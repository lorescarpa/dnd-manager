"""Generates the Flyway migrations with the SRD 5.1 catalog (docs/decisions.md, "Dati SRD").

Reads the JSON files of the 5e-database dataset at a fixed commit and writes, in
backend/src/main/resources/db/migration:
- V4__srd_data.sql: spells, features, spellcasting tables, weapons (already applied: the output
  must stay the same);
- V8__srd_feature_data.sql: data of the automated features (values per level, racial traits,
  draconic ancestries, monk weapons).
Only the standard library is used.

    python tools/srd-import/generate_srd_migration.py                 # downloads the files
    python tools/srd-import/generate_srd_migration.py --source DIR    # reads the same files from DIR

Files: 5e-SRD-{Spells,Features,Subclasses,Levels,Equipment,Traits}.json and the dataset's LICENSE.md.

The output is sorted, so the same commit always gives the same file. Every value is mapped to the
enums of docs/api.yaml; anything unexpected stops the script instead of being skipped silently.
"""

import argparse
import json
import pathlib
import re
import sys
import urllib.request

COMMIT = "7a36b5c14508eec72b9acfc804a485fed403cff6"
BASE_URL = ("https://raw.githubusercontent.com/5e-bits/5e-srd-api/" + COMMIT
            + "/packages/5e-database/src/2014/en/5e-SRD-{}.json")
FILES = ["Spells", "Features", "Subclasses", "Levels", "Equipment", "Traits"]
LICENSE_URL = "https://raw.githubusercontent.com/5e-bits/5e-srd-api/" + COMMIT + "/LICENSE.md"
OUTPUT_DIR = pathlib.Path(__file__).resolve().parents[2] / "backend/src/main/resources/db/migration"
CATALOG_FILE = "V4__srd_data.sql"
FEATURE_DATA_FILE = "V8__srd_feature_data.sql"

CLASSES = {"barbarian", "bard", "cleric", "druid", "fighter", "monk", "paladin", "ranger",
           "rogue", "sorcerer", "warlock", "wizard"}
SUBCLASSES = {"berserker": "BERSERKER", "lore": "LORE", "life": "LIFE", "land": "LAND",
              "champion": "CHAMPION", "open-hand": "OPEN_HAND", "devotion": "DEVOTION",
              "hunter": "HUNTER", "thief": "THIEF", "draconic": "DRACONIC", "fiend": "FIEND",
              "evocation": "EVOCATION"}
ABILITIES = {"str", "dex", "con", "int", "wis", "cha"}
DAMAGE_TYPES = {"acid", "bludgeoning", "cold", "fire", "force", "lightning", "necrotic",
                "piercing", "poison", "psychic", "radiant", "slashing", "thunder"}
DICE = {4, 6, 8, 10, 12}
WEAPON_PROPERTIES = {"ammunition", "finesse", "heavy", "light", "loading", "reach", "special",
                     "thrown", "two-handed", "versatile"}
# Marks monk weapons, not an SRD property: left out of the properties in V4, imported in V8 as the
# monk column (decisions.md).
IGNORED_WEAPON_PROPERTIES = {"monk"}
RACES = {"dragonborn", "dwarf", "elf", "gnome", "half-elf", "halfling", "half-orc", "human", "tiefling"}
SUBRACES = {"hill-dwarf", "high-elf", "lightfoot-halfling", "rock-gnome"}
# Values per level of the class tables (class_specific, subclass_specific), imported as integers.
# Dictionaries and lists are converted in class_level_values; anything else stops the script.
CLASS_VALUES = {
    "barbarian": {"rage_count", "rage_damage_bonus", "brutal_critical_dice"},
    "bard": {"bardic_inspiration_die", "song_of_rest_die", "magical_secrets_max_5", "magical_secrets_max_7",
             "magical_secrets_max_9"},
    "cleric": {"channel_divinity_charges"},
    "druid": set(),
    "fighter": {"action_surges", "indomitable_uses", "extra_attacks"},
    "monk": {"martial_arts", "ki_points", "unarmored_movement"},
    "paladin": {"aura_range"},
    "ranger": {"favored_enemies", "favored_terrain"},
    "rogue": {"sneak_attack"},
    "sorcerer": {"sorcery_points", "metamagic_known", "creating_spell_slots"},
    "warlock": {"invocations_known", "mystic_arcanum_level_6", "mystic_arcanum_level_7", "mystic_arcanum_level_8",
                "mystic_arcanum_level_9"},
    "wizard": {"arcane_recovery_levels"},
}
SUBCLASS_VALUES = {"devotion": {"aura_range"}, "lore": {"additional_magical_secrets_max_lvl"}}
# Descriptive only, not imported: challenge ratings of Destroy Undead and Wild Shape (fractions in
# the dataset) and the movements of Wild Shape (the beast stats are out of scope).
IGNORED_CLASS_VALUES = {"destroy_undead_cr", "wild_shape_max_cr", "wild_shape_swim", "wild_shape_fly"}
# The dataset writes "no limit" as 9999 (Rage at 20th level): imported as NULL.
UNLIMITED = 9999

# Dice that the dataset lists as damage but are not: Sleep's 5d8 are the hit points of the
# creatures it affects. The description stays; the cast effect has no damage.
NOT_DAMAGE = {"sleep"}
# Domain spells that the dataset leaves out: the SRD lists Guardian of Faith among the 7th-level
# spells of the Life Domain, next to Death Ward.
MISSING_SUBCLASS_SPELLS = {("LIFE", "guardian-of-faith", 7, None)}
DICE_EXPRESSION = re.compile(r"^(?:(\d+)d(\d+)|(\d+))(?: \+ (\d+|MOD))?$")


class DataError(Exception):
    pass


def check(condition, message):
    if not condition:
        raise DataError(message)


# ---------- loading ----------

def read(source, file_name, url):
    if source:
        return (pathlib.Path(source) / file_name).read_text(encoding="utf-8")
    with urllib.request.urlopen(url) as response:
        return response.read().decode("utf-8")


def load(source):
    data = {name: json.loads(read(source, f"5e-SRD-{name}.json", BASE_URL.format(name))) for name in FILES}
    # MIT: the notice must go with every copy of the data, so it is written into the migration.
    data["LICENSE"] = read(source, "LICENSE.md", LICENSE_URL)
    check("MIT License" in data["LICENSE"], "unexpected dataset license")
    return data


# ---------- mapping helpers ----------

def class_code(reference):
    check(reference["index"] in CLASSES, f"unknown class {reference['index']}")
    return reference["index"].upper()


def subclass_code(reference):
    check(reference["index"] in SUBCLASSES, f"unknown subclass {reference['index']}")
    return SUBCLASSES[reference["index"]]


def damage_type_code(reference):
    check(reference["index"] in DAMAGE_TYPES, f"unknown damage type {reference['index']}")
    return reference["index"].upper()


def die_code(faces):
    check(faces in DICE, f"unsupported die d{faces}")
    return f"D{faces}"


def parse_dice(expression):
    """'2d8 + MOD' -> (2, 'D8', 0, True); '4d8 + 15' -> (4, 'D8', 15, False); '10' -> (0, None, 10, False)."""
    match = DICE_EXPRESSION.match(expression)
    check(match is not None, f"unsupported dice expression {expression!r}")
    count, faces, fixed, plus = match.groups()
    if fixed is not None:
        dice = (0, None, int(fixed))
    else:
        dice = (int(count), die_code(int(faces)), 0)
    if plus == "MOD":
        return dice + (True,)
    return (dice[0], dice[1], dice[2] + (int(plus) if plus else 0), False)


def choose_alternative(spell_key, position, expression):
    """'4d6 OR 5d6' (only Flame Strike above 5th level): the extra die goes to one damage type of
    the caster's choice. The first damage entry takes the increased value, the others the base one,
    so the total is right; the client can still move the die."""
    if " OR " not in expression:
        return expression
    check(spell_key == "flame-strike", f"{spell_key}: alternative damage {expression!r}")
    base, increased = expression.split(" OR ")
    return increased if position == 0 else base


def text(paragraphs):
    return "\n\n".join(paragraphs)


def last_segment(url):
    return url.rstrip("/").rsplit("/", 1)[1]


# ---------- spells ----------

def spells(data):
    rows, classes, subclasses, dice = [], [], [], []
    for spell in data["Spells"]:
        key = spell["index"]
        components = set(spell["components"])
        check(components <= {"V", "S", "M"}, f"{key}: components {components}")
        save = None
        if "dc" in spell:
            save = spell["dc"]["dc_type"]["index"]
            check(save in ABILITIES, f"{key}: save {save}")
            save = save.upper()
        attack = spell.get("attack_type")
        check(attack in (None, "melee", "ranged"), f"{key}: attack {attack}")
        rows.append((key, spell["name"], spell["level"], spell["school"]["name"], spell["casting_time"],
                     spell["range"], "V" in components, "S" in components, "M" in components,
                     spell.get("material") if "M" in components else None, spell["duration"],
                     spell["ritual"], spell["concentration"], text(spell["desc"]),
                     text(spell["higher_level"]) if spell.get("higher_level") else None,
                     attack.upper() if attack else None, save))
        classes += [(key, class_code(c)) for c in spell["classes"]]
        subclasses += [(key, subclass_code(s)) for s in spell.get("subclasses", [])]

        for position, damage in enumerate([] if key in NOT_DAMAGE else spell.get("damage", [])):
            damage_type = damage_type_code(damage["damage_type"]) if "damage_type" in damage else None
            scalings = [s for s in ("damage_at_slot_level", "damage_at_character_level") if s in damage]
            check(len(scalings) == 1, f"{key}: damage scaling {scalings}")
            scaling = "SLOT" if scalings[0] == "damage_at_slot_level" else "CHARACTER"
            for level, expression in damage[scalings[0]].items():
                dice.append((key, "DAMAGE", position, damage_type, scaling, int(level))
                            + parse_dice(choose_alternative(key, position, expression)))
        for level, expression in spell.get("heal_at_slot_level", {}).items():
            dice.append((key, "HEALING", 0, None, "SLOT", int(level)) + parse_dice(expression))
    return rows, classes, subclasses, dice


# ---------- features ----------

def option_prerequisites(feature):
    """Level, feature and spell required by an option (e.g. an eldritch invocation)."""
    min_level = required_feature = required_spell = None
    for prerequisite in feature.get("prerequisites", []):
        kind = prerequisite["type"]
        if kind == "level":
            min_level = prerequisite["level"]
        elif kind == "feature":
            required_feature = last_segment(prerequisite["feature"])
        elif kind == "spell":
            required_spell = last_segment(prerequisite["spell"])
        else:
            raise DataError(f"{feature['index']}: prerequisite {prerequisite}")
    return min_level, required_feature, required_spell


def counts_from_levels(data, class_index, field):
    """[(level, count)] where the count changes, from the class tables (e.g. invocations_known)."""
    result, previous = [], 0
    for entry in sorted((e for e in data["Levels"]
                         if e["class"]["index"] == class_index and "subclass" not in e),
                        key=lambda e: e["level"]):
        count = entry["class_specific"][field]
        if count != previous and count > 0:
            result.append((entry["level"], count))
        previous = count
    return result


def features(data):
    by_key = {f["index"]: f for f in data["Features"]}
    rows, counts, options = [], [], []
    for feature in data["Features"]:
        key = feature["index"]
        rows.append((key, feature["name"], class_code(feature["class"]),
                     subclass_code(feature["subclass"]) if "subclass" in feature else None,
                     feature["level"], text(feature["desc"]),
                     feature["parent"]["index"] if "parent" in feature else None))

        specific = feature.get("feature_specific", {})
        check(set(specific) <= {"subfeature_options", "invocations", "enemy_type_options",
                                "terrain_type_options", "expertise_options"}, f"{key}: {specific.keys()}")
        if "subfeature_options" in specific:
            choice = specific["subfeature_options"]
            counts.append((key, feature["level"], choice["choose"]))
            references = [o["item"] for o in choice["from"]["options"]]
        elif "invocations" in specific:
            counts += [(key, level, count)
                       for level, count in counts_from_levels(data, "warlock", "invocations_known")]
            references = specific["invocations"]
        else:
            references = None
        if references is not None:
            for position, reference in enumerate(references):
                option = by_key[reference["index"]]
                options.append((key, option["index"], position, option["name"], text(option["desc"]))
                               + option_prerequisites(option))

        for field in ("enemy_type_options", "terrain_type_options"):
            if field in specific:
                choice = specific[field]
                counts.append((key, feature["level"], choice["choose"]))
                for position, value in enumerate(choice["from"]["options"]):
                    check(re.fullmatch(r"[a-z]+", value) is not None, f"{key}: option {value!r}")
                    options.append((key, value, position, value.capitalize(), "", None, None, None))
        # expertise_options: chosen with skillExpertise, not with featureChoices.

    # Parents before their options (self-referencing foreign key).
    rows.sort(key=lambda r: (r[6] is not None, r[0]))
    return rows, counts, options


def subclass_spells(data):
    rows = set()
    for subclass in data["Subclasses"]:
        for entry in subclass.get("spells", []):
            min_level, required_feature = None, None
            for prerequisite in entry["prerequisites"]:
                if prerequisite["type"] == "level":
                    min_level = int(prerequisite["index"].rsplit("-", 1)[1])
                elif prerequisite["type"] == "feature":
                    required_feature = prerequisite["index"]
                else:
                    raise DataError(f"{subclass['index']}: prerequisite {prerequisite}")
            check(min_level is not None, f"{subclass['index']}: {entry}")
            rows.add((subclass_code(subclass), entry["spell"]["index"], min_level, required_feature))
    check(not MISSING_SUBCLASS_SPELLS & rows, "a missing subclass spell is now in the dataset")
    rows |= MISSING_SUBCLASS_SPELLS
    return sorted(rows, key=lambda r: (r[0], r[1], r[3] or ""))


# ---------- class tables ----------

def class_spellcasting(data):
    rows = []
    for entry in data["Levels"]:
        if "subclass" in entry or "spellcasting" not in entry:
            continue
        spellcasting = entry["spellcasting"]
        rows.append((class_code(entry["class"]), entry["level"], spellcasting.get("cantrips_known"),
                     spellcasting.get("spells_known"))
                    + tuple(spellcasting.get(f"spell_slots_level_{n}", 0) for n in range(1, 10)))
    return rows


# ---------- weapons ----------

def weapons(data):
    rows, properties = [], []
    for item in data["Equipment"]:
        if item.get("equipment_category", {}).get("index") != "weapon":
            continue
        key = item["index"]
        damage = item.get("damage")
        if damage is None or "d" not in damage["damage_dice"]:
            continue  # net, blowgun: no damage dice (decisions.md)
        count, die, bonus, modifier = parse_dice(damage["damage_dice"])
        check(bonus == 0 and not modifier, f"{key}: damage {damage}")
        versatile = None
        if item.get("two_handed_damage"):
            versatile = parse_dice(item["two_handed_damage"]["damage_dice"])[1]
        kind = item["weapon_range"].upper()
        check(kind in ("MELEE", "RANGED"), f"{key}: range {kind}")
        span = item["range"] if kind == "RANGED" else item.get("throw_range")
        normal_range, long_range = (span["normal"], span["long"]) if span else (None, None)
        rows.append((key, item["name"], item["weapon_category"].upper(), kind, count, die, versatile,
                     damage_type_code(damage["damage_type"]), normal_range, long_range))
        for reference in item.get("properties", []):
            name = reference["index"]
            if name in IGNORED_WEAPON_PROPERTIES:
                continue
            check(name in WEAPON_PROPERTIES, f"{key}: property {name}")
            properties.append((key, name.upper().replace("-", "_")))
    return rows, properties


# ---------- automated features: values per level ----------

def class_value_rows(class_index, subclass, values_by_level, known):
    """Rows (class, subclass, key, level, value) for the levels where a value changes."""
    rows, previous = [], {}
    for level in sorted(values_by_level):
        flat = {}
        for key, value in values_by_level[level].items():
            if key in IGNORED_CLASS_VALUES:
                continue
            check(key in known, f"{class_index}: unknown value {key}")
            if key == "martial_arts":
                check(value["dice_count"] == 1, f"martial arts {value}")
                flat["martial_arts_die"] = value["dice_value"]
            elif key == "sneak_attack":
                check(value["dice_value"] == 6, f"sneak attack {value}")
                flat["sneak_attack_dice"] = value["dice_count"]
            elif key == "creating_spell_slots":
                for slot in value:
                    flat[f"creating_spell_slot_cost_{slot['spell_slot_level']}"] = slot["sorcery_point_cost"]
            else:
                check(isinstance(value, int) and not isinstance(value, bool), f"{class_index} {key}: {value!r}")
                check(value != UNLIMITED or key == "rage_count", f"{class_index} {key}: unexpected {UNLIMITED}")
                flat[key] = None if value == UNLIMITED else value
        for key, value in flat.items():
            if previous.get(key, 0) != value:
                rows.append((class_code({"index": class_index}), subclass, key, level, value))
            previous[key] = value
    return rows


def class_level_values(data):
    by_class, by_subclass = {}, {}
    for entry in data["Levels"]:
        class_index = entry["class"]["index"]
        if "subclass" in entry:
            values = entry.get("subclass_specific") or {}
            by_subclass.setdefault((class_index, entry["subclass"]["index"]), {})[entry["level"]] = values
        else:
            by_class.setdefault(class_index, {})[entry["level"]] = entry.get("class_specific") or {}
    check(set(by_class) == CLASSES, f"classes {set(by_class)}")
    rows = []
    for class_index, levels in by_class.items():
        check(sorted(levels) == list(range(1, 21)), f"{class_index}: levels {sorted(levels)}")
        rows += class_value_rows(class_index, None, levels, CLASS_VALUES[class_index])
    for (class_index, subclass_index), levels in by_subclass.items():
        rows += class_value_rows(class_index, subclass_code({"index": subclass_index}), levels,
                                 SUBCLASS_VALUES.get(subclass_index, set()))
    return rows


# ---------- automated features: racial traits ----------

def race_code(index, known):
    check(index in known, f"unknown race or subrace {index}")
    return index.upper().replace("-", "_")


def traits(data):
    rows, races, spell_options, ancestries, breath = [], [], [], [], set()
    for trait in data["Traits"]:
        key = trait["index"]
        specific = trait.get("trait_specific", {})
        if "parent" in trait:
            check(trait["parent"]["index"] == "draconic-ancestry", f"{key}: parent {trait['parent']}")
            ancestries.append(draconic_ancestry(key, specific, breath))
            continue
        rows.append((key, trait["name"], text(trait["desc"])))
        races += [(key, race_code(r["index"], RACES), None) for r in trait.get("races", [])]
        races += [(key, None, race_code(s["index"], SUBRACES)) for s in trait.get("subraces", [])]
        check(trait.get("races") or trait.get("subraces"), f"{key}: no race")
        check(set(specific) <= {"spell_options", "subtrait_options"}, f"{key}: {specific.keys()}")
        if "spell_options" in specific:
            choice = specific["spell_options"]
            check(choice["choose"] == 1, f"{key}: choose {choice['choose']}")
            spell_options += [(key, option["item"]["index"], position)
                              for position, option in enumerate(choice["from"]["options"])]
        # proficiency_choices, language_options: chosen by the user, not imported.
    check(len(ancestries) == 10, f"{len(ancestries)} draconic ancestries")
    check(len(breath) == 1, f"breath weapon damage differs by ancestry: {breath}")
    breath_rows = [(int(level),) + parse_dice(expression)[:2] for level, expression in next(iter(breath))]
    return rows, races, spell_options, ancestries, breath_rows


def draconic_ancestry(key, specific, breath):
    """(ancestry, damage type, area shape, area size, save) of a draconic-ancestry-<colour> trait."""
    weapon = specific["breath_weapon"]
    check(weapon["usage"] == {"type": "per rest", "times": 1}, f"{key}: usage {weapon['usage']}")
    check(weapon["dc"]["success_type"] == "half", f"{key}: {weapon['dc']}")
    save = weapon["dc"]["dc_type"]["index"]
    check(save in ("dex", "con"), f"{key}: save {save}")
    area = weapon["area_of_effect"]
    check(area["type"] in ("cone", "line"), f"{key}: area {area}")
    check(len(weapon["damage"]) == 1, f"{key}: damage {weapon['damage']}")
    damage = weapon["damage"][0]
    damage_type = damage_type_code(specific["damage_type"])
    check(damage_type_code(damage["damage_type"]) == damage_type, f"{key}: damage type")
    breath.add(tuple(sorted(damage["damage_at_character_level"].items(), key=lambda item: int(item[0]))))
    return (key.removeprefix("draconic-ancestry-").upper(), damage_type, area["type"].upper(), area["size"],
            save.upper())


def monk_weapons(data):
    keys = [item["index"] for item in data["Equipment"]
            if item.get("equipment_category", {}).get("index") == "weapon"
            and any(p["index"] == "monk" for p in item.get("properties", []))]
    check(keys, "no monk weapons")
    return sorted(keys)


# ---------- SQL ----------

def literal(value):
    if value is None:
        return "NULL"
    if isinstance(value, bool):
        return "true" if value else "false"
    if isinstance(value, int):
        return str(value)
    check(isinstance(value, str) and "\x00" not in value, f"unsupported value {value!r}")
    return "'" + value.replace("'", "''") + "'"


def sort_key(row):
    """NULL first; the values of a column always have the same type, so they compare."""
    return tuple((0, 0) if value is None else (1, value) for value in row)


def insert(table, columns, rows, batch=100, keep_order=False):
    """Multi-row INSERTs; rows sorted (unless keep_order) so the output does not depend on the input order."""
    rows = list(rows) if keep_order else sorted(rows, key=sort_key)
    statements = []
    for start in range(0, len(rows), batch):
        values = ",\n".join("    (" + ", ".join(literal(v) for v in row) + ")" for row in rows[start:start + batch])
        statements.append(f"INSERT INTO {table} ({', '.join(columns)}) VALUES\n{values};\n")
    return "".join(statements)


def header(data):
    return (
        "-- GENERATO da tools/srd-import/generate_srd_migration.py: non modificare a mano.\n"
        f"-- Fonte: 5e-bits/5e-srd-api@{COMMIT}, packages/5e-database/src/2014/en.\n"
        "-- Contenuto: System Reference Document 5.1 di Wizards of the Coast LLC, licenza CC-BY-4.0.\n"
        "-- Dataset: 5e-database, licenza MIT, testo completo qui sotto.\n--\n"
        + "".join(("-- " + line).rstrip() + "\n" for line in data["LICENSE"].strip().splitlines())
        + "\n")


def generate_feature_data(data):
    trait_rows, trait_races, trait_spells, ancestries, breath = traits(data)
    monk = monk_weapons(data)
    weapon_keys = {row[0] for row in weapons(data)[0]}
    check(set(monk) <= weapon_keys, f"monk weapons not in the catalog: {set(monk) - weapon_keys}")
    parts = [
        insert("srd_class_level_values", ["character_class", "subclass", "value_key", "level", "value"],
               class_level_values(data)),
        insert("srd_traits", ["key", "name", "description"], trait_rows),
        insert("srd_trait_races", ["trait_key", "race", "subrace"], trait_races),
        insert("srd_trait_spell_options", ["trait_key", "spell_key", "position"], trait_spells),
        insert("srd_draconic_ancestries", ["ancestry", "damage_type", "area_shape", "area_size", "save_ability"],
               ancestries),
        insert("srd_breath_weapon_damage", ["min_level", "dice_count", "die"], breath),
        "UPDATE srd_weapons SET monk = true WHERE key IN (\n    "
        + ",\n    ".join(literal(key) for key in monk) + ");\n",
    ]
    return header(data) + "\n".join(parts)


def generate(data):
    spell_rows, spell_classes, spell_subclasses, spell_dice = spells(data)
    feature_rows, choice_counts, feature_options = features(data)
    weapon_rows, weapon_properties = weapons(data)
    parts = [
        insert("srd_spells", ["key", "name", "level", "school", "casting_time", "spell_range", "component_verbal",
                              "component_somatic", "component_material", "material", "duration", "ritual",
                              "concentration", "description", "higher_level", "attack_kind", "save_ability"],
               spell_rows),
        insert("srd_spell_classes", ["spell_key", "character_class"], spell_classes),
        insert("srd_spell_subclasses", ["spell_key", "subclass"], spell_subclasses),
        insert("srd_spell_dice", ["spell_key", "effect", "position", "damage_type", "scaling", "level",
                                  "dice_count", "die", "bonus", "adds_modifier"], spell_dice),
        insert("srd_features", ["key", "name", "character_class", "subclass", "level", "description",
                                "parent_key"], feature_rows, keep_order=True),
        insert("srd_feature_choice_counts", ["feature_key", "level", "count"], choice_counts),
        insert("srd_feature_options", ["feature_key", "option_key", "position", "name", "description",
                                       "min_level", "required_feature", "required_spell"], feature_options),
        insert("srd_subclass_spells", ["subclass", "spell_key", "min_level", "required_feature"],
               subclass_spells(data)),
        insert("srd_class_spellcasting", ["character_class", "level", "cantrips_known", "spells_known"]
               + [f"slots_level_{n}" for n in range(1, 10)], class_spellcasting(data)),
        insert("srd_weapons", ["key", "name", "category", "kind", "damage_dice_count", "damage_die",
                               "versatile_die", "damage_type", "normal_range", "long_range"], weapon_rows),
        insert("srd_weapon_properties", ["weapon_key", "property"], weapon_properties),
    ]
    return header(data) + "\n".join(parts)


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--source", help="directory with the 5e-SRD-*.json files (default: download)")
    parser.add_argument("--output-dir", default=str(OUTPUT_DIR), help="directory of the migrations to write")
    arguments = parser.parse_args()
    try:
        data = load(arguments.source)
        migrations = {CATALOG_FILE: generate(data), FEATURE_DATA_FILE: generate_feature_data(data)}
    except DataError as error:
        sys.exit(f"Unexpected data: {error}")
    for name, sql in migrations.items():
        path = pathlib.Path(arguments.output_dir) / name
        path.write_text(sql, encoding="utf-8", newline="\n")
        print(f"Written {path}")


if __name__ == "__main__":
    main()
