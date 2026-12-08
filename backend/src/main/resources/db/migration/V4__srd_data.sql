-- GENERATO da tools/srd-import/generate_srd_migration.py: non modificare a mano.
-- Fonte: 5e-bits/5e-srd-api@7a36b5c14508eec72b9acfc804a485fed403cff6, packages/5e-database/src/2014/en.
-- Contenuto: System Reference Document 5.1 di Wizards of the Coast LLC, licenza CC-BY-4.0.
-- Dataset: 5e-database, licenza MIT, testo completo qui sotto.
--
-- MIT License
--
-- Copyright (c) [2018-2020] [Adrian Padua, Christopher Ward]
--
-- Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:
--
-- The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.
--
-- THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

INSERT INTO srd_spells (key, name, level, school, casting_time, spell_range, component_verbal, component_somatic, component_material, material, duration, ritual, concentration, description, higher_level, attack_kind, save_ability) VALUES
    ('acid-arrow', 'Acid Arrow', 2, 'Evocation', '1 action', '90 feet', true, true, true, 'Powdered rhubarb leaf and an adder''s stomach.', 'Instantaneous', false, false, 'A shimmering green arrow streaks toward a target within range and bursts in a spray of acid. Make a ranged spell attack against the target. On a hit, the target takes 4d4 acid damage immediately and 2d4 acid damage at the end of its next turn. On a miss, the arrow splashes the target with acid for half as much of the initial damage and no damage at the end of its next turn.', 'When you cast this spell using a spell slot of 3rd level or higher, the damage (both initial and later) increases by 1d4 for each slot level above 2nd.', 'RANGED', NULL),
    ('acid-splash', 'Acid Splash', 0, 'Conjuration', '1 action', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You hurl a bubble of acid. Choose one creature within range, or choose two creatures within range that are within 5 feet of each other. A target must succeed on a dexterity saving throw or take 1d6 acid damage.

This spell''s damage increases by 1d6 when you reach 5th level (2d6), 11th level (3d6), and 17th level (4d6).', NULL, NULL, 'DEX'),
    ('aid', 'Aid', 2, 'Abjuration', '1 action', '30 feet', true, true, true, 'A tiny strip of white cloth.', '8 hours', false, false, 'Your spell bolsters your allies with toughness and resolve. Choose up to three creatures within range. Each target''s hit point maximum and current hit points increase by 5 for the duration.', 'When you cast this spell using a spell slot of 3rd level or higher, a target''s hit points increase by an additional 5 for each slot level above 2nd.', NULL, NULL),
    ('alarm', 'Alarm', 1, 'Abjuration', '1 minute', '30 feet', true, true, true, 'A tiny bell and a piece of fine silver wire.', '8 hours', true, false, 'You set an alarm against unwanted intrusion. Choose a door, a window, or an area within range that is no larger than a 20-foot cube. Until the spell ends, an alarm alerts you whenever a Tiny or larger creature touches or enters the warded area. When you cast the spell, you can designate creatures that won''t set off the alarm. You also choose whether the alarm is mental or audible.

A mental alarm alerts you with a ping in your mind if you are within 1 mile of the warded area. This ping awakens you if you are sleeping.

An audible alarm produces the sound of a hand bell for 10 seconds within 60 feet.', NULL, NULL, NULL),
    ('alter-self', 'Alter Self', 2, 'Transmutation', '1 action', 'Self', true, true, false, NULL, 'Up to 1 hour', false, true, 'You assume a different form. When you cast the spell, choose one of the following options, the effects of which last for the duration of the spell. While the spell lasts, you can end one option as an action to gain the benefits of a different one.

***Aquatic Adaptation.*** You adapt your body to an aquatic environment, sprouting gills and growing webbing between your fingers. You can breathe underwater and gain a swimming speed equal to your walking speed.

***Change Appearance.*** You transform your appearance. You decide what you look like, including your height, weight, facial features, sound of your voice, hair length, coloration, and distinguishing characteristics, if any. You can make yourself appear as a member of another race, though none of your statistics change. You also can''t appear as a creature of a different size than you, and your basic shape stays the same; if you''re bipedal, you can''t use this spell to become quadrupedal, for instance. At any time for the duration of the spell, you can use your action to change your appearance in this way again.

***Natural Weapons.*** You grow claws, fangs, spines, horns, or a different natural weapon of your choice. Your unarmed strikes deal 1d6 bludgeoning, piercing, or slashing damage, as appropriate to the natural weapon you chose, and you are proficient with your unarmed strikes. Finally, the natural weapon is magic and you have a +1 bonus to the attack and damage rolls you make using it.', NULL, NULL, NULL),
    ('animal-friendship', 'Animal Friendship', 1, 'Enchantment', '1 action', '30 feet', true, true, true, 'A morsel of food.', '24 hours', false, false, 'This spell lets you convince a beast that you mean it no harm. Choose a beast that you can see within range. It must see and hear you. If the beast''s Intelligence is 4 or higher, the spell fails. Otherwise, the beast must succeed on a wisdom saving throw or be charmed by you for the spell''s duration. If you or one of your companions harms the target, the spells ends.', NULL, NULL, 'WIS'),
    ('animal-messenger', 'Animal Messenger', 2, 'Enchantment', '1 action', '30 feet', true, true, true, 'A morsel of food.', '24 hours', true, false, 'By means of this spell, you use an animal to deliver a message. Choose a Tiny beast you can see within range, such as a squirrel, a blue jay, or a bat. You specify a location, which you must have visited, and a recipient who matches a general description, such as "a man or woman dressed in the uniform of the town guard" or "a red-haired dwarf wearing a pointed hat." You also speak a message of up to twenty-five words. The target beast travels for the duration of the spell toward the specified location, covering about 50 miles per 24 hours for a flying messenger, or 25 miles for other animals.

When the messenger arrives, it delivers your message to the creature that you described, replicating the sound of your voice. The messenger speaks only to a creature matching the description you gave. If the messenger doesn''t reach its destination before the spell ends, the message is lost, and the beast makes its way back to where you cast this spell.', 'If you cast this spell using a spell slot of 3nd level or higher, the duration of the spell increases by 48 hours for each slot level above 2nd.', NULL, NULL),
    ('animal-shapes', 'Animal Shapes', 8, 'Transmutation', '1 action', '30 feet', true, true, false, NULL, 'Up to 24 hours', false, true, 'Your magic turns others into beasts. Choose any number of willing creatures that you can see within range. You transform each target into the form of a Large or smaller beast with a challenge rating of 4 or lower. On subsequent turns, you can use your action to transform affected creatures into new forms.

The transformation lasts for the duration for each target, or until the target drops to 0 hit points or dies. You can choose a different form for each target. A target''s game statistics are replaced by the statistics of the chosen beast, though the target retains its alignment and Intelligence, Wisdom, and Charisma scores. The target assumes the hit points of its new form, and when it reverts to its normal form, it returns to the number of hit points it had before it transformed. If it reverts as a result of dropping to 0 hit points, any excess damage carries over to its normal form. As long as the excess damage doesn''t reduce the creature''s normal form to 0 hit points, it isn''t knocked unconscious. The creature is limited in the actions it can perform by the nature of its new form, and it can''t speak or cast spells.

The target''s gear melds into the new form. The target can''t activate, wield, or otherwise benefit from any of its equipment.', NULL, NULL, NULL),
    ('animate-dead', 'Animate Dead', 3, 'Necromancy', '1 minute', '10 feet', true, true, true, 'A drop of blood, a piece of flesh, and a pinch of bone dust.', 'Instantaneous', false, false, 'This spell creates an undead servant. Choose a pile of bones or a corpse of a Medium or Small humanoid within range. Your spell imbues the target with a foul mimicry of life, raising it as an undead creature. The target becomes a skeleton if you chose bones or a zombie if you chose a corpse (the GM has the creature''s game statistics).

On each of your turns, you can use a bonus action to mentally command any creature you made with this spell if the creature is within 60 feet of you (if you control multiple creatures, you can command any or all of them at the same time, issuing the same command to each one). You decide what action the creature will take and where it will move during its next turn, or you can issue a general command, such as to guard a particular chamber or corridor. If you issue no commands, the creature only defends itself against hostile creatures. Once given an order, the creature continues to follow it until its task is complete.

The creature is under your control for 24 hours, after which it stops obeying any command you''ve given it. To maintain control of the creature for another 24 hours, you must cast this spell on the creature again before the current 24-hour period ends. This use of the spell reasserts your control over up to four creatures you have animated with this spell, rather than animating a new one.', 'When you cast this spell using a spell slot of 4th level or higher, you animate or reassert control over two additional undead creatures for each slot level above 3rd. Each of the creatures must come from a different corpse or pile of bones.', NULL, NULL),
    ('animate-objects', 'Animate Objects', 5, 'Transmutation', '1 action', '120 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'Objects come to life at your command. Choose up to ten nonmagical objects within range that are not being worn or carried. Medium targets count as two objects, Large targets count as four objects, Huge targets count as eight objects. You can''t animate any object larger than Huge. Each target animates and becomes a creature under your control until the spell ends or until reduced to 0 hit points.

As a bonus action, you can mentally command any creature you made with this spell if the creature is within 500 feet of you (if you control multiple creatures, you can command any or all of them at the same time, issuing the same command to each one). You decide what action the creature will take and where it will move during its next turn, or you can issue a general command, such as to guard a particular chamber or corridor. If you issue no commands, the creature only defends itself against hostile creatures. Once given an order, the creature continues to follow it until its task is complete.

##### Animated Object Statistics

| Size | HP | AC | Attack | Str | Dex |

|---|---|---|---|---|---|

| Tiny | 20 | 18 | +8 to hit, 1d4 + 4 damage | 4 | 18 |

| Small | 25 | 16 | +6 to hit, 1d8 + 2 damage | 6 | 14 |

| Medium | 40 | 13 | +5 to hit, 2d6 + 1 damage | 10 | 12 |

| Large | 50 | 10 | +6 to hit, 2d10 + 2 damage | 14 | 10 |

| Huge | 80 | 10 | +8 to hit, 2d12 + 4 damage | 18 | 6 |

An animated object is a construct with AC, hit points, attacks, Strength, and Dexterity determined by its size. Its Constitution is 10 and its Intelligence and Wisdom are 3, and its Charisma is 1. Its speed is 30 feet; if the object lacks legs or other appendages it can use for locomotion, it instead has a flying speed of 30 feet and can hover. If the object is securely attached to a surface or a larger object, such as a chain bolted to a wall, its speed is 0. It has blindsight with a radius of 30 feet and is blind beyond that distance. When the animated object drops to 0 hit points, it reverts to its original object form, and any remaining damage carries over to its original object form.

If you command an object to attack, it can make a single melee attack against a creature within 5 feet of it. It makes a slam attack with an attack bonus and bludgeoning damage determined by its size. The GM might rule that a specific object inflicts slashing or piercing damage based on its form.', 'If you cast this spell using a spell slot of 6th level or higher, you can animate two additional objects for each slot level above 5th.', NULL, NULL),
    ('antilife-shell', 'Antilife Shell', 5, 'Abjuration', '1 action', 'Self', true, true, false, NULL, 'Up to 1 hour', false, true, 'A shimmering barrier extends out from you in a 10-foot radius and moves with you, remaining centered on you and hedging out creatures other than undead and constructs. The barrier lasts for the duration.

The barrier prevents an affected creature from passing or reaching through. An affected creature can cast spells or make attacks with ranged or reach weapons through the barrier.

If you move so that an affected creature is forced to pass through the barrier, the spell ends.', NULL, NULL, NULL),
    ('antimagic-field', 'Antimagic Field', 8, 'Abjuration', '1 action', 'Self', true, true, true, 'A pinch of powdered iron or iron filings.', 'Up to 1 hour', false, true, 'A 10-foot-radius invisible sphere of antimagic surrounds you. This area is divorced from the magical energy that suffuses the multiverse. Within the sphere, spells can''t be cast, summoned creatures disappear, and even magic items become mundane. Until the spell ends, the sphere moves with you, centered on you.

Spells and other magical effects, except those created by an artifact or a deity, are suppressed in the sphere and can''t protrude into it. A slot expended to cast a suppressed spell is consumed. While an effect is suppressed, it doesn''t function, but the time it spends suppressed counts against its duration.

***Targeted Effects.*** Spells and other magical effects, such as magic missile and charm person, that target a creature or an object in the sphere have no effect on that target.

***Areas of Magic.*** The area of another spell or magical effect, such as fireball, can''t extend into the sphere. If the sphere overlaps an area of magic, the part of the area that is covered by the sphere is suppressed. For example, the flames created by a wall of fire are suppressed within the sphere, creating a gap in the wall if the overlap is large enough.

***Spells.*** Any active spell or other magical effect on a creature or an object in the sphere is suppressed while the creature or object is in it.

***Magic Items.*** The properties and powers of magic items are suppressed in the sphere. For example, a +1 longsword in the sphere functions as a nonmagical longsword.

A magic weapon''s properties and powers are suppressed if it is used against a target in the sphere or wielded by an attacker in the sphere. If a magic weapon or a piece of magic ammunition fully leaves the sphere (for example, if you fire a magic arrow or throw a magic spear at a target outside the sphere), the magic of the item ceases to be suppressed as soon as it exits.

***Magical Travel.*** Teleportation and planar travel fail to work in the sphere, whether the sphere is the destination or the departure point for such magical travel. A portal to another location, world, or plane of existence, as well as an opening to an extradimensional space such as that created by the rope trick spell, temporarily closes while in the sphere.

***Creatures and Objects.*** A creature or object summoned or created by magic temporarily winks out of existence in the sphere. Such a creature instantly reappears once the space the creature occupied is no longer within the sphere.

***Dispel Magic.*** Spells and magical effects such as dispel magic have no effect on the sphere. Likewise, the spheres created by different antimagic field spells don''t nullify each other.', NULL, NULL, NULL),
    ('antipathy-sympathy', 'Antipathy/Sympathy', 8, 'Enchantment', '1 hour', '60 feet', true, true, true, 'Either a lump of alum soaked in vinegar for the antipathy effect or a drop of honey for the sympathy effect.', '10 days', false, false, 'This spell attracts or repels creatures of your choice. You target something within range, either a Huge or smaller object or creature or an area that is no larger than a 200-foot cube. Then specify a kind of intelligent creature, such as red dragons, goblins, or vampires. You invest the target with an aura that either attracts or repels the specified creatures for the duration. Choose antipathy or sympathy as the aura''s effect.

***Antipathy.*** The enchantment causes creatures of the kind you designated to feel an intense urge to leave the area and avoid the target. When such a creature can see the target or comes within 60 feet of it, the creature must succeed on a wisdom saving throw or become frightened. The creature remains frightened while it can see the target or is within 60 feet of it. While frightened by the target, the creature must use its movement to move to the nearest safe spot from which it can''t see the target. If the creature moves more than 60 feet from the target and can''t see it, the creature is no longer frightened, but the creature becomes frightened again if it regains sight of the target or moves within 60 feet of it.

***Sympathy.*** The enchantment causes the specified creatures to feel an intense urge to approach the target while within 60 feet of it or able to see it. When such a creature can see the target or comes within 60 feet of it, the creature must succeed on a wisdom saving throw or use its movement on each of its turns to enter the area or move within reach of the target. When the creature has done so, it can''t willingly move away from the target.

If the target damages or otherwise harms an affected creature, the affected creature can make a wisdom saving throw to end the effect, as described below.

***Ending the Effect.*** If an affected creature ends its turn while not within 60 feet of the target or able to see it, the creature makes a wisdom saving throw. On a successful save, the creature is no longer affected by the target and recognizes the feeling of repugnance or attraction as magical. In addition, a creature affected by the spell is allowed another wisdom saving throw every 24 hours while the spell persists.

A creature that successfully saves against this effect is immune to it for 1 minute, after which time it can be affected again.', NULL, NULL, NULL),
    ('arcane-eye', 'Arcane Eye', 4, 'Divination', '1 action', '30 feet', true, true, true, 'A bit of bat fur.', 'Up to 1 hour', false, true, 'You create an invisible, magical eye within range that hovers in the air for the duration.

You mentally receive visual information from the eye, which has normal vision and darkvision out to 30 feet. The eye can look in every direction.

As an action, you can move the eye up to 30 feet in any direction. There is no limit to how far away from you the eye can move, but it can''t enter another plane of existence. A solid barrier blocks the eye''s movement, but the eye can pass through an opening as small as 1 inch in diameter.', NULL, NULL, NULL),
    ('arcane-hand', 'Arcane Hand', 5, 'Evocation', '1 action', '120 feet', true, true, true, 'An eggshell and a snakeskin glove.', 'Up to 1 minute', false, true, 'You create a Large hand of shimmering, translucent force in an unoccupied space that you can see within range. The hand lasts for the spell''s duration, and it moves at your command, mimicking the movements of your own hand.

The hand is an object that has AC 20 and hit points equal to your hit point maximum. If it drops to 0 hit points, the spell ends. It has a Strength of 26 (+8) and a Dexterity of 10 (+0). The hand doesn''t fill its space.

When you cast the spell and as a bonus action on your subsequent turns, you can move the hand up to 60 feet and then cause one of the following effects with it.

***Clenched Fist.*** The hand strikes one creature or object within 5 feet of it. Make a melee spell attack for the hand using your game statistics. On a hit, the target takes 4d8 force damage.

***Forceful Hand.*** The hand attempts to push a creature within 5 feet of it in a direction you choose. Make a check with the hand''s Strength contested by the Strength (Athletics) check of the target. If the target is Medium or smaller, you have advantage on the check. If you succeed, the hand pushes the target up to 5 feet plus a number of feet equal to five times your spellcasting ability modifier. The hand moves with the target to remain within 5 feet of it.

***Grasping Hand.*** The hand attempts to grapple a Huge or smaller creature within 5 feet of it. You use the hand''s Strength score to resolve the grapple. If the target is Medium or smaller, you have advantage on the check. While the hand is grappling the target, you can use a bonus action to have the hand crush it. When you do so, the target takes bludgeoning damage equal to 2d6 + your spellcasting ability modifier.

***Interposing Hand.*** The hand interposes itself between you and a creature you choose until you give the hand a different command. The hand moves to stay between you and the target, providing you with half cover against the target. The target can''t move through the hand''s space if its Strength score is less than or equal to the hand''s Strength score. If its Strength score is higher than the hand''s Strength score, the target can move toward you through the hand''s space, but that space is difficult terrain for the target.', 'When you cast this spell using a spell slot of 6th level or higher, the damage from the clenched fist option increases by 2d8 and the damage from the grasping hand increases by 2d6 for each slot level above 5th.', NULL, NULL),
    ('arcane-lock', 'Arcane Lock', 2, 'Abjuration', '1 action', 'Touch', true, true, true, 'Gold dust worth at least 25gp, which the spell consumes.', 'Until dispelled', false, false, 'You touch a closed door, window, gate, chest, or other entryway, and it becomes locked for the duration. You and the creatures you designate when you cast this spell can open the object normally. You can also set a password that, when spoken within 5 feet of the object, suppresses this spell for 1 minute. Otherwise, it is impassable until it is broken or the spell is dispelled or suppressed. Casting knock on the object suppresses arcane lock for 10 minutes.

While affected by this spell, the object is more difficult to break or force open; the DC to break it or pick any locks on it increases by 10.', NULL, NULL, NULL),
    ('arcane-sword', 'Arcane Sword', 7, 'Evocation', '1 action', '60 feet', true, true, true, 'A miniature platinum sword with a grip and pommel of copper and zinc, worth 250 gp.', 'Up to 1 minute', false, true, 'You create a sword-shaped plane of force that hovers within range. It lasts for the duration.

When the sword appears, you make a melee spell attack against a target of your choice within 5 feet of the sword. On a hit, the target takes 3d10 force damage. Until the spell ends, you can use a bonus action on each of your turns to move the sword up to 20 feet to a spot you can see and repeat this attack against the same target or a different one.', NULL, 'MELEE', NULL),
    ('arcanists-magic-aura', 'Arcanist''s Magic Aura', 2, 'Illusion', '1 action', 'Touch', true, true, true, 'A small square of silk.', '24 hours', false, false, 'You place an illusion on a creature or an object you touch so that divination spells reveal false information about it. The target can be a willing creature or an object that isn''t being carried or worn by another creature.

When you cast the spell, choose one or both of the following effects. The effect lasts for the duration. If you cast this spell on the same creature or object every day for 30 days, placing the same effect on it each time, the illusion lasts until it is dispelled.

***False Aura.*** You change the way the target appears to spells and magical effects, such as detect magic, that detect magical auras. You can make a nonmagical object appear magical, a magical object appear nonmagical, or change the object''s magical aura so that it appears to belong to a specific school of magic that you choose. When you use this effect on an object, you can make the false magic apparent to any creature that handles the item.

***Mask.*** You change the way the target appears to spells and magical effects that detect creature types, such as a paladin''s Divine Sense or the trigger of a symbol spell. You choose a creature type and other spells and magical effects treat the target as if it were a creature of that type or of that alignment.', NULL, NULL, NULL),
    ('astral-projection', 'Astral Projection', 9, 'Necromancy', '1 hour', '10 feet', true, true, true, 'For each creature you affect with this spell, you must provide one jacinth worth at least 1,000gp and one ornately carved bar of silver worth at least 100gp, all of which the spell consumes.', 'Special', false, false, 'You and up to eight willing creatures within range project your astral bodies into the Astral Plane (the spell fails and the casting is wasted if you are already on that plane). The material body you leave behind is unconscious and in a state of suspended animation; it doesn''t need food or air and doesn''t age.

Your astral body resembles your mortal form in almost every way, replicating your game statistics and possessions. The principal difference is the addition of a silvery cord that extends from between your shoulder blades and trails behind you, fading to invisibility after 1 foot. This cord is your tether to your material body. As long as the tether remains intact, you can find your way home. If the cord is cut--something that can happen only when an effect specifically states that it does--your soul and body are separated, killing you instantly.

Your astral form can freely travel through the Astral Plane and can pass through portals there leading to any other plane. If you enter a new plane or return to the plane you were on when casting this spell, your body and possessions are transported along the silver cord, allowing you to re-enter your body as you enter the new plane. Your astral form is a separate incarnation. Any damage or other effects that apply to it have no effect on your physical body, nor do they persist when you return to it.

The spell ends for you and your companions when you use your action to dismiss it. When the spell ends, the affected creature returns to its physical body, and it awakens.

The spell might also end early for you or one of your companions. A successful dispel magic spell used against an astral or physical body ends the spell for that creature. If a creature''s original body or its astral form drops to 0 hit points, the spell ends for that creature. If the spell ends and the silver cord is intact, the cord pulls the creature''s astral form back to its body, ending its state of suspended animation.

If you are returned to your body prematurely, your companions remain in their astral forms and must find their own way back to their bodies, usually by dropping to 0 hit points.', NULL, NULL, NULL),
    ('augury', 'Augury', 2, 'Divination', '1 minute', 'Self', true, true, true, 'Specially marked sticks, bones, or similar tokens worth at least 25gp.', 'Instantaneous', true, false, 'By casting gem-inlaid sticks, rolling dragon bones, laying out ornate cards, or employing some other divining tool, you receive an omen from an otherworldly entity about the results of a specific course of action that you plan to take within the next 30 minutes. The GM chooses from the following possible omens:

- Weal, for good results

- Woe, for bad results

- Weal and woe, for both good and bad results

- Nothing, for results that aren''t especially good or bad

The spell doesn''t take into account any possible circumstances that might change the outcome, such as the casting of additional spells or the loss or gain of a companion.

If you cast the spell two or more times before completing your next long rest, there is a cumulative 25 percent chance for each casting after the first that you get a random reading. The GM makes this roll in secret.', NULL, NULL, NULL),
    ('awaken', 'Awaken', 5, 'Transmutation', '8 hours', 'Touch', true, true, true, 'An agate worth at least 1,000 gp, which the spell consumes.', 'Instantaneous', false, false, 'After spending the casting time tracing magical pathways within a precious gemstone, you touch a Huge or smaller beast or plant. The target must have either no Intelligence score or an Intelligence of 3 or less. The target gains an Intelligence of 10. The target also gains the ability to speak one language you know. If the target is a plant, it gains the ability to move its limbs, roots, vines, creepers, and so forth, and it gains senses similar to a human''s. Your GM chooses statistics appropriate for the awakened plant, such as the statistics for the awakened shrub or the awakened tree.

The awakened beast or plant is charmed by you for 30 days or until you or your companions do anything harmful to it. When the charmed condition ends, the awakened creature chooses whether to remain friendly to you, based on how you treated it while it was charmed.', NULL, NULL, NULL),
    ('bane', 'Bane', 1, 'Enchantment', '1 action', '30 feet', true, true, true, 'A drop of blood.', 'Up to 1 minute', false, true, 'Up to three creatures of your choice that you can see within range must make charisma saving throws. Whenever a target that fails this saving throw makes an attack roll or a saving throw before the spell ends, the target must roll a d4 and subtract the number rolled from the attack roll or saving throw.', 'When you cast this spell using a spell slot of 2nd level or higher, you can target one additional creature for each slot level above 1st.', NULL, 'CHA'),
    ('banishment', 'Banishment', 4, 'Abjuration', '1 action', '60 feet', true, true, true, 'An item distasteful to the target.', 'Up to 1 minute', false, true, 'You attempt to send one creature that you can see within range to another plane of existence. The target must succeed on a charisma saving throw or be banished.

If the target is native to the plane of existence you''re on, you banish the target to a harmless demiplane. While there, the target is incapacitated. The target remains there until the spell ends, at which point the target reappears in the space it left or in the nearest unoccupied space if that space is occupied.

If the target is native to a different plane of existence than the one you''re on, the target is banished with a faint popping noise, returning to its home plane. If the spell ends before 1 minute has passed, the target reappears in the space it left or in the nearest unoccupied space if that space is occupied. Otherwise, the target doesn''t return.', 'When you cast this spell using a spell slot of 5th level or higher, you can target one additional creature for each slot level above 4th.', NULL, 'CHA'),
    ('barkskin', 'Barkskin', 2, 'Transmutation', '1 action', 'Touch', true, true, true, 'A handful of oak bark.', 'Up to 1 hour', false, true, 'You touch a willing creature. Until the spell ends, the target''s skin has a rough, bark-like appearance, and the target''s AC can''t be less than 16, regardless of what kind of armor it is wearing.', NULL, NULL, NULL),
    ('beacon-of-hope', 'Beacon of Hope', 3, 'Abjuration', '1 action', '30 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'This spell bestows hope and vitality. Choose any number of creatures within range. For the duration, each target has advantage on wisdom saving throws and death saving throws, and regains the maximum number of hit points possible from any healing.', NULL, NULL, NULL),
    ('bestow-curse', 'Bestow Curse', 3, 'Necromancy', '1 action', 'Touch', true, true, false, NULL, 'Up to 1 minute', false, true, 'You touch a creature, and that creature must succeed on a wisdom saving throw or become cursed for the duration of the spell. When you cast this spell, choose the nature of the curse from the following options:

- Choose one ability score. While cursed, the target has disadvantage on ability checks and saving throws made with that ability score.

- While cursed, the target has disadvantage on attack rolls against you.

- While cursed, the target must make a wisdom saving throw at the start of each of its turns. If it fails, it wastes its action that turn doing nothing.

- While the target is cursed, your attacks and spells deal an extra 1d8 necrotic damage to the target.

A remove curse spell ends this effect. At the GM''s option, you may choose an alternative curse effect, but it should be no more powerful than those described above. The GM has final say on such a curse''s effect.', 'If you cast this spell using a spell slot of 4th level or higher, the duration is concentration, up to 10 minutes. If you use a spell slot of 5th level or higher, the duration is 8 hours. If you use a spell slot of 7th level or higher, the duration is 24 hours. If you use a 9th level spell slot, the spell lasts until it is dispelled. Using a spell slot of 5th level or higher grants a duration that doesn''t require concentration.', NULL, 'WIS'),
    ('black-tentacles', 'Black Tentacles', 4, 'Conjuration', '1 action', '90 feet', true, true, true, 'A piece of tentacle from a giant octopus or a giant squid', 'Up to 1 minute', false, true, 'Squirming, ebony tentacles fill a 20-foot square on ground that you can see within range. For the duration, these tentacles turn the ground in the area into difficult terrain.

When a creature enters the affected area for the first time on a turn or starts its turn there, the creature must succeed on a Dexterity saving throw or take 3d6 bludgeoning damage and be restrained by the tentacles until the spell ends. A creature that starts its turn in the area and is already restrained by the tentacles takes 3d6 bludgeoning damage.

A creature restrained by the tentacles can use its action to make a Strength or Dexterity check (its choice) against your spell save DC. On a success, it frees itself.', NULL, NULL, 'DEX'),
    ('blade-barrier', 'Blade Barrier', 6, 'Evocation', '1 action', '90 feet', true, true, false, NULL, 'Up to 10 minutes', false, true, 'You create a vertical wall of whirling, razor-sharp blades made of magical energy. The wall appears within range and lasts for the duration. You can make a straight wall up to 100 feet long, 20 feet high, and 5 feet thick, or a ringed wall up to 60 feet in diameter, 20 feet high, and 5 feet thick. The wall provides three-quarters cover to creatures behind it, and its space is difficult terrain.

When a creature enters the wall''s area for the first time on a turn or starts its turn there, the creature must make a dexterity saving throw. On a failed save, the creature takes 6d10 slashing damage. On a successful save, the creature takes half as much damage.', NULL, NULL, 'DEX'),
    ('bless', 'Bless', 1, 'Enchantment', '1 action', '30 feet', true, true, true, 'A sprinkling of holy water.', 'Up to 1 minute', false, true, 'You bless up to three creatures of your choice within range. Whenever a target makes an attack roll or a saving throw before the spell ends, the target can roll a d4 and add the number rolled to the attack roll or saving throw.', 'When you cast this spell using a spell slot of 2nd level or higher, you can target one additional creature for each slot level above 1st.', NULL, NULL),
    ('blight', 'Blight', 4, 'Necromancy', '1 action', '30 feet', true, true, false, NULL, 'Instantaneous', false, false, 'Necromantic energy washes over a creature of your choice that you can see within range, draining moisture and vitality from it. The target must make a constitution saving throw. The target takes 8d8 necrotic damage on a failed save, or half as much damage on a successful one. The spell has no effect on undead or constructs.

If you target a plant creature or a magical plant, it makes the saving throw with disadvantage, and the spell deals maximum damage to it.

If you target a nonmagical plant that isn''t a creature, such as a tree or shrub, it doesn''t make a saving throw; it simply withers and dies.', 'When you cast this spell using a spell slot of 5th level of higher, the damage increases by 1d8 for each slot level above 4th.', NULL, 'CON'),
    ('blindness-deafness', 'Blindness/Deafness', 2, 'Necromancy', '1 action', '30 feet', true, false, false, NULL, '1 minute', false, false, 'You can blind or deafen a foe. Choose one creature that you can see within range to make a constitution saving throw. If it fails, the target is either blinded or deafened (your choice) for the duration. At the end of each of its turns, the target can make a constitution saving throw. On a success, the spell ends.', 'When you cast this spell using a spell slot of 3rd level or higher, you can target one additional creature for each slot level above 2nd.', NULL, 'CON'),
    ('blink', 'Blink', 3, 'Transmutation', '1 action', 'Self', true, true, false, NULL, '1 minute', false, false, 'Roll a d20 at the end of each of your turns for the duration of the spell. On a roll of 11 or higher, you vanish from your current plane of existence and appear in the Ethereal Plane (the spell fails and the casting is wasted if you were already on that plane). At the start of your next turn, and when the spell ends if you are on the Ethereal Plane, you return to an unoccupied space of your choice that you can see within 10 feet of the space you vanished from. If no unoccupied space is available within that range, you appear in the nearest unoccupied space (chosen at random if more than one space is equally near). You can dismiss this spell as an action.

While on the Ethereal Plane, you can see and hear the plane you originated from, which is cast in shades of gray, and you can''t see anything there more than 60 feet away. You can only affect and be affected by other creatures on the Ethereal Plane. Creatures that aren''t there can''t perceive you or interact with you, unless they have the ability to do so.', NULL, NULL, NULL),
    ('blur', 'Blur', 2, 'Illusion', '1 action', 'Self', true, false, false, NULL, 'Up to 1 minute', false, true, 'Your body becomes blurred, shifting and wavering to all who can see you. For the duration, any creature has disadvantage on attack rolls against you. An attacker is immune to this effect if it doesn''t rely on sight, as with blindsight, or can see through illusions, as with truesight.', NULL, NULL, NULL),
    ('branding-smite', 'Branding Smite', 2, 'Evocation', '1 bonus action', 'Self', true, false, false, NULL, 'Up to 1 minute', false, true, 'The next time you hit a creature with a weapon attack before this spell ends, the weapon gleams with astral radiance as you strike. The attack deals an extra 2d6 radiant damage to the target, which becomes visible if it''s invisible, and the target sheds dim light in a 5-foot radius and can''t become invisible until the spell ends.', 'When you cast this spell using a spell slot of 3rd level or higher, the extra damage increases by 1d6 for each slot level above 2nd.', NULL, NULL),
    ('burning-hands', 'Burning Hands', 1, 'Evocation', '1 action', 'Self', true, true, false, NULL, 'Instantaneous', false, false, 'As you hold your hands with thumbs touching and fingers spread, a thin sheet of flames shoots forth from your outstretched fingertips. Each creature in a 15-foot cone must make a dexterity saving throw. A creature takes 3d6 fire damage on a failed save, or half as much damage on a successful one.

The fire ignites any flammable objects in the area that aren''t being worn or carried.', 'When you cast this spell using a spell slot of 2nd level or higher, the damage increases by 1d6 for each slot level above 1st.', NULL, 'DEX'),
    ('call-lightning', 'Call Lightning', 3, 'Conjuration', '1 action', '120 feet', true, true, false, NULL, 'Up to 10 minutes', false, true, 'A storm cloud appears in the shape of a cylinder that is 10 feet tall with a 60-foot radius, centered on a point you can see 100 feet directly above you. The spell fails if you can''t see a point in the air where the storm cloud could appear (for example, if you are in a room that can''t accommodate the cloud).

When you cast the spell, choose a point you can see within range. A bolt of lightning flashes down from the cloud to that point. Each creature within 5 feet of that point must make a dexterity saving throw. A creature takes 3d10 lightning damage on a failed save, or half as much damage on a successful one. On each of your turns until the spell ends, you can use your action to call down lightning in this way again, targeting the same point or a different one.

If you are outdoors in stormy conditions when you cast this spell, the spell gives you control over the existing storm instead of creating a new one. Under such conditions, the spell''s damage increases by 1d10.', 'When you cast this spell using a spell slot of 4th or higher level, the damage increases by 1d10 for each slot level above 3rd.', NULL, NULL),
    ('calm-emotions', 'Calm Emotions', 2, 'Enchantment', '1 action', '60 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'You attempt to suppress strong emotions in a group of people. Each humanoid in a 20-foot-radius sphere centered on a point you choose within range must make a charisma saving throw; a creature can choose to fail this saving throw if it wishes. If a creature fails its saving throw, choose one of the following two effects. You can suppress any effect causing a target to be charmed or frightened. When this spell ends, any suppressed effect resumes, provided that its duration has not expired in the meantime.

Alternatively, you can make a target indifferent about creatures of your choice that it is hostile toward. This indifference ends if the target is attacked or harmed by a spell or if it witnesses any of its friends being harmed. When the spell ends, the creature becomes hostile again, unless the GM rules otherwise.', NULL, NULL, 'CHA'),
    ('chain-lightning', 'Chain Lightning', 6, 'Evocation', '1 action', '150 feet', true, true, true, 'A bit of fur; a piece of amber, glass, or a crystal rod; and three silver pins.', 'Instantaneous', false, false, 'You create a bolt of lightning that arcs toward a target of your choice that you can see within range. Three bolts then leap from that target to as many as three other targets, each of which must be within 30 feet of the first target. A target can be a creature or an object and can be targeted by only one of the bolts.

A target must make a dexterity saving throw. The target takes 10d8 lightning damage on a failed save, or half as much damage on a successful one.', 'When you cast this spell using a spell slot of 7th level or higher, one additional bolt leaps from the first target to another target for each slot level above 6th.', NULL, 'DEX'),
    ('charm-person', 'Charm Person', 1, 'Enchantment', '1 action', '30 feet', true, true, false, NULL, '1 hour', false, false, 'You attempt to charm a humanoid you can see within range. It must make a wisdom saving throw, and does so with advantage if you or your companions are fighting it. If it fails the saving throw, it is charmed by you until the spell ends or until you or your companions do anything harmful to it. The charmed creature regards you as a friendly acquaintance. When the spell ends, the creature knows it was charmed by you.', 'When you cast this spell using a spell slot of 2nd level or higher, you can target one additional creature for each slot level above 1st. The creatures must be within 30 feet of each other when you target them.', NULL, 'WIS'),
    ('chill-touch', 'Chill Touch', 0, 'Necromancy', '1 action', '120 feet', true, true, false, NULL, '1 round', false, false, 'You create a ghostly, skeletal hand in the space of a creature within range. Make a ranged spell attack against the creature to assail it with the chill of the grave. On a hit, the target takes 1d8 necrotic damage, and it can''t regain hit points until the start of your next turn. Until then, the hand clings to the target.

If you hit an undead target, it also has disadvantage on attack rolls against you until the end of your next turn.

This spell''s damage increases by 1d8 when you reach 5th level (2d8), 11th level (3d8), and 17th level (4d8).', NULL, 'RANGED', NULL),
    ('circle-of-death', 'Circle of Death', 6, 'Necromancy', '1 action', '150 feet', true, true, true, 'The powder of a crushed black pearl worth at least 500 gp.', 'Instantaneous', false, false, 'A sphere of negative energy ripples out in a 60-foot radius sphere from a point within range. Each creature in that area must make a constitution saving throw. A target takes 8d6 necrotic damage on a failed save, or half as much damage on a successful one.', 'When you cast this spell using a spell slot of 7th level or higher, the damage increases by 2d6 for each slot level above 6th.', NULL, 'CON'),
    ('clairvoyance', 'Clairvoyance', 3, 'Divination', '10 minutes', '1 mile', true, true, true, 'A focus worth at least 100gp, either a jeweled horn for hearing or a glass eye for seeing.', 'Up to 10 minutes', false, true, 'You create an invisible sensor within range in a location familiar to you (a place you have visited or seen before) or in an obvious location that is unfamiliar to you (such as behind a door, around a corner, or in a grove of trees). The sensor remains in place for the duration, and it can''t be attacked or otherwise interacted with.

When you cast the spell, you choose seeing or hearing. You can use the chosen sense through the sensor as if you were in its space. As your action, you can switch between seeing and hearing.

A creature that can see the sensor (such as a creature benefiting from see invisibility or truesight) sees a luminous, intangible orb about the size of your fist.', NULL, NULL, NULL),
    ('clone', 'Clone', 8, 'Necromancy', '1 hour', 'Touch', true, true, true, 'A diamond worth at least 1,000 gp and at least 1 cubic inch of flesh of the creature that is to be cloned, which the spell consumes, and a vessel worth at least 2,000 gp that has a sealable lid and is large enough to hold a Medium creature, such as a huge urn, coffin, mud-filled cyst in the ground, or crystal container filled with salt water.', 'Instantaneous', false, false, 'This spell grows an inert duplicate of a living creature as a safeguard against death. This clone forms inside a sealed vessel and grows to full size and maturity after 120 days; you can also choose to have the clone be a younger version of the same creature. It remains inert and endures indefinitely, as long as its vessel remains undisturbed.

At any time after the clone matures, if the original creature dies, its soul transfers to the clone, provided that the soul is free and willing to return. The clone is physically identical to the original and has the same personality, memories, and abilities, but none of the original''s equipment. The original creature''s physical remains, if they still exist, become inert and can''t thereafter be restored to life, since the creature''s soul is elsewhere.', NULL, NULL, NULL),
    ('cloudkill', 'Cloudkill', 5, 'Conjuration', '1 action', '120 feet', true, true, false, NULL, 'Up to 10 minutes', false, true, 'You create a 20-foot-radius sphere of poisonous, yellow-green fog centered on a point you choose within range. The fog spreads around corners. It lasts for the duration or until strong wind disperses the fog, ending the spell. Its area is heavily obscured.

When a creature enters the spell''s area for the first time on a turn or starts its turn there, that creature must make a constitution saving throw. The creature takes 5d8 poison damage on a failed save, or half as much damage on a successful one. Creatures are affected even if they hold their breath or don''t need to breathe.

The fog moves 10 feet away from you at the start of each of your turns, rolling along the surface of the ground. The vapors, being heavier than air, sink to the lowest level of the land, even pouring down openings.', 'When you cast this spell using a spell slot of 6th level or higher, the damage increases by 1d8 for each slot level above 5th.', NULL, 'CON'),
    ('color-spray', 'Color Spray', 1, 'Illusion', '1 action', 'Self', true, true, true, 'A pinch of powder or sand that is colored red, yellow, and blue.', '1 round', false, false, 'A dazzling array of flashing, colored light springs from your hand. Roll 6d10; the total is how many hit points of creatures this spell can effect. Creatures in a 15-foot cone originating from you are affected in ascending order of their current hit points (ignoring unconscious creatures and creatures that can''t see).

Starting with the creature that has the lowest current hit points, each creature affected by this spell is blinded until the spell ends. Subtract each creature''s hit points from the total before moving on to the creature with the next lowest hit points. A creature''s hit points must be equal to or less than the remaining total for that creature to be affected.', 'When you cast this spell using a spell slot of 2nd level or higher, roll an additional 2d10 for each slot level above 1st.', NULL, NULL),
    ('command', 'Command', 1, 'Enchantment', '1 action', '60 feet', true, false, false, NULL, '1 round', false, false, 'You speak a one-word command to a creature you can see within range. The target must succeed on a wisdom saving throw or follow the command on its next turn. The spell has no effect if the target is undead, if it doesn''t understand your language, or if your command is directly harmful to it.

Some typical commands and their effects follow. You might issue a command other than one described here. If you do so, the GM determines how the target behaves. If the target can''t follow your command, the spell ends.

***Approach.*** The target moves toward you by the shortest and most direct route, ending its turn if it moves within 5 feet of you.

***Drop.*** The target drops whatever it is holding and then ends its turn.

***Flee.*** The target spends its turn moving away from you by the fastest available means.

***Grovel.*** The target falls prone and then ends its turn.

***Halt.*** The target doesn''t move and takes no actions. A flying creature stays aloft, provided that it is able to do so. If it must move to stay aloft, it flies the minimum distance needed to remain in the air.', 'When you cast this spell using a spell slot of 2nd level or higher, you can affect one additional creature for each slot level above 1st. The creatures must be within 30 feet of each other when you target them.', NULL, 'WIS'),
    ('commune', 'Commune', 5, 'Divination', '1 minute', 'Self', true, true, true, 'Incense and a vial of holy or unholy water.', '1 minute', true, false, 'You contact your deity or a divine proxy and ask up to three questions that can be answered with a yes or no. You must ask your questions before the spell ends. You receive a correct answer for each question.

Divine beings aren''t necessarily omniscient, so you might receive "unclear" as an answer if a question pertains to information that lies beyond the deity''s knowledge. In a case where a one-word answer could be misleading or contrary to the deity''s interests, the GM might offer a short phrase as an answer instead.

If you cast the spell two or more times before finishing your next long rest, there is a cumulative 25 percent chance for each casting after the first that you get no answer. The GM makes this roll in secret.', NULL, NULL, NULL),
    ('commune-with-nature', 'Commune With Nature', 5, 'Divination', '1 minute', 'Self', true, true, false, NULL, 'Instantaneous', true, false, 'You briefly become one with nature and gain knowledge of the surrounding territory. In the outdoors, the spell gives you knowledge of the land within 3 miles of you. In caves and other natural underground settings, the radius is limited to 300 feet. The spell doesn''t function where nature has been replaced by construction, such as in dungeons and towns.

You instantly gain knowledge of up to three facts of your choice about any of the following subjects as they relate to the area:

- terrain and bodies of water

- prevalent plants, minerals, animals, or peoples

- powerful celestials, fey, fiends, elementals, or undead

- influence from other planes of existence

- buildings

For example, you could determine the location of powerful undead in the area, the location of major sources of safe drinking water, and the location of any nearby towns.', NULL, NULL, NULL),
    ('comprehend-languages', 'Comprehend Languages', 1, 'Divination', '1 action', 'Self', true, true, true, 'A pinch of soot and salt.', '1 hour', true, false, 'For the duration, you understand the literal meaning of any spoken language that you hear. You also understand any written language that you see, but you must be touching the surface on which the words are written. It takes about 1 minute to read one page of text.

This spell doesn''t decode secret messages in a text or a glyph, such as an arcane sigil, that isn''t part of a written language.', NULL, NULL, NULL),
    ('compulsion', 'Compulsion', 4, 'Enchantment', '1 action', '30 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'Creatures of your choice that you can see within range and that can hear you must make a wisdom saving throw. A target automatically succeeds on this saving throw if it can''t be charmed. On a failed save, a target is affected by this spell. Until the spell ends, you can use a bonus action on each of your turns to designate a direction that is horizontal to you. Each affected target must use as much of its movement as possible to move in that direction on its next turn. It can take any action before it moves. After moving in this way, it can make another Wisdom save to try to end the effect.

A target isn''t compelled to move into an obviously deadly hazard, such as a fire or a pit, but it will provoke opportunity attacks to move in the designated direction.', NULL, NULL, 'WIS'),
    ('cone-of-cold', 'Cone of Cold', 5, 'Evocation', '1 action', 'Self', true, true, true, 'A small crystal or glass cone.', 'Instantaneous', false, false, 'A blast of cold air erupts from your hands. Each creature in a 60-foot cone must make a constitution saving throw. A creature takes 8d8 cold damage on a failed save, or half as much damage on a successful one.

A creature killed by this spell becomes a frozen statue until it thaws.', 'When you cast this spell using a spell slot of 6th level or higher, the damage increases by 1d8 for each slot level above 5th.', NULL, 'CON'),
    ('confusion', 'Confusion', 4, 'Enchantment', '1 action', '90 feet', true, true, true, 'Three walnut shells.', 'Up to 1 minute', false, true, 'This spell assaults and twists creatures'' minds, spawning delusions and provoking uncontrolled action. Each creature in a 10-foot-radius sphere centered on a point you choose within range must succeed on a Wisdom saving throw when you cast this spell or be affected by it.

An affected target can''t take reactions and must roll a d10 at the start of each of its turns to determine its behavior for that turn.

| d10 | Behavior |

|---|---|

| 1 | The creature uses all its movement to move in a random direction. To determine the direction, roll a d8 and assign a direction to each die face. The creature doesn''t take an action this turn. |

| 2-6 | The creature doesn''t move or take actions this turn. |

| 7-8 | The creature uses its action to make a melee attack against a randomly determined creature within its reach. If there is no creature within its reach, the creature does nothing this turn. |

| 9-10 | The creature can act and move normally. |

At the end of each of its turns, an affected target can make a Wisdom saving throw. If it succeeds, this effect ends for that target.', 'When you cast this spell using a spell slot of 5th level or higher, the radius of the sphere increases by 5 feet for each slot level above 4th.', NULL, 'WIS'),
    ('conjure-animals', 'Conjure Animals', 3, 'Conjuration', '1 action', '60 feet', true, true, false, NULL, 'Up to 1 hour', false, true, 'You summon fey spirits that take the form of beasts and appear in unoccupied spaces that you can see within range. Choose one of the following options for what appears:

- One beast of challenge rating 2 or lower

- Two beasts of challenge rating 1 or lower

- Four beasts of challenge rating 1/2 or lower

- Eight beasts of challenge rating 1/4 or lower

- Each beast is also considered fey, and it disappears when it drops to 0 hit points or when the spell ends.

The summoned creatures are friendly to you and your companions. Roll initiative for the summoned creatures as a group, which has its own turns. They obey any verbal commands that you issue to them (no action required by you). If you don''t issue any commands to them, they defend themselves from hostile creatures, but otherwise take no actions.

The GM has the creatures'' statistics.', 'When you cast this spell using certain higher-level spell slots, you choose one of the summoning options above, and more creatures appear: twice as many with a 5th-level slot, three times as many with a 7th-level.', NULL, NULL),
    ('conjure-celestial', 'Conjure Celestial', 7, 'Conjuration', '1 minute', '90 feet', true, true, false, NULL, 'Up to 1 hour', false, true, 'You summon a celestial of challenge rating 4 or lower, which appears in an unoccupied space that you can see within range. The celestial disappears when it drops to 0 hit points or when the spell ends.

The celestial is friendly to you and your companions for the duration. Roll initiative for the celestial, which has its own turns. It obeys any verbal commands that you issue to it (no action required by you), as long as they don''t violate its alignment. If you don''t issue any commands to the celestial, it defends itself from hostile creatures but otherwise takes no actions.

The GM has the celestial''s statistics.', 'When you cast this spell using a 9th-level spell slot, you summon a celestial of challenge rating 5 or lower.', NULL, NULL),
    ('conjure-elemental', 'Conjure Elemental', 5, 'Conjuration', '1 minute', '90 feet', true, true, true, 'Burning incense for air, soft clay for earth, sulfur and phosphorus for fire, or water and sand for water.', 'Up to 1 hour', false, true, 'You call forth an elemental servant. Choose an area of air, earth, fire, or water that fills a 10-foot cube within range. An elemental of challenge rating 5 or lower appropriate to the area you chose appears in an unoccupied space within 10 feet of it. For example, a fire elemental emerges from a bonfire, and an earth elemental rises up from the ground. The elemental disappears when it drops to 0 hit points or when the spell ends.

The elemental is friendly to you and your companions for the duration. Roll initiative for the elemental, which has its own turns. It obeys any verbal commands that you issue to it (no action required by you). If you don''t issue any commands to the elemental, it defends itself from hostile creatures but otherwise takes no actions.

If your concentration is broken, the elemental doesn''t disappear. Instead, you lose control of the elemental, it becomes hostile toward you and your companions, and it might attack. An uncontrolled elemental can''t be dismissed by you, and it disappears 1 hour after you summoned it.

The GM has the elemental''s statistics.', 'When you cast this spell using a spell slot of 6th level or higher, the challenge rating increases by 1 for each slot level above 5th.', NULL, NULL),
    ('conjure-fey', 'Conjure Fey', 6, 'Conjuration', '1 minute', '90 feet', true, true, false, NULL, 'Up to 1 hour', false, true, 'You summon a fey creature of challenge rating 6 or lower, or a fey spirit that takes the form of a beast of challenge rating 6 or lower. It appears in an unoccupied space that you can see within range. The fey creature disappears when it drops to 0 hit points or when the spell ends.

The fey creature is friendly to you and your companions for the duration. Roll initiative for the creature, which has its own turns. It obeys any verbal commands that you issue to it (no action required by you), as long as they don''t violate its alignment. If you don''t issue any commands to the fey creature, it defends itself from hostile creatures but otherwise takes no actions.

If your concentration is broken, the fey creature doesn''t disappear. Instead, you lose control of the fey creature, it becomes hostile toward you and your companions, and it might attack. An uncontrolled fey creature can''t be dismissed by you, and it disappears 1 hour after you summoned it.

The GM has the fey creature''s statistics.', 'When you cast this spell using a spell slot of 7th level or higher, the challenge rating increases by 1 for each slot level above 6th.', NULL, NULL),
    ('conjure-minor-elementals', 'Conjure Minor Elementals', 4, 'Conjuration', '1 minute', '90 feet', true, true, false, NULL, 'Up to 1 hour', false, true, 'You summon elementals that appear in unoccupied spaces that you can see within range. You choose one the following options for what appears:

- One elemental of challenge rating 2 or lower

- Two elementals of challenge rating 1 or lower

- Four elementals of challenge rating 1/2 or lower

- Eight elementals of challenge rating 1/4 or lower.

An elemental summoned by this spell disappears when it drops to 0 hit points or when the spell ends.

The summoned creatures are friendly to you and your companions. Roll initiative for the summoned creatures as a group, which has its own turns. They obey any verbal commands that you issue to them (no action required by you). If you don''t issue any commands to them, they defend themselves from hostile creatures, but otherwise take no actions.

The GM has the creatures'' statistics.', 'When you cast this spell using certain higher-level spell slots, you choose one of the summoning options above, and more creatures appear: twice as many with a 6th-level slot and three times as many with an 8th-level slot.', NULL, NULL),
    ('conjure-woodland-beings', 'Conjure Woodland Beings', 4, 'Conjuration', '1 action', '60 feet', true, true, true, 'One holly berry per creature summoned.', 'Up to 1 hour', false, true, 'You summon fey creatures that appear in unoccupied spaces that you can see within range. Choose one of the following options for what appears:

- One fey creature of challenge rating 2 or lower

- Two fey creatures of challenge rating 1 or lower

- Four fey creatures of challenge rating 1/2 or lower

- Eight fey creatures of challenge rating 1/4 or lower

A summoned creature disappears when it drops to 0 hit points or when the spell ends.

The summoned creatures are friendly to you and your companions. Roll initiative for the summoned creatures as a group, which have their own turns. They obey any verbal commands that you issue to them (no action required by you). If you don''t issue any commands to them, they defend themselves from hostile creatures, but otherwise take no actions.

The GM has the creatures'' statistics.', 'When you cast this spell using certain higher-level spell slots, you choose one of the summoning options above, and more creatures appear: twice as many with a 6th-level slot and three times as many with an 8th-level slot.', NULL, NULL),
    ('contact-other-plane', 'Contact Other Plane', 5, 'Divination', '1 minute', 'Self', true, false, false, NULL, '1 minute', true, false, 'You mentally contact a demigod, the spirit of a long-dead sage, or some other mysterious entity from another plane. Contacting this extraplanar intelligence can strain or even break your mind. When you cast this spell, make a DC 15 intelligence saving throw. On a failure, you take 6d6 psychic damage and are insane until you finish a long rest. While insane, you can''t take actions, can''t understand what other creatures say, can''t read, and speak only in gibberish. A greater restoration spell cast on you ends this effect.

On a successful save, you can ask the entity up to five questions. You must ask your questions before the spell ends. The GM answers each question with one word, such as "yes," "no," "maybe," "never," "irrelevant," or "unclear" (if the entity doesn''t know the answer to the question). If a one-word answer would be misleading, the GM might instead offer a short phrase as an answer.', NULL, NULL, 'INT'),
    ('contagion', 'Contagion', 5, 'Necromancy', '1 action', 'Touch', true, true, false, NULL, '7 days', false, false, 'Your touch inflicts disease. Make a melee spell attack against a creature within your reach. On a hit, you afflict the creature with a disease of your choice from any of the ones described below.

At the end of each of the target''s turns, it must make a constitution saving throw. After failing three of these saving throws, the disease''s effects last for the duration, and the creature stops making these saves. After succeeding on three of these saving throws, the creature recovers from the disease, and the spell ends.

Since this spell induces a natural disease in its target, any effect that removes a disease or otherwise ameliorates a disease''s effects apply to it.

***Blinding Sickness.*** Pain grips the creature''s mind, and its eyes turn milky white. The creature has disadvantage on wisdom checks and wisdom saving throws and is blinded.

***Filth Fever.*** A raging fever sweeps through the creature''s body. The creature has disadvantage on strength checks, strength saving throws, and attack rolls that use Strength.

***Flesh Rot.*** The creature''s flesh decays. The creature has disadvantage on Charisma checks and vulnerability to all damage.

***Mindfire.*** The creature''s mind becomes feverish. The creature has disadvantage on intelligence checks and intelligence saving throws, and the creature behaves as if under the effects of the confusion spell during combat.

***Seizure.*** The creature is overcome with shaking. The creature has disadvantage on dexterity checks, dexterity saving throws, and attack rolls that use Dexterity.

***Slimy Doom.*** The creature begins to bleed uncontrollably. The creature has disadvantage on constitution checks and constitution saving throws. In addition, whenever the creature takes damage, it is stunned until the end of its next turn.', NULL, 'MELEE', 'CON'),
    ('contingency', 'Contingency', 6, 'Evocation', '10 minutes', 'Self', true, true, true, 'A statuette of yourself carved from ivory and decorated with gems worth at least 1,500 gp.', '10 days', false, false, 'Choose a spell of 5th level or lower that you can cast, that has a casting time of 1 action, and that can target you. You cast that spell--called the contingent spell--as part of casting contingency, expending spell slots for both, but the contingent spell doesn''t come into effect. Instead, it takes effect when a certain circumstance occurs. You describe that circumstance when you cast the two spells. For example, a contingency cast with water breathing might stipulate that water breathing comes into effect when you are engulfed in water or a similar liquid.

The contingent spell takes effect immediately after the circumstance is met for the first time, whether or not you want it to. and then contingency ends.

The contingent spell takes effect only on you, even if it can normally target others. You can use only one contingency spell at a time. If you cast this spell again, the effect of another contingency spell on you ends. Also, contingency ends on you if its material component is ever not on your person.', NULL, NULL, NULL),
    ('continual-flame', 'Continual Flame', 2, 'Evocation', '1 action', 'Touch', true, true, true, 'Ruby dust worth 50 gp, which the spell consumes.', 'Until dispelled', false, false, 'A flame, equivalent in brightness to a torch, springs forth from an object that you touch. The effect looks like a regular flame, but it creates no heat and doesn''t use oxygen. A continual flame can be covered or hidden but not smothered or quenched.', NULL, NULL, NULL),
    ('control-water', 'Control Water', 4, 'Transmutation', '1 action', '300 feet', true, true, true, 'A drop of water and a pinch of dust.', 'Up to 10 minutes', false, true, 'Until the spell ends, you control any freestanding water inside an area you choose that is a cube up to 100 feet on a side. You can choose from any of the following effects when you cast this spell. As an action on your turn, you can repeat the same effect or choose a different one.

***Flood.*** You cause the water level of all standing water in the area to rise by as much as 20 feet. If the area includes a shore, the flooding water spills over onto dry land.

If you choose an area in a large body of water, you instead create a 20-foot tall wave that travels from one side of the area to the other and then crashes down. Any Huge or smaller vehicles in the wave''s path are carried with it to the other side. Any Huge or smaller vehicles struck by the wave have a 25 percent chance of capsizing.

The water level remains elevated until the spell ends or you choose a different effect. If this effect produced a wave, the wave repeats on the start of your next turn while the flood effect lasts.

***Part Water.*** You cause water in the area to move apart and create a trench. The trench extends across the spell''s area, and the separated water forms a wall to either side. The trench remains until the spell ends or you choose a different effect. The water then slowly fills in the trench over the course of the next round until the normal water level is restored.

***Redirect Flow.*** You cause flowing water in the area to move in a direction you choose, even if the water has to flow over obstacles, up walls, or in other unlikely directions. The water in the area moves as you direct it, but once it moves beyond the spell''s area, it resumes its flow based on the terrain conditions. The water continues to move in the direction you chose until the spell ends or you choose a different effect.

***Whirlpool.*** This effect requires a body of water at least 50 feet square and 25 feet deep. You cause a whirlpool to form in the center of the area. The whirlpool forms a vortex that is 5 feet wide at the base, up to 50 feet wide at the top, and 25 feet tall. Any creature or object in the water and within 25 feet of the vortex is pulled 10 feet toward it. A creature can swim away from the vortex by making a Strength (Athletics) check against your spell save DC.

When a creature enters the vortex for the first time on a turn or starts its turn there, it must make a strength saving throw. On a failed save, the creature takes 2d8 bludgeoning damage and is caught in the vortex until the spell ends. On a successful save, the creature takes half damage, and isn''t caught in the vortex. A creature caught in the vortex can use its action to try to swim away from the vortex as described above, but has disadvantage on the Strength (Athletics) check to do so.

The first time each turn that an object enters the vortex, the object takes 2d8 bludgeoning damage; this damage occurs each round it remains in the vortex.', NULL, NULL, 'STR'),
    ('control-weather', 'Control Weather', 8, 'Transmutation', '10 minutes', 'Self', true, true, true, 'Burning incense and bits of earth and wood mixed in water.', 'Up to 8 hours', false, true, 'You take control of the weather within 5 miles of you for the duration. You must be outdoors to cast this spell. Moving to a place where you don''t have a clear path to the sky ends the spell early.

When you cast the spell, you change the current weather conditions, which are determined by the GM based on the climate and season. You can change precipitation, temperature, and wind. It takes 1d4 x 10 minutes for the new conditions to take effect. Once they do so, you can change the conditions again. When the spell ends, the weather gradually returns to normal.

When you change the weather conditions, find a current condition on the following tables and change its stage by one, up or down. When changing the wind, you can change its direction.

##### Precipitation

| Stage | Condition |

|---|---|

| 1 | Clear |

| 2 | Light clouds |

| 3 | Overcast or ground fog |

| 4 | Rain, hail, or snow |

| 5 | Torrential rain, driving hail, or blizzard |

##### Temperature

| Stage | Condition |

|---|---|

| 1 | Unbearable heat |

| 2 | Hot |

| 3 | Warm |

| 4 | Cool |

| 5 | Cold |

| 6 | Arctic cold |

##### Wind

| Stage | Condition |

|---|---|

| 1 | Calm |

| 2 | Moderate wind |

| 3 | Strong wind |

| 4 | Gale |

| 5 | Storm |', NULL, NULL, NULL),
    ('counterspell', 'Counterspell', 3, 'Abjuration', '1 reaction', '60 feet', false, true, false, NULL, 'Instantaneous', false, false, 'You attempt to interrupt a creature in the process of casting a spell. If the creature is casting a spell of 3rd level or lower, its spell fails and has no effect. If it is casting a spell of 4th level or higher, make an ability check using your spellcasting ability. The DC equals 10 + the spell''s level. On a success, the creature''s spell fails and has no effect.', 'When you cast this spell using a spell slot of 4th level or higher, the interrupted spell has no effect if its level is less than or equal to the level of the spell slot you used.', NULL, NULL),
    ('create-food-and-water', 'Create Food and Water', 3, 'Conjuration', '1 action', '30 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You create 45 pounds of food and 30 gallons of water on the ground or in containers within range, enough to sustain up to fifteen humanoids or five steeds for 24 hours. The food is bland but nourishing, and spoils if uneaten after 24 hours. The water is clean and doesn''t go bad.', NULL, NULL, NULL),
    ('create-or-destroy-water', 'Create or Destroy Water', 1, 'Transmutation', '1 action', '30 feet', true, true, true, 'A drop of water if creating water, or a few grains of sand if destroying it.', 'Instantaneous', false, false, 'You either create or destroy water.

***Create Water.*** You create up to 10 gallons of clean water within range in an open container. Alternatively, the water falls as rain in a 30-foot cube within range.

***Destroy Water.*** You destroy up to 10 gallons of water in an open container within range. Alternatively, you destroy fog in a 30-foot cube within range.', 'When you cast this spell using a spell slot of 2nd level or higher, you create or destroy 10 additional gallons of water, or the size of the cube increases by 5 feet, for each slot level above 1st.', NULL, NULL),
    ('create-undead', 'Create Undead', 6, 'Necromancy', '1 minute', '10 feet', true, true, true, 'One clay pot filled with grave dirt, one clay pot filled with brackish water, and one 150 gp black onyx stone for each corpse.', 'Instantaneous', false, false, 'You can cast this spell only at night. Choose up to three corpses of Medium or Small humanoids within range. Each corpse becomes a ghoul under your control. (The GM has game statistics for these creatures.)

As a bonus action on each of your turns, you can mentally command any creature you animated with this spell if the creature is within 120 feet of you (if you control multiple creatures, you can command any or all of them at the same time, issuing the same command to each one). You decide what action the creature will take and where it will move during its next turn, or you can issue a general command, such as to guard a particular chamber or corridor. If you issue no commands, the creature only defends itself against hostile creatures. Once given an order, the creature continues to follow it until its task is complete.

The creature is under your control for 24 hours, after which it stops obeying any command you have given it. To maintain control of the creature for another 24 hours, you must cast this spell on the creature before the current 24-hour period ends. This use of the spell reasserts your control over up to three creatures you have animated with this spell, rather than animating new ones.', 'When you cast this spell using a 7th-level spell slot, you can animate or reassert control over four ghouls. When you cast this spell using an 8th-level spell slot, you can animate or reassert control over five ghouls or two ghasts or wights. When you cast this spell using a 9th-level spell slot, you can animate or reassert control over six ghouls, three ghasts or wights, or two mummies.', NULL, NULL),
    ('creation', 'Creation', 5, 'Illusion', '1 minute', '30 feet', true, true, true, 'A tiny piece of matter of the same type of the item you plan to create.', 'Special', false, false, 'You pull wisps of shadow material from the Shadowfell to create a nonliving object of vegetable matter within range: soft goods, rope, wood, or something similar. You can also use this spell to create mineral objects such as stone, crystal, or metal. The object created must be no larger than a 5-foot cube, and the object must be of a form and material that you have seen before.

The duration depends on the object''s material. If the object is composed of multiple materials, use the shortest duration.

| Material | Duration |

|---|---|

| Vegetable matter | 1 day |

| Stone or crystal | 12 hours |

| Precious metals | 1 hour |

| Gems | 10 minutes |

| Adamantine or mithral | 1 minute |

Using any material created by this spell as another spell''s material component causes that spell to fail.', 'When you cast this spell using a spell slot of 6th level or higher, the cube increases by 5 feet for each slot level above 5th.', NULL, NULL),
    ('cure-wounds', 'Cure Wounds', 1, 'Evocation', '1 action', 'Touch', true, true, false, NULL, 'Instantaneous', false, false, 'A creature you touch regains a number of hit points equal to 1d8 + your spellcasting ability modifier. This spell has no effect on undead or constructs.', 'When you cast this spell using a spell slot of 2nd level or higher, the healing increases by 1d8 for each slot level above 1st.', NULL, NULL),
    ('dancing-lights', 'Dancing Lights', 0, 'Evocation', '1 action', '120 feet', true, true, true, 'A bit of phosphorus or wychwood, or a glowworm.', 'Up to 1 minute', false, true, 'You create up to four torch-sized lights within range, making them appear as torches, lanterns, or glowing orbs that hover in the air for the duration. You can also combine the four lights into one glowing vaguely humanoid form of Medium size. Whichever form you choose, each light sheds dim light in a 10-foot radius.

As a bonus action on your turn, you can move the lights up to 60 feet to a new spot within range. A light must be within 20 feet of another light created by this spell, and a light winks out if it exceeds the spell''s range.', NULL, NULL, NULL),
    ('darkness', 'Darkness', 2, 'Evocation', '1 action', '60 feet', true, false, true, 'Bat fur and a drop of pitch or piece of coal.', 'Up to 10 minutes', false, true, 'Magical darkness spreads from a point you choose within range to fill a 15-foot-radius sphere for the duration. The darkness spreads around corners. A creature with darkvision can''t see through this darkness, and nonmagical light can''t illuminate it.

If the point you choose is on an object you are holding or one that isn''t being worn or carried, the darkness emanates from the object and moves with it. Completely covering the source of the darkness with an opaque object, such as a bowl or a helm, blocks the darkness.

If any of this spell''s area overlaps with an area of light created by a spell of 2nd level or lower, the spell that created the light is dispelled.', NULL, NULL, NULL),
    ('darkvision', 'Darkvision', 2, 'Transmutation', '1 action', 'Touch', true, true, true, 'Either a pinch of dried carrot or an agate.', '8 hours', false, false, 'You touch a willing creature to grant it the ability to see in the dark. For the duration, that creature has darkvision out to a range of 60 feet.', NULL, NULL, NULL),
    ('daylight', 'Daylight', 3, 'Evocation', '1 action', '60 feet', true, true, false, NULL, '1 hour', false, false, 'A 60-foot-radius sphere of light spreads out from a point you choose within range. The sphere is bright light and sheds dim light for an additional 60 feet.

If you chose a point on an object you are holding or one that isn''t being worn or carried, the light shines from the object and moves with it. Completely covering the affected object with an opaque object, such as a bowl or a helm, blocks the light.

If any of this spell''s area overlaps with an area of darkness created by a spell of 3rd level or lower, the spell that created the darkness is dispelled.', NULL, NULL, NULL),
    ('death-ward', 'Death Ward', 4, 'Abjuration', '1 action', 'Touch', true, true, false, NULL, '8 hours', false, false, 'You touch a creature and grant it a measure of protection from death.

The first time the target would drop to 0 hit points as a result of taking damage, the target instead drops to 1 hit point, and the spell ends.

If the spell is still in effect when the target is subjected to an effect that would kill it instantaneously without dealing damage, that effect is instead negated against the target, and the spell ends.', NULL, NULL, NULL),
    ('delayed-blast-fireball', 'Delayed Blast Fireball', 7, 'Evocation', '1 action', '150 feet', true, true, true, 'A tiny ball of bat guano and sulfur.', 'Up to 1 minute', false, true, 'A beam of yellow light flashes from your pointing finger, then condenses to linger at a chosen point within range as a glowing bead for the duration. When the spell ends, either because your concentration is broken or because you decide to end it, the bead blossoms with a low roar into an explosion of flame that spreads around corners. Each creature in a 20-foot-radius sphere centered on that point must make a dexterity saving throw. A creature takes fire damage equal to the total accumulated damage on a failed save, or half as much damage on a successful one.

The spell''s base damage is 12d6. If at the end of your turn the bead has not yet detonated, the damage increases by 1d6.

If the glowing bead is touched before the interval has expired, the creature touching it must make a dexterity saving throw. On a failed save, the spell ends immediately, causing the bead to erupt in flame. On a successful save, the creature can throw the bead up to 40 feet. When it strikes a creature or a solid object, the spell ends, and the bead explodes.

The fire damages objects in the area and ignites flammable objects that aren''t being worn or carried.', 'When you cast this spell using a spell slot of 8th level or higher, the base damage increases by 1d6 for each slot level above 7th.', NULL, 'DEX'),
    ('demiplane', 'Demiplane', 8, 'Conjuration', '1 action', '60 feet', false, true, false, NULL, '1 hour', false, false, 'You create a shadowy door on a flat solid surface that you can see within range. The door is large enough to allow Medium creatures to pass through unhindered. When opened, the door leads to a demiplane that appears to be an empty room 30 feet in each dimension, made of wood or stone. When the spell ends, the door disappears, and any creatures or objects inside the demiplane remain trapped there, as the door also disappears from the other side.

Each time you cast this spell, you can create a new demiplane, or have the shadowy door connect to a demiplane you created with a previous casting of this spell. Additionally, if you know the nature and contents of a demiplane created by a casting of this spell by another creature, you can have the shadowy door connect to its demiplane instead.', NULL, NULL, NULL),
    ('detect-evil-and-good', 'Detect Evil and Good', 1, 'Divination', '1 action', 'Self', true, true, false, NULL, 'Up to 10 minutes', false, true, 'For the duration, you know if there is an aberration, celestial, elemental, fey, fiend, or undead within 30 feet of you, as well as where the creature is located. Similarly, you know if there is a place or object within 30 feet of you that has been magically consecrated or desecrated.

The spell can penetrate most barriers, but it is blocked by 1 foot of stone, 1 inch of common metal, a thin sheet of lead, or 3 feet of wood or dirt.', NULL, NULL, NULL),
    ('detect-magic', 'Detect Magic', 1, 'Divination', '1 action', 'Self', true, true, false, NULL, 'Up to 10 minutes', true, true, 'For the duration, you sense the presence of magic within 30 feet of you. If you sense magic in this way, you can use your action to see a faint aura around any visible creature or object in the area that bears magic, and you learn its school of magic, if any.

The spell can penetrate most barriers, but it is blocked by 1 foot of stone, 1 inch of common metal, a thin sheet of lead, or 3 feet of wood or dirt.', NULL, NULL, NULL),
    ('detect-poison-and-disease', 'Detect Poison and Disease', 1, 'Divination', '1 action', 'Self', true, true, true, 'A yew leaf.', 'Up to 10 minutes', true, true, 'For the duration, you can sense the presence and location of poisons, poisonous creatures, and diseases within 30 feet of you. You also identify the kind of poison, poisonous creature, or disease in each case.

The spell can penetrate most barriers, but it is blocked by 1 foot of stone, 1 inch of common metal, a thin sheet of lead, or 3 feet of wood or dirt.', NULL, NULL, NULL),
    ('detect-thoughts', 'Detect Thoughts', 2, 'Divination', '1 action', 'Self', true, true, true, 'A copper coin.', 'Up to 1 minute', false, true, 'For the duration, you can read the thoughts of certain creatures. When you cast the spell and as your action on each turn until the spell ends, you can focus your mind on any one creature that you can see within 30 feet of you. If the creature you choose has an Intelligence of 3 or lower or doesn''t speak any language, the creature is unaffected.

You initially learn the surface thoughts of the creature - what is most on its mind in that moment. As an action, you can either shift your attention to another creature''s thoughts or attempt to probe deeper into the same creature''s mind. If you probe deeper, the target must make a Wisdom saving throw. If it fails, you gain insight into its reasoning (if any), its emotional state, and something that looms large in its mind (such as something it worries over, loves, or hates). If it succeeds, the spell ends. Either way, the target knows that you are probing into its mind, and unless you shift your attention to another creature''s thoughts, the creature can use its action on its turn to make an Intelligence check contested by your Intelligence check; if it succeeds, the spell ends.

Questions verbally directed at the target creature naturally shape the course of its thoughts, so this spell is particularly effective as part of an interrogation.

You can also use this spell to detect the presence of thinking creatures you can''t see. When you cast the spell or as your action during the duration, you can search for thoughts within 30 feet of you. The spell can penetrate barriers, but 2 feet of rock, 2 inches of any metal other than lead, or a thin sheet of lead blocks you. You can''t detect a creature with an Intelligence of 3 or lower or one that doesn''t speak any language.

Once you detect the presence of a creature in this way, you can read its thoughts for the rest of the duration as described above, even if you can''t see it, but it must still be within range.', NULL, NULL, NULL),
    ('dimension-door', 'Dimension Door', 4, 'Conjuration', '1 action', '500 feet', true, false, false, NULL, 'Instantaneous', false, false, 'You teleport yourself from your current location to any other spot within range. You arrive at exactly the spot desired. It can be a place you can see, one you can visualize, or one you can describe by stating distance and direction, such as "200 feet straight downward" or "upward to the northwest at a 45-degree angle, 300 feet."

You can bring along objects as long as their weight doesn''t exceed what you can carry. You can also bring one willing creature of your size or smaller who is carrying gear up to its carrying capacity. The creature must be within 5 feet of you when you cast this spell.

If you would arrive in a place already occupied by an object or a creature, you and any creature traveling with you each take 4d6 force damage, and the spell fails to teleport you.', NULL, NULL, NULL),
    ('disguise-self', 'Disguise Self', 1, 'Illusion', '1 action', 'Self', true, true, false, NULL, '1 hour', false, false, 'You make yourself--including your clothing, armor, weapons, and other belongings on your person--look different until the spell ends or until you use your action to dismiss it. You can seem 1 foot shorter or taller and can appear thin, fat, or in between. You can''t change your body type, so you must adopt a form that has the same basic arrangement of limbs. Otherwise, the extent of the illusion is up to you.

The changes wrought by this spell fail to hold up to physical inspection. For example, if you use this spell to add a hat to your outfit, objects pass through the hat, and anyone who touches it would feel nothing or would feel your head and hair. If you use this spell to appear thinner than you are, the hand of someone who reaches out to touch you would bump into you while it was seemingly still in midair.

To discern that you are disguised, a creature can use its action to inspect your appearance and must succeed on an Intelligence (Investigation) check against your spell save DC.', NULL, NULL, NULL),
    ('disintegrate', 'Disintegrate', 6, 'Transmutation', '1 action', '60 feet', true, true, true, 'A lodestone and a pinch of dust.', 'Instantaneous', false, false, 'A thin green ray springs from your pointing finger to a target that you can see within range. The target can be a creature, an object, or a creation of magical force, such as the wall created by wall of force.

A creature targeted by this spell must make a dexterity saving throw. On a failed save, the target takes 10d6 + 40 force damage. If this damage reduces the target to 0 hit points, it is disintegrated.

A disintegrated creature and everything it is wearing and carrying, except magic items, are reduced to a pile of fine gray dust. The creature can be restored to life only by means of a true resurrection or a wish spell.

This spell automatically disintegrates a Large or smaller nonmagical object or a creation of magical force. If the target is a Huge or larger object or creation of force, this spell disintegrates a 10-foot-cube portion of it. A magic item is unaffected by this spell.', 'When you cast this spell using a spell slot of 7th level or higher, the damage increases by 3d6 for each slot level above 6th.', NULL, 'DEX'),
    ('dispel-evil-and-good', 'Dispel Evil and Good', 5, 'Abjuration', '1 action', 'Self', true, true, true, 'Holy water or powdered silver and iron.', 'Up to 1 minute', false, true, 'Shimmering energy surrounds and protects you from fey, undead, and creatures originating from beyond the Material Plane. For the duration, celestials, elementals, fey, fiends, and undead have disadvantage on attack rolls against you.

You can end the spell early by using either of the following special functions.

***Break Enchantment.*** As your action, you touch a creature you can reach that is charmed, frightened, or possessed by a celestial, an elemental, a fey, a fiend, or an undead. The creature you touch is no longer charmed, frightened, or possessed by such creatures.

***Dismissal.*** As your action, make a melee spell attack against a celestial, an elemental, a fey, a fiend, or an undead you can reach. On a hit, you attempt to drive the creature back to its home plane. The creature must succeed on a charisma saving throw or be sent back to its home plane (if it isn''t there already). If they aren''t on their home plane, undead are sent to the Shadowfell, and fey are sent to the Feywild.', NULL, NULL, 'CHA'),
    ('dispel-magic', 'Dispel Magic', 3, 'Abjuration', '1 action', '120 feet', true, true, false, NULL, 'Instantaneous', false, false, 'Choose one creature, object, or magical effect within range. Any spell of 3rd level or lower on the target ends. For each spell of 4th level or higher on the target, make an ability check using your spellcasting ability. The DC equals 10 + the spell''s level. On a successful check, the spell ends.', 'When you cast this spell using a spell slot of 4th level or higher, you automatically end the effects of a spell on the target if the spell''s level is equal to or less than the level of the spell slot you used.', NULL, NULL),
    ('divination', 'Divination', 4, 'Divination', '1 action', 'Self', true, true, true, 'Incense and a sacrificial offering appropriate to your religion, together worth at least 25gp, which the spell consumes.', 'Instantaneous', true, false, 'Your magic and an offering put you in contact with a god or a god''s servants. You ask a single question concerning a specific goal, event, or activity to occur within 7 days. The GM offers a truthful reply. The reply might be a short phrase, a cryptic rhyme, or an omen.

The spell doesn''t take into account any possible circumstances that might change the outcome, such as the casting of additional spells or the loss or gain of a companion.

If you cast the spell two or more times before finishing your next long rest, there is a cumulative 25 percent chance for each casting after the first that you get a random reading. The GM makes this roll in secret.', NULL, NULL, NULL),
    ('divine-favor', 'Divine Favor', 1, 'Evocation', '1 bonus action', 'Self', true, true, false, NULL, 'Up to 1 minute', false, true, 'Your prayer empowers you with divine radiance. Until the spell ends, your weapon attacks deal an extra 1d4 radiant damage on a hit.', NULL, NULL, NULL),
    ('divine-word', 'Divine Word', 7, 'Evocation', '1 bonus action', '30 feet', true, false, false, NULL, 'Instantaneous', false, false, 'You utter a divine word, imbued with the power that shaped the world at the dawn of creation. Choose any number of creatures you can see within range. Each creature that can hear you must make a Charisma saving throw. On a failed save, a creature suffers an effect based on its current hit points:

- 50 hit points or fewer: deafened for 1 minute

- 40 hit points or fewer: deafened and blinded for 10 minutes

- 30 hit points or fewer: blinded, deafened, and stunned for 1 hour

- 20 hit points or fewer: killed instantly

Regardless of its current hit points, a celestial, an elemental, a fey, or a fiend that fails its save is forced back to its plane of origin (if it isn''t there already) and can''t return to your current plane for 24 hours by any means short of a wish spell.', NULL, NULL, 'CHA'),
    ('dominate-beast', 'Dominate Beast', 4, 'Enchantment', '1 action', '60 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'You attempt to beguile a creature that you can see within range. It must succeed on a wisdom saving throw or be charmed by you for the duration. If you or creatures that are friendly to you are fighting it, it has advantage on the saving throw.

While the creature is charmed, you have a telepathic link with it as long as the two of you are on the same plane of existence. You can use this telepathic link to issue commands to the creature while you are conscious (no action required), which it does its best to obey. You can specify a simple and general course of action, such as "Attack that creature," "Run over there," or "Fetch that object." If the creature completes the order and doesn''t receive further direction from you, it defends and preserves itself to the best of its ability.

You can use your action to take total and precise control of the target. Until the end of your next turn, the creature takes only the actions you choose, and doesn''t do anything that you don''t allow it to do. During this time, you can also cause the creature to use a reaction, but this requires you to use your own reaction as well. Each time the target takes damage, it makes a new wisdom saving throw against the spell. If the saving throw succeeds, the spell ends.', 'When you cast this spell with a 9th level spell slot, the duration is concentration, up to 8 hours.', NULL, 'WIS'),
    ('dominate-monster', 'Dominate Monster', 8, 'Enchantment', '1 action', '60 feet', true, true, false, NULL, 'Up to 1 hour', false, true, 'You attempt to beguile a creature that you can see within range. It must succeed on a wisdom saving throw or be charmed by you for the duration. If you or creatures that are friendly to you are fighting it, it has advantage on the saving throw.

While the creature is charmed, you have a telepathic link with it as long as the two of you are on the same plane of existence. You can use this telepathic link to issue commands to the creature while you are conscious (no action required), which it does its best to obey. You can specify a simple and general course of action, such as "Attack that creature," "Run over there," or "Fetch that object." If the creature completes the order and doesn''t receive further direction from you, it defends and preserves itself to the best of its ability.

You can use your action to take total and precise control of the target. Until the end of your next turn, the creature takes only the actions you choose, and doesn''t do anything that you don''t allow it to do. During this time, you can also cause the creature to use a reaction, but this requires you to use your own reaction as well.

Each time the target takes damage, it makes a new wisdom saving throw against the spell. If the saving throw succeeds, the spell ends.', 'When you cast this spell with a 9th-level spell slot, the duration is concentration, up to 8 hours.', NULL, 'WIS'),
    ('dominate-person', 'Dominate Person', 5, 'Enchantment', '1 action', '60 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'You attempt to beguile a humanoid that you can see within range. It must succeed on a wisdom saving throw or be charmed by you for the duration. If you or creatures that are friendly to you are fighting it, it has advantage on the saving throw.

While the target is charmed, you have a telepathic link with it as long as the two of you are on the same plane of existence. You can use this telepathic link to issue commands to the creature while you are conscious (no action required), which it does its best to obey. You can specify a simple and general course of action, such as "Attack that creature," "Run over there," or "Fetch that object." If the creature completes the order and doesn''t receive further direction from you, it defends and preserves itself to the best of its ability.

You can use your action to take total and precise control of the target. Until the end of your next turn, the creature takes only the actions you choose, and doesn''t do anything that you don''t allow it to do. During this time you can also cause the creature to use a reaction, but this requires you to use your own reaction as well.

Each time the target takes damage, it makes a new wisdom saving throw against the spell. If the saving throw succeeds, the spell ends.', 'When you cast this spell using a 6th-level spell slot, the duration is concentration, up to 10 minutes. When you use a 7th-level spell slot, the duration is concentration, up to 1 hour. When you use a spell slot of 8th level or higher, the duration is concentration, up to 8 hours.', NULL, 'WIS'),
    ('dream', 'Dream', 5, 'Illusion', '1 minute', 'Special', true, true, true, 'A handful of sand, a dab of ink, and a writing quill plucked from a sleeping bird.', '8 hours', false, false, 'This spell shapes a creature''s dreams. Choose a creature known to you as the target of this spell. The target must be on the same plane of existence as you. Creatures that don''t sleep, such as elves, can''t be contacted by this spell. You, or a willing creature you touch, enters a trance state, acting as a messenger.

While in the trance, the messenger is aware of his or her surroundings, but can''t take actions or move.

If the target is asleep, the messenger appears in the target''s dreams and can converse with the target as long as it remains asleep, through the duration of the spell. The messenger can also shape the environment of the dream, creating landscapes, objects, and other images. The messenger can emerge from the trance at any time, ending the effect of the spell early. The target recalls the dream perfectly upon waking. If the target is awake when you cast the spell, the messenger knows it, and can either end the trance (and the spell) or wait for the target to fall asleep, at which point the messenger appears in the target''s dreams.

You can make the messenger appear monstrous and terrifying to the target. If you do, the messenger can deliver a message of no more than ten words and then the target must make a wisdom saving throw. On a failed save, echoes of the phantasmal monstrosity spawn a nightmare that lasts the duration of the target''s sleep and prevents the target from gaining any benefit from that rest. In addition, when the target wakes up, it takes 3d6 psychic damage.

If you have a body part, lock of hair, clipping from a nail, or similar portion of the target''s body, the target makes its saving throw with disadvantage.', NULL, NULL, 'WIS'),
    ('druidcraft', 'Druidcraft', 0, 'Transmutation', '1 action', '30 feet', true, true, false, NULL, 'Instantaneous', false, false, 'Whispering to the spirits of nature, you create one of the following effects within ''range'':

- You create a tiny, harmless sensory effect that predicts what the weather will be at your location for the next 24 hours. The effect might manifest as a golden orb for clear skies, a cloud for rain, falling snowflakes for snow, and so on. This effect persists for 1 round.

- You instantly make a flower bloom, a seed pod open, or a leaf bud bloom.

- You create an instantaneous, harmless sensory effect, such as falling leaves, a puff of wind, the sound of a small animal, or the faint order of skunk. The effect must fit in a 5-foot cube.

- You instantly light or snuff out a candle, a torch, or a small campfire.', NULL, NULL, NULL),
    ('earthquake', 'Earthquake', 8, 'Evocation', '1 action', '500 feet', true, true, true, 'A pinch of dirt, a piece of rock, and a lump of clay.', 'Up to 1 minute', false, true, 'You create a seismic disturbance at a point on the ground that you can see within range. For the duration, an intense tremor rips through the ground in a 100-foot-radius circle centered on that point and shakes creatures and structures in contact with the ground in that area.

The ground in the area becomes difficult terrain. Each creature on the ground that is concentrating must make a constitution saving throw. On a failed save, the creature''s concentration is broken.

When you cast this spell and at the end of each turn you spend concentrating on it, each creature on the ground in the area must make a dexterity saving throw. On a failed save, the creature is knocked prone.

This spell can have additional effects depending on the terrain in the area, as determined by the GM.

Fissures. Fissures open throughout the spell''s area at the start of your next turn after you cast the spell. A total of 1d6 such fissures open in locations chosen by the GM. Each is 1d10 x 10 feet deep, 10 feet wide, and extends from one edge of the spell''s area to the opposite side. A creature standing on a spot where a fissure opens must succeed on a dexterity saving throw or fall in. A creature that successfully saves moves with the fissure''s edge as it opens.

A fissure that opens beneath a structure causes it to automatically collapse (see below).

Structures. The tremor deals 50 bludgeoning damage to any structure in contact with the ground in the area when you cast the spell and at the start of each of your turns until the spell ends. If a structure drops to 0 hit points, it collapses and potentially damages nearby creatures. A creature within half the distance of a structure''s height must make a dexterity saving throw. On a failed save, the creature takes 5d6 bludgeoning damage, is knocked prone, and is buried in the rubble, requiring a DC 20 Strength (Athletics) check as an action to escape. The GM can adjust the DC higher or lower, depending on the nature of the rubble. On a successful save, the creature takes half as much damage and doesn''t fall prone or become buried.', NULL, NULL, NULL),
    ('eldritch-blast', 'Eldritch Blast', 0, 'Evocation', '1 action', '120 feet', true, true, false, NULL, 'Instantaneous', false, false, 'A beam of crackling energy streaks toward a creature within range. Make a ranged spell attack against the target. On a hit, the target takes 1d10 force damage. The spell creates more than one beam when you reach higher levels: two beams at 5th level, three beams at 11th level, and four beams at 17th level. You can direct the beams at the same target or at different ones. Make a separate attack roll for each beam.', NULL, 'RANGED', NULL),
    ('enhance-ability', 'Enhance Ability', 2, 'Transmutation', '1 action', 'Touch', true, true, true, 'Fur or a feather from a beast.', 'Up to 1 hour', false, true, 'You touch a creature and bestow upon it a magical enhancement. Choose one of the following effects; the target gains that effect until the spell ends.

***Bear''s Endurance.*** The target has advantage on constitution checks. It also gains 2d6 temporary hit points, which are lost when the spell ends.

***Bull''s Strength.*** The target has advantage on strength checks, and his or her carrying capacity doubles.

***Cat''s Grace.*** The target has advantage on dexterity checks. It also doesn''t take damage from falling 20 feet or less if it isn''t incapacitated.

***Eagle''s Splendor.*** The target has advantage on Charisma checks.

***Fox''s Cunning.*** The target has advantage on intelligence checks.

***Owl''s Wisdom.*** The target has advantage on wisdom checks.', 'When you cast this spell using a spell slot of 3rd level or higher, you can target one additional creature for each slot level above 2nd.', NULL, NULL),
    ('enlarge-reduce', 'Enlarge/Reduce', 2, 'Transmutation', '1 action', '30 feet', true, true, true, 'A pinch iron powder.', 'Up to 1 minute', false, true, 'You cause a creature or an object you can see within range to grow larger or smaller for the duration. Choose either a creature or an object that is neither worn nor carried. If the target is unwilling, it can make a Constitution saving throw. On a success, the spell has no effect.

If the target is a creature, everything it is wearing and carrying changes size with it. Any item dropped by an affected creature returns to normal size at once.

***Enlarge.*** The target''s size doubles in all dimensions, and its weight is multiplied by eight. This growth increases its size by one category-from Medium to Large, for example. If there isn''t enough room for the target to double its size, the creature or object attains the maximum possible size in the space available. Until the spell ends, the target also has advantage on Strength checks and Strength saving throws. The target''s weapons also grow to match its new size. While these weapons are enlarged, the target''s attacks with them deal 1d4 extra damage.

***Reduce.*** The target''s size is halved in all dimensions, and its weight is reduced to one-eighth of normal. This reduction decreases its size by one category-from Medium to Small, for example. Until the spell ends, the target also has disadvantage on Strength checks and Strength saving throws. The target''s weapons also shrink to match its new size. While these weapons are reduced, the target''s attacks with them deal 1d4 less damage (this can''t reduce the damage below 1).', NULL, NULL, 'CON'),
    ('entangle', 'Entangle', 1, 'Conjuration', '1 action', '90 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'Grasping weeds and vines sprout from the ground in a 20-foot square starting form a point within range. For the duration, these plants turn the ground in the area into difficult terrain.

A creature in the area when you cast the spell must succeed on a strength saving throw or be restrained by the entangling plants until the spell ends. A creature restrained by the plants can use its action to make a Strength check against your spell save DC. On a success, it frees itself.

When the spell ends, the conjured plants wilt away.', NULL, NULL, 'STR'),
    ('enthrall', 'Enthrall', 2, 'Enchantment', '1 action', '60 feet', true, true, false, NULL, '1 minute', false, false, 'You weave a distracting string of words, causing creatures of your choice that you can see within range and that can hear you to make a wisdom saving throw. Any creature that can''t be charmed succeeds on this saving throw automatically, and if you or your companions are fighting a creature, it has advantage on the save. On a failed save, the target has disadvantage on Wisdom (Perception) checks made to perceive any creature other than you until the spell ends or until the target can no longer hear you. The spell ends if you are incapacitated or can no longer speak.', NULL, NULL, 'WIS');
INSERT INTO srd_spells (key, name, level, school, casting_time, spell_range, component_verbal, component_somatic, component_material, material, duration, ritual, concentration, description, higher_level, attack_kind, save_ability) VALUES
    ('etherealness', 'Etherealness', 7, 'Transmutation', '1 action', 'Self', true, true, false, NULL, '8 hours', false, false, 'You step into the border regions of the Ethereal Plane, in the area where it overlaps with your current plane. You remain in the Border Ethereal for the duration or until you use your action to dismiss the spell. During this time, you can move in any direction. If you move up or down, every foot of movement costs an extra foot. You can see and hear the plane you originated from, but everything there looks gray, and you can''t see anything more than 60 feet away.

While on the Ethereal Plane, you can only affect and be affected by other creatures on that plane. Creatures that aren''t on the Ethereal Plane can''t perceive you and can''t interact with you, unless a special ability or magic has given them the ability to do so.

You ignore all objects and effects that aren''t on the Ethereal Plane, allowing you to move through objects you perceive on the plane you originated from.

When the spell ends, you immediately return to the plane you originated from in the spot you currently occupy. If you occupy the same spot as a solid object or creature when this happens, you are immediately shunted to the nearest unoccupied space that you can occupy and take force damage equal to twice the number of feet you are moved.

This spell has no effect if you cast it while you are on the Ethereal Plane or a plane that doesn''t border it, such as one of the Outer Planes.', 'When you cast this spell using a spell slot of 8th level or higher, you can target up to three willing creatures (including you) for each slot level above 7th. The creatures must be within 10 feet of you when you cast the spell.', NULL, NULL),
    ('expeditious-retreat', 'Expeditious Retreat', 1, 'Transmutation', '1 bonus action', 'Self', true, true, false, NULL, 'Up to 10 minutes', false, true, 'This spell allows you to move at an incredible pace. When you cast this spell, and then as a bonus action on each of your turns until the spell ends, you can take the Dash action.', NULL, NULL, NULL),
    ('eyebite', 'Eyebite', 6, 'Necromancy', '1 action', 'Self', true, true, false, NULL, 'Up to 1 minute', false, true, 'For the spell''s duration, your eyes become an inky void imbued with dread power. One creature of your choice within 60 feet of you that you can see must succeed on a wisdom saving throw or be affected by one of the following effects of your choice for the duration. On each of your turns until the spell ends, you can use your action to target another creature but can''t target a creature again if it has succeeded on a saving throw against this casting of eyebite.

***Asleep.*** The target falls unconscious. It wakes up if it takes any damage or if another creature uses its action to shake the sleeper awake.

***Panicked.*** The target is frightened of you. On each of its turns, the frightened creature must take the Dash action and move away from you by the safest and shortest available route, unless there is nowhere to move. If the target moves to a place at least 60 feet away from you where it can no longer see you, this effect ends.

***Sickened.*** The target has disadvantage on attack rolls and ability checks. At the end of each of its turns, it can make another wisdom saving throw. If it succeeds, the effect ends.', NULL, NULL, 'WIS'),
    ('fabricate', 'Fabricate', 4, 'Transmutation', '10 minutes', '120 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You convert raw materials into products of the same material. For example, you can fabricate a wooden bridge from a clump of trees, a rope from a patch of hemp, and clothes from flax or wool.

Choose raw materials that you can see within range. You can fabricate a Large or smaller object (contained within a 10-foot cube, or eight connected 5-foot cubes), given a sufficient quantity of raw material. If you are working with metal, stone, or another mineral substance, however, the fabricated object can be no larger than Medium (contained within a single 5-foot cube). The quality of objects made by the spell is commensurate with the quality of the raw materials.

Creatures or magic items can''t be created or transmuted by this spell. You also can''t use it to create items that ordinarily require a high degree of craftsmanship, such as jewelry, weapons, glass, or armor, unless you have proficiency with the type of artisan''s tools used to craft such objects.', NULL, NULL, NULL),
    ('faerie-fire', 'Faerie Fire', 1, 'Evocation', '1 action', '60 feet', true, false, false, NULL, 'Up to 1 minute', false, true, 'Each object in a 20-foot cube within range is outlined in blue, green, or violet light (your choice). Any creature in the area when the spell is cast is also outlined in light if it fails a dexterity saving throw. For the duration, objects and affected creatures shed dim light in a 10-foot radius.

Any attack roll against an affected creature or object has advantage if the attacker can see it, and the affected creature or object can''t benefit from being invisible.', NULL, NULL, 'DEX'),
    ('faithful-hound', 'Faithful Hound', 4, 'Conjuration', '1 action', '30 feet', true, true, true, 'A tiny silver whistle, a piece of bone, and a thread', '8 hours', false, false, 'You conjure a phantom watchdog in an unoccupied space that you can see within range, where it remains for the duration, until you dismiss it as an action, or until you move more than 100 feet away from it.

The hound is invisible to all creatures except you and can''t be harmed. When a Small or larger creature comes within 30 feet of it without first speaking the password that you specify when you cast this spell, the hound starts barking loudly. The hound sees invisible creatures and can see into the Ethereal Plane. It ignores illusions.

At the start of each of your turns, the hound attempts to bite one creature within 5 feet of it that is hostile to you. The hound''s attack bonus is equal to your spellcasting ability modifier + your proficiency bonus. On a hit, it deals 4d8 piercing damage.', NULL, 'MELEE', NULL),
    ('false-life', 'False Life', 1, 'Necromancy', '1 action', 'Self', true, true, true, 'A small amount of alcohol or distilled spirits.', '1 hour', false, false, 'Bolstering yourself with a necromantic facsimile of life, you gain 1d4 + 4 temporary hit points for the duration.', 'When you cast this spell using a spell slot of 2nd level or higher, you gain 5 additional temporary hit points for each slot level above 1st.', NULL, NULL),
    ('fear', 'Fear', 3, 'Illusion', '1 action', 'Self', true, true, true, 'A white feather or the heart of a hen.', 'Up to 1 minute', false, true, 'You project a phantasmal image of a creature''s worst fears. Each creature in a 30-foot cone must succeed on a wisdom saving throw or drop whatever it is holding and become frightened for the duration.

While frightened by this spell, a creature must take the Dash action and move away from you by the safest available route on each of its turns, unless there is nowhere to move. If the creature ends its turn in a location where it doesn''t have line of sight to you, the creature can make a wisdom saving throw. On a successful save, the spell ends for that creature.', NULL, NULL, 'WIS'),
    ('feather-fall', 'Feather Fall', 1, 'Transmutation', '1 reaction', '60 feet', true, false, true, 'A small feather or a piece of down.', '1 minute', false, false, 'Choose up to five falling creatures within range. A falling creature''s rate of descent slows to 60 feet per round until the spell ends. If the creature lands before the spell ends, it takes no falling damage and can land on its feet, and the spell ends for that creature.', NULL, NULL, NULL),
    ('feeblemind', 'Feeblemind', 8, 'Enchantment', '1 action', '150 feet', true, true, true, 'A handful of clay, crystal, glass, or mineral spheres.', 'Instantaneous', false, false, 'You blast the mind of a creature that you can see within range, attempting to shatter its intellect and personality. The target takes 4d6 psychic damage and must make an intelligence saving throw.

On a failed save, the creature''s Intelligence and Charisma scores become 1. The creature can''t cast spells, activate magic items, understand language, or communicate in any intelligible way. The creature can, however, identify its friends, follow them, and even protect them.

At the end of every 30 days, the creature can repeat its saving throw against this spell. If it succeeds on its saving throw, the spell ends.

The spell can also be ended by greater restoration, heal, or wish.', NULL, NULL, 'INT'),
    ('find-familiar', 'Find Familiar', 1, 'Conjuration', '1 hour', '10 feet', true, true, true, '10gp worth of charcoal, incense, and herbs that must be consumed by fire in a brass brazier.', 'Instantaneous', true, false, 'You gain the service of a familiar, a spirit that takes an animal form you choose: bat, cat, crab, frog (toad), hawk, lizard, octopus, owl, poisonous snake, fish (quipper), rat, raven, sea horse, spider, or weasel. Appearing in an unoccupied space within range, the familiar has the statistics of the chosen form, though it is a celestial, fey, or fiend (your choice) instead of a beast.

Your familiar acts independently of you, but it always obeys your commands. In combat, it rolls its own initiative and acts on its own turn. A familiar can''t attack, but it can take other actions as normal.

When the familiar drops to 0 hit points, it disappears, leaving behind no physical form. It reappears after you cast this spell again.

While your familiar is within 100 feet of you, you can communicate with it telepathically. Additionally, as an action, you can see through your familiar''s eyes and hear what it hears until the start of your next turn, gaining the benefits of any special senses that the familiar has. During this time, you are deaf and blind with regard to your own senses.

As an action, you can temporarily dismiss your familiar. It disappears into a pocket dimension where it awaits your summons. Alternatively, you can dismiss it forever. As an action while it is temporarily dismissed, you can cause it to reappear in any unoccupied space within 30 feet of you.

You can''t have more than one familiar at a time. If you cast this spell while you already have a familiar, you instead cause it to adopt a new form. Choose one of the forms from the above list. Your familiar transforms into the chosen creature.

Finally, when you cast a spell with a range of touch, your familiar can deliver the spell as if it had cast the spell. Your familiar must be within 100 feet of you, and it must use its reaction to deliver the spell when you cast it. If the spell requires an attack roll, you use your action modifier for the roll.', NULL, NULL, NULL),
    ('find-steed', 'Find Steed', 2, 'Conjuration', '10 minutes', '30 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You summon a spirit that assumes the form of an unusually intelligent, strong, and loyal steed, creating a long-lasting bond with it. Appearing in an unoccupied space within range, the steed takes on a form that you choose, such as a warhorse, a pony, a camel, an elk, or a mastiff. (Your GM might allow other animals to be summoned as steeds.) The steed has the statistics of the chosen form, though it is a celestial, fey, or fiend (your choice) instead of its normal type. Additionally, if your steed has an Intelligence of 5 or less, its Intelligence becomes 6, and it gains the ability to understand one language of your choice that you speak.

Your steed serves you as a mount, both in combat and out, and you have an instinctive bond with it that allows you to fight as a seamless unit. While mounted on your steed, you can make any spell you cast that targets only you also target your steed.

When the steed drops to 0 hit points, it disappears, leaving behind no physical form. You can also dismiss your steed at any time as an action, causing it to disappear. In either case, casting this spell again summons the same steed, restored to its hit point maximum.

While your steed is within 1 mile of you, you can communicate with it telepathically.

You can''t have more than one steed bonded by this spell at a time. As an action, you can release the steed from its bond at any time, causing it to disappear.', NULL, NULL, NULL),
    ('find-the-path', 'Find the Path', 6, 'Divination', '1 minute', 'Self', true, true, true, 'A set of divinatory tools--such as bones, ivory sticks, cards, teeth, or carved runes--worth 100gp and an object from the location you wish to find.', 'Up to 24 hours', false, true, 'This spell allows you to find the shortest, most direct physical route to a specific fixed location that you are familiar with on the same plane of existence. If you name a destination on another plane of existence, a destination that moves (such as a mobile fortress), or a destination that isn''t specific (such as "a green dragon''s lair"), the spell fails.

For the duration, as long as you are on the same plane of existence as the destination, you know how far it is and in what direction it lies. While you are traveling there, whenever you are presented with a choice of paths along the way, you automatically determine which path is the shortest and most direct route (but not necessarily the safest route) to the destination.', NULL, NULL, NULL),
    ('find-traps', 'Find Traps', 2, 'Divination', '1 action', '120 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You sense the presence of any trap within range that is within line of sight. A trap, for the purpose of this spell, includes anything that would inflict a sudden or unexpected effect you consider harmful or undesirable, which was specifically intended as such by its creator. Thus, the spell would sense an area affected by the alarm spell, a glyph of warding, or a mechanical pit trap, but it would not reveal a natural weakness in the floor, an unstable ceiling, or a hidden sinkhole.

This spell merely reveals that a trap is present. You don''t learn the location of each trap, but you do learn the general nature of the danger posed by a trap you sense.', NULL, NULL, NULL),
    ('finger-of-death', 'Finger of Death', 7, 'Necromancy', '1 action', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You send negative energy coursing through a creature that you can see within range, causing it searing pain. The target must make a constitution saving throw. It takes 7d8 + 30 necrotic damage on a failed save, or half as much damage on a successful one.

A humanoid killed by this spell rises at the start of your next turn as a zombie that is permanently under your command, following your verbal orders to the best of its ability.', NULL, NULL, 'CON'),
    ('fire-bolt', 'Fire Bolt', 0, 'Evocation', '1 action', '120 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You hurl a mote of fire at a creature or object within range. Make a ranged spell attack against the target. On a hit, the target takes 1d10 fire damage. A flammable object hit by this spell ignites if it isn''t being worn or carried.

This spell''s damage increases by 1d10 when you reach 5th level (2d10), 11th level (3d10), and 17th level (4d10).', NULL, 'RANGED', NULL),
    ('fire-shield', 'Fire Shield', 4, 'Evocation', '1 action', 'Self', true, true, true, 'A little phosphorus or a firefly.', '10 minutes', false, false, 'Thin and vaporous flame surround your body for the duration of the spell, radiating a bright light bright light in a 10-foot radius and dim light for an additional 10 feet. You can end the spell using an action to make it disappear.

The flames are around you a heat shield or cold, your choice. The heat shield gives you cold damage resistance and the cold resistance to fire damage.

In addition, whenever a creature within 5 feet of you hits you with a melee attack, flames spring from the shield. The attacker then suffers 2d8 points of fire damage or cold, depending on the model.', NULL, NULL, NULL),
    ('fire-storm', 'Fire Storm', 7, 'Evocation', '1 action', '150 feet', true, true, false, NULL, 'Instantaneous', false, false, 'A storm made up of sheets of roaring flame appears in a location you choose within range. The area of the storm consists of up to ten 10-foot cubes, which you can arrange as you wish. Each cube must have at least one face adjacent to the face of another cube. Each creature in the area must make a dexterity saving throw. It takes 7d10 fire damage on a failed save, or half as much damage on a successful one.

The fire damages objects in the area and ignites flammable objects that aren''t being worn or carried. If you choose, plant life in the area is unaffected by this spell.', NULL, NULL, 'DEX'),
    ('fireball', 'Fireball', 3, 'Evocation', '1 action', '150 feet', true, true, true, 'A tiny ball of bat guano and sulfur.', 'Instantaneous', false, false, 'A bright streak flashes from your pointing finger to a point you choose within range and then blossoms with a low roar into an explosion of flame. Each creature in a 20-foot-radius sphere centered on that point must make a dexterity saving throw. A target takes 8d6 fire damage on a failed save, or half as much damage on a successful one.

The fire spreads around corners. It ignites flammable objects in the area that aren''t being worn or carried.', 'When you cast this spell using a spell slot of 4th level or higher, the damage increases by 1d6 for each slot level above 3rd.', NULL, 'DEX'),
    ('flame-blade', 'Flame Blade', 2, 'Evocation', '1 bonus action', 'Self', true, true, true, 'Leaf of sumac.', 'Up to 10 minutes', false, true, 'You evoke a fiery blade in your free hand. The blade is similar in size and shape to a scimitar, and it lasts for the duration. If you let go of the blade, it disappears, but you can evoke the blade again as a bonus action.

You can use your action to make a melee spell attack with the fiery blade. On a hit, the target takes 3d6 fire damage.

The flaming blade sheds bright light in a 10-foot radius and dim light for an additional 10 feet.', 'When you cast this spell using a spell slot of 4th level or higher, the damage increases by 1d6 for every two slot levels above 2nd.', NULL, NULL),
    ('flame-strike', 'Flame Strike', 5, 'Evocation', '1 action', '60 feet', true, true, true, 'Pinch of sulfur.', 'Instantaneous', false, false, 'A vertical column of divine fire roars down from the heavens in a location you specify. Each creature in a 10-foot-radius, 40-foot-high cylinder centered on a point within range must make a dexterity saving throw. A creature takes 4d6 fire damage and 4d6 radiant damage on a failed save, or half as much damage on a successful one.', 'When you cast this spell using a spell slot of 6th level or higher, the fire damage or the radiant damage (your choice) increases by 1d6 for each slot level above 5th.', NULL, 'DEX'),
    ('flaming-sphere', 'Flaming Sphere', 2, 'Conjuration', '1 action', '60 feet', true, true, true, 'A bit of tallow, a pinch of brimstone, and a dusting of powdered iron.', 'Up to 1 minute', false, true, 'A 5-foot-diameter sphere of fire appears in an unoccupied space of your choice within range and lasts for the duration. Any creature that ends its turn within 5 feet of the sphere must make a dexterity saving throw. The creature takes 2d6 fire damage on a failed save, or half as much damage on a successful one.

As a bonus action, you can move the sphere up to 30 feet. If you ram the sphere into a creature, that creature must make the saving throw against the sphere''s damage, and the sphere stops moving this turn.

When you move the sphere, you can direct it over barriers up to 5 feet tall and jump it across pits up to 10 feet wide. The sphere ignites flammable objects not being worn or carried, and it sheds bright light in a 20-foot radius and dim light for an additional 20 feet.', 'When you cast this spell using a spell slot of 3rd level or higher, the damage increases by 1d6 for each slot level above 2nd.', NULL, NULL),
    ('flesh-to-stone', 'Flesh to Stone', 6, 'Transmutation', '1 action', '60 feet', true, true, true, 'A pinch of lime, water, and earth.', 'Up to 1 minute', false, true, 'You attempt to turn one creature that you can see within range into stone. If the target''s body is made of flesh, the creature must make a constitution saving throw. On a failed save, it is restrained as its flesh begins to harden. On a successful save, the creature isn''t affected.

A creature restrained by this spell must make another constitution saving throw at the end of each of its turns. If it successfully saves against this spell three times, the spell ends. If it fails its saves three times, it is turned to stone and subjected to the petrified condition for the duration. The successes and failures don''t need to be consecutive; keep track of both until the target collects three of a kind.

If the creature is physically broken while petrified, it suffers from similar deformities if it reverts to its original state.

If you maintain your concentration on this spell for the entire possible duration, the creature is turned to stone until the effect is removed.', NULL, NULL, 'CON'),
    ('floating-disk', 'Floating Disk', 1, 'Conjuration', '1 action', '30 feet', true, true, true, 'A drop of mercury.', '1 hour', true, false, 'This spell creates a circular, horizontal plane of force, 3 feet in diameter and 1 inch thick, that floats 3 feet above the ground in an unoccupied space of your choice that you can see within range. The disk remains for the duration, and can hold up to 500 pounds. If more weight is placed on it, the spell ends, and everything on the disk falls to the ground.

The disk is immobile while you are within 20 feet of it. If you move more than 20 feet away from it, the disk follows you so that it remains within 20 feet of you. If can move across uneven terrain, up or down stairs, slopes and the like, but it can''t cross an elevation change of 10 feet or more. For example, the disk can''t move across a 10-foot-deep pit, nor could it leave such a pit if it was created at the bottom.

If you move more than 100 feet away from the disk (typically because it can''t move around an obstacle to follow you), the spell ends.', NULL, NULL, NULL),
    ('fly', 'Fly', 3, 'Transmutation', '1 action', 'Touch', true, true, true, 'A wing feather from any bird.', 'Up to 10 minutes', false, true, 'You touch a willing creature. The target gains a flying speed of 60 feet for the duration. When the spell ends, the target falls if it is still aloft, unless it can stop the fall.', 'When you cast this spell using a spell slot of 4th level or higher, you can target one additional creature for each slot level above 3rd.', NULL, NULL),
    ('fog-cloud', 'Fog Cloud', 1, 'Conjuration', '1 action', '120 feet', true, true, false, NULL, 'Up to 1 hour', false, true, 'You create a 20-foot-radius sphere of fog centered on a point within range. The sphere spreads around corners, and its area is heavily obscured. It lasts for the duration or until a wind of moderate or greater speed (at least 10 miles per hour) disperses it.', 'When you cast this spell using a spell slot of 2nd level or higher, the radius of the fog increases by 20 feet for each slot level above 1st.', NULL, NULL),
    ('forbiddance', 'Forbiddance', 6, 'Abjuration', '10 minutes', 'Touch', true, true, true, 'A sprinkling of holy water, rare incense, and powdered ruby worth at least 1,000 gp.', '24 hours', true, false, 'You create a ward against magical travel that protects up to 40,000 square feet of floor space to a height of 30 feet above the floor. For the duration, creatures can''t teleport into the area or use portals, such as those created by the gate spell, to enter the area. The spell proofs the area against planar travel, and therefore prevents creatures from accessing the area by way of the Astral Plane, Ethereal Plane, Feywild, Shadowfell, or the plane shift spell.

In addition, the spell damages types of creatures that you choose when you cast it. Choose one or more of the following: celestials, elementals, fey, fiends, and undead. When a chosen creature enters the spell''s area for the first time on a turn or starts its turn there, the creature takes 5d10 radiant or necrotic damage (your choice when you cast this spell).

When you cast this spell, you can designate a password. A creature that speaks the password as it enters the area takes no damage from the spell.

The spell''s area can''t overlap with the area of another forbiddance spell. If you cast forbiddance every day for 30 days in the same location, the spell lasts until it is dispelled, and the material components are consumed on the last casting.', NULL, NULL, NULL),
    ('forcecage', 'Forcecage', 7, 'Evocation', '1 action', '100 feet', true, true, true, 'Ruby dust worth 1,500 gp.', '1 hour', false, false, 'An immobile, invisible, cube-shaped prison composed of magical force springs into existence around an area you choose within range. The prison can be a cage or a solid box, as you choose.

A prison in the shape of a cage can be up to 20 feet on a side and is made from 1/2-inch diameter bars spaced 1/2 inch apart.

A prison in the shape of a box can be up to 10 feet on a side, creating a solid barrier that prevents any matter from passing through it and blocking any spells cast into or out from the area.

When you cast the spell, any creature that is completely inside the cage''s area is trapped. Creatures only partially within the area, or those too large to fit inside the area, are pushed away from the center of the area until they are completely outside the area.

A creature inside the cage can''t leave it by nonmagical means. If the creature tries to use teleportation or interplanar travel to leave the cage, it must first make a charisma saving throw. On a success, the creature can use that magic to exit the cage. On a failure, the creature can''t exit the cage and wastes the use of the spell or effect. The cage also extends into the Ethereal Plane, blocking ethereal travel.

This spell can''t be dispelled by dispel magic.', NULL, NULL, NULL),
    ('foresight', 'Foresight', 9, 'Divination', '1 minute', 'Touch', true, true, true, 'A hummingbird feather.', '8 hours', false, false, 'You touch a willing creature and bestow a limited ability to see into the immediate future. For the duration, the target can''t be surprised and has advantage on attack rolls, ability checks, and saving throws. Additionally, other creatures have disadvantage on attack rolls against the target for the duration.

This spell immediately ends if you cast it again before its duration ends.', NULL, NULL, NULL),
    ('freedom-of-movement', 'Freedom of Movement', 4, 'Abjuration', '1 action', 'Touch', true, true, true, 'A leather strap, bound around the arm or a similar appendage.', '1 hour', false, false, 'You touch a willing creature. For the duration, the target''s movement is unaffected by difficult terrain, and spells and other magical effects can neither reduce the target''s speed nor cause the target to be paralyzed or restrained.

The target can also spend 5 feet of movement to automatically escape from nonmagical restraints, such as manacles or a creature that has it grappled. Finally, being underwater imposes no penalties on the target''s movement or attacks.', NULL, NULL, NULL),
    ('freezing-sphere', 'Freezing Sphere', 6, 'Evocation', '1 action', '300 feet', true, true, true, 'A small crystal sphere.', 'Instantaneous', false, false, 'A frigid globe of cold energy streaks from your fingertips to a point of your choice within range, where it explodes in a 60-foot-radius sphere. Each creature within the area must make a constitution saving throw. On a failed save, a creature takes 10d6 cold damage. On a successful save, it takes half as much damage.

If the globe strikes a body of water or a liquid that is principally water (not including water-based creatures), it freezes the liquid to a depth of 6 inches over an area 30 feet square. This ice lasts for 1 minute. Creatures that were swimming on the surface of frozen water are trapped in the ice. A trapped creature can use an action to make a Strength check against your spell save DC to break free.

You can refrain from firing the globe after completing the spell, if you wish. A small globe about the size of a sling stone, cool to the touch, appears in your hand. At any time, you or a creature you give the globe to can throw the globe (to a range of 40 feet) or hurl it with a sling (to the sling''s normal range). It shatters on impact, with the same effect as the normal casting of the spell. You can also set the globe down without shattering it. After 1 minute, if the globe hasn''t already shattered, it explodes.', 'When you cast this spell using a spell slot of 7th level or higher, the damage increases by 1d6 for each slot level above 6th.', NULL, 'CON'),
    ('gaseous-form', 'Gaseous Form', 3, 'Transmutation', '1 action', 'Touch', true, true, true, 'A bit of gauze and a wisp of smoke.', 'Up to 1 hour', false, true, 'You transform a willing creature you touch, along with everything it''s wearing and carrying, into a misty cloud for the duration. The spell ends if the creature drops to 0 hit points. An incorporeal creature isn''t affected.

While in this form, the target''s only method of movement is a flying speed of 10 feet. The target can enter and occupy the space of another creature. The target has resistance to nonmagical damage, and it has advantage on Strength, Dexterity, and constitution saving throws. The target can pass through small holes, narrow openings, and even mere cracks, though it treats liquids as though they were solid surfaces. The target can''t fall and remains hovering in the air even when stunned or otherwise incapacitated.

While in the form of a misty cloud, the target can''t talk or manipulate objects, and any objects it was carrying or holding can''t be dropped, used, or otherwise interacted with. The target can''t attack or cast spells.', NULL, NULL, NULL),
    ('gate', 'Gate', 9, 'Conjuration', '1 action', '60 feet', true, true, true, 'A diamond worth at least 5,000gp.', 'Up to 1 minute', false, true, 'You conjure a portal linking an unoccupied space you can see within range to a precise location on a different plane of existence. The portal is a circular opening, which you can make 5 to 20 feet in diameter. You can orient the portal in any direction you choose. The portal lasts for the duration.

The portal has a front and a back on each plane where it appears. Travel through the portal is possible only by moving through its front. Anything that does so is instantly transported to the other plane, appearing in the unoccupied space nearest to the portal.

Deities and other planar rulers can prevent portals created by this spell from opening in their presence or anywhere within their domains.

When you cast this spell, you can speak the name of a specific creature (a pseudonym, title, or nickname doesn''t work). If that creature is on a plane other than the one you are on, the portal opens in the named creature''s immediate vicinity and draws the creature through it to the nearest unoccupied space on your side of the portal. You gain no special power over the creature, and it is free to act as the GM deems appropriate. It might leave, attack you, or help you.', NULL, NULL, NULL),
    ('geas', 'Geas', 5, 'Enchantment', '1 minute', '60 feet', true, false, false, NULL, '30 days', false, false, 'You place a magical command on a creature that you can see within range, forcing it to carry out some service or refrain from some action or course of activity as you decide. If the creature can understand you, it must succeed on a wisdom saving throw or become charmed by you for the duration. While the creature is charmed by you, it takes 5d10 psychic damage each time it acts in a manner directly counter to your instructions, but no more than once each day. A creature that can''t understand you is unaffected by the spell.

You can issue any command you choose, short of an activity that would result in certain death. Should you issue a suicidal command, the spell ends.

You can end the spell early by using an action to dismiss it. A remove curse, greater restoration, or wish spell also ends it.', 'When you cast this spell using a spell slot of 7th or 8th level, the duration is 1 year. When you cast this spell using a spell slot of 9th level, the spell lasts until it is ended by one of the spells mentioned above.', NULL, 'WIS'),
    ('gentle-repose', 'Gentle Repose', 2, 'Necromancy', '1 action', 'Touch', true, true, true, 'A pinch of salt and one copper piece placed on each of the corpse''s eyes, which must remain there for the duration.', '10 days', true, false, 'You touch a corpse or other remains. For the duration, the target is protected from decay and can''t become undead.

The spell also effectively extends the time limit on raising the target from the dead, since days spent under the influence of this spell don''t count against the time limit of spells such as raise dead.', NULL, NULL, NULL),
    ('giant-insect', 'Giant Insect', 4, 'Transmutation', '1 action', '30 feet', true, true, false, NULL, 'Up to 10 minutes', false, true, 'You transform up to ten centipedes, three spiders, five wasps, or one scorpion within range into giant versions of their natural forms for the duration. A centipede becomes a giant centipede, a spider becomes a giant spider, a wasp becomes a giant wasp, and a scorpion becomes a giant scorpion.

Each creature obeys your verbal commands, and in combat, they act on your turn each round. The GM has the statistics for these creatures and resolves their actions and movement.

A creature remains in its giant size for the duration, until it drops to 0 hit points, or until you use an action to dismiss the effect on it.

The GM might allow you to choose different targets. For example, if you transform a bee, its giant version might have the same statistics as a giant wasp.', NULL, NULL, NULL),
    ('glibness', 'Glibness', 8, 'Transmutation', '1 action', 'Self', true, false, false, NULL, '1 hour', false, false, 'Until the spell ends, when you make a Charisma check, you can replace the number you roll with a 15. Additionally, no matter what you say, magic that would determine if you are telling the truth indicates that you are being truthful.', NULL, NULL, NULL),
    ('globe-of-invulnerability', 'Globe of Invulnerability', 6, 'Abjuration', '1 action', 'Self', true, true, true, 'A glass or crystal bead that shatters when the spell ends.', 'Up to 1 minute', false, true, 'An immobile, faintly shimmering barrier springs into existence in a 10-foot radius around you and remains for the duration.

Any spell of 5th level or lower cast from outside the barrier can''t affect creatures or objects within it, even if the spell is cast using a higher level spell slot. Such a spell can target creatures and objects within the barrier, but the spell has no effect on them. Similarly, the area within the barrier is excluded from the areas affected by such spells.', 'When you cast this spell using a spell slot of 7th level or higher, the barrier blocks spells of one level higher for each slot level above 6th.', NULL, NULL),
    ('glyph-of-warding', 'Glyph of Warding', 3, 'Abjuration', '1 hour', 'Touch', true, true, true, 'Incense and powdered diamond worth at least 200 gp, which the spell consumes.', 'Until dispelled', false, false, 'When you cast this spell, you inscribe a glyph that harms other creatures, either upon a surface (such as a table or a section of floor or wall) or within an object that can be closed (such as a book, a scroll, or a treasure chest) to conceal the glyph. If you choose a surface, the glyph can cover an area of the surface no larger than 10 feet in diameter. If you choose an object, that object must remain in its place; if the object is moved more than 10 feet from where you cast this spell, the glyph is broken, and the spell ends without being triggered.

The glyph is nearly invisible and requires a successful Intelligence (Investigation) check against your spell save DC to be found.

You decide what triggers the glyph when you cast the spell. For glyphs inscribed on a surface, the most typical triggers include touching or standing on the glyph, removing another object covering the glyph, approaching within a certain distance of the glyph, or manipulating the object on which the glyph is inscribed. For glyphs inscribed within an object, the most common triggers include opening that object, approaching within a certain distance of the object, or seeing or reading the glyph. Once a glyph is triggered, this spell ends.

You can further refine the trigger so the spell activates only under certain circumstances or according to physical characteristics (such as height or weight), creature kind (for example, the ward could be set to affect aberrations or drow), or alignment. You can also set conditions for creatures that don''t trigger the glyph, such as those who say a certain password.

When you inscribe the glyph, choose *explosive runes* or a *spell glyph*.

***Explosive Runes.*** When triggered, the glyph erupts with magical energy in a 20-foot-radius sphere centered on the glyph. The sphere spreads around corners. Each creature in the area must make a Dexterity saving throw. A creature takes 5d8 acid, cold, fire, lightning, or thunder damage on a failed saving throw (your choice when you create the glyph), or half as much damage on a successful one.

***Spell Glyph.*** You can store a prepared spell of 3rd level or lower in the glyph by casting it as part of creating the glyph. The spell must target a single creature or an area. The spell being stored has no immediate effect when cast in this way. When the glyph is triggered, the stored spell is cast. If the spell has a target, it targets the creature that triggered the glyph. If the spell affects an area, the area is centered on that creature. If the spell summons hostile creatures or creates harmful objects or traps, they appear as close as possible to the intruder and attack it. If the spell requires concentration, it lasts until the end of its full duration.', 'When you cast this spell using a spell slot of 4th level or higher, the damage of an explosive runes glyph increases by 1d8 for each slot level above 3rd. If you create a spell glyph, you can store any spell of up to the same level as the slot you use for the glyph of warding.', NULL, NULL),
    ('goodberry', 'Goodberry', 1, 'Transmutation', '1 action', 'Touch', true, true, true, 'A sprig of mistletoe.', 'Instantaneous', false, false, 'Up to ten berries appear in your hand and are infused with magic for the duration. A creature can use its action to eat one berry. Eating a berry restores 1 hit point, and the berry provides enough nourishment to sustain a creature for a day.

The berries lose their potency if they have not been consumed within 24 hours of the casting of this spell.', NULL, NULL, NULL),
    ('grease', 'Grease', 1, 'Conjuration', '1 action', '60 feet', true, true, true, 'A bit of pork rind or butter.', '1 minute', false, false, 'Slick grease covers the ground in a 10-foot square centered on a point within range and turns it into difficult terrain for the duration.

When the grease appears, each creature standing in its area must succeed on a dexterity saving throw or fall prone. A creature that enters the area or ends its turn there must also succeed on a dexterity saving throw or fall prone.', NULL, NULL, 'DEX'),
    ('greater-invisibility', 'Greater Invisibility', 4, 'Illusion', '1 action', 'Touch', true, true, false, NULL, 'Up to 1 minute', false, true, 'You or a creature you touch becomes invisible until the spell ends. Anything the target is wearing or carrying is invisible as long as it is on the target''s person.', NULL, NULL, NULL),
    ('greater-restoration', 'Greater Restoration', 5, 'Abjuration', '1 action', 'Touch', true, true, true, 'Diamond dust worth at least 100gp, which the spell consumes.', 'Instantaneous', false, false, 'You imbue a creature you touch with positive energy to undo a debilitating effect. You can reduce the target''s exhaustion level by one, or end one of the following effects on the target:

- One effect that charmed or petrified the target

- One curse, including the target''s attunement to a cursed magic item

- Any reduction to one of the target''s ability scores

- One effect reducing the target''s hit point maximum', NULL, NULL, NULL),
    ('guardian-of-faith', 'Guardian of Faith', 4, 'Conjuration', '1 action', '30 feet', true, false, false, NULL, '8 hours', false, false, 'A Large spectral guardian appears and hovers for the duration in an unoccupied space of your choice that you can see within range. The guardian occupies that space and is indistinct except for a gleaming sword and shield emblazoned with the symbol of your deity.

Any creature hostile to you that moves to a space within 10 feet of the guardian for the first time on a turn must succeed on a dexterity saving throw. The creature takes 20 radiant damage on a failed save, or half as much damage on a successful one. The guardian vanishes when it has dealt a total of 60 damage.', NULL, NULL, 'DEX'),
    ('guards-and-wards', 'Guards and Wards', 6, 'Abjuration', '10 minutes', 'Touch', true, true, true, 'Burning incense, a small measure of brimstone and oil, a knotted string, a small amount of umber hulk blood, and a small silver rod worth at least 10 gp.', '24 hours', false, false, 'You create a ward that protects up to 2,500 square feet of floor space (an area 50 feet square, or one hundred 5-foot squares or twenty-five 10-foot squares). The warded area can be up to 20 feet tall, and shaped as you desire. You can ward several stories of a stronghold by dividing the area among them, as long as you can walk into each contiguous area while you are casting the spell.

When you cast this spell, you can specify individuals that are unaffected by any or all of the effects that you choose. You can also specify a password that, when spoken aloud, makes the speaker immune to these effects.

Guards and wards creates the following effects within the warded area.

***Corridors.*** Fog fills all the warded corridors, making them heavily obscured. In addition, at each intersection or branching passage offering a choice of direction, there is a 50 percent chance that a creature other than you will believe it is going in the opposite direction from the one it chooses.

***Doors.*** All doors in the warded area are magically locked, as if sealed by an arcane lock spell. In addition, you can cover up to ten doors with an illusion (equivalent to the illusory object function of the minor illusion spell) to make them appear as plain sections of wall.

***Stairs.*** Webs fill all stairs in the warded area from top to bottom, as the web spell. These strands regrow in 10 minutes if they are burned or torn away while guards and wards lasts.

***Other Spell Effect.*** You can place your choice of one of the following magical effects within the warded area of the stronghold.

- Place dancing lights in four corridors. You can designate a simple program that the lights repeat as long as guards and wards lasts.

- Place magic mouth in two locations.

- Place stinking cloud in two locations. The vapors appear in the places you designate; they return within 10 minutes if dispersed by wind while guards and wards lasts.

- Place a constant gust of wind in one corridor or room.

- Place a suggestion in one location. You select an area of up to 5 feet square, and any creature that enters or passes through the area receives the suggestion mentally.

The whole warded area radiates magic. A dispel magic cast on a specific effect, if successful, removes only that effect.

You can create a permanently guarded and warded structure by casting this spell there every day for one year.', NULL, NULL, NULL),
    ('guidance', 'Guidance', 0, 'Divination', '1 action', 'Touch', true, true, false, NULL, 'Up to 1 minute', false, true, 'You touch one willing creature. Once before the spell ends, the target can roll a d4 and add the number rolled to one ability check of its choice. It can roll the die before or after making the ability check. The spell then ends.', NULL, NULL, NULL),
    ('guiding-bolt', 'Guiding Bolt', 1, 'Evocation', '1 action', '120 feet', true, true, false, NULL, '1 round', false, false, 'A flash of light streaks toward a creature of your choice within range. Make a ranged spell attack against the target. On a hit, the target takes 4d6 radiant damage, and the next attack roll made against this target before the end of your next turn has advantage, thanks to the mystical dim light glittering on the target until then.', 'When you cast this spell using a spell slot of 2nd level or higher, the damage increases by 1d6 for each slot level above 1st.', 'RANGED', NULL),
    ('gust-of-wind', 'Gust of Wind', 2, 'Evocation', '1 action', 'Self', true, true, true, 'A legume seed.', 'Up to 1 minute', false, true, 'A line of strong wind 60 feet long and 10 feet wide blasts from you in a direction you choose for the spell''s duration. Each creature that starts its turn in the line must succeed on a strength saving throw or be pushed 15 feet away from you in a direction following the line.

Any creature in the line must spend 2 feet of movement for every 1 foot it moves when moving closer to you.

The gust disperses gas or vapor, and it extinguishes candles, torches, and similar unprotected flames in the area. It causes protected flames, such as those of lanterns, to dance wildly and has a 50 percent chance to extinguish them.

As a bonus action on each of your turns before the spell ends, you can change the direction in which the line blasts from you.', NULL, NULL, 'STR'),
    ('hallow', 'Hallow', 5, 'Evocation', '24 hours', 'Touch', true, true, true, 'Herbs, oils, and incense worth at least 1,000 gp, which the spell consumes.', 'Until dispelled', false, false, 'You touch a point and infuse an area around it with holy (or unholy) power. The area can have a radius up to 60 feet, and the spell fails if the radius includes an area already under the effect a hallow spell. The affected area is subject to the following effects.

First, celestials, elementals, fey, fiends, and undead can''t enter the area, nor can such creatures charm, frighten, or possess creatures within it. Any creature charmed, frightened, or possessed by such a creature is no longer charmed, frightened, or possessed upon entering the area. You can exclude one or more of those types of creatures from this effect.

Second, you can bind an extra effect to the area. Choose the effect from the following list, or choose an effect offered by the GM. Some of these effects apply to creatures in the area; you can designate whether the effect applies to all creatures, creatures that follow a specific deity or leader, or creatures of a specific sort, such as ores or trolls. When a creature that would be affected enters the spell''s area for the first time on a turn or starts its turn there, it can make a charisma saving throw. On a success, the creature ignores the extra effect until it leaves the area.

***Courage.*** Affected creatures can''t be frightened while in the area.

***Darkness.*** Darkness fills the area. Normal light, as well as magical light created by spells of a lower level than the slot you used to cast this spell, can''t illuminate the area.

***Daylight.*** Bright light fills the area. Magical darkness created by spells of a lower level than the slot you used to cast this spell can''t extinguish the light.

***Energy Protection.*** Affected creatures in the area have resistance to one damage type of your choice, except for bludgeoning, piercing, or slashing.

***Energy Vulnerability.*** Affected creatures in the area have vulnerability to one damage type of your choice, except for bludgeoning, piercing, or slashing.

***Everlasting Rest.*** Dead bodies interred in the area can''t be turned into undead.

***Extradimensional Interference.*** Affected creatures can''t move or travel using teleportation or by extradimensional or interplanar means.

***Fear.*** Affected creatures are frightened while in the area.

***Silence.*** No sound can emanate from within the area, and no sound can reach into it.

***Tongues.*** Affected creatures can communicate with any other creature in the area, even if they don''t share a common language.', NULL, NULL, 'CHA'),
    ('hallucinatory-terrain', 'Hallucinatory Terrain', 4, 'Illusion', '10 minutes', '300 feet', true, true, true, 'A stone, a twig, and a bit of green plant.', '24 hours', false, false, 'You make natural terrain in a 150-foot cube in range look, sound, and smell like some other sort of natural terrain. Thus, open fields or a road can be made to resemble a swamp, hill, crevasse, or some other difficult or impassable terrain. A pond can be made to seem like a grassy meadow, a precipice like a gentle slope, or a rock-strewn gully like a wide and smooth road. Manufactured structures, equipment, and creatures within the area aren''t changed in appearance.

The tactile characteristics of the terrain are unchanged, so creatures entering the area are likely to see through the illusion. If the difference isn''t obvious by touch, a creature carefully examining the illusion can attempt an Intelligence (Investigation) check against your spell save DC to disbelieve it. A creature who discerns the illusion for what it is, sees it as a vague image superimposed on the terrain.', NULL, NULL, NULL),
    ('harm', 'Harm', 6, 'Necromancy', '1 action', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You unleash a virulent disease on a creature that you can see within range. The target must make a constitution saving throw. On a failed save, it takes 14d6 necrotic damage, or half as much damage on a successful save. The damage can''t reduce the target''s hit points below 1. If the target fails the saving throw, its hit point maximum is reduced for 1 hour by an amount equal to the necrotic damage it took. Any effect that removes a disease allows a creature''s hit point maximum to return to normal before that time passes.', NULL, NULL, 'CON'),
    ('haste', 'Haste', 3, 'Transmutation', '1 action', '30 feet', true, true, true, 'A shaving of licorice root.', 'Up to 1 minute', false, true, 'Choose a willing creature that you can see within range. Until the spell ends, the target''s speed is doubled, it gains a +2 bonus to AC, it has advantage on dexterity saving throws, and it gains an additional action on each of its turns. That action can be used only to take the Attack (one weapon attack only), Dash, Disengage, Hide, or Use an Object action.

When the spell ends, the target can''t move or take actions until after its next turn, as a wave of lethargy sweeps over it.', NULL, NULL, NULL),
    ('heal', 'Heal', 6, 'Evocation', '1 action', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'Choose a creature that you can see within range. A surge of positive energy washes through the creature, causing it to regain 70 hit points. This spell also ends blindness, deafness, and any diseases affecting the target. This spell has no effect on constructs or undead.', 'When you cast this spell using a spell slot of 7th level or higher, the amount of healing increases by 10 for each slot level above 6th.', NULL, NULL),
    ('healing-word', 'Healing Word', 1, 'Evocation', '1 bonus action', '60 feet', true, false, false, NULL, 'Instantaneous', false, false, 'A creature of your choice that you can see within range regains hit points equal to 1d4 + your spellcasting ability modifier. This spell has no effect on undead or constructs.', 'When you cast this spell using a spell slot of 2nd level or higher, the healing increases by 1d4 for each slot level above 1st.', NULL, NULL),
    ('heat-metal', 'Heat Metal', 2, 'Transmutation', '1 action', '60 feet', true, true, true, 'A piece of iron and a flame.', 'Up to 1 minute', false, true, 'Choose a manufactured metal object, such as a metal weapon or a suit of heavy or medium metal armor, that you can see within range. You cause the object to glow red-hot. Any creature in physical contact with the object takes 2d8 fire damage when you cast the spell. Until the spell ends, you can use a bonus action on each of your subsequent turns to cause this damage again.

If a creature is holding or wearing the object and takes the damage from it, the creature must succeed on a constitution saving throw or drop the object if it can. If it doesn''t drop the object, it has disadvantage on attack rolls and ability checks until the start of your next turn.', 'When you cast this spell using a spell slot of 3rd level or higher, the damage increases by 1d8 for each slot level above 2nd.', NULL, 'CON'),
    ('hellish-rebuke', 'Hellish Rebuke', 1, 'Evocation', '1 reaction', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You point your finger, and the creature that damaged you is momentarily surrounded by hellish flames. The creature must make a dexterity saving throw. It takes 2d10 fire damage on a failed save, or half as much damage on a successful one.', 'When you cast this spell using a spell slot of 2nd level or higher, the damage increases by 1d10 for each slot level above 1st.', NULL, 'DEX'),
    ('heroes-feast', 'Heroes'' Feast', 6, 'Conjuration', '10 minutes', '30 feet', true, true, true, 'A gem-encrusted bowl worth at least 1,000gp, which the spell consumes.', 'Instantaneous', false, false, 'You bring forth a great feast, including magnificent food and drink. The feast takes 1 hour to consume and disappears at the end of that time, and the beneficial effects don''t set in until this hour is over. Up to twelve other creatures can partake of the feast.

A creature that partakes of the feast gains several benefits. The creature is cured of all diseases and poison, becomes immune to poison and being frightened, and makes all wisdom saving throws with advantage. Its hit point maximum also increases by 2d10, and it gains the same number of hit points. These benefits last for 24 hours.', NULL, NULL, NULL),
    ('heroism', 'Heroism', 1, 'Enchantment', '1 action', 'Touch', true, true, false, NULL, 'Up to 1 minute', false, true, 'A willing creature you touch is imbued with bravery. Until the spell ends, the creature is immune to being frightened and gains temporary hit points equal to your spellcasting ability modifier at the start of each of its turns. When the spell ends, the target loses any remaining temporary hit points from this spell.', NULL, NULL, NULL),
    ('hideous-laughter', 'Hideous Laughter', 1, 'Enchantment', '1 action', '30 feet', true, true, true, 'Tiny tarts and a feather that is waved in the air.', 'Up to 1 minute', false, true, 'A creature of your choice that you can see within range perceives everything as hilariously funny and falls into fits of laughter if this spell affects it. The target must succeed on a wisdom saving throw or fall prone, becoming incapacitated and unable to stand up for the duration. A creature with an Intelligence score of 4 or less isn''t affected.

At the end of each of its turns, and each time it takes damage, the target can make another wisdom saving throw. The target had advantage on the saving throw if it''s triggered by damage. On a success, the spell ends.', NULL, NULL, 'WIS'),
    ('hold-monster', 'Hold Monster', 5, 'Enchantment', '1 action', '90 feet', true, true, true, 'A small piece of iron.', 'Up to 1 minute', false, true, 'Choose a creature you can see and reach. The target must make a saving throw of Wisdom or be paralyzed for the duration of the spell. This spell has no effect against the undead. At the end of each round, the target can make a new saving throw of Wisdom. If successful, the spell ends for the creature.', 'When you cast this spell using a level 6 or higher location, you can target an additional creature for each level of location beyond the fifth. The creatures must be within 30 feet o f each other when you target them.', NULL, 'WIS'),
    ('hold-person', 'Hold Person', 2, 'Enchantment', '1 action', '60 feet', true, true, true, 'A small, straight piece of iron.', 'Up to 1 minute', false, true, 'Choose a humanoid that you can see within range. The target must succeed on a wisdom saving throw or be paralyzed for the duration. At the end of each of its turns, the target can make another wisdom saving throw. On a success, the spell ends on the target.', 'When you cast this spell using a spell slot of 3rd level or higher, you can target one additional humanoid for each slot level above 2nd. The humanoids must be within 30 feet of each other when you target them.', NULL, 'WIS'),
    ('holy-aura', 'Holy Aura', 8, 'Abjuration', '1 action', 'Self', true, true, true, 'A tiny reliquary worth at least 1,000gp containing a sacred relic, such as a scrap of cloth from a saint''s robe or a piece of parchment from a religious text.', 'Up to 1 minute', false, true, 'Divine light washes out from you and coalesces in a soft radiance in a 30-foot radius around you. Creatures of your choice in that radius when you cast this spell shed dim light in a 5-foot radius and have advantage on all saving throws, and other creatures have disadvantage on attack rolls against them until the spell ends. In addition, when a fiend or an undead hits an affected creature with a melee attack, the aura flashes with brilliant light. The attacker must succeed on a constitution saving throw or be blinded until the spell ends.', NULL, NULL, NULL),
    ('hunters-mark', 'Hunter''s Mark', 1, 'Divination', '1 bonus action', '90 feet', true, false, false, NULL, 'Up to 1 hour', false, true, 'You choose a creature you can see within range and mystically mark it as your quarry. Until the spell ends, you deal an extra 1d6 damage to the target whenever you hit it with a weapon attack, and you have advantage on any Wisdom (Perception) or Wisdom (Survival) check you make to find it. If the target drops to 0 hit points before this spell ends, you can use a bonus action on a subsequent turn of yours to mark a new creature.', 'When you cast this spell using a spell slot of 3rd or 4th level, you can maintain your concentration on the spell for up to 8 hours. When you use a spell slot of 5th level or higher, you can maintain your concentration on the spell for up to 24 hours.', NULL, NULL),
    ('hypnotic-pattern', 'Hypnotic Pattern', 3, 'Illusion', '1 action', '120 feet', false, true, true, 'A glowing stick of incense or a crystal vial filled with phosphorescent material.', 'Up to 1 minute', false, true, 'You create a twisting pattern of colors that weaves through the air inside a 30-foot cube within range. The pattern appears for a moment and vanishes. Each creature in the area who sees the pattern must make a wisdom saving throw. On a failed save, the creature becomes charmed for the duration. While charmed by this spell, the creature is incapacitated and has a speed of 0.

The spell ends for an affected creature if it takes any damage or if someone else uses an action to shake the creature out of its stupor.', NULL, NULL, 'WIS'),
    ('ice-storm', 'Ice Storm', 4, 'Evocation', '1 action', '300 feet', true, true, true, 'A pinch of dust and a few drops of water.', 'Instantaneous', false, false, 'A hail of rock-hard ice pounds to the ground in a 20-foot-radius, 40-foot-high cylinder centered on a point within range. Each creature in the cylinder must make a dexterity saving throw. A creature takes 2d8 bludgeoning damage and 4d6 cold damage on a failed save, or half as much damage on a successful one.

Hailstones turn the storm''s area of effect into difficult terrain until the end of your next turn.', 'When you cast this spell using a spell slot of 5th level or higher, the bludgeoning damage increases by 1d8 for each slot level above 4th.', NULL, 'DEX'),
    ('identify', 'Identify', 1, 'Divination', '1 minute', 'Touch', true, true, true, 'A pearl worth at least 100gp and an owl feather.', 'Instantaneous', true, false, 'You choose one object that you must touch throughout the casting of the spell. If it is a magic item or some other magic-imbued object, you learn its properties and how to use them, whether it requires attunement to use, and how many charges it has, if any. You learn whether any spells are affecting the item and what they are. If the item was created by a spell, you learn which spell created it.

If you instead touch a creature throughout the casting, you learn what spells, if any, are currently affecting it.', NULL, NULL, NULL),
    ('illusory-script', 'Illusory Script', 1, 'Illusion', '1 minute', 'Touch', false, true, true, 'A lead-based ink worth at least 10gp, which this spell consumes.', '10 days', true, false, 'You write on parchment, paper, or some other suitable writing material and imbue it with a potent illusion that lasts for the duration.

To you and any creatures you designate when you cast the spell, the writing appears normal, written in your hand, and conveys whatever meaning you intended when you wrote the text. To all others, the writing appears as if it were written in an unknown or magical script that is unintelligible. Alternatively, you can cause the writing to appear to be an entirely different message, written in a different hand and language, though the language must be one you know.

Should the spell be dispelled, the original script and the illusion both disappear.

A creature with truesight can read the hidden message.', NULL, NULL, NULL),
    ('imprisonment', 'Imprisonment', 9, 'Abjuration', '1 minute', '30 feet', true, true, true, 'A vellum depiction or a carved statuette in the likeness of the target, and a special component that varies according to the version of the spell you choose, worth at least 500gp per Hit Die of the target.', 'Until dispelled', false, false, 'You create a magical restraint to hold a creature that you can see within range. The target must succeed on a wisdom saving throw or be bound by the spell; if it succeeds, it is immune to this spell if you cast it again. While affected by this spell, the creature doesn''t need to breathe, eat, or drink, and it doesn''t age. Divination spells can''t locate or perceive the target.

When you cast the spell, you choose one of the following forms of imprisonment.

***Burial.*** The target is entombed far beneath the earth in a sphere of magical force that is just large enough to contain the target. Nothing can pass through the sphere, nor can any creature teleport or use planar travel to get into or out of it.

The special component for this version of the spell is a small mithral orb.

***Chaining.*** Heavy chains, firmly rooted in the ground, hold the target in place. The target is restrained until the spell ends, and it can''t move or be moved by any means until then.

The special component for this version of the spell is a fine chain of precious metal.

***Hedged Prison.*** The spell transports the target into a tiny demiplane that is warded against teleportation and planar travel. The demiplane can be a labyrinth, a cage, a tower, or any similar confined structure or area of your choice.

The special component for this version of the spell is a miniature representation of the prison made from jade.

***Minimus Containment.*** The target shrinks to a height of 1 inch and is imprisoned inside a gemstone or similar object. Light can pass through the gemstone normally (allowing the target to see out and other creatures to see in), but nothing else can pass through, even by means of teleportation or planar travel. The gemstone can''t be cut or broken while the spell remains in effect.

The special component for this version of the spell is a large, transparent gemstone, such as a corundum, diamond, or ruby.

***Slumber.*** The target falls asleep and can''t be awoken.

The special component for this version of the spell consists of rare soporific herbs.

***Ending the Spell.*** During the casting of the spell, in any of its versions, you can specify a condition that will cause the spell to end and release the target. The condition can be as specific or as elaborate as you choose, but the GM must agree that the condition is reasonable and has a likelihood of coming to pass. The conditions can be based on a creature''s name, identity, or deity but otherwise must be based on observable actions or qualities and not based on intangibles such as level, class, or hit points.

A dispel magic spell can end the spell only if it is cast as a 9th-level spell, targeting either the prison or the special component used to create it.

You can use a particular special component to create only one prison at a time. If you cast the spell again using the same component, the target of the first casting is immediately freed from its binding.', NULL, NULL, 'WIS'),
    ('incendiary-cloud', 'Incendiary Cloud', 8, 'Conjuration', '1 action', '150 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'A swirling cloud of smoke shot through with white-hot embers appears in a 20-foot-radius sphere centered on a point within range. The cloud spreads around corners and is heavily obscured. It lasts for the duration or until a wind of moderate or greater speed (at least 10 miles per hour) disperses it.

When the cloud appears, each creature in it must make a dexterity saving throw. A creature takes 10d8 fire damage on a failed save, or half as much damage on a successful one. A creature must also make this saving throw when it enters the spell''s area for the first time on a turn or ends its turn there.

The cloud moves 10 feet directly away from you in a direction that you choose at the start of each of your turns.', NULL, NULL, 'DEX'),
    ('inflict-wounds', 'Inflict Wounds', 1, 'Necromancy', '1 action', 'Touch', true, true, false, NULL, 'Instantaneous', false, false, 'Make a melee spell attack against a creature you can reach. On a hit, the target takes 3d10 necrotic damage.', 'When you cast this spell using a spell slot of 2nd level or higher, the damage increases by 1d10 for each slot level above 1st.', 'MELEE', NULL),
    ('insect-plague', 'Insect Plague', 5, 'Conjuration', '1 action', '300 feet', true, true, true, 'A few grains of sugar, some kernels of grain, and a smear of fat.', 'Up to 10 minutes', false, true, 'Swarming, biting locusts fill a 20-foot-radius sphere centered on a point you choose within range. The sphere spreads around corners. The sphere remains for the duration, and its area is lightly obscured. The sphere''s area is difficult terrain.

When the area appears, each creature in it must make a constitution saving throw. A creature takes 4d10 piercing damage on a failed save, or half as much damage on a successful one. A creature must also make this saving throw when it enters the spell''s area for the first time on a turn or ends its turn there.', 'When you cast this spell using a spell slot of 6th level or higher, the damage increases by 1d10 for each slot level above 5th.', NULL, 'CON'),
    ('instant-summons', 'Instant Summons', 6, 'Conjuration', '1 minute', 'Touch', true, true, true, 'A sapphire worth 1,000 gp.', 'Until dispelled', true, false, 'You touch an object weighing 10 pounds or less whose longest dimension is 6 feet or less. The spell leaves an invisible mark on its surface and invisibly inscribes the name of the item on the sapphire you use as the material component. Each time you cast this spell, you must use a different sapphire.

At any time thereafter, you can use your action to speak the item''s name and crush the sapphire. The item instantly appears in your hand regardless of physical or planar distances, and the spell ends.

If another creature is holding or carrying the item, crushing the sapphire doesn''t transport the item to you, but instead you learn who the creature possessing the object is and roughly where that creature is located at that moment.

Dispel magic or a similar effect successfully applied to the sapphire ends this spell''s effect.', NULL, NULL, NULL),
    ('invisibility', 'Invisibility', 2, 'Illusion', '1 action', 'Touch', true, true, true, 'An eyelash encased in gum arabic.', 'Up to 1 hour', false, true, 'A creature you touch becomes invisible until the spell ends. Anything the target is wearing or carrying is invisible as long as it is on the target''s person. The spell ends for a target that attacks or casts a spell.', 'When you cast this spell using a spell slot of 3rd level or higher, you can target one additional creature for each slot level above 2nd.', NULL, NULL),
    ('irresistible-dance', 'Irresistible Dance', 6, 'Enchantment', '1 action', '30 feet', true, false, false, NULL, 'Up to 1 minute', false, true, 'Choose one creature that you can see within range. The target begins a comic dance in place: shuffling, tapping its feet, and capering for the duration. Creatures that can''t be charmed are immune to this spell.

A dancing creature must use all its movement to dance without leaving its space and has disadvantage on dexterity saving throws and attack rolls. While the target is affected by this spell, other creatures have advantage on attack rolls against it. As an action, a dancing creature makes a wisdom saving throw to regain control of itself. On a successful save, the spell ends.', NULL, NULL, NULL),
    ('jump', 'Jump', 1, 'Transmutation', '1 action', 'Touch', true, true, true, 'A grasshopper''s hind leg.', '1 minute', false, false, 'You touch a creature. The creature''s jump distance is tripled until the spell ends.', NULL, NULL, NULL),
    ('knock', 'Knock', 2, 'Transmutation', '1 action', '60 feet', true, false, false, NULL, 'Instantaneous', false, false, 'Choose an object that you can see within range. The object can be a door, a box, a chest, a set of manacles, a padlock, or another object that contains a mundane or magical means that prevents access.

A target that is held shut by a mundane lock or that is stuck or barred becomes unlocked, unstuck, or unbarred. If the object has multiple locks, only one of them is unlocked.

If you choose a target that is held shut with arcane lock, that spell is suppressed for 10 minutes, during which time the target can be opened and shut normally.

When you cast the spell, a loud knock, audible from as far away as 300 feet, emanates from the target object.', NULL, NULL, NULL),
    ('legend-lore', 'Legend Lore', 5, 'Divination', '10 minutes', 'Self', true, true, true, 'Incense worth at least 250 gp, which the spell consumes, and four ivory strips worth at least 50 gp each.', 'Instantaneous', false, false, 'Name or describe a person, place, or object. The spell brings to your mind a brief summary of the significant lore about the thing you named. The lore might consist of current tales, forgotten stories, or even secret lore that has never been widely known. If the thing you named isn''t of legendary importance, you gain no information. The more information you already have about the thing, the more precise and detailed the information you receive is.

The information you learn is accurate but might be couched in figurative language. For example, if you have a mysterious magic axe on hand the spell might yield this information: "Woe to the evildoer whose hand touches the axe, for even the haft slices the hand of the evil ones. Only a true Child of Stone, lover and beloved of Moradin, may awaken the true powers of the axe, and only with the sacred word *Rudnogg* on the lips."', NULL, NULL, NULL),
    ('lesser-restoration', 'Lesser Restoration', 2, 'Abjuration', '1 action', 'Touch', true, true, false, NULL, 'Instantaneous', false, false, 'You touch a creature and can end either one disease or one condition afflicting it. The condition can be blinded, deafened, paralyzed, or poisoned.', NULL, NULL, NULL),
    ('levitate', 'Levitate', 2, 'Transmutation', '1 action', '60 feet', true, true, true, 'Either a small leather loop or a piece of golden wire bent into a cup shape with a long shank on one end.', 'Up to 10 minutes', false, true, 'One creature or object of your choice that you can see within range rises vertically, up to 20 feet, and remains suspended there for the duration. The spell can levitate a target that weighs up to 500 pounds. An unwilling creature that succeeds on a constitution saving throw is unaffected.

The target can move only by pushing or pulling against a fixed object or surface within reach (such as a wall or a ceiling), which allows it to move as if it were climbing. You can change the target''s altitude by up to 20 feet in either direction on your turn. If you are the target, you can move up or down as part of your move. Otherwise, you can use your action to move the target, which must remain within the spell''s range.

When the spell ends, the target floats gently to the ground if it is still aloft.', NULL, NULL, NULL),
    ('light', 'Light', 0, 'Evocation', '1 action', 'Touch', true, false, true, 'A firefly or phosphorescent moss.', '1 hour', false, false, 'You touch one object that is no larger than 10 feet in any dimension. Until the spell ends, the object sheds bright light in a 20-foot radius and dim light for an additional 20 feet. The light can be colored as you like. Completely covering the object with something opaque blocks the light. The spell ends if you cast it again or dismiss it as an action.

If you target an object held or worn by a hostile creature, that creature must succeed on a dexterity saving throw to avoid the spell.', NULL, NULL, 'DEX'),
    ('lightning-bolt', 'Lightning Bolt', 3, 'Evocation', '1 action', 'Self', true, true, true, 'A bit of fur and a rod of amber, crystal, or glass.', 'Instantaneous', false, false, 'A stroke of lightning forming a line 100 feet long and 5 feet wide blasts out from you in a direction you choose. Each creature in the line must make a dexterity saving throw. A creature takes 8d6 lightning damage on a failed save, or half as much damage on a successful one.

The lightning ignites flammable objects in the area that aren''t being worn or carried.', 'When you cast this spell using a spell slot of 4th level or higher, the damage increases by 1d6 for each slot level above 3rd.', NULL, 'DEX'),
    ('locate-animals-or-plants', 'Locate Animals or Plants', 2, 'Divination', '1 action', 'Self', true, true, true, 'A bit of fur from a bloodhound.', 'Instantaneous', true, false, 'Describe or name a specific kind of beast or plant. Concentrating on the voice of nature in your surroundings, you learn the direction and distance to the closest creature or plant of that kind within 5 miles, if any are present.', NULL, NULL, NULL),
    ('locate-creature', 'Locate Creature', 4, 'Divination', '1 action', 'Self', true, true, true, 'A bit of fur from a bloodhound.', 'Up to 1 hour', false, true, 'Describe or name a creature that is familiar to you. You sense the direction to the creature''s location, as long as that creature is within 1,000 feet of you. If the creature is moving, you know the direction of its movement.

The spell can locate a specific creature known to you, or the nearest creature of a specific kind (such as a human or a unicorn), so long as you have seen such a creature up close--within 30 feet--at least once. If the creature you described or named is in a different form, such as being under the effects of a polymorph spell, this spell doesn''t locate the creature.

This spell can''t locate a creature if running water at least 10 feet wide blocks a direct path between you and the creature.', NULL, NULL, NULL),
    ('locate-object', 'Locate Object', 2, 'Divination', '1 action', 'Self', true, true, true, 'A forked twig.', 'Up to 10 minutes', false, true, 'Describe or name an object that is familiar to you. You sense the direction to the object''s location, as long as that object is within 1,000 feet of you. If the object is in motion, you know the direction of its movement.

The spell can locate a specific object known to you, as long as you have seen it up close--within 30 feet--at least once. Alternatively, the spell can locate the nearest object of a particular kind, such as a certain kind of apparel, jewelry, furniture, tool, or weapon.

This spell can''t locate an object if any thickness of lead, even a thin sheet, blocks a direct path between you and the object.', NULL, NULL, NULL),
    ('longstrider', 'Longstrider', 1, 'Transmutation', '1 action', 'Touch', true, true, true, 'A pinch of dirt.', '1 hour', false, false, 'You touch a creature. The target''s speed increases by 10 feet until the spell ends.', 'When you cast this spell using a spell slot of 2nd level or higher, you can target one additional creature for each spell slot above 1st.', NULL, NULL),
    ('mage-armor', 'Mage Armor', 1, 'Abjuration', '1 action', 'Touch', true, true, true, 'A piece of cured leather.', '8 hours', false, false, 'You touch a willing creature who isn''t wearing armor, and a protective magical force surrounds it until the spell ends. The target''s base AC becomes 13 + its Dexterity modifier. The spell ends if the target dons armor or if you dismiss the spell as an action.', NULL, NULL, NULL),
    ('mage-hand', 'Mage Hand', 0, 'Conjuration', '1 action', '30 feet', true, true, false, NULL, '1 minute', false, false, 'A spectral, floating hand appears at a point you choose within range. The hand lasts for the duration or until you dismiss it as an action. The hand vanishes if it is ever more than 30 feet away from you or if you cast this spell again.

You can use your action to control the hand. You can use the hand to manipulate an object, open an unlocked door or container, stow or retrieve an item from an open container, or pour the contents out of a vial. You can move the hand up to 30 feet each time you use it.

The hand can''t attack, activate magic items, or carry more than 10 pounds.', NULL, NULL, NULL),
    ('magic-circle', 'Magic Circle', 3, 'Abjuration', '1 minute', '10 feet', true, true, true, 'Holy water or powdered silver and iron worth at least 100 gp, which the spell consumes.', '1 hour', false, false, 'You create a 10-foot radius, 20-foot-tall cylinder of magical energy centered on a point on the ground that you can see within range. Glowing runes appear whenever the cylinder intersects with the floor or other surface.

Choose one or more of the following types of creatures: celestials, elementals, fey, fiends, or undead. The circle affects a creature of the chosen type in the following ways:

- The creature can''t willingly enter the cylinder by nonmagical means. If the creature tries to use teleportation or interplanar travel to do so, it must first succeed on a charisma saving throw.

- The creature has disadvantage on attack rolls against targets within the cylinder.

- Targets within the cylinder can''t be charmed, frightened, or possessed by the creature.

When you cast this spell, you can elect to cause its magic to operate in the reverse direction, preventing a creature of the specified type from leaving the cylinder and protecting targets outside it.', 'When you cast this spell using a spell slot of 4th level or higher, the duration increases by 1 hour for each slot level above 3rd.', NULL, 'CHA'),
    ('magic-jar', 'Magic Jar', 6, 'Necromancy', '1 minute', 'Self', true, true, true, 'A gem, crystal, reliquary, or some other ornamental container worth at least 500 gp.', 'Until dispelled', false, false, 'Your body falls into a catatonic state as your soul leaves it and enters the container you used for the spell''s material component. While your soul inhabits the container, you are aware of your surroundings as if you were in the container''s space. You can''t move or use reactions. The only action you can take is to project your soul up to 100 feet out of the container, either returning to your living body (and ending the spell) or attempting to possess a humanoids body.

You can attempt to possess any humanoid within 100 feet of you that you can see (creatures warded by a protection from evil and good or magic circle spell can''t be possessed). The target must make a charisma saving throw. On a failure, your soul moves into the target''s body, and the target''s soul becomes trapped in the container. On a success, the target resists your efforts to possess it, and you can''t attempt to possess it again for 24 hours.

Once you possess a creature''s body, you control it. Your game statistics are replaced by the statistics of the creature, though you retain your alignment and your Intelligence, Wisdom, and Charisma scores. You retain the benefit of your own class features. If the target has any class levels, you can''t use any of its class features.

Meanwhile, the possessed creature''s soul can perceive from the container using its own senses, but it can''t move or take actions at all.

While possessing a body, you can use your action to return from the host body to the container if it is within 100 feet of you, returning the host creature''s soul to its body. If the host body dies while you''re in it, the creature dies, and you must make a charisma saving throw against your own spellcasting DC. On a success, you return to the container if it is within 100 feet of you. Otherwise, you die.

If the container is destroyed or the spell ends, your soul immediately returns to your body. If your body is more than 100 feet away from you or if your body is dead when you attempt to return to it, you die. If another creature''s soul is in the container when it is destroyed, the creature''s soul returns to its body if the body is alive and within 100 feet. Otherwise, that creature dies.

When the spell ends, the container is destroyed.', NULL, NULL, 'CHA'),
    ('magic-missile', 'Magic Missile', 1, 'Evocation', '1 action', '120 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You create three glowing darts of magical force. Each dart hits a creature of your choice that you can see within range. A dart deals 1d4 + 1 force damage to its target. The darts all strike simultaneously, and you can direct them to hit one creature or several.', 'When you cast this spell using a spell slot of 2nd level or higher, the spell creates one more dart for each slot level above 1st.', NULL, NULL),
    ('magic-mouth', 'Magic Mouth', 2, 'Illusion', '1 minute', '30 feet', true, true, true, 'A honeycomb and jade dust of at least 10 inches, the spell consumes.', 'Until dispelled', true, false, 'You plant a message to an object in the range of the spell. The message is verbalized when the trigger conditions are met. Choose an object that you see, and that is not worn or carried by another creature. Then say the message, which should not exceed 25 words but listening can take up to 10 minutes. Finally, establish the circumstances that trigger the spell to deliver your message.

When these conditions are satisfied, a magical mouth appears on the object and it articulates the message imitating your voice, the same tone used during implantation of the message. If the selected object has a mouth or something that approaches such as the mouth of a statue, the magic mouth come alive at this point, giving the illusion that the words come from the mouth of the object.

When you cast this spell, you may decide that the spell ends when the message is delivered or it can persist and repeat the message whenever circumstances occur.

The triggering circumstance can be as general or as detailed as you like, though it must be based on visual or audible conditions that occur within 30 feet of the object. For example, you could instruct the mouth to speak when any creature moves within 30 feet of the object or when a silver bell rings within 30 feet of it.', NULL, NULL, NULL),
    ('magic-weapon', 'Magic Weapon', 2, 'Transmutation', '1 bonus action', 'Touch', true, true, false, NULL, 'Up to 1 hour', false, true, 'You touch a nonmagical weapon. Until the spell ends, that weapon becomes a magic weapon with a +1 bonus to attack rolls and damage rolls.', 'When you cast this spell using a spell slot of 4th level or higher, the bonus increases to +2. When you use a spell slot of 6th level or higher, the bonus increases to +3.', NULL, NULL),
    ('magnificent-mansion', 'Magnificent Mansion', 7, 'Conjuration', '1 minute', '300 feet', true, true, true, 'A miniature portal carved from ivory, a small piece of polished marble, and a tiny silver spoon, each item worth at least 5 gp.', '24 hours', false, false, 'You conjure an extradimensional dwelling in range that lasts for the duration. You choose where its one entrance is located. The entrance shimmers faintly and is 5 feet wide and 10 feet tall. You and any creature you designate when you cast the spell can enter the extradimensional dwelling as long as the portal remains open. You can open or close the portal if you are within 30 feet of it. While closed, the portal is invisible.

Beyond the portal is a magnificent foyer with numerous chambers beyond. The atmosphere is clean, fresh, and warm.

You can create any floor plan you like, but the space can''t exceed 50 cubes, each cube being 10 feet on each side. The place is furnished and decorated as you choose. It contains sufficient food to serve a nine course banquet for up to 100 people. A staff of 100 near-transparent servants attends all who enter. You decide the visual appearance of these servants and their attire. They are completely obedient to your orders. Each servant can perform any task a normal human servant could perform, but they can''t attack or take any action that would directly harm another creature. Thus the servants can fetch things, clean, mend, fold clothes, light fires, serve food, pour wine, and so on. The servants can go anywhere in the mansion but can''t leave it. Furnishings and other objects created by this spell dissipate into smoke if removed from the mansion. When the spell ends, any creatures inside the extradimensional space are expelled into the open spaces nearest to the entrance.', NULL, NULL, NULL),
    ('major-image', 'Major Image', 3, 'Illusion', '1 action', '120 feet', true, true, true, 'A bit of fleece.', 'Up to 10 minutes', false, true, 'You create the image of an object, a creature, or some other visible phenomenon that is no larger than a 20-foot cube. The image appears at a spot that you can see within range and lasts for the duration. It seems completely real, including sounds, smells, and temperature appropriate to the thing depicted. You can''t create sufficient heat or cold to cause damage, a sound loud enough to deal thunder damage or deafen a creature, or a smell that might sicken a creature (like a troglodyte''s stench).

As long as you are within range of the illusion, you can use your action to cause the image to move to any other spot within range. As the image changes location, you can alter its appearance so that its movements appear natural for the image. For example, if you create an image of a creature and move it, you can alter the image so that it appears to be walking. Similarly, you can cause the illusion to make different sounds at different times, even making it carry on a conversation, for example.

Physical interaction with the image reveals it to be an illusion, because things can pass through it. A creature that uses its action to examine the image can determine that it is an illusion with a successful Intelligence (Investigation) check against your spell save DC. If a creature discerns the illusion for what it is, the creature can see through the image, and its other sensory qualities become faint to the creature.', 'When you cast this spell using a spell slot of 6th level or higher, the spell lasts until dispelled, without requiring your concentration.', NULL, NULL),
    ('mass-cure-wounds', 'Mass Cure Wounds', 5, 'Conjuration', '1 action', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'A wave of healing energy washes out from a point of your choice within range. Choose up to six creatures in a 30-foot-radius sphere centered on that point. Each target regains hit points equal to 3d8 + your spellcasting ability modifier. This spell has no effect on undead or constructs.', 'When you cast this spell using a spell slot of 6th level or higher, the healing increases by 1d8 for each slot level above 5th.', NULL, NULL),
    ('mass-heal', 'Mass Heal', 9, 'Conjuration', '1 action', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'A flood of healing energy flows from you into injured creatures around you. You restore up to 700 hit points, divided as you choose among any number of creatures that you can see within range. Creatures healed by this spell are also cured of all diseases and any effect making them blinded or deafened. This spell has no effect on undead or constructs.', NULL, NULL, NULL),
    ('mass-healing-word', 'Mass Healing Word', 3, 'Evocation', '1 bonus action', '60 feet', true, false, false, NULL, 'Instantaneous', false, false, 'As you call out words of restoration, up to six creatures of your choice that you can see within range regain hit points equal to 1d4 + your spellcasting ability modifier. This spell has no effect on undead or constructs.', 'When you cast this spell using a spell slot of 4th level or higher, the healing increases by 1d4 for each slot level above 3rd.', NULL, NULL),
    ('mass-suggestion', 'Mass Suggestion', 6, 'Enchantment', '1 action', '60 feet', true, false, true, 'A snake''s tongue and either a bit of honeycomb or a drop of sweet oil.', '24 hours', false, false, 'You suggest a course of activity (limited to a sentence or two) and magically influence up to twelve creatures of your choice that you can see within range and that can hear and understand you. Creatures that can''t be charmed are immune to this effect. The suggestion must be worded in such a manner as to make the course of action sound reasonable. Asking the creature to stab itself, throw itself onto a spear, immolate itself, or do some other obviously harmful act automatically negates the effect of the spell.

Each target must make a wisdom saving throw. On a failed save, it pursues the course of action you described to the best of its ability. The suggested course of action can continue for the entire duration. If the suggested activity can be completed in a shorter time, the spell ends when the subject finishes what it was asked to do.

You can also specify conditions that will trigger a special activity during the duration. For example, you might suggest that a group of soldiers give all their money to the first beggar they meet. If the condition isn''t met before the spell ends, the activity isn''t performed.

If you or any of your companions damage a creature affected by this spell, the spell ends for that creature.', 'When you cast this spell using a 7th-level spell slot, the duration is 10 days. When you use an 8th-level spell slot, the duration is 30 days. When you use a 9th-level spell slot, the duration is a year and a day.', NULL, 'WIS'),
    ('maze', 'Maze', 8, 'Conjuration', '1 action', '60 feet', true, true, false, NULL, 'Up to 10 minutes', false, true, 'You banish a creature that you can see within range into a labyrinthine demiplane. The target remains there for the duration or until it escapes the maze.

The target can use its action to attempt to escape. When it does so, it makes a DC 20 Intelligence check. If it succeeds, it escapes, and the spell ends (a minotaur or goristro demon automatically succeeds).

When the spell ends, the target reappears in the space it left or, if that space is occupied, in the nearest unoccupied space.', NULL, NULL, NULL),
    ('meld-into-stone', 'Meld Into Stone', 3, 'Transmutation', '1 action', 'Touch', true, true, false, NULL, '8 hours', true, false, 'You step into a stone object or surface large enough to fully contain your body, melding yourself and all the equipment you carry with the stone for the duration. Using your movement, you step into the stone at a point you can touch. Nothing of your presence remains visible or otherwise detectable by nonmagical senses.

While merged with the stone, you can''t see what occurs outside it, and any Wisdom (Perception) checks you make to hear sounds outside it are made with disadvantage. You remain aware of the passage of time and can cast spells on yourself while merged in the stone. You can use your movement to leave the stone where you entered it, which ends the spell. You otherwise can''t move.

Minor physical damage to the stone doesn''t harm you, but its partial destruction or a change in its shape (to the extent that you no longer fit within it) expels you and deals 6d6 bludgeoning damage to you. The stone''s complete destruction (or transmutation into a different substance) expels you and deals 50 bludgeoning damage to you. If expelled, you fall prone in an unoccupied space closest to where you first entered.', NULL, NULL, NULL);
INSERT INTO srd_spells (key, name, level, school, casting_time, spell_range, component_verbal, component_somatic, component_material, material, duration, ritual, concentration, description, higher_level, attack_kind, save_ability) VALUES
    ('mending', 'Mending', 0, 'Transmutation', '1 minute', 'Touch', true, true, true, 'Two lodestones.', 'Instantaneous', false, false, 'This spell repairs a single break or tear in an object you touch, such as a broken key, a torn cloak, or a leaking wineskin. As long as the break or tear is no longer than 1 foot in any dimension, you mend it, leaving no trace of the former damage.

This spell can physically repair a magic item or construct, but the spell can''t restore magic to such an object.', NULL, NULL, NULL),
    ('message', 'Message', 0, 'Transmutation', '1 action', '120 feet', true, true, true, 'A short piece of copper wire.', '1 round', false, false, 'You point your finger toward a creature within range and whisper a message. The target (and only the target) hears the message and can reply in a whisper that only you can hear.

You can cast this spell through solid objects if you are familiar with the target and know it is beyond the barrier. Magical silence, 1 foot of stone, 1 inch of common metal, a thin sheet of lead, or 3 feet of wood blocks the spell. The spell doesn''t have to follow a straight line and can travel freely around corners or through openings.', NULL, NULL, NULL),
    ('meteor-swarm', 'Meteor Swarm', 9, 'Evocation', '1 action', '1 mile', true, true, false, NULL, 'Instantaneous', false, false, 'Blazing orbs of fire plummet to the ground at four different points you can see within range. Each creature in a 40-foot-radius sphere centered on each point you choose must make a dexterity saving throw. The sphere spreads around corners. A creature takes 20d6 fire damage and 20d6 bludgeoning damage on a failed save, or half as much damage on a successful one. A creature in the area of more than one fiery burst is affected only once.

The spell damages objects in the area and ignites flammable objects that aren''t being worn or carried.', NULL, NULL, 'DEX'),
    ('mind-blank', 'Mind Blank', 8, 'Abjuration', '1 action', 'Touch', true, true, false, NULL, '24 hours', false, false, 'Until the spell ends, one willing creature you touch is immune to psychic damage, any effect that would sense its emotions or read its thoughts, divination spells, and the charmed condition. The spell even foils wish spells and spells or effects of similar power used to affect the target''s mind or to gain information about the target.', NULL, NULL, NULL),
    ('minor-illusion', 'Minor Illusion', 0, 'Illusion', '1 action', '30 feet', false, true, true, 'A bit of fleece.', '1 minute', false, false, 'You create a sound or an image of an object within range that lasts for the duration. The illusion also ends if you dismiss it as an action or cast this spell again.

If you create a sound, its volume can range from a whisper to a scream. It can be your voice, someone else''s voice, a lion''s roar, a beating of drums, or any other sound you choose. The sound continues unabated throughout the duration, or you can make discrete sounds at different times before the spell ends.

If you create an image of an object--such as a chair, muddy footprints, or a small chest--it must be no larger than a 5-foot cube. The image can''t create sound, light, smell, or any other sensory effect. Physical interaction with the image reveals it to be an illusion, because things can pass through it.

If a creature uses its action to examine the sound or image, the creature can determine that it is an illusion with a successful Intelligence (Investigation) check against your spell save DC. If a creature discerns the illusion for what it is, the illusion becomes faint to the creature.', NULL, NULL, NULL),
    ('mirage-arcane', 'Mirage Arcane', 7, 'Illusion', '10 minutes', 'Sight', true, true, false, NULL, '10 days', false, false, 'You make terrain in an area up to 1 mile square look, sound, smell, and even feel like some other sort of terrain. The terrain''s general shape remains the same, however. Open fields or a road could be made to resemble a swamp, hill, crevasse, or some other difficult or impassable terrain. A pond can be made to seem like a grassy meadow, a precipice like a gentle slope, or a rock-strewn gully like a wide and smooth road.

Similarly, you can alter the appearance of structures, or add them where none are present. The spell doesn''t disguise, conceal, or add creatures.

The illusion includes audible, visual, tactile, and olfactory elements, so it can turn clear ground into difficult terrain (or vice versa) or otherwise impede movement through the area. Any piece of the illusory terrain (such as a rock or stick) that is removed from the spell''s area disappears immediately.

Creatures with truesight can see through the illusion to the terrain''s true form; however, all other elements of the illusion remain, so while the creature is aware of the illusion''s presence, the creature can still physically interact with the illusion.', NULL, NULL, NULL),
    ('mirror-image', 'Mirror Image', 2, 'Illusion', '1 action', 'Self', true, true, false, NULL, '1 minute', false, false, 'Three illusory duplicates of yourself appear in your space. Until the spell ends, the duplicates move with you and mimic your actions, shifting position so it''s impossible to track which image is real. You can use your action to dismiss the illusory duplicates.

Each time a creature targets you with an attack during the spell''s duration, roll a d20 to determine whether the attack instead targets one of your duplicates.

If you have three duplicates, you must roll a 6 or higher to change the attack''s target to a duplicate. With two duplicates, you must roll an 8 or higher. With one duplicate, you must roll an 11 or higher.

A duplicate''s AC equals 10 + your Dexterity modifier. If an attack hits a duplicate, the duplicate is destroyed. A duplicate can be destroyed only by an attack that hits it. It ignores all other damage and effects. The spell ends when all three duplicates are destroyed.

A creature is unaffected by this spell if it can''t see, if it relies on senses other than sight, such as blindsight, or if it can perceive illusions as false, as with truesight.', NULL, NULL, NULL),
    ('mislead', 'Mislead', 5, 'Illusion', '1 action', 'Self', false, true, false, NULL, 'Up to 1 hour', false, true, 'You become invisible at the same time that an illusory double of you appears where you are standing. The double lasts for the duration, but the invisibility ends if you attack or cast a spell.

You can use your action to move your illusory double up to twice your speed and make it gesture, speak, and behave in whatever way you choose.

You can see through its eyes and hear through its ears as if you were located where it is. On each of your turns as a bonus action, you can switch from using its senses to using your own, or back again. While you are using its senses, you are blinded and deafened in regard to your own surroundings.', NULL, NULL, NULL),
    ('misty-step', 'Misty Step', 2, 'Conjuration', '1 bonus action', 'Self', true, false, false, NULL, 'Instantaneous', false, false, 'Briefly surrounded by silvery mist, you teleport up to 30 feet to an unoccupied space that you can see.', NULL, NULL, NULL),
    ('modify-memory', 'Modify Memory', 5, 'Enchantment', '1 action', '30 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'You attempt to reshape another creature''s memories. One creature that you can see must make a wisdom saving throw. If you are fighting the creature, it has advantage on the saving throw. On a failed save, the target becomes charmed by you for the duration. The charmed target is incapacitated and unaware of its surroundings, though it can still hear you. If it takes any damage or is targeted by another spell, this spell ends, and none of the target''s memories are modified.

While this charm lasts, you can affect the target''s memory of an event that it experienced within the last 24 hours and that lasted no more than 10 minutes. You can permanently eliminate all memory of the event, allow the target to recall the event with perfect clarity and exacting detail, change its memory of the details of the event, or create a memory of some other event.

You must speak to the target to describe how its memories are affected, and it must be able to understand your language for the modified memories to take root. Its mind fills in any gaps in the details of your description. If the spell ends before you have finished describing the modified memories, the creature''s memory isn''t altered. Otherwise, the modified memories take hold when the spell ends.

A modified memory doesn''t necessarily affect how a creature behaves, particularly if the memory contradicts the creature''s natural inclinations, alignment, or beliefs. An illogical modified memory, such as implanting a memory of how much the creature enjoyed dousing itself in acid, is dismissed, perhaps as a bad dream. The GM might deem a modified memory too nonsensical to affect a creature in a significant manner.

A remove curse or greater restoration spell cast on the target restores the creature''s true memory.', 'If you cast this spell using a spell slot of 6th level or higher, you can alter the target''s memories of an event that took place up to 7 days ago (6th level), 30 days ago (7th level), 1 year ago (8th level), or any time in the creature''s past (9th level).', NULL, 'WIS'),
    ('moonbeam', 'Moonbeam', 2, 'Evocation', '1 action', '120 feet', true, true, true, 'Several seeds of any moonseed plant and a piece of opalescent feldspar.', 'Up to 1 minute', false, true, 'A silvery beam of pale light shines down in a 5-foot radius, 40-foot-high cylinder centered on a point within range. Until the spell ends, dim light fills the cylinder.

When a creature enters the spell''s area for the first time on a turn or starts its turn there, it is engulfed in ghostly flames that cause searing pain, and it must make a constitution saving throw. It takes 2d10 radiant damage on a failed save, or half as much damage on a successful one.

A shapechanger makes its saving throw with disadvantage. If it fails, it also instantly reverts to its original form and can''t assume a different form until it leaves the spell''s light.

On each of your turns after you cast this spell, you can use an action to move the beam 60 feet in any direction.', 'When you cast this spell using a spell slot of 3rd level or higher, the damage increases by 1dl0 for each slot level above 2nd.', NULL, 'CON'),
    ('move-earth', 'Move Earth', 6, 'Transmutation', '1 action', '120 feet', true, true, true, 'An iron blade and a small bag containing a mixture of soils--clay, loam, and sand.', 'Up to 2 hours', false, true, 'Choose an area of terrain no larger than 40 feet on a side within range. You can reshape dirt, sand, or clay in the area in any manner you choose for the duration. You can raise or lower the area''s elevation, create or fill in a trench, erect or flatten a wall, or form a pillar. The extent of any such changes can''t exceed half the area''s largest dimension. So, if you affect a 40-foot square, you can create a pillar up to 20 feet high, raise or lower the square''s elevation by up to 20 feet, dig a trench up to 20 feet deep, and so on. It takes 10 minutes for these changes to complete.

At the end of every 10 minutes you spend concentrating on the spell, you can choose a new area of terrain to affect.

Because the terrain''s transformation occurs slowly, creatures in the area can''t usually be trapped or injured by the ground''s movement.

This spell can''t manipulate natural stone or stone construction. Rocks and structures shift to accommodate the new terrain. If the way you shape the terrain would make a structure unstable, it might collapse.

Similarly, this spell doesn''t directly affect plant growth. The moved earth carries any plants along with it.', NULL, NULL, NULL),
    ('nondetection', 'Nondetection', 3, 'Abjuration', '1 action', 'Touch', true, true, true, 'A pinch of diamond dust worth 25 gp sprinkled over the target, which the spell consumes.', '8 hours', false, false, 'For the duration, you hide a target that you touch from divination magic. The target can be a willing creature or a place or an object no larger than 10 feet in any dimension. The target can''t be targeted by any divination magic or perceived through magical scrying sensors.', NULL, NULL, NULL),
    ('pass-without-trace', 'Pass Without Trace', 2, 'Abjuration', '1 action', 'Self', true, true, true, 'Ashes from a burned leaf of mistletoe and a sprig of spruce.', 'Up to 1 hour', false, true, 'A veil of shadows and silence radiates from you, masking you and your companions from detection. For the duration, each creature you choose within 30 feet of you (including you) has a +10 bonus to Dexterity (Stealth) checks and can''t be tracked except by magical means. A creature that receives this bonus leaves behind no tracks or other traces of its passage.', NULL, NULL, NULL),
    ('passwall', 'Passwall', 5, 'Transmutation', '1 action', '30 feet', true, true, true, 'A pinch of sesame seeds.', '1 hour', false, false, 'A passage appears at a point of your choice that you can see on a wooden, plaster, or stone surface (such as a wall, a ceiling, or a floor) within range, and lasts for the duration. You choose the opening''s dimensions: up to 5 feet wide, 8 feet tall, and 20 feet deep. The passage creates no instability in a structure surrounding it.

When the opening disappears, any creatures or objects still in the passage created by the spell are safely ejected to an unoccupied space nearest to the surface on which you cast the spell.', NULL, NULL, NULL),
    ('phantasmal-killer', 'Phantasmal Killer', 4, 'Illusion', '1 action', '120 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'You tap into the nightmares of a creature you can see within range and create an illusory manifestation of its deepest fears, visible only to that creature. The target must make a wisdom saving throw. On a failed save, the target becomes frightened for the duration. At the start of each of the target''s turns before the spell ends, the target must succeed on a wisdom saving throw or take 4d10 psychic damage. On a successful save, the spell ends.', 'When you cast this spell using a spell slot of 5th level or higher, the damage increases by 1d10 for each slot level above 4th.', NULL, 'WIS'),
    ('phantom-steed', 'Phantom Steed', 3, 'Illusion', '1 minute', '30 feet', true, true, false, NULL, '1 hour', true, false, 'A Large quasi-real, horselike creature appears on the ground in an unoccupied space of your choice within range. You decide the creature''s appearance, but it is equipped with a saddle, bit, and bridle. Any of the equipment created by the spell vanishes in a puff of smoke if it is carried more than 10 feet away from the steed.

For the duration, you or a creature you choose can ride the steed. The creature uses the statistics for a riding horse, except it has a speed of 100 feet and can travel 10 miles in an hour, or 13 miles at a fast pace. When the spell ends, the steed gradually fades, giving the rider 1 minute to dismount. The spell ends if you use an action to dismiss it or if the steed takes any damage.', NULL, NULL, NULL),
    ('planar-ally', 'Planar Ally', 6, 'Conjuration', '10 minutes', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You beseech an otherworldly entity for aid. The being must be known to you: a god, a primordial, a demon prince, or some other being of cosmic power. That entity sends a celestial, an elemental, or a fiend loyal to it to aid you, making the creature appear in an unoccupied space within range. If you know a specific creature''s name, you can speak that name when you cast this spell to request that creature, though you might get a different creature anyway (GM''s choice).

When the creature appears, it is under no compulsion to behave in any particular way. You can ask the creature to perform a service in exchange for payment, but it isn''t obliged to do so. The requested task could range from simple (fly us across the chasm, or help us fight a battle) to complex (spy on our enemies, or protect us during our foray into the dungeon). You must be able to communicate with the creature to bargain for its services.

Payment can take a variety of forms. A celestial might require a sizable donation of gold or magic items to an allied temple, while a fiend might demand a living sacrifice or a gift of treasure. Some creatures might exchange their service for a quest undertaken by you.

As a rule of thumb, a task that can be measured in minutes requires a payment worth 100 gp per minute. A task measured in hours requires 1,000 gp per hour. And a task measured in days (up to 10 days) requires 10,000 gp per day. The GM can adjust these payments based on the circumstances under which you cast the spell. If the task is aligned with the creature''s ethos, the payment might be halved or even waived. Nonhazardous tasks typically require only half the suggested payment, while especially dangerous tasks might require a greater gift. Creatures rarely accept tasks that seem suicidal.

After the creature completes the task, or when the agreed-upon duration of service expires, the creature returns to its home plane after reporting back to you, if appropriate to the task and if possible. If you are unable to agree on a price for the creature''s service, the creature immediately returns to its home plane.

A creature enlisted to join your group counts as a member of it, receiving a full share of experience points awarded.', NULL, NULL, NULL),
    ('planar-binding', 'Planar Binding', 5, 'Abjuration', '1 hour', '60 feet', true, true, true, 'A jewel worth at least 1,000 gp, which the spell consumes.', '24 hours', false, false, 'With this spell, you attempt to bind a celestial, an elemental, a fey, or a fiend to your service. The creature must be within range for the entire casting of the spell. (Typically, the creature is first summoned into the center of an inverted magic circle in order to keep it trapped while this spell is cast.) At the completion of the casting, the target must make a charisma saving throw. On a failed save, it is bound to serve you for the duration. If the creature was summoned or created by another spell, that spell''s duration is extended to match the duration of this spell.

A bound creature must follow your instructions to the best of its ability. You might command the creature to accompany you on an adventure, to guard a location, or to deliver a message. The creature obeys the letter of your instructions, but if the creature is hostile to you, it strives to twist your words to achieve its own objectives. If the creature carries out your instructions completely before the spell ends, it travels to you to report this fact if you are on the same plane of existence. If you are on a different plane of existence, it returns to the place where you bound it and remains there until the spell ends.', 'When you cast this spell using a spell slot of a higher level, the duration increases to 10 days with a 6th-level slot, to 30 days with a 7th-level slot, to 180 days with an 8th-level slot, and to a year and a day with a 9th-level spell slot.', NULL, 'CHA'),
    ('plane-shift', 'Plane Shift', 7, 'Conjuration', '1 action', 'Touch', true, true, true, 'A forked, metal rod worth at least 250 gp, attuned to a particular plane of existence.', 'Instantaneous', false, false, 'You and up to eight willing creatures who link hands in a circle are transported to a different plane of existence. You can specify a target destination in general terms, such as the City of Brass on the Elemental Plane of Fire or the palace of Dispater on the second level of the Nine Hells, and you appear in or near that destination. If you are trying to reach the City of Brass, for example, you might arrive in its Street of Steel, before its Gate of Ashes, or looking at the city from across the Sea of Fire, at the GM''s discretion.

Alternatively, if you know the sigil sequence of a teleportation circle on another plane of existence, this spell can take you to that circle. If the teleportation circle is too small to hold all the creatures you transported, they appear in the closest unoccupied spaces next to the circle.

You can use this spell to banish an unwilling creature to another plane. Choose a creature within your reach and make a melee spell attack against it. On a hit, the creature must make a charisma saving throw. If the creature fails this save, it is transported to a random location on the plane of existence you specify. A creature so transported must find its own way back to your current plane of existence.', NULL, 'MELEE', 'CHA'),
    ('plant-growth', 'Plant Growth', 3, 'Transmutation', '1 action', '150 feet', true, true, false, NULL, 'Instantaneous', false, false, 'This spell channels vitality into plants within a specific area. There are two possible uses for the spell, granting either immediate or long-term benefits.

If you cast this spell using 1 action, choose a point within range. All normal plants in a 100-foot radius centered on that point become thick and overgrown. A creature moving through the area must spend 4 feet of movement for every 1 foot it moves.

You can exclude one or more areas of any size within the spell''s area from being affected.

If you cast this spell over 8 hours, you enrich the land. All plants in a half-mile radius centered on a point within range become enriched for 1 year. The plants yield twice the normal amount of food when harvested.', NULL, NULL, NULL),
    ('poison-spray', 'Poison Spray', 0, 'Conjuration', '1 action', '10 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You extend your hand toward a creature you can see within range and project a puff of noxious gas from your palm. The creature must succeed on a constitution saving throw or take 1d12 poison damage.

This spell''s damage increases by 1d12 when you reach 5th level (2d12), 11th level (3d12), and 17th level (4d12).', NULL, NULL, 'CON'),
    ('polymorph', 'Polymorph', 4, 'Transmutation', '1 action', '60 feet', true, true, true, 'A caterpillar cocoon.', 'Up to 1 hour', false, true, 'This spell transforms a creature that you can see within range into a new form. An unwilling creature must make a wisdom saving throw to avoid the effect. A shapechanger automatically succeeds on this saving throw.

The transformation lasts for the duration, or until the target drops to 0 hit points or dies. The new form can be any beast whose challenge rating is equal to or less than the target''s (or the target''s level, if it doesn''t have a challenge rating). The target''s game statistics, including mental ability scores, are replaced by the statistics of the chosen beast. It retains its alignment and personality.

The target assumes the hit points of its new form. When it reverts to its normal form, the creature returns to the number of hit points it had before it transformed. If it reverts as a result of dropping to 0 hit points, any excess damage carries over to its normal form. As long as the excess damage doesn''t reduce the creature''s normal form to 0 hit points, it isn''t knocked unconscious.

The creature is limited in the actions it can perform by the nature of its new form, and it can''t speak, cast spells, or take any other action that requires hands or speech.

The target''s gear melds into the new form. The creature can''t activate, use, wield, or otherwise benefit from any of its equipment.', NULL, NULL, 'WIS'),
    ('power-word-kill', 'Power Word Kill', 9, 'Enchantment', '1 action', '60 feet', true, false, false, NULL, 'Instantaneous', false, false, 'You utter a word of power that can compel one creature you can see within range to die instantly. If the creature you choose has 100 hit points or fewer, it dies. Otherwise, the spell has no effect.', NULL, NULL, NULL),
    ('power-word-stun', 'Power Word Stun', 8, 'Enchantment', '1 action', '60 feet', true, false, false, NULL, 'Instantaneous', false, false, 'You speak a word of power that can overwhelm the mind of one creature you can see within range, leaving it dumbfounded. If the target has 150 hit points or fewer, it is stunned. Otherwise, the spell has no effect.

The stunned target must make a constitution saving throw at the end of each of its turns. On a successful save, this stunning effect ends.', NULL, NULL, NULL),
    ('prayer-of-healing', 'Prayer of Healing', 2, 'Evocation', '10 minutes', '30 feet', true, false, false, NULL, 'Instantaneous', false, false, 'Up to six creatures of your choice that you can see within range each regain hit points equal to 2d8 + your spellcasting ability modifier. This spell has no effect on undead or constructs.', 'When you cast this spell using a spell slot of 3rd level or higher, the healing increases by 1d8 for each slot level above 2nd.', NULL, NULL),
    ('prestidigitation', 'Prestidigitation', 0, 'Transmutation', '1 action', '10 feet', true, true, false, NULL, '1 hour', false, false, 'This spell is a minor magical trick that novice spellcasters use for practice. You create one of the following magical effects within ''range'':

You create an instantaneous, harmless sensory effect, such as a shower of sparks, a puff of wind, faint musical notes, or an odd odor.

You instantaneously light or snuff out a candle, a torch, or a small campfire.

You instantaneously clean or soil an object no larger than 1 cubic foot.

You chill, warm, or flavor up to 1 cubic foot of nonliving material for 1 hour.

You make a color, a small mark, or a symbol appear on an object or a surface for 1 hour.

You create a nonmagical trinket or an illusory image that can fit in your hand and that lasts until the end of your next turn.

If you cast this spell multiple times, you can have up to three of its non-instantaneous effects active at a time, and you can dismiss such an effect as an action.', NULL, NULL, NULL),
    ('prismatic-spray', 'Prismatic Spray', 7, 'Evocation', '1 action', 'Self', true, true, false, NULL, 'Instantaneous', false, false, 'Eight multicolored rays of light flash from your hand. Each ray is a different color and has a different power and purpose. Each creature in a 60-foot cone must make a dexterity saving throw. For each target, roll a d8 to determine which color ray affects it.

***1. Red.*** The target takes 10d6 fire damage on a failed save, or half as much damage on a successful one.

***2. Orange.*** The target takes 10d6 acid damage on a failed save, or half as much damage on a successful one.

***3. Yellow.*** The target takes 10d6 lightning damage on a failed save, or half as much damage on a successful one.

***4. Green.*** The target takes 10d6 poison damage on a failed save, or half as much damage on a successful one.

***5. Blue.*** The target takes 10d6 cold damage on a failed save, or half as much damage on a successful one.

***6. Indigo.*** On a failed save, the target is restrained. It must then make a constitution saving throw at the end of each of its turns. If it successfully saves three times, the spell ends. If it fails its save three times, it permanently turns to stone and is subjected to the petrified condition. The successes and failures don''t need to be consecutive; keep track of both until the target collects three of a kind.

***7. Violet.*** On a failed save, the target is blinded. It must then make a wisdom saving throw at the start of your next turn. A successful save ends the blindness. If it fails that save, the creature is transported to another plane of existence of the GM''s choosing and is no longer blinded. (Typically, a creature that is on a plane that isn''t its home plane is banished home, while other creatures are usually cast into the Astral or Ethereal planes.)

***8. Special.*** The target is struck by two rays. Roll twice more, rerolling any 8.', NULL, NULL, 'DEX'),
    ('prismatic-wall', 'Prismatic Wall', 9, 'Abjuration', '1 action', '60 feet', true, true, false, NULL, '10 minutes', false, false, 'A shimmering, multicolored plane of light forms a vertical opaque wall--up to 90 feet long, 30 feet high, and 1 inch thick--centered on a point you can see within range. Alternatively, you can shape the wall into a sphere up to 30 feet in diameter centered on a point you choose within range. The wall remains in place for the duration. If you position the wall so that it passes through a space occupied by a creature, the spell fails, and your action and the spell slot are wasted.

The wall sheds bright light out to a range of 100 feet and dim light for an additional 100 feet. You and creatures you designate at the time you cast the spell can pass through and remain near the wall without harm. If another creature that can see the wall moves to within 20 feet of it or starts its turn there, the creature must succeed on a constitution saving throw or become blinded for 1 minute.

The wall consists of seven layers, each with a different color. When a creature attempts to reach into or pass through the wall, it does so one layer at a time through all the wall''s layers. As it passes or reaches through each layer, the creature must make a dexterity saving throw or be affected by that layer''s properties as described below.

The wall can be destroyed, also one layer at a time, in order from red to violet, by means specific to each layer. Once a layer is destroyed, it remains so for the duration of the spell. A rod of cancellation destroys a prismatic wall, but an antimagic field has no effect on it.

***1. Red.*** The creature takes 10d6 fire damage on a failed save, or half as much damage on a successful one. While this layer is in place, nonmagical ranged attacks can''t pass through the wall. The layer can be destroyed by dealing at least 25 cold damage to it.

***2. Orange.*** The creature takes 10d6 acid damage on a failed save, or half as much damage on a successful one. While this layer is in place, magical ranged attacks can''t pass through the wall. The layer is destroyed by a strong wind.

***3. Yellow.*** The creature takes 10d6 lightning damage on a failed save, or half as much damage on a successful one. This layer can be destroyed by dealing at least 60 force damage to it.

***4. Green.*** The creature takes 10d6 poison damage on a failed save, or half as much damage on a successful one. A passwall spell, or another spell of equal or greater level that can open a portal on a solid surface, destroys this layer.

***5. Blue.*** The creature takes 10d6 cold damage on a failed save, or half as much damage on a successful one. This layer can be destroyed by dealing at least 25 fire damage to it.

***6. Indigo.*** On a failed save, the creature is restrained. It must then make a constitution saving throw at the end of each of its turns. If it successfully saves three times, the spell ends. If it fails its save three times, it permanently turns to stone and is subjected to the petrified condition. The successes and failures don''t need to be consecutive; keep track of both until the creature collects three of a kind.

While this layer is in place, spells can''t be cast through the wall. The layer is destroyed by bright light shed by a daylight spell or a similar spell of equal or higher level.

***7. Violet.*** On a failed save, the creature is blinded. It must then make a wisdom saving throw at the start of your next turn. A successful save ends the blindness. If it fails that save, the creature is transported to another plane of the GM''s choosing and is no longer blinded. (Typically, a creature that is on a plane that isn''t its home plane is banished home, while other creatures are usually cast into the Astral or Ethereal planes.) This layer is destroyed by a dispel magic spell or a similar spell of equal or higher level that can end spells and magical effects.', NULL, NULL, NULL),
    ('private-sanctum', 'Private Sanctum', 4, 'Abjuration', '10 minutes', '120 feet', true, true, true, 'A thin sheet of lead, a piece of opaque glass, a wad of cotton or cloth, and powdered chrysolite.', '24 hours', false, false, 'You make an area within range magically secure. The area is a cube that can be as small as 5 feet to as large as 100 feet on each side. The spell lasts for the duration or until you use an action to dismiss it.

When you cast the spell, you decide what sort of security the spell provides, choosing any or all of the following properties:

- Sound can''t pass through the barrier at the edge of the warded area.

- The barrier of the warded area appears dark and foggy, preventing vision (including darkvision) through it.

- Sensors created by divination spells can''t appear inside the protected area or pass through the barrier at its perimeter.

- Creatures in the area can''t be targeted by divination spells.

- Nothing can teleport into or out of the warded area.

- Planar travel is blocked within the warded area.

Casting this spell on the same spot every day for a year makes this effect permanent.', 'When you cast this spell using a spell slot of 5th level or higher, you can increase the size of the cube by 100 feet for each slot level beyond 4th. Thus you could protect a cube that can be up to 200 feet on one side by using a spell slot of 5th level.', NULL, NULL),
    ('produce-flame', 'Produce Flame', 0, 'Conjuration', '1 action', 'Self', true, true, false, NULL, '10 minutes', false, false, 'A flickering flame appears in your hand. The flame remains there for the duration and harms neither you nor your equipment. The flame sheds bright light in a 10-foot radius and dim light for an additional 10 feet. The spell ends if you dismiss it as an action or if you cast it again.

You can also attack with the flame, although doing so ends the spell. When you cast this spell, or as an action on a later turn, you can hurl the flame at a creature within 30 feet of you. Make a ranged spell attack. On a hit, the target takes 1d8 fire damage.

This spell''s damage increases by 1d8 when you reach 5th level (2d8), 11th level (3d8), and 17th level (4d8).', NULL, 'RANGED', NULL),
    ('programmed-illusion', 'Programmed Illusion', 6, 'Illusion', '1 action', '120 feet', true, true, true, 'A bit of fleece and jade dust worth at least 25 gp.', 'Until dispelled', false, false, 'You create an illusion of an object, a creature, or some other visible phenomenon within range that activates when a specific condition occurs. The illusion is imperceptible until then. It must be no larger than a 30-foot cube, and you decide when you cast the spell how the illusion behaves and what sounds it makes. This scripted performance can last up to 5 minutes.

When the condition you specify occurs, the illusion springs into existence and performs in the manner you described. Once the illusion finishes performing, it disappears and remains dormant for 10 minutes. After this time, the illusion can be activated again.

The triggering condition can be as general or as detailed as you like, though it must be based on visual or audible conditions that occur within 30 feet of the area. For example, you could create an illusion of yourself to appear and warn off others who attempt to open a trapped door, or you could set the illusion to trigger only when a creature says the correct word or phrase.

Physical interaction with the image reveals it to be an illusion, because things can pass through it. A creature that uses its action to examine the image can determine that it is an illusion with a successful Intelligence (Investigation) check against your spell save DC. If a creature discerns the illusion for what it is, the creature can see through the image, and any noise it makes sounds hollow to the creature.', NULL, NULL, NULL),
    ('project-image', 'Project Image', 7, 'Illusion', '1 action', '500 miles', true, true, true, 'A small replica of you made from materials worth at least 5 gp.', 'Up to 24 hours', false, true, 'You create an illusory copy of yourself that lasts for the duration. The copy can appear at any location within range that you have seen before, regardless of intervening obstacles. The illusion looks and sounds like you but is intangible. If the illusion takes any damage, it disappears, and the spell ends.

You can use your action to move this illusion up to twice your speed, and make it gesture, speak, and behave in whatever way you choose. It mimics your mannerisms perfectly.

You can see through its eyes and hear through its ears as if you were in its space. On your turn as a bonus action, you can switch from using its senses to using your own, or back again. While you are using its senses, you are blinded and deafened in regard to your own surroundings.

Physical interaction with the image reveals it to be an illusion, because things can pass through it. A creature that uses its action to examine the image can determine that it is an illusion with a successful Intelligence (Investigation) check against your spell save DC. If a creature discerns the illusion for what it is, the creature can see through the image, and any noise it makes sounds hollow to the creature.', NULL, NULL, NULL),
    ('protection-from-energy', 'Protection From Energy', 3, 'Abjuration', '1 action', 'Touch', true, true, false, NULL, 'Up to 1 hour', false, true, 'For the duration, the willing creature you touch has resistance to one damage type of your choice: acid, cold, fire, lightning, or thunder.', NULL, NULL, NULL),
    ('protection-from-evil-and-good', 'Protection from Evil and Good', 1, 'Abjuration', '1 action', 'Touch', true, true, true, 'Holy water or powdered silver and iron, which the spell consumes.', 'Up to 10 minutes', false, true, 'Until the spell ends, one willing creature you touch is protected against certain types of creatures: aberrations, celestials, elementals, fey, fiends, and undead.

The protection grants several benefits. Creatures of those types have disadvantage on attack rolls against the target. The target also can''t be charmed, frightened, or possessed by them. If the target is already charmed, frightened, or possessed by such a creature, the target has advantage on any new saving throw against the relevant effect.', NULL, NULL, NULL),
    ('protection-from-poison', 'Protection from Poison', 2, 'Abjuration', '1 action', 'Touch', true, true, false, NULL, '1 hour', false, false, 'You touch a creature. If it is poisoned, you neutralize the poison. If more than one poison afflicts the target, you neutralize one poison that you know is present, or you neutralize one at random.

For the duration, the target has advantage on saving throws against being poisoned, and it has resistance to poison damage.', NULL, NULL, NULL),
    ('purify-food-and-drink', 'Purify Food and Drink', 1, 'Transmutation', '1 action', '10 feet', true, true, false, NULL, 'Instantaneous', true, false, 'All nonmagical food and drink within a 5-foot radius sphere centered on a point of your choice within range is purified and rendered free of poison and disease.', NULL, NULL, NULL),
    ('raise-dead', 'Raise Dead', 5, 'Necromancy', '1 hour', 'Touch', true, true, true, 'A diamond worth at least 500gp, which the spell consumes.', 'Instantaneous', false, false, 'You return a dead creature you touch to life, provided that it has been dead no longer than 10 days. If the creature''s soul is both willing and at liberty to rejoin the body, the creature returns to life with 1 hit point.

This spell also neutralizes any poisons and cures nonmagical diseases that affected the creature at the time it died. This spell doesn''t, however, remove magical diseases, curses, or similar effects; if these aren''t first removed prior to casting the spell, they take effect when the creature returns to life. The spell can''t return an undead creature to life.

This spell closes all mortal wounds, but it doesn''t restore missing body parts. If the creature is lacking body parts or organs integral for its survival--its head, for instance--the spell automatically fails.

Coming back from the dead is an ordeal. The target takes a -4 penalty to all attack rolls, saving throws, and ability checks. Every time the target finishes a long rest, the penalty is reduced by 1 until it disappears.', NULL, NULL, NULL),
    ('ray-of-enfeeblement', 'Ray of Enfeeblement', 2, 'Necromancy', '1 action', '60 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'A black beam of enervating energy springs from your finger toward a creature within range. Make a ranged spell attack against the target. On a hit, the target deals only half damage with weapon attacks that use Strength until the spell ends.

At the end of each of the target''s turns, it can make a constitution saving throw against the spell. On a success, the spell ends.', NULL, 'RANGED', 'CON'),
    ('ray-of-frost', 'Ray of Frost', 0, 'Evocation', '1 action', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'A frigid beam of blue-white light streaks toward a creature within range. Make a ranged spell attack against the target. On a hit, it takes 1d8 cold damage, and its speed is reduced by 10 feet until the start of your next turn.

The spell''s damage increases by 1d8 when you reach 5th level (2d8), 11th level (3d8), and 17th level (4d8).', NULL, 'RANGED', NULL),
    ('regenerate', 'Regenerate', 7, 'Transmutation', '1 minute', 'Touch', true, true, true, 'A prayer wheel and holy water.', '1 hour', false, false, 'You touch a creature and stimulate its natural healing ability. The target regains 4d8 + 15 hit points. For the duration of the spell, the target regains 1 hit point at the start of each of its turns (10 hit points each minute).

The target''s severed body members (fingers, legs, tails, and so on), if any, are restored after 2 minutes. If you have the severed part and hold it to the stump, the spell instantaneously causes the limb to knit to the stump.', NULL, NULL, NULL),
    ('reincarnate', 'Reincarnate', 5, 'Transmutation', '1 hour', 'Touch', true, true, true, 'Rare oils and unguents worth at least 1,000 gp, which the spell consumes.', 'Instantaneous', false, false, 'You touch a dead humanoid or a piece of a dead humanoid. Provided that the creature has been dead no longer than 10 days, the spell forms a new adult body for it and then calls the soul to enter that body. If the target''s soul isn''t free or willing to do so, the spell fails.

The magic fashions a new body for the creature to inhabit, which likely causes the creature''s race to change. The GM rolls a d 100 and consults the following table to determine what form the creature takes when restored to life, or the GM chooses a form.

| d100 | Race |

|---|---|

| 01-04 | Dragonborn |

| 05-13 | Dwarf, hill |

| 14-21 | Dwarf, mountain |

| 22-25 | Elf, dark |

| 26-34 | Elf, high |

| 35-42 | Elf, wood |

| 43-46 | Gnome, forest |

| 47-52 | Gnome, rock |

| 53-56 | Half-elf |

| 57-60 | Half-orc |

| 61-68 | Halfling, lightfoot |

| 69-76 | Halfling, stout |

| 77-96 | Human |

| 97-00 | Tiefling |

The reincarnated creature recalls its former life and experiences. It retains the capabilities it had in its original form, except it exchanges its original race for the new one and changes its racial traits accordingly.', NULL, NULL, NULL),
    ('remove-curse', 'Remove Curse', 3, 'Abjuration', '1 action', 'Touch', true, true, false, NULL, 'Instantaneous', false, false, 'At your touch, all curses affecting one creature or object end. If the object is a cursed magic item, its curse remains, but the spell breaks its owner''s attunement to the object so it can be removed or discarded.', NULL, NULL, NULL),
    ('resilient-sphere', 'Resilient Sphere', 4, 'Evocation', '1 action', '30 feet', true, true, true, 'A hemispherical piece of clear crystal and a matching hemispherical piece of gum arabic.', 'Up to 1 minute', false, true, 'A sphere of shimmering force encloses a creature or object of Large size or smaller within range. An unwilling creature must make a dexterity saving throw. On a failed save, the creature is enclosed for the duration.

Nothing--not physical objects, energy, or other spell effects--can pass through the barrier, in or out, though a creature in the sphere can breathe there. The sphere is immune to all damage, and a creature or object inside can''t be damaged by attacks or effects originating from outside, nor can a creature inside the sphere damage anything outside it.

The sphere is weightless and just large enough to contain the creature or object inside. An enclosed creature can use its action to push against the sphere''s walls and thus roll the sphere at up to half the creature''s speed. Similarly, the globe can be picked up and moved by other creatures.

A disintegrate spell targeting the globe destroys it without harming anything inside it.', NULL, NULL, 'DEX'),
    ('resistance', 'Resistance', 0, 'Abjuration', '1 action', 'Touch', true, true, true, 'A miniature cloak.', 'Up to 1 minute', false, true, 'You touch one willing creature. Once before the spell ends, the target can roll a d4 and add the number rolled to one saving throw of its choice. It can roll the die before or after making the saving throw. The spell then ends.', NULL, NULL, NULL),
    ('resurrection', 'Resurrection', 7, 'Necromancy', '1 hour', 'Touch', true, true, true, 'A diamond worth at least 1,000gp, which the spell consumes.', 'Instantaneous', false, false, 'You touch a dead creature that has been dead for no more than a century, that didn''t die of old age, and that isn''t undead. If its soul is free and willing, the target returns to life with all its hit points.

This spell neutralizes any poisons and cures normal diseases afflicting the creature when it died. It doesn''t, however, remove magical diseases, curses, and the like; if such effects aren''t removed prior to casting the spell, they afflict the target on its return to life.

This spell closes all mortal wounds and restores any missing body parts.

Coming back from the dead is an ordeal. The target takes a -4 penalty to all attack rolls, saving throws, and ability checks. Every time the target finishes a long rest, the penalty is reduced by 1 until it disappears.

Casting this spell to restore life to a creature that has been dead for one year or longer taxes you greatly. Until you finish a long rest, you can''t cast spells again, and you have disadvantage on all attack rolls, ability checks, and saving throws.', NULL, NULL, NULL),
    ('reverse-gravity', 'Reverse Gravity', 7, 'Transmutation', '1 action', '100 feet', true, true, true, 'A lodestone and iron filings.', 'Up to 1 minute', false, true, 'This spell reverses gravity in a 50-foot-radius, 100-foot high cylinder centered on a point within range. All creatures and objects that aren''t somehow anchored to the ground in the area fall upward and reach the top of the area when you cast this spell. A creature can make a dexterity saving throw to grab onto a fixed object it can reach, thus avoiding the fall.

If some solid object (such as a ceiling) is encountered in this fall, falling objects and creatures strike it just as they would during a normal downward fall. If an object or creature reaches the top of the area without striking anything, it remains there, oscillating slightly, for the duration.

At the end of the duration, affected objects and creatures fall back down.', NULL, NULL, 'DEX'),
    ('revivify', 'Revivify', 3, 'Conjuration', '1 action', 'Touch', true, true, true, 'Diamonds worth 300gp, which the spell consumes.', 'Instantaneous', false, false, 'You touch a creature that has died within the last minute. That creature returns to life with 1 hit point. This spell can''t return to life a creature that has died of old age, nor can it restore any missing body parts.', NULL, NULL, NULL),
    ('rope-trick', 'Rope Trick', 2, 'Transmutation', '1 action', 'Touch', true, true, true, 'Powdered corn extract and a twisted loop of parchment.', '1 hour', false, false, 'You touch a length of rope that is up to 60 feet long. One end of the rope then rises into the air until the whole rope hangs perpendicular to the ground. At the upper end of the rope, an invisible entrance opens to an extradimensional space that lasts until the spell ends.

The extradimensional space can be reached by climbing to the top of the rope. The space can hold as many as eight Medium or smaller creatures. The rope can be pulled into the space, making the rope disappear from view outside the space.

Attacks and spells can''t cross through the entrance into or out of the extradimensional space, but those inside can see out of it as if through a 3-foot-by-5-foot window centered on the rope.

Anything inside the extradimensional space drops out when the spell ends.', NULL, NULL, NULL),
    ('sacred-flame', 'Sacred Flame', 0, 'Evocation', '1 action', '60 feet', true, true, false, NULL, 'Instantaneous', false, false, 'Flame-like radiance descends on a creature that you can see within range. The target must succeed on a dexterity saving throw or take 1d8 radiant damage. The target gains no benefit from cover for this saving throw.

The spell''s damage increases by 1d8 when you reach 5th level (2d8), 11th level (3d8), and 17th level (4d8).', NULL, NULL, 'DEX'),
    ('sanctuary', 'Sanctuary', 1, 'Abjuration', '1 bonus action', '30 feet', true, true, true, 'A small silver mirror.', '1 minute', false, false, 'You ward a creature within range against attack. Until the spell ends, any creature who targets the warded creature with an attack or a harmful spell must first make a wisdom saving throw. On a failed save, the creature must choose a new target or lose the attack or spell. This spell doesn''t protect the warded creature from area effects, such as the explosion of a fireball.

If the warded creature makes an attack or casts a spell that affects an enemy creature, this spell ends.', NULL, NULL, NULL),
    ('scorching-ray', 'Scorching Ray', 2, 'Evocation', '1 action', '120 feet', true, true, false, NULL, 'Instantaneous', false, false, 'You create three rays of fire and hurl them at targets within range. You can hurl them at one target or several.

Make a ranged spell attack for each ray. On a hit, the target takes 2d6 fire damage.', 'When you cast this spell using a spell slot of 3rd level or higher, you create one additional ray for each slot level above 2nd.', NULL, NULL),
    ('scrying', 'Scrying', 5, 'Divination', '10 minutes', 'Self', true, true, true, 'A focus worth at least 1,000 gp, such as a crystal ball, a silver mirror, or a font filled with holy water.', 'Up to 10 minutes', false, true, 'You can see and hear a particular creature you choose that is on the same plane of existence as you. The target must make a wisdom saving throw, which is modified by how well you know the target and the sort of physical connection you have to it. If a target knows you''re casting this spell, it can fail the saving throw voluntarily if it wants to be observed.

| Knowledge | Save Modifier |

|---|---|

| Secondhand (you have heard of the target) | +5 |

| Firsthand (you have met the target) | +0 |

| Familiar (you know the target well) | -5 |



| Connection | Save Modifier |

|---|---|

| Likeness or picture | -2 |

| Possession or garment | -4 |

| Body part, lock of hair, bit of nail, or the like | -10 |

On a successful save, the target isn''t affected, and you can''t use this spell against it again for 24 hours.

On a failed save, the spell creates an invisible sensor within 10 feet of the target. You can see and hear through the sensor as if you were there. The sensor moves with the target, remaining within 10 feet of it for the duration. A creature that can see invisible objects sees the sensor as a luminous orb about the size of your fist.

Instead of targeting a creature, you can choose a location you have seen before as the target of this spell. When you do, the sensor appears at that location and doesn''t move.', NULL, NULL, 'WIS'),
    ('secret-chest', 'Secret Chest', 4, 'Conjuration', '1 action', 'Touch', true, true, true, 'An exquisite chest, 3 feet by 2 feet by 2 feet, constructed from rare materials worth at least 5,000 gp, and a Tiny replica made from the same materials worth at least 50 gp.', 'Instantaneous', false, false, 'You hide a chest, and all its contents, on the Ethereal Plane. You must touch the chest and the miniature replica that serves as a material component for the spell. The chest can contain up to 12 cubic feet of nonliving material (3 feet by 2 feet by 2 feet).

While the chest remains on the Ethereal Plane, you can use an action and touch the replica to recall the chest. It appears in an unoccupied space on the ground within 5 feet of you. You can send the chest back to the Ethereal Plane by using an action and touching both the chest and the replica.

After 60 days, there is a cumulative 5 percent chance per day that the spell''s effect ends. This effect ends if you cast this spell again, if the smaller replica chest is destroyed, or if you choose to end the spell as an action. If the spell ends and the larger chest is on the Ethereal Plane, it is irretrievably lost.', NULL, NULL, NULL),
    ('see-invisibility', 'See Invisibility', 2, 'Divination', '1 action', 'Self', true, true, true, 'A dash of talc and a small amount of silver powder.', '1 hour', false, false, 'For the duration of the spell, you see invisible creatures and objects as if they were visible, and you can see through Ethereal. The ethereal objects and creatures appear ghostly translucent.', NULL, NULL, NULL),
    ('seeming', 'Seeming', 5, 'Illusion', '1 action', '30 feet', true, true, false, NULL, '8 hours', false, false, 'This spell allows you to change the appearance of any number of creatures that you can see within range. You give each target you choose a new, illusory appearance. An unwilling target can make a charisma saving throw, and if it succeeds, it is unaffected by this spell.

The spell disguises physical appearance as well as clothing, armor, weapons, and equipment. You can make each creature seem 1 foot shorter or taller and appear thin, fat, or in between. You can''t change a target''s body type, so you must choose a form that has the same basic arrangement of limbs. Otherwise, the extent of the illusion is up to you. The spell lasts for the duration, unless you use your action to dismiss it sooner.

The changes wrought by this spell fail to hold up to physical inspection. For example, if you use this spell to add a hat to a creature''s outfit, objects pass through the hat, and anyone who touches it would feel nothing or would feel the creature''s head and hair. If you use this spell to appear thinner than you are, the hand of someone who reaches out to touch you would bump into you while it was seemingly still in midair.

A creature can use its action to inspect a target and make an Intelligence (Investigation) check against your spell save DC. If it succeeds, it becomes aware that the target is disguised.', NULL, NULL, NULL),
    ('sending', 'Sending', 3, 'Evocation', '1 action', 'Unlimited', true, true, true, 'A short piece of fine copper wire.', '1 round', false, false, 'You send a short message of twenty-five words or less to a creature with which you are familiar. The creature hears the message in its mind, recognizes you as the sender if it knows you, and can answer in a like manner immediately. The spell enables creatures with Intelligence scores of at least 1 to understand the meaning of your message.

You can send the message across any distance and even to other planes of existence, but if the target is on a different plane than you, there is a 5 percent chance that the message doesn''t arrive.', NULL, NULL, NULL),
    ('sequester', 'Sequester', 7, 'Transmutation', '1 action', 'Touch', true, true, true, 'A powder composed of diamond, emerald, ruby, and sapphire dust worth at least 5,000 gp, which the spell consumes.', 'Until dispelled', false, false, 'By means of this spell, a willing creature or an object can be hidden away, safe from detection for the duration. When you cast the spell and touch the target, it becomes invisible and can''t be targeted by divination spells or perceived through scrying sensors created by divination spells.

If the target is a creature, it falls into a state of suspended animation. Time ceases to flow for it, and it doesn''t grow older.

You can set a condition for the spell to end early. The condition can be anything you choose, but it must occur or be visible within 1 mile of the target. Examples include "after 1,000 years" or "when the tarrasque awakens." This spell also ends if the target takes any damage.', NULL, NULL, NULL),
    ('shapechange', 'Shapechange', 9, 'Transmutation', '1 action', 'Self', true, true, true, 'A jade circlet worth at least 1,500 gp, which you must place on your head before you cast the spell.', 'Up to 1 hour', false, true, 'You assume the form of a different creature for the duration. The new form can be of any creature with a challenge rating equal to your level or lower. The creature can''t be a construct or an undead, and you must have seen the sort of creature at least once. You transform into an average example of that creature, one without any class levels or the Spellcasting trait.

Your game statistics are replaced by the statistics of the chosen creature, though you retain your alignment and Intelligence, Wisdom, and Charisma scores. You also retain all of your skill and saving throw proficiencies, in addition to gaining those of the creature. If the creature has the same proficiency as you and the bonus listed in its statistics is higher than yours, use the creature''s bonus in place of yours. You can''t use any legendary actions or lair actions of the new form.

You assume the hit points and Hit Dice of the new form. When you revert to your normal form, you return to the number of hit points you had before you transformed. If you revert as a result of dropping to 0 hit points, any excess damage carries over to your normal form. As long as the excess damage doesn''t reduce your normal form to 0 hit points, you aren''t knocked unconscious.

You retain the benefit of any features from your class, race, or other source and can use them, provided that your new form is physically capable of doing so. You can''t use any special senses you have (for example, darkvision) unless your new form also has that sense. You can only speak if the creature can normally speak.

When you transform, you choose whether your equipment falls to the ground, merges into the new form, or is worn by it. Worn equipment functions as normal. The GM determines whether it is practical for the new form to wear a piece of equipment, based on the creature''s shape and size. Your equipment doesn''t change shape or size to match the new form, and any equipment that the new form can''t wear must either fall to the ground or merge into your new form. Equipment that merges has no effect in that state.

During this spell''s duration, you can use your action to assume a different form following the same restrictions and rules for the original form, with one exception: if your new form has more hit points than your current one, your hit points remain at their current value.', NULL, NULL, NULL),
    ('shatter', 'Shatter', 2, 'Evocation', '1 action', '60 feet', true, true, true, 'A burst of mica.', 'Instantaneous', false, false, 'A sudden loud ringing noise, painfully intense, erupts from a point of your choice within range. Each creature in a 10-foot-radius sphere centered on that point must make a Constitution saving throw. A creature takes 3d8 thunder damage on a failed save, or half as much damage on a successful one. A creature made of inorganic material such as stone, crystal, or metal has disadvantage on this saving throw.

A non-magical item that is not worn or carried also suffers damage if it is in the area of the spell.', 'When you cast this spell using a 3 or higher level spell slot, the damage of the spell increases by 1d8 for each level of higher spell slot 2.', NULL, 'CON'),
    ('shield', 'Shield', 1, 'Abjuration', '1 reaction', 'Self', true, true, false, NULL, '1 round', false, false, 'An invisible barrier of magical force appears and protects you. Until the start of your next turn, you have a +5 bonus to AC, including against the triggering attack, and you take no damage from magic missile.', NULL, NULL, NULL),
    ('shield-of-faith', 'Shield of Faith', 1, 'Abjuration', '1 bonus action', '60 feet', true, true, true, 'A small parchment with a bit of holy text written on it.', 'Up to 10 minutes', false, true, 'A shimmering field appears and surrounds a creature of your choice within range, granting it a +2 bonus to AC for the duration.', NULL, NULL, NULL),
    ('shillelagh', 'Shillelagh', 0, 'Transmutation', '1 bonus action', 'Touch', true, true, true, 'Mistletoe, a shamrock leaf, and a club or quarterstaff.', '1 minute', false, false, 'The wood of a club or a quarterstaff you are holding is imbued with nature''s power. For the duration, you can use your spellcasting ability instead of Strength for the attack and damage rolls of melee attacks using that weapon, and the weapon''s damage die becomes a d8. The weapon also becomes magical, if it isn''t already. The spell ends if you cast it again or if you let go of the weapon.', NULL, NULL, NULL),
    ('shocking-grasp', 'Shocking Grasp', 0, 'Evocation', '1 action', 'Touch', true, true, false, NULL, 'Instantaneous', false, false, 'Lightning springs from your hand to deliver a shock to a creature you try to touch. Make a melee spell attack against the target. You have advantage on the attack roll if the target is wearing armor made of metal. On a hit, the target takes 1d8 lightning damage, and it can''t take reactions until the start of its next turn.

The spell''s damage increases by 1d8 when you reach 5th level (2d8), 11th level (3d8), and 17th level (4d8).', NULL, 'MELEE', NULL),
    ('silence', 'Silence', 2, 'Illusion', '1 action', '120 feet', true, true, false, NULL, 'Up to 10 minutes', true, true, 'For the duration, no sound can be created within or pass through a 20-foot-radius sphere centered on a point you choose within range. Any creature or object entirely inside the sphere is immune to thunder damage, and creatures are deafened while entirely inside it.

Casting a spell that includes a verbal component is impossible there.', NULL, NULL, NULL),
    ('silent-image', 'Silent Image', 1, 'Illusion', '1 action', '60 feet', true, true, true, 'A bit of fleece.', 'Up to 10 minutes', false, true, 'You create the image of an object, a creature, or some other visible phenomenon that is no larger than a 15-foot cube. The image appears at a spot within range and lasts for the duration. The image is purely visual; it isn''t accompanied by sound, smell, or other sensory effects.

You can use your action to cause the image to move to any spot within range. As the image changes location, you can alter its appearance so that its movements appear natural for the image. For example, if you create an image of a creature and move it, you can alter the image so that it appears to be walking.

Physical interaction with the image reveals it to be an illusion, because things can pass through it. A creature that uses its action to examine the image can determine that it is an illusion with a successful Intelligence (Investigation) check against your spell save DC. If a creature discerns the illusion for what it is, the creature can see through the image.', NULL, NULL, NULL),
    ('simulacrum', 'Simulacrum', 7, 'Illusion', '12 hours', 'Touch', true, true, true, 'Snow or ice in quantities sufficient to made a life-size copy of the duplicated creature; some hair, fingernail clippings, or other piece of that creature''s body placed inside the snow or ice; and powdered ruby worth 1,500 gp, sprinkled over the duplicate and consumed by the spell.', 'Until dispelled', false, false, 'You shape an illusory duplicate of one beast or humanoid that is within range for the entire casting time of the spell. The duplicate is a creature, partially real and formed from ice or snow, and it can take actions and otherwise be affected as a normal creature. It appears to be the same as the original, but it has half the creature''s hit point maximum and is formed without any equipment. Otherwise, the illusion uses all the statistics of the creature it duplicates.

The simulacrum is friendly to you and creatures you designate. It obeys your spoken commands, moving and acting in accordance with your wishes and acting on your turn in combat. The simulacrum lacks the ability to learn or become more powerful, so it never increases its level or other abilities, nor can it regain expended spell slots.

If the simulacrum is damaged, you can repair it in an alchemical laboratory, using rare herbs and minerals worth 100 gp per hit point it regains. The simulacrum lasts until it drops to 0 hit points, at which point it reverts to snow and melts instantly.

If you cast this spell again, any currently active duplicates you created with this spell are instantly destroyed.', NULL, NULL, NULL),
    ('sleep', 'Sleep', 1, 'Enchantment', '1 action', '90 feet', true, true, true, 'A pinch of fine sand, rose petals, or a cricket.', '1 minute', false, false, 'This spell sends creatures into a magical slumber. Roll 5d8; the total is how many hit points of creatures this spell can affect. Creatures within 20 feet of a point you choose within range are affected in ascending order of their current hit points (ignoring unconscious creatures).

Starting with the creature that has the lowest current hit points, each creature affected by this spell falls unconscious until the spell ends, the sleeper takes damage, or someone uses an action to shake or slap the sleeper awake. Subtract each creature''s hit points from the total before moving on to the creature with the next lowest hit points. A creature''s hit points must be equal to or less than the remaining total for that creature to be affected.

Undead and creatures immune to being charmed aren''t affected by this spell.', 'When you cast this spell using a spell slot of 2nd level or higher, roll an additional 2d8 for each slot level above 1st.', NULL, NULL),
    ('sleet-storm', 'Sleet Storm', 3, 'Conjuration', '1 action', '150 feet', true, true, true, 'A pinch of dust and a few drops of water.', 'Up to 1 minute', false, true, 'Until the spell ends, freezing rain and sleet fall in a 20-foot-tall cylinder with a 40-foot radius centered on a point you choose within range. The area is heavily obscured, and exposed flames in the area are doused.

The ground in the area is covered with slick ice, making it difficult terrain. When a creature enters the spell''s area for the first time on a turn or starts its turn there, it must make a dexterity saving throw. On a failed save, it falls prone.

If a creature is concentrating in the spell''s area, the creature must make a successful constitution saving throw against your spell save DC or lose concentration.', NULL, NULL, NULL),
    ('slow', 'Slow', 3, 'Transmutation', '1 action', '120 feet', true, true, true, 'A drop of molasses.', 'Up to 1 minute', false, true, 'You alter time around up to six creatures of your choice in a 40-foot cube within range. Each target must succeed on a wisdom saving throw or be affected by this spell for the duration.

An affected target''s speed is halved, it takes a -2 penalty to AC and dexterity saving throws, and it can''t use reactions. On its turn, it can use either an action or a bonus action, not both. Regardless of the creature''s abilities or magic items, it can''t make more than one melee or ranged attack during its turn.

If the creature attempts to cast a spell with a casting time of 1 action, roll a d20. On an 11 or higher, the spell doesn''t take effect until the creature''s next turn, and the creature must use its action on that turn to complete the spell. If it can''t, the spell is wasted.

A creature affected by this spell makes another wisdom saving throw at the end of its turn. On a successful save, the effect ends for it.', NULL, NULL, 'WIS'),
    ('spare-the-dying', 'Spare the Dying', 0, 'Necromancy', '1 action', 'Touch', true, true, false, NULL, 'Instantaneous', false, false, 'You touch a living creature that has 0 hit points. The creature becomes stable. This spell has no effect on undead or constructs.', NULL, NULL, NULL),
    ('speak-with-animals', 'Speak with Animals', 1, 'Divination', '1 action', 'Self', true, true, false, NULL, '10 minutes', true, false, 'You gain the ability to comprehend and verbally communicate with beasts for the duration. The knowledge and awareness of many beasts is limited by their intelligence, but at a minimum, beasts can give you information about nearby locations and monsters, including whatever they can perceive or have perceived within the past day. You might be able to persuade a beast to perform a small favor for you, at the GM''s discretion.', NULL, NULL, NULL),
    ('speak-with-dead', 'Speak with Dead', 3, 'Necromancy', '1 action', '10 feet', true, true, true, 'Burning incense.', '10 minutes', false, false, 'You grant the semblance of life and intelligence to a corpse of your choice within range, allowing it to answer the questions you pose. The corpse must still have a mouth and can''t be undead. The spell fails if the corpse was the target of this spell within the last 10 days.

Until the spell ends, you can ask the corpse up to five questions. The corpse knows only what it knew in life, including the languages it knew. Answers are usually brief, cryptic, or repetitive, and the corpse is under no compulsion to offer a truthful answer if you are hostile to it or it recognizes you as an enemy. This spell doesn''t return the creature''s soul to its body, only its animating spirit. Thus, the corpse can''t learn new information, doesn''t comprehend anything that has happened since it died, and can''t speculate about future events.', NULL, NULL, NULL),
    ('speak-with-plants', 'Speak with Plants', 3, 'Transmutation', '1 action', 'Self', true, true, false, NULL, '10 minutes', false, false, 'You imbue plants within 30 feet of you with limited sentience and animation, giving them the ability to communicate with you and follow your simple commands. You can question plants about events in the spell''s area within the past day, gaining information about creatures that have passed, weather, and other circumstances.

You can also turn difficult terrain caused by plant growth (such as thickets and undergrowth) into ordinary terrain that lasts for the duration. Or you can turn ordinary terrain where plants are present into difficult terrain that lasts for the duration, causing vines and branches to hinder pursuers, for example.

Plants might be able to perform other tasks on your behalf, at the GM''s discretion. The spell doesn''t enable plants to uproot themselves and move about, but they can freely move branches, tendrils, and stalks.

If a plant creature is in the area, you can communicate with it as if you shared a common language, but you gain no magical ability to influence it.

This spell can cause the plants created by the entangle spell to release a restrained creature.', NULL, NULL, NULL),
    ('spider-climb', 'Spider Climb', 2, 'Transmutation', '1 action', 'Touch', true, true, true, 'A drop of bitumen and a spider.', 'Up to 1 hour', false, true, 'Until the spell ends, one willing creature you touch gains the ability to move up, down, and across vertical surfaces and upside down along ceilings, while leaving its hands free. The target also gains a climbing speed equal to its walking speed.', NULL, NULL, NULL),
    ('spike-growth', 'Spike Growth', 2, 'Transmutation', '1 action', '150 feet', true, true, true, 'Seven sharp thorns or seven small twigs, each sharpened to a point.', 'Up to 10 minutes', false, true, 'The ground in a 20-foot radius centered on a point within range twists and sprouts hard spikes and thorns. The area becomes difficult terrain for the duration. When a creature moves into or within the area, it takes 2d4 piercing damage for every 5 feet it travels.

The transformation of the ground is camouflaged to look natural. Any creature that can''t see the area at the time the spell is cast can make a Wisdom (Perception) check against your spell save DC to recognize the terrain as hazardous before entering it.', NULL, NULL, NULL),
    ('spirit-guardians', 'Spirit Guardians', 3, 'Conjuration', '1 action', 'Self', true, true, true, 'A holy symbol.', 'Up to 10 minutes', false, true, 'You call forth spirits to protect you. They flit around you to a distance of 15 feet for the duration. If you are good or neutral, their spectral form appears angelic or fey (your choice). If you are evil, they appear fiendish.

When you cast this spell, you can designate any number of creatures you can see to be unaffected by it. An affected creature''s speed is halved in the area, and when the creature enters the area for the first time on a turn or starts its turn there, it must make a wisdom saving throw. On a failed save, the creature takes 3d8 radiant damage (if you are good or neutral) or 3d8 necrotic damage (if you are evil). On a successful save, the creature takes half as much damage.', 'When you cast this spell using a spell slot of 4th level or higher, the damage increases by 1d8 for each slot level above 3rd.', NULL, NULL),
    ('spiritual-weapon', 'Spiritual Weapon', 2, 'Evocation', '1 bonus action', '60 feet', true, true, false, NULL, '1 minute', false, false, 'You create a floating, spectral weapon within range that lasts for the duration or until you cast this spell again. When you cast the spell, you can make a melee spell attack against a creature within 5 feet of the weapon. On a hit, the target takes force damage equal to 1d8 + your spellcasting ability modifier.

As a bonus action on your turn, you can move the weapon up to 20 feet and repeat the attack against a creature within 5 feet of it.

The weapon can take whatever form you choose. Clerics of deities who are associated with a particular weapon (as St. Cuthbert is known for his mace and Thor for his hammer) make this spell''s effect resemble that weapon.', 'When you cast this spell using a spell slot of 3rd level or higher, the damage increases by 1d8 for every two slot levels above the 2nd.', 'MELEE', NULL),
    ('stinking-cloud', 'Stinking Cloud', 3, 'Conjuration', '1 action', '90 feet', true, true, true, 'A rotten egg or several skunk cabbage leaves.', 'Up to 1 minute', false, true, 'You create a 20-foot-radius sphere of yellow, nauseating gas centered on a point within range. The cloud spreads around corners, and its area is heavily obscured. The cloud lingers in the air for the duration.

Each creature that is completely within the cloud at the start of its turn must make a constitution saving throw against poison. On a failed save, the creature spends its action that turn retching and reeling. Creatures that don''t need to breathe or are immune to poison automatically succeed on this saving throw.

A moderate wind (at least 10 miles per hour) disperses the cloud after 4 rounds. A strong wind (at least 20 miles per hour) disperses it after 1 round.', NULL, NULL, 'CON'),
    ('stone-shape', 'Stone Shape', 4, 'Transmutation', '1 action', 'Touch', true, true, true, 'Soft clay, to be crudely worked into the desired shape for the stone object.', 'Instantaneous', false, false, 'You touch a stone object of Medium size or smaller or a section of stone no more than 5 feet in any dimension and form it into any shape that suits your purpose. So, for example, you could shape a large rock into a weapon, idol, or coffer, or make a small passage through a wall, as long as the wall is less than 5 feet thick. You could also shape a stone door or its frame to seal the door shut. The object you create can have up to two hinges and a latch, but finer mechanical detail isn''t possible.', NULL, NULL, NULL),
    ('stoneskin', 'Stoneskin', 4, 'Abjuration', '1 action', 'Touch', true, true, true, 'Diamond dust worth 100 gp, which the spell consumes.', 'Up to 1 hour', false, true, 'This spell turns the flesh of a willing creature you touch as hard as stone. Until the spell ends, the target has resistance to nonmagical bludgeoning, piercing, and slashing damage.', NULL, NULL, NULL),
    ('storm-of-vengeance', 'Storm of Vengeance', 9, 'Conjuration', '1 action', 'Sight', true, true, false, NULL, 'Up to 1 minute', false, true, 'A churning storm cloud forms, centered on a point you can see and spreading to a radius of 360 feet. Lightning flashes in the area, thunder booms, and strong winds roar. Each creature under the cloud (no more than 5,000 feet beneath the cloud) when it appears must make a constitution saving throw. On a failed save, a creature takes 2d6 thunder damage and becomes deafened for 5 minutes.

Each round you maintain concentration on this spell, the storm produces additional effects on your turn.

***Round 2.*** Acidic rain falls from the cloud. Each creature and object under the cloud takes 1d6 acid damage.

***Round 3.*** You call six bolts of lightning from the cloud to strike six creatures or objects of your choice beneath the cloud. A given creature or object can''t be struck by more than one bolt. A struck creature must make a dexterity saving throw. The creature takes 10d6 lightning damage on a failed save, or half as much damage on a successful one.

***Round 4.*** Hailstones rain down from the cloud. Each creature under the cloud takes 2d6 bludgeoning damage.

***Round 5-10.*** Gusts and freezing rain assail the area under the cloud. The area becomes difficult terrain and is heavily obscured. Each creature there takes 1d6 cold damage. Ranged weapon attacks in the area are impossible. The wind and rain count as a severe distraction for the purposes of maintaining concentration on spells. Finally, gusts of strong wind (ranging from 20 to 50 miles per hour) automatically disperse fog, mists, and similar phenomena in the area, whether mundane or magical.', NULL, NULL, 'CON'),
    ('suggestion', 'Suggestion', 2, 'Enchantment', '1 action', '30 feet', true, false, true, 'A snake''s tongue and either a bit of honeycomb or a drop of sweet oil.', 'Up to 8 hours', false, true, 'You suggest a course of activity (limited to a sentence or two) and magically influence a creature you can see within range that can hear and understand you. Creatures that can''t be charmed are immune to this effect. The suggestion must be worded in such a manner as to make the course of action sound reasonable. Asking the creature to stab itself, throw itself onto a spear, immolate itself, or do some other obviously harmful act ends the spell.

The target must make a wisdom saving throw. On a failed save, it pursues the course of action you described to the best of its ability. The suggested course of action can continue for the entire duration. If the suggested activity can be completed in a shorter time, the spell ends when the subject finishes what it was asked to do.

You can also specify conditions that will trigger a special activity during the duration. For example, you might suggest that a knight give her warhorse to the first beggar she meets. If the condition isn''t met before the spell expires, the activity isn''t performed.

If you or any of your companions damage the target, the spell ends.', NULL, NULL, 'WIS'),
    ('sunbeam', 'Sunbeam', 6, 'Evocation', '1 action', 'Self', true, true, true, 'A magnifying glass.', 'Up to 1 minute', false, true, 'A beam of brilliant light flashes out from your hand in a 5-foot-wide, 60-foot-long line. Each creature in the line must make a constitution saving throw. On a failed save, a creature takes 6d8 radiant damage and is blinded until your next turn. On a successful save, it takes half as much damage and isn''t blinded by this spell. Undead and oozes have disadvantage on this saving throw.

You can create a new line of radiance as your action on any turn until the spell ends.

For the duration, a mote of brilliant radiance shines in your hand. It sheds bright light in a 30-foot radius and dim light for an additional 30 feet. This light is sunlight.', NULL, NULL, 'CON'),
    ('sunburst', 'Sunburst', 8, 'Evocation', '1 action', '150 feet', true, true, true, 'Fire and a piece of sunstone.', 'Instantaneous', false, false, 'Brilliant sunlight flashes in a 60-foot radius centered on a point you choose within range. Each creature in that light must make a constitution saving throw. On a failed save, a creature takes 12d6 radiant damage and is blinded for 1 minute. On a successful save, it takes half as much damage and isn''t blinded by this spell. Undead and oozes have disadvantage on this saving throw.

A creature blinded by this spell makes another constitution saving throw at the end of each of its turns. On a successful save, it is no longer blinded.

This spell dispels any darkness in its area that was created by a spell.', NULL, NULL, 'CON'),
    ('symbol', 'Symbol', 7, 'Abjuration', '1 minute', 'Touch', true, true, true, 'Mercury, phosphorus, and powdered diamond and opal with a total value of at least 1,000 gp, which the spell consumes.', 'Until dispelled', false, false, 'When you cast this spell, you inscribe a harmful glyph either on a surface (such as a section of floor, a wall, or a table) or within an object that can be closed to conceal the glyph (such as a book, a scroll, or a treasure chest). If you choose a surface, the glyph can cover an area of the surface no larger than 10 feet in diameter. If you choose an object, that object must remain in its place; if the object is moved more than 10 feet from where you cast this spell, the glyph is broken, and the spell ends without being triggered.

The glyph is nearly invisible, requiring an Intelligence (Investigation) check against your spell save DC to find it.

You decide what triggers the glyph when you cast the spell. For glyphs inscribed on a surface, the most typical triggers include touching or stepping on the glyph, removing another object covering it, approaching within a certain distance of it, or manipulating the object that holds it. For glyphs inscribed within an object, the most common triggers are opening the object, approaching within a certain distance of it, or seeing or reading the glyph.

You can further refine the trigger so the spell is activated only under certain circumstances or according to a creature''s physical characteristics (such as height or weight), or physical kind (for example, the ward could be set to affect hags or shapechangers). You can also specify creatures that don''t trigger the glyph, such as those who say a certain password.

When you inscribe the glyph, choose one of the options below for its effect. Once triggered, the glyph glows, filling a 60-foot-radius sphere with dim light for 10 minutes, after which time the spell ends. Each creature in the sphere when the glyph activates is targeted by its effect, as is a creature that enters the sphere for the first time on a turn or ends its turn there.

***Death.*** Each target must make a constitution saving throw, taking 10d 10 necrotic damage on a failed save, or half as much damage on a successful save.

***Discord.*** Each target must make a constitution saving throw. On a failed save, a target bickers and argues with other creatures for 1 minute. During this time, it is incapable of meaningful communication and has disadvantage on attack rolls and ability checks.

***Fear.*** Each target must make a wisdom saving throw and becomes frightened for 1 minute on a failed save. While frightened, the target drops whatever it is holding and must move at least 30 feet away from the glyph on each of its turns, if able.

***Hopelessness.*** Each target must make a charisma saving throw. On a failed save, the target is overwhelmed with despair for 1 minute. During this time, it can''t attack or target any creature with harmful abilities, spells, or other magical effects.

***Insanity.*** Each target must make an intelligence saving throw. On a failed save, the target is driven insane for 1 minute. An insane creature can''t take actions, can''t understand what other creatures say, can''t read, and speaks only in gibberish. The GM controls its movement, which is erratic.

***Pain.*** Each target must make a constitution saving throw and becomes incapacitated with excruciating pain for 1 minute on a failed save.

***Sleep.*** Each target must make a wisdom saving throw and falls unconscious for 10 minutes on a failed save. A creature awakens if it takes damage or if someone uses an action to shake or slap it awake.

***Stunning.*** Each target must make a wisdom saving throw and becomes stunned for 1 minute on a failed save.', NULL, NULL, NULL),
    ('telekinesis', 'Telekinesis', 5, 'Transmutation', '1 action', '60 feet', true, true, false, NULL, 'Up to 10 minutes', false, true, 'You gain the ability to move or manipulate creatures or objects by thought. When you cast the spell, and as your action each round for the duration, you can exert your will on one creature or object that you can see within range, causing the appropriate effect below. You can affect the same target round after round, or choose a new one at any time. If you switch targets, the prior target is no longer affected by the spell.

***Creature.*** You can try to move a Huge or smaller creature. Make an ability check with your spellcasting ability contested by the creature''s Strength check. If you win the contest, you move the creature up to 30 feet in any direction, including upward but not beyond the range of this spell. Until the end of your next turn, the creature is restrained in your telekinetic grip. A creature lifted upward is suspended in mid-air.

On subsequent rounds, you can use your action to attempt to maintain your telekinetic grip on the creature by repeating the contest.

***Object.*** You can try to move an object that weighs up to 1,000 pounds. If the object isn''t being worn or carried, you automatically move it up to 30 feet in any direction, but not beyond the range of this spell.

If the object is worn or carried by a creature, you must make an ability check with your spellcasting ability contested by that creature''s Strength check. If you succeed, you pull the object away from that creature and can move it up to 30 feet in any direction but not beyond the range of this spell.

You can exert fine control on objects with your telekinetic grip, such as manipulating a simple tool, opening a door or a container, stowing or retrieving an item from an open container, or pouring the contents from a vial.', NULL, NULL, NULL),
    ('telepathic-bond', 'Telepathic Bond', 5, 'Divination', '1 action', '30 feet', true, true, true, 'Pieces of eggshell from two different kinds of creatures', '1 hour', true, false, 'You forge a telepathic link among up to eight willing creatures of your choice within range, psychically linking each creature to all the others for the duration. Creatures with Intelligence scores of 2 or less aren''t affected by this spell.

Until the spell ends, the targets can communicate telepathically through the bond whether or not they have a common language. The communication is possible over any distance, though it can''t extend to other planes of existence.', NULL, NULL, NULL),
    ('teleport', 'Teleport', 7, 'Conjuration', '1 action', '10 feet', true, false, false, NULL, 'Instantaneous', false, false, 'This spell instantly transports you and up to eight willing creatures of your choice that you can see within range, or a single object that you can see within range, to a destination you select. If you target an object, it must be able to fit entirely inside a 10-foot cube, and it can''t be held or carried by an unwilling creature.

The destination you choose must be known to you, and it must be on the same plane of existence as you. Your familiarity with the destination determines whether you arrive there successfully. The GM rolls d100 and consults the table.

| Familiarity | Mishap | Similar Area | Off Target | On Target |

|---|---|---|---|---|

| Permanent circle | -- | -- | -- | 01-100 |

| Associated object | -- | -- | -- | 01-100 |

| Very familiar | 01-05 | 06-13 | 14-24 | 25-100 |

| Seen casually | 01-33 | 34-43 | 44-53 | 54-100 |

| Viewed once | 01-43 | 44-53 | 54-73 | 74-100 |

| Description | 01-43 | 44-53 | 54-73 | 74-100 |

| False destination | 01-50 | 51-100 | -- | -- |

***Familiarity.*** "Permanent circle" means a permanent teleportation circle whose sigil sequence you know.

"Associated object" means that you possess an object taken from the desired destination within the last six months, such as a book from a wizard''s library, bed linen from a royal suite, or a chunk of marble from a lich''s secret tomb.

"Very familiar" is a place you have been very often, a place you have carefully studied, or a place you can see when you cast the spell.

"Seen casually" is someplace you have seen more than once but with which you aren''t very familiar.

"Viewed once" is a place you have seen once, possibly using magic.

"Description" is a place whose location and appearance you know through someone else''s description, perhaps from a map.

"False destination" is a place that doesn''t exist. Perhaps you tried to scry an enemy''s sanctum but instead viewed an illusion, or you are attempting to teleport to a familiar location that no longer exists.

***On Target.*** You and your group (or the target object) appear where you want to.

***Off Target.*** You and your group (or the target object) appear a random distance away from the destination in a random direction. Distance off target is 1d10 x 1d10 percent of the distance that was to be traveled. For example, if you tried to travel 120 miles, landed off target, and rolled a 5 and 3 on the two d10s, then you would be off target by 15 percent, or 18 miles. The GM determines the direction off target randomly by rolling a d8 and designating 1 as north, 2 as northeast, 3 as east, and so on around the points of the compass.  If you were teleporting to a coastal city and wound up 18 miles out at sea, you could be in trouble.

***Similar Area.*** You and your group (or the target object) wind up in a different area that''s visually or thematically similar to the target area. If you are heading for your home laboratory, for example, you might wind up in another wizard''s laboratory or in an alchemical supply shop that has many of the same tools and implements as your laboratory. Generally, you appear in the closest similar place, but since the spell has no range limit, you could conceivably wind up anywhere on the plane.

***Mishap.*** The spell''s unpredictable magic results in a difficult journey. Each teleporting creature (or the target object) takes 3d10 force damage, and the GM rerolls on the table to see where you wind up (multiple mishaps can occur, dealing damage each time).', NULL, NULL, NULL),
    ('teleportation-circle', 'Teleportation Circle', 5, 'Conjuration', '1 minute', '10 feet', true, false, true, 'Rare chalks and inks infused with precious gems with 50 gp, which the spell consumes.', '1 round', false, false, 'As you cast the spell, you draw a 10-foot-diameter circle on the ground inscribed with sigils that link your location to a permanent teleportation circle of your choice whose sigil sequence you know and that is on the same plane of existence as you. A shimmering portal opens within the circle you drew and remains open until the end of your next turn. Any creature that enters the portal instantly appears within 5 feet of the destination circle or in the nearest unoccupied space if that space is occupied.

Many major temples, guilds, and other important places have permanent teleportation circles inscribed somewhere within their confines. Each such circle includes a unique sigil sequence--a string of magical runes arranged in a particular pattern. When you first gain the ability to cast this spell, you learn the sigil sequences for two destinations on the Material Plane, determined by the GM. You can learn additional sigil sequences during your adventures. You can commit a new sigil sequence to memory after studying it for 1 minute.

You can create a permanent teleportation circle by casting this spell in the same location every day for one year. You need not use the circle to teleport when you cast the spell in this way.', NULL, NULL, NULL),
    ('thaumaturgy', 'Thaumaturgy', 0, 'Transmutation', '1 action', '30 feet', true, false, false, NULL, '1 minute', false, false, 'You manifest a minor wonder, a sign of supernatural power, within range. You create one of the following magical effects within range.

- Your voice booms up to three times as loud as normal for 1 minute.

- You cause flames to flicker, brighten, dim, or change color for 1 minute.

- You cause harmless tremors in the ground for 1 minute.

- You create an instantaneous sound that originates from a point of your choice within range, such as a rumble of thunder, the cry of a raven, or ominous whispers.

- You instantaneously cause an unlocked door or window to fly open or slam shut.

- You alter the appearance of your eyes for 1 minute.

If you cast this spell multiple times, you can have up to three of its 1-minute effects active at a time, and you can dismiss such an effect as an action.', NULL, NULL, NULL),
    ('thunderwave', 'Thunderwave', 1, 'Evocation', '1 action', 'Self', true, true, false, NULL, 'Instantaneous', false, false, 'A wave of thunderous force sweeps out from you. Each creature in a 15-foot cube originating from you must make a constitution saving throw. On a failed save, a creature takes 2d8 thunder damage and is pushed 10 feet away from you. On a successful save, the creature takes half as much damage and isn''t pushed.

In addition, unsecured objects that are completely within the area of effect are automatically pushed 10 feet away from you by the spell''s effect, and the spell emits a thunderous boom audible out to 300 feet.', 'When you cast this spell using a spell slot of 2nd level or higher, the damage increases by 1d8 for each slot level above 1st.', NULL, 'CON'),
    ('time-stop', 'Time Stop', 9, 'Transmutation', '1 action', 'Self', true, false, false, NULL, 'Instantaneous', false, false, 'You briefly stop the flow of time for everyone but yourself. No time passes for other creatures, while you take 1d4 + 1 turns in a row, during which you can use actions and move as normal.

This spell ends if one of the actions you use during this period, or any effects that you create during this period, affects a creature other than you or an object being worn or carried by someone other than you. In addition, the spell ends if you move to a place more than 1,000 feet from the location where you cast it.', NULL, NULL, NULL),
    ('tiny-hut', 'Tiny Hut', 3, 'Evocation', '1 minute', 'Self', true, true, true, 'A small crystal bead.', '8 hours', true, false, 'A 10-foot-radius immobile dome of force springs into existence around and above you and remains stationary for the duration. The spell ends if you leave its area.

Nine creatures of Medium size or smaller can fit inside the dome with you. The spell fails if its area includes a larger creature or more than nine creatures. Creatures and objects within the dome when you cast this spell can move through it freely. All other creatures and objects are barred from passing through it. Spells and other magical effects can''t extend through the dome or be cast through it. The atmosphere inside the space is comfortable and dry, regardless of the weather outside.

Until the spell ends, you can command the interior to become dimly lit or dark. The dome is opaque from the outside, of any color you choose, but it is transparent from the inside.', NULL, NULL, NULL),
    ('tongues', 'Tongues', 3, 'Divination', '1 action', 'Touch', true, false, true, 'A small clay model of a ziggurat.', '1 hour', false, false, 'This spell grants the creature you touch the ability to understand any spoken language it hears. Moreover, when the target speaks, any creature that knows at least one language and can hear the target understands what it says.', NULL, NULL, NULL),
    ('transport-via-plants', 'Transport via Plants', 6, 'Conjuration', '1 action', '10 feet', true, true, false, NULL, '1 round', false, false, 'This spell creates a magical link between a Large or larger inanimate plant within range and another plant, at any distance, on the same plane of existence. You must have seen or touched the destination plant at least once before. For the duration, any creature can step into the target plant and exit from the destination plant by using 5 feet of movement.', NULL, NULL, NULL),
    ('tree-stride', 'Tree Stride', 5, 'Conjuration', '1 action', 'Self', true, true, false, NULL, 'Up to 1 minute', false, true, 'You gain the ability to enter a tree and move from inside it to inside another tree of the same kind within 500 feet. Both trees must be living and at least the same size as you. You must use 5 feet of movement to enter a tree. You instantly know the location of all other trees of the same kind within 500 feet and, as part of the move used to enter the tree, can either pass into one of those trees or step out of the tree you''re in. You appear in a spot of your choice within 5 feet of the destination tree, using another 5 feet of movement. If you have no movement left, you appear within 5 feet of the tree you entered.

You can use this transportation ability once per round for the duration. You must end each turn outside a tree.', NULL, NULL, NULL),
    ('true-polymorph', 'True Polymorph', 9, 'Transmutation', '1 action', '30 feet', true, true, true, 'A drop of mercury, a dollop of gum arabic, and a wisp of smoke.', 'Up to 1 hour', false, true, 'Choose one creature or nonmagical object that you can see within range. You transform the creature into a different creature, the creature into an object, or the object into a creature (the object must be neither worn nor carried by another creature). The transformation lasts for the duration, or until the target drops to 0 hit points or dies. If you concentrate on this spell for the full duration, the transformation becomes permanent.

Shapechangers aren''t affected by this spell. An unwilling creature can make a wisdom saving throw, and if it succeeds, it isn''t affected by this spell.

***Creature into Creature.*** If you turn a creature into another kind of creature, the new form can be any kind you choose whose challenge rating is equal to or less than the target''s (or its level, if the target doesn''t have a challenge rating). The target''s game statistics, including mental ability scores, are replaced by the statistics of the new form. It retains its alignment and personality.

The target assumes the hit points of its new form, and when it reverts to its normal form, the creature returns to the number of hit points it had before it transformed. If it reverts as a result of dropping to 0 hit points, any excess damage carries over to its normal form. As long as the excess damage doesn''t reduce the creature''s normal form to 0 hit points, it isn''t knocked unconscious.

The creature is limited in the actions it can perform by the nature of its new form, and it can''t speak, cast spells, or take any other action that requires hands or speech unless its new form is capable of such actions.

The target''s gear melds into the new form. The creature can''t activate, use, wield, or otherwise benefit from any of its equipment.

***Object into Creature.*** You can turn an object into any kind of creature, as long as the creature''s size is no larger than the object''s size and the creature''s challenge rating is 9 or lower. The creature is friendly to you and your companions. It acts on each of your turns. You decide what action it takes and how it moves. The GM has the creature''s statistics and resolves all of its actions and movement.

If the spell becomes permanent, you no longer control the creature. It might remain friendly to you, depending on how you have treated it.

***Creature into Object.*** If you turn a creature into an object, it transforms along with whatever it is wearing and carrying into that form. The creature''s statistics become those of the object, and the creature has no memory of time spent in this form, after the spell ends and it returns to its normal form.', NULL, NULL, NULL),
    ('true-resurrection', 'True Resurrection', 9, 'Necromancy', '1 hour', 'Touch', true, true, true, 'A sprinkle of holy water and diamonds worth at least 25,000gp, which the spell consumes.', 'Instantaneous', false, false, 'You touch a creature that has been dead for no longer than 200 years and that died for any reason except old age. If the creature''s soul is free and willing, the creature is restored to life with all its hit points.

This spell closes all wounds, neutralizes any poison, cures all diseases, and lifts any curses affecting the creature when it died. The spell replaces damaged or missing organs and limbs.

The spell can even provide a new body if the original no longer exists, in which case you must speak the creature''s name. The creature then appears in an unoccupied space you choose within 10 feet of you.', NULL, NULL, NULL),
    ('true-seeing', 'True Seeing', 6, 'Divination', '1 action', 'Touch', true, true, true, 'An ointment for the eyes that costs 25gp; is made from mushroom powder, saffron, and fat; and is consumed by the spell.', '1 hour', false, false, 'This spell gives the willing creature you touch the ability to see things as they actually are. For the duration, the creature has truesight, notices secret doors hidden by magic, and can see into the Ethereal Plane, all out to a range of 120 feet.', NULL, NULL, NULL);
INSERT INTO srd_spells (key, name, level, school, casting_time, spell_range, component_verbal, component_somatic, component_material, material, duration, ritual, concentration, description, higher_level, attack_kind, save_ability) VALUES
    ('true-strike', 'True Strike', 0, 'Divination', '1 action', '30 feet', false, true, false, NULL, 'Up to 1 round', false, true, 'You extend your hand and point a finger at a target in range. Your magic grants you a brief insight into the target''s defenses. On your next turn, you gain advantage on your first attack roll against the target, provided that this spell hasn''t ended.', NULL, NULL, NULL),
    ('unseen-servant', 'Unseen Servant', 1, 'Conjuration', '1 action', '60 feet', true, true, true, 'A piece of string and a bit of wood.', '1 hour', true, false, 'This spell creates an invisible, mindless, shapeless force that performs simple tasks at your command until the spell ends. The servant springs into existence in an unoccupied space on the ground within range. It has AC 10, 1 hit point, and a Strength of 2, and it can''t attack. If it drops to 0 hit points, the spell ends.

Once on each of your turns as a bonus action, you can mentally command the servant to move up to 15 feet and interact with an object. The servant can perform simple tasks that a human servant could do, such as fetching things, cleaning, mending, folding clothes, lighting fires, serving food, and pouring wine. Once you give the command, the servant performs the task to the best of its ability until it completes the task, then waits for your next command.

If you command the servant to perform a task that would move it more than 60 feet away from you, the spell ends.', NULL, NULL, NULL),
    ('vampiric-touch', 'Vampiric Touch', 3, 'Necromancy', '1 action', 'Self', true, true, false, NULL, 'Up to 1 minute', false, true, 'The touch of your shadow-wreathed hand can siphon life force from others to heal your wounds. Make a melee spell attack against a creature within your reach. On a hit, the target takes 3d6 necrotic damage, and you regain hit points equal to half the amount of necrotic damage dealt. Until the spell ends, you can make the attack again on each of your turns as an action.', 'When you cast this spell using a spell slot of 4th level or higher, the damage increases by 1d6 for each slot level above 3rd.', 'MELEE', NULL),
    ('vicious-mockery', 'Vicious Mockery', 0, 'Enchantment', '1 action', '60 feet', true, false, false, NULL, 'Instantaneous', false, false, 'You unleash a string of insults laced with subtle enchantments at a creature you can see within range. If the target can hear you (though it need not understand you), it must succeed on a wisdom saving throw or take 1d4 psychic damage and have disadvantage on the next attack roll it makes before the end of its next turn.

This spell''s damage increases by 1d4 when you reach 5th level (2d4), 11th level (3d4), and 17th level (4d4).', NULL, NULL, 'WIS'),
    ('wall-of-fire', 'Wall of Fire', 4, 'Evocation', '1 action', '120 feet', true, true, true, 'A small piece of phosphorus.', 'Up to 1 minute', false, true, 'You create a wall of fire on a solid surface within range. You can make the wall up to 60 feet long, 20 feet high, and 1 foot thick, or a ringed wall up to 20 feet in diameter, 20 feet high, and 1 foot thick. The wall is opaque and lasts for the duration.

When the wall appears, each creature within its area must make a Dexterity saving throw. On a failed save, a creature takes 5d8 fire damage, or half as much damage on a successful save.

One side of the wall, selected by you when you cast this spell, deals 5d8 fire damage to each creature that ends its turn within 10 feet o f that side or inside the wall. A creature takes the same damage when it enters the wall for the first time on a turn or ends its turn there. The other side of the wall deals no damage.

The other side of the wall deals no damage.', 'When you cast this spell using a spell slot of 5th level or higher, the damage increases by 1d8 for each slot level above 4th.', NULL, 'DEX'),
    ('wall-of-force', 'Wall of Force', 5, 'Evocation', '1 action', '120 feet', true, true, true, 'A pinch of powder made by crushing a clear gemstone.', 'Up to 10 minutes', false, true, 'An invisible wall of force springs into existence at a point you choose within range. The wall appears in any orientation you choose, as a horizontal or vertical barrier or at an angle. It can be free floating or resting on a solid surface. You can form it into a hemispherical dome or a sphere with a radius of up to 10 feet, or you can shape a flat surface made up of ten 10-foot-by-10-foot panels. Each panel must be contiguous with another panel. In any form, the wall is 1/4 inch thick. It lasts for the duration. If the wall cuts through a creature''s space when it appears, the creature is pushed to one side of the wall (your choice which side).

Nothing can physically pass through the wall. It is immune to all damage and can''t be dispelled by dispel magic. A disintegrate spell destroys the wall instantly, however. The wall also extends into the Ethereal Plane, blocking ethereal travel through the wall.', NULL, NULL, NULL),
    ('wall-of-ice', 'Wall of Ice', 6, 'Evocation', '1 action', '120 feet', true, true, true, 'A small piece of quartz.', 'Up to 10 minutes', false, true, 'You create a wall of ice on a solid surface within range. You can form it into a hemispherical dome or a sphere with a radius of up to 10 feet, or you can shape a flat surface made up of ten 10-foot-square panels. Each panel must be contiguous with another panel. In any form, the wall is 1 foot thick and lasts for the duration.

If the wall cuts through a creature''s space when it appears, the creature within its area is pushed to one side of the wall and must make a dexterity saving throw. On a failed save, the creature takes 10d6 cold damage, or half as much damage on a successful save.

The wall is an object that can be damaged and thus breached. It has AC 12 and 30 hit points per 10-foot section, and it is vulnerable to fire damage. Reducing a 10-foot section of wall to 0 hit points destroys it and leaves behind a sheet of frigid air in the space the wall occupied. A creature moving through the sheet of frigid air for the first time on a turn must make a constitution saving throw. That creature takes 5d6 cold damage on a failed save, or half as much damage on a successful one.', 'When you cast this spell using a spell slot of 7th level or higher, the damage the wall deals when it appears increases by 2d6, and the damage from passing through the sheet of frigid air increases by 1d6, for each slot level above 6th.', NULL, 'DEX'),
    ('wall-of-stone', 'Wall of Stone', 5, 'Evocation', '1 action', '120 feet', true, true, true, 'A small block of granite.', 'Up to 10 minutes', false, true, 'A nonmagical wall of solid stone springs into existence at a point you choose within range. The wall is 6 inches thick and is composed of ten 10-foot-by-10-foot panels. Each panel must be contiguous with at least one other panel. Alternatively, you can create 10-foot-by-20-foot panels that are only 3 inches thick.

If the wall cuts through a creature''s space when it appears, the creature is pushed to one side of the wall (your choice). If a creature would be surrounded on all sides by the wall (or the wall and another solid surface), that creature can make a dexterity saving throw. On a success, it can use its reaction to move up to its speed so that it is no longer enclosed by the wall.

The wall can have any shape you desire, though it can''t occupy the same space as a creature or object. The wall doesn''t need to be vertical or rest on any firm foundation. It must, however, merge with and be solidly supported by existing stone. Thus, you can use this spell to bridge a chasm or create a ramp.

If you create a span greater than 20 feet in length, you must halve the size of each panel to create supports. You can crudely shape the wall to create crenellations, battlements, and so on.

The wall is an object made of stone that can be damaged and thus breached. Each panel has AC 15 and 30 hit points per inch of thickness. Reducing a panel to 0 hit points destroys it and might cause connected panels to collapse at the GM''s discretion.

If you maintain your concentration on this spell for its whole duration, the wall becomes permanent and can''t be dispelled. Otherwise, the wall disappears when the spell ends.', NULL, NULL, NULL),
    ('wall-of-thorns', 'Wall of Thorns', 6, 'Conjuration', '1 action', '120 feet', true, true, true, 'A handful of thorns.', 'Up to 10 minutes', false, true, 'You create a wall of tough, pliable, tangled brush bristling with needle-sharp thorns. The wall appears within range on a solid surface and lasts for the duration. You choose to make the wall up to 60 feet long, 10 feet high, and 5 feet thick or a circle that has a 20-foot diameter and is up to 20 feet high and 5 feet thick. The wall blocks line of sight.

When the wall appears, each creature within its area must make a dexterity saving throw. On a failed save, a creature takes 7d8 piercing damage, or half as much damage on a successful save.

A creature can move through the wall, albeit slowly and painfully. For every 1 foot a creature moves through the wall, it must spend 4 feet of movement. Furthermore, the first time a creature enters the wall on a turn or ends its turn there, the creature must make a dexterity saving throw. It takes 7d8 slashing damage on a failed save, or half as much damage on a successful one.', 'When you cast this spell using a spell slot of 7th level or higher, both types of damage increase by 1d8 for each slot level above 6th.', NULL, 'DEX'),
    ('warding-bond', 'Warding Bond', 2, 'Abjuration', '1 action', 'Touch', true, true, true, 'A pair of platinum rings worth at least 50gp each, which you and the target must wear for the duration.', '1 hour', false, false, 'This spell wards a willing creature you touch and creates a mystic connection between you and the target until the spell ends. While the target is within 60 feet of you, it gains a +1 bonus to AC and saving throws, and it has resistance to all damage. Also, each time it takes damage, you take the same amount of damage.

The spell ends if you drop to 0 hit points or if you and the target become separated by more than 60 feet.

It also ends if the spell is cast again on either of the connected creatures. You can also dismiss the spell as an action.', NULL, NULL, NULL),
    ('water-breathing', 'Water Breathing', 3, 'Transmutation', '1 action', '30 feet', true, true, true, 'A short piece of reed or straw.', '24 hours', true, false, 'This spell gives a maximum of ten willing creatures within range and you can see, the ability to breathe underwater until the end of its term. Affected creatures also retain their normal breathing pattern.', NULL, NULL, NULL),
    ('water-walk', 'Water Walk', 3, 'Transmutation', '1 action', '30 feet', true, true, true, 'A piece of cork.', '1 hour', true, false, 'This spell grants the ability to move across any liquid surface--such as water, acid, mud, snow, quicksand, or lava--as if it were harmless solid ground (creatures crossing molten lava can still take damage from the heat). Up to ten willing creatures you can see within range gain this ability for the duration.

If you target a creature submerged in a liquid, the spell carries the target to the surface of the liquid at a rate of 60 feet per round.', NULL, NULL, NULL),
    ('web', 'Web', 2, 'Conjuration', '1 action', '60 feet', true, true, true, 'A bit of spiderweb.', 'Up to 1 hour', false, true, 'You conjure a mass of thick, sticky webbing at a point of your choice within range. The webs fill a 20-foot cube from that point for the duration. The webs are difficult terrain and lightly obscure their area.

If the webs aren''t anchored between two solid masses (such as walls or trees) or layered across a floor, wall, or ceiling, the conjured web collapses on itself, and the spell ends at the start of your next turn. Webs layered over a flat surface have a depth of 5 feet.

Each creature that starts its turn in the webs or that enters them during its turn must make a dexterity saving throw. On a failed save, the creature is restrained as long as it remains in the webs or until it breaks free.

A creature restrained by the webs can use its action to make a Strength check against your spell save DC. If it succeeds, it is no longer restrained.

The webs are flammable. Any 5-foot cube of webs exposed to fire burns away in 1 round, dealing 2d4 fire damage to any creature that starts its turn in the fire.', NULL, NULL, NULL),
    ('weird', 'Weird', 9, 'Illusion', '1 action', '120 feet', true, true, false, NULL, 'Up to 1 minute', false, true, 'Drawing on the deepest fears of a group of creatures, you create illusory creatures in their minds, visible only to them. Each creature in a 30-foot-radius sphere centered on a point of your choice within range must make a wisdom saving throw. On a failed save, a creature becomes frightened for the duration. The illusion calls on the creature''s deepest fears, manifesting its worst nightmares as an implacable threat. At the start of each of the frightened creature''s turns, it must succeed on a wisdom saving throw or take 4d10 psychic damage. On a successful save, the spell ends for that creature.', NULL, NULL, 'WIS'),
    ('wind-walk', 'Wind Walk', 6, 'Transmutation', '1 minute', '30 feet', true, true, true, 'Fire and holy water.', '8 hours', false, false, 'You and up to ten willing creatures you can see within range assume a gaseous form for the duration, appearing as wisps of cloud. While in this cloud form, a creature has a flying speed of 300 feet and has resistance to damage from nonmagical weapons. The only actions a creature can take in this form are the Dash action or to revert to its normal form. Reverting takes 1 minute, during which time a creature is incapacitated and can''t move. Until the spell ends, a creature can revert to cloud form, which also requires the 1-minute transformation.

If a creature is in cloud form and flying when the effect ends, the creature descends 60 feet per round for 1 minute until it lands, which it does safely. If it can''t land after 1 minute, the creature falls the remaining distance.', NULL, NULL, NULL),
    ('wind-wall', 'Wind Wall', 3, 'Evocation', '1 action', '120 feet', true, true, true, 'A tiny fan and a feather of exotic origin.', 'Up to 1 minute', false, true, 'A wall of strong wind rises from the ground at a point you choose within range. You can make the wall up to 50 feet long, 15 feet high, and 1 foot thick. You can shape the wall in any way you choose so long as it makes one continuous path along the ground. The wall lasts for the duration.

When the wall appears, each creature within its area must make a strength saving throw. A creature takes 3d8 bludgeoning damage on a failed save, or half as much damage on a successful one.

The strong wind keeps fog, smoke, and other gases at bay. Small or smaller flying creatures or objects can''t pass through the wall. Loose, lightweight materials brought into the wall fly upward. Arrows, bolts, and other ordinary projectiles launched at targets behind the wall are deflected upward and automatically miss. (Boulders hurled by giants or siege engines, and similar projectiles, are unaffected.) Creatures in gaseous form can''t pass through it.', NULL, NULL, 'STR'),
    ('wish', 'Wish', 9, 'Conjuration', '1 action', 'Self', true, false, false, NULL, 'Instantaneous', false, false, 'Wish is the mightiest spell a mortal creature can cast. By simply speaking aloud, you can alter the very foundations of reality in accord with your desires.

The basic use of this spell is to duplicate any other spell of 8th level or lower. You don''t need to meet any requirements in that spell, including costly components. The spell simply takes effect.

Alternatively, you can create one of the following effects of your choice:

- You create one object of up to 25,000 gp in value that isn''t a magic item. The object can be no more than 300 feet in any dimension, and it appears in an unoccupied space you can see on the ground.

- You allow up to twenty creatures that you can see to regain all hit points, and you end all effects on them described in the greater restoration spell.

- You grant up to ten creatures that you can see resistance to a damage type you choose.

- You grant up to ten creatures you can see immunity to a single spell or other magical effect for 8 hours. For instance, you could make yourself and all your companions immune to a lich''s life drain attack.

- You undo a single recent event by forcing a reroll of any roll made within the last round (including your last turn). Reality reshapes itself to accommodate the new result. For example, a wish spell could undo an opponent''s successful save, a foe''s critical hit, or a friend''s failed save. You can force the reroll to be made with advantage or disadvantage, and you can choose whether to use the reroll or the original roll.

You might be able to achieve something beyond the scope of the above examples. State your wish to the GM as precisely as possible. The GM has great latitude in ruling what occurs in such an instance; the greater the wish, the greater the likelihood that something goes wrong. This spell might simply fail, the effect you desire might only be partly achieved, or you might suffer some unforeseen consequence as a result of how you worded the wish. For example, wishing that a villain were dead might propel you forward in time to a period when that villain is no longer alive, effectively removing you from the game. Similarly, wishing for a legendary magic item or artifact might instantly transport you to the presence of the item''s current owner.

The stress of casting this spell to produce any effect other than duplicating another spell weakens you. After enduring that stress, each time you cast a spell until you finish a long rest, you take 1d10 necrotic damage per level of that spell. This damage can''t be reduced or prevented in any way. In addition, your Strength drops to 3, if it isn''t 3 or lower already, for 2d4 days. For each of those days that you spend resting and doing nothing more than light activity, your remaining recovery time decreases by 2 days. Finally, there is a 33 percent chance that you are unable to cast wish ever again if you suffer this stress.', NULL, NULL, NULL),
    ('word-of-recall', 'Word of Recall', 6, 'Conjuration', '1 action', '5 feet', true, false, false, NULL, 'Instantaneous', false, false, 'You and up to five willing creatures within 5 feet of you instantly teleport to a previously designated sanctuary. You and any creatures that teleport with you appear in the nearest unoccupied space to the spot you designated when you prepared your sanctuary (see below). If you cast this spell without first preparing a sanctuary, the spell has no effect.

You must designate a sanctuary by casting this spell within a location, such as a temple, dedicated to or strongly linked to your deity. If you attempt to cast the spell in this manner in an area that isn''t dedicated to your deity, the spell has no effect.', NULL, NULL, NULL),
    ('zone-of-truth', 'Zone of Truth', 2, 'Enchantment', '1 action', '60 feet', true, true, false, NULL, '10 minutes', false, false, 'You create a magical zone that guards against deception in a 15-foot-radius sphere centered on a point of your choice within range. Until the spell ends, a creature that enters the spell''s area for the first time on a turn or starts its turn there must make a Charisma saving throw. On a failed save, a creature can''t speak a deliberate lie while in the radius. You know whether each creature succeeds or fails on its saving throw.

An affected creature is aware of the spell and can thus avoid answering questions to which it would normally respond with a lie. Such a creature can remain evasive in its answers as long as it remains within the boundaries of the truth.', NULL, NULL, NULL);

INSERT INTO srd_spell_classes (spell_key, character_class) VALUES
    ('acid-arrow', 'WIZARD'),
    ('acid-splash', 'SORCERER'),
    ('acid-splash', 'WIZARD'),
    ('aid', 'CLERIC'),
    ('aid', 'PALADIN'),
    ('alarm', 'RANGER'),
    ('alarm', 'WIZARD'),
    ('alter-self', 'SORCERER'),
    ('alter-self', 'WIZARD'),
    ('animal-friendship', 'BARD'),
    ('animal-friendship', 'DRUID'),
    ('animal-friendship', 'RANGER'),
    ('animal-messenger', 'BARD'),
    ('animal-messenger', 'DRUID'),
    ('animal-messenger', 'RANGER'),
    ('animal-shapes', 'DRUID'),
    ('animate-dead', 'CLERIC'),
    ('animate-dead', 'WIZARD'),
    ('animate-objects', 'BARD'),
    ('animate-objects', 'SORCERER'),
    ('animate-objects', 'WIZARD'),
    ('antilife-shell', 'DRUID'),
    ('antimagic-field', 'CLERIC'),
    ('antimagic-field', 'WIZARD'),
    ('antipathy-sympathy', 'DRUID'),
    ('antipathy-sympathy', 'WIZARD'),
    ('arcane-eye', 'CLERIC'),
    ('arcane-eye', 'WIZARD'),
    ('arcane-hand', 'WIZARD'),
    ('arcane-lock', 'WIZARD'),
    ('arcane-sword', 'BARD'),
    ('arcane-sword', 'WIZARD'),
    ('arcanists-magic-aura', 'WIZARD'),
    ('astral-projection', 'CLERIC'),
    ('astral-projection', 'WARLOCK'),
    ('astral-projection', 'WIZARD'),
    ('augury', 'CLERIC'),
    ('awaken', 'BARD'),
    ('awaken', 'DRUID'),
    ('bane', 'BARD'),
    ('bane', 'CLERIC'),
    ('banishment', 'CLERIC'),
    ('banishment', 'PALADIN'),
    ('banishment', 'SORCERER'),
    ('banishment', 'WARLOCK'),
    ('banishment', 'WIZARD'),
    ('barkskin', 'DRUID'),
    ('barkskin', 'RANGER'),
    ('beacon-of-hope', 'CLERIC'),
    ('bestow-curse', 'BARD'),
    ('bestow-curse', 'CLERIC'),
    ('bestow-curse', 'WIZARD'),
    ('black-tentacles', 'WIZARD'),
    ('blade-barrier', 'CLERIC'),
    ('bless', 'CLERIC'),
    ('bless', 'PALADIN'),
    ('blight', 'DRUID'),
    ('blight', 'SORCERER'),
    ('blight', 'WARLOCK'),
    ('blight', 'WIZARD'),
    ('blindness-deafness', 'BARD'),
    ('blindness-deafness', 'CLERIC'),
    ('blindness-deafness', 'SORCERER'),
    ('blindness-deafness', 'WIZARD'),
    ('blink', 'SORCERER'),
    ('blink', 'WIZARD'),
    ('blur', 'SORCERER'),
    ('blur', 'WIZARD'),
    ('branding-smite', 'PALADIN'),
    ('burning-hands', 'SORCERER'),
    ('burning-hands', 'WIZARD'),
    ('call-lightning', 'DRUID'),
    ('calm-emotions', 'BARD'),
    ('calm-emotions', 'CLERIC'),
    ('chain-lightning', 'SORCERER'),
    ('chain-lightning', 'WIZARD'),
    ('charm-person', 'BARD'),
    ('charm-person', 'DRUID'),
    ('charm-person', 'SORCERER'),
    ('charm-person', 'WARLOCK'),
    ('charm-person', 'WIZARD'),
    ('chill-touch', 'SORCERER'),
    ('chill-touch', 'WARLOCK'),
    ('chill-touch', 'WIZARD'),
    ('circle-of-death', 'SORCERER'),
    ('circle-of-death', 'WARLOCK'),
    ('circle-of-death', 'WIZARD'),
    ('clairvoyance', 'BARD'),
    ('clairvoyance', 'CLERIC'),
    ('clairvoyance', 'SORCERER'),
    ('clairvoyance', 'WIZARD'),
    ('clone', 'WIZARD'),
    ('cloudkill', 'SORCERER'),
    ('cloudkill', 'WIZARD'),
    ('color-spray', 'SORCERER'),
    ('color-spray', 'WIZARD'),
    ('command', 'CLERIC'),
    ('command', 'PALADIN'),
    ('commune', 'CLERIC'),
    ('commune-with-nature', 'DRUID');
INSERT INTO srd_spell_classes (spell_key, character_class) VALUES
    ('commune-with-nature', 'RANGER'),
    ('comprehend-languages', 'BARD'),
    ('comprehend-languages', 'SORCERER'),
    ('comprehend-languages', 'WARLOCK'),
    ('comprehend-languages', 'WIZARD'),
    ('compulsion', 'BARD'),
    ('cone-of-cold', 'SORCERER'),
    ('cone-of-cold', 'WIZARD'),
    ('confusion', 'BARD'),
    ('confusion', 'DRUID'),
    ('confusion', 'SORCERER'),
    ('confusion', 'WIZARD'),
    ('conjure-animals', 'DRUID'),
    ('conjure-animals', 'RANGER'),
    ('conjure-celestial', 'CLERIC'),
    ('conjure-elemental', 'DRUID'),
    ('conjure-elemental', 'WIZARD'),
    ('conjure-fey', 'DRUID'),
    ('conjure-fey', 'WARLOCK'),
    ('conjure-minor-elementals', 'DRUID'),
    ('conjure-minor-elementals', 'WIZARD'),
    ('conjure-woodland-beings', 'DRUID'),
    ('conjure-woodland-beings', 'RANGER'),
    ('contact-other-plane', 'WARLOCK'),
    ('contact-other-plane', 'WIZARD'),
    ('contagion', 'CLERIC'),
    ('contagion', 'DRUID'),
    ('contingency', 'WIZARD'),
    ('continual-flame', 'CLERIC'),
    ('continual-flame', 'WIZARD'),
    ('control-water', 'CLERIC'),
    ('control-water', 'DRUID'),
    ('control-water', 'WIZARD'),
    ('control-weather', 'CLERIC'),
    ('control-weather', 'DRUID'),
    ('control-weather', 'WIZARD'),
    ('counterspell', 'SORCERER'),
    ('counterspell', 'WARLOCK'),
    ('counterspell', 'WIZARD'),
    ('create-food-and-water', 'CLERIC'),
    ('create-food-and-water', 'DRUID'),
    ('create-food-and-water', 'PALADIN'),
    ('create-or-destroy-water', 'CLERIC'),
    ('create-or-destroy-water', 'DRUID'),
    ('create-undead', 'CLERIC'),
    ('create-undead', 'WARLOCK'),
    ('create-undead', 'WIZARD'),
    ('creation', 'SORCERER'),
    ('creation', 'WIZARD'),
    ('cure-wounds', 'BARD'),
    ('cure-wounds', 'CLERIC'),
    ('cure-wounds', 'DRUID'),
    ('cure-wounds', 'PALADIN'),
    ('cure-wounds', 'RANGER'),
    ('dancing-lights', 'BARD'),
    ('dancing-lights', 'SORCERER'),
    ('dancing-lights', 'WIZARD'),
    ('darkness', 'SORCERER'),
    ('darkness', 'WARLOCK'),
    ('darkness', 'WIZARD'),
    ('darkvision', 'DRUID'),
    ('darkvision', 'RANGER'),
    ('darkvision', 'SORCERER'),
    ('darkvision', 'WIZARD'),
    ('daylight', 'CLERIC'),
    ('daylight', 'DRUID'),
    ('daylight', 'PALADIN'),
    ('daylight', 'RANGER'),
    ('daylight', 'SORCERER'),
    ('death-ward', 'CLERIC'),
    ('death-ward', 'PALADIN'),
    ('delayed-blast-fireball', 'SORCERER'),
    ('delayed-blast-fireball', 'WIZARD'),
    ('demiplane', 'WARLOCK'),
    ('demiplane', 'WIZARD'),
    ('detect-evil-and-good', 'CLERIC'),
    ('detect-evil-and-good', 'PALADIN'),
    ('detect-magic', 'BARD'),
    ('detect-magic', 'CLERIC'),
    ('detect-magic', 'DRUID'),
    ('detect-magic', 'PALADIN'),
    ('detect-magic', 'RANGER'),
    ('detect-magic', 'SORCERER'),
    ('detect-magic', 'WIZARD'),
    ('detect-poison-and-disease', 'CLERIC'),
    ('detect-poison-and-disease', 'DRUID'),
    ('detect-poison-and-disease', 'PALADIN'),
    ('detect-poison-and-disease', 'RANGER'),
    ('detect-thoughts', 'BARD'),
    ('detect-thoughts', 'SORCERER'),
    ('detect-thoughts', 'WIZARD'),
    ('dimension-door', 'BARD'),
    ('dimension-door', 'SORCERER'),
    ('dimension-door', 'WARLOCK'),
    ('dimension-door', 'WIZARD'),
    ('disguise-self', 'BARD'),
    ('disguise-self', 'SORCERER'),
    ('disguise-self', 'WIZARD'),
    ('disintegrate', 'SORCERER'),
    ('disintegrate', 'WIZARD');
INSERT INTO srd_spell_classes (spell_key, character_class) VALUES
    ('dispel-evil-and-good', 'CLERIC'),
    ('dispel-evil-and-good', 'PALADIN'),
    ('dispel-magic', 'BARD'),
    ('dispel-magic', 'CLERIC'),
    ('dispel-magic', 'DRUID'),
    ('dispel-magic', 'PALADIN'),
    ('dispel-magic', 'SORCERER'),
    ('dispel-magic', 'WARLOCK'),
    ('dispel-magic', 'WIZARD'),
    ('divination', 'DRUID'),
    ('divine-favor', 'PALADIN'),
    ('divine-word', 'CLERIC'),
    ('dominate-beast', 'DRUID'),
    ('dominate-beast', 'SORCERER'),
    ('dominate-monster', 'BARD'),
    ('dominate-monster', 'SORCERER'),
    ('dominate-monster', 'WARLOCK'),
    ('dominate-monster', 'WIZARD'),
    ('dominate-person', 'BARD'),
    ('dominate-person', 'SORCERER'),
    ('dominate-person', 'WIZARD'),
    ('dream', 'BARD'),
    ('dream', 'WARLOCK'),
    ('dream', 'WIZARD'),
    ('druidcraft', 'DRUID'),
    ('earthquake', 'CLERIC'),
    ('earthquake', 'DRUID'),
    ('earthquake', 'SORCERER'),
    ('eldritch-blast', 'WARLOCK'),
    ('enhance-ability', 'BARD'),
    ('enhance-ability', 'CLERIC'),
    ('enhance-ability', 'DRUID'),
    ('enhance-ability', 'SORCERER'),
    ('enlarge-reduce', 'SORCERER'),
    ('enlarge-reduce', 'WIZARD'),
    ('entangle', 'DRUID'),
    ('enthrall', 'BARD'),
    ('enthrall', 'WARLOCK'),
    ('etherealness', 'BARD'),
    ('etherealness', 'CLERIC'),
    ('etherealness', 'SORCERER'),
    ('etherealness', 'WARLOCK'),
    ('etherealness', 'WIZARD'),
    ('expeditious-retreat', 'SORCERER'),
    ('expeditious-retreat', 'WARLOCK'),
    ('expeditious-retreat', 'WIZARD'),
    ('eyebite', 'BARD'),
    ('eyebite', 'SORCERER'),
    ('eyebite', 'WARLOCK'),
    ('eyebite', 'WIZARD'),
    ('fabricate', 'WIZARD'),
    ('faerie-fire', 'DRUID'),
    ('faithful-hound', 'WIZARD'),
    ('false-life', 'SORCERER'),
    ('false-life', 'WIZARD'),
    ('fear', 'BARD'),
    ('fear', 'SORCERER'),
    ('fear', 'WARLOCK'),
    ('fear', 'WIZARD'),
    ('feather-fall', 'BARD'),
    ('feather-fall', 'SORCERER'),
    ('feather-fall', 'WIZARD'),
    ('feeblemind', 'BARD'),
    ('feeblemind', 'DRUID'),
    ('feeblemind', 'WARLOCK'),
    ('feeblemind', 'WIZARD'),
    ('find-familiar', 'WIZARD'),
    ('find-steed', 'PALADIN'),
    ('find-the-path', 'BARD'),
    ('find-the-path', 'CLERIC'),
    ('find-the-path', 'DRUID'),
    ('find-traps', 'CLERIC'),
    ('find-traps', 'DRUID'),
    ('find-traps', 'RANGER'),
    ('finger-of-death', 'SORCERER'),
    ('finger-of-death', 'WARLOCK'),
    ('finger-of-death', 'WIZARD'),
    ('fire-bolt', 'SORCERER'),
    ('fire-bolt', 'WIZARD'),
    ('fire-shield', 'WIZARD'),
    ('fire-storm', 'CLERIC'),
    ('fire-storm', 'DRUID'),
    ('fire-storm', 'SORCERER'),
    ('fireball', 'SORCERER'),
    ('fireball', 'WIZARD'),
    ('flame-blade', 'DRUID'),
    ('flame-strike', 'CLERIC'),
    ('flaming-sphere', 'DRUID'),
    ('flaming-sphere', 'WIZARD'),
    ('flesh-to-stone', 'WARLOCK'),
    ('flesh-to-stone', 'WIZARD'),
    ('floating-disk', 'WIZARD'),
    ('fly', 'SORCERER'),
    ('fly', 'WARLOCK'),
    ('fly', 'WIZARD'),
    ('fog-cloud', 'DRUID'),
    ('fog-cloud', 'RANGER'),
    ('fog-cloud', 'SORCERER'),
    ('fog-cloud', 'WIZARD'),
    ('forbiddance', 'CLERIC');
INSERT INTO srd_spell_classes (spell_key, character_class) VALUES
    ('forcecage', 'BARD'),
    ('forcecage', 'WARLOCK'),
    ('forcecage', 'WIZARD'),
    ('foresight', 'BARD'),
    ('foresight', 'DRUID'),
    ('foresight', 'WARLOCK'),
    ('foresight', 'WIZARD'),
    ('freedom-of-movement', 'BARD'),
    ('freedom-of-movement', 'CLERIC'),
    ('freedom-of-movement', 'DRUID'),
    ('freedom-of-movement', 'RANGER'),
    ('freezing-sphere', 'WIZARD'),
    ('gaseous-form', 'SORCERER'),
    ('gaseous-form', 'WARLOCK'),
    ('gaseous-form', 'WIZARD'),
    ('gate', 'CLERIC'),
    ('gate', 'SORCERER'),
    ('gate', 'WIZARD'),
    ('geas', 'BARD'),
    ('geas', 'CLERIC'),
    ('geas', 'DRUID'),
    ('geas', 'PALADIN'),
    ('geas', 'WIZARD'),
    ('gentle-repose', 'CLERIC'),
    ('gentle-repose', 'WIZARD'),
    ('giant-insect', 'DRUID'),
    ('glibness', 'BARD'),
    ('glibness', 'WARLOCK'),
    ('globe-of-invulnerability', 'SORCERER'),
    ('globe-of-invulnerability', 'WIZARD'),
    ('glyph-of-warding', 'BARD'),
    ('glyph-of-warding', 'CLERIC'),
    ('glyph-of-warding', 'WIZARD'),
    ('goodberry', 'DRUID'),
    ('goodberry', 'RANGER'),
    ('grease', 'WIZARD'),
    ('greater-invisibility', 'BARD'),
    ('greater-invisibility', 'SORCERER'),
    ('greater-invisibility', 'WIZARD'),
    ('greater-restoration', 'BARD'),
    ('greater-restoration', 'CLERIC'),
    ('greater-restoration', 'DRUID'),
    ('guardian-of-faith', 'CLERIC'),
    ('guards-and-wards', 'BARD'),
    ('guards-and-wards', 'WIZARD'),
    ('guidance', 'CLERIC'),
    ('guidance', 'DRUID'),
    ('guiding-bolt', 'CLERIC'),
    ('gust-of-wind', 'DRUID'),
    ('gust-of-wind', 'SORCERER'),
    ('gust-of-wind', 'WIZARD'),
    ('hallow', 'CLERIC'),
    ('hallucinatory-terrain', 'BARD'),
    ('hallucinatory-terrain', 'DRUID'),
    ('hallucinatory-terrain', 'WARLOCK'),
    ('hallucinatory-terrain', 'WIZARD'),
    ('harm', 'CLERIC'),
    ('haste', 'SORCERER'),
    ('haste', 'WIZARD'),
    ('heal', 'CLERIC'),
    ('heal', 'DRUID'),
    ('healing-word', 'BARD'),
    ('healing-word', 'CLERIC'),
    ('healing-word', 'DRUID'),
    ('heat-metal', 'BARD'),
    ('heat-metal', 'DRUID'),
    ('hellish-rebuke', 'WARLOCK'),
    ('heroes-feast', 'CLERIC'),
    ('heroes-feast', 'DRUID'),
    ('heroism', 'BARD'),
    ('heroism', 'PALADIN'),
    ('hideous-laughter', 'BARD'),
    ('hideous-laughter', 'WIZARD'),
    ('hold-monster', 'BARD'),
    ('hold-monster', 'SORCERER'),
    ('hold-monster', 'WARLOCK'),
    ('hold-monster', 'WIZARD'),
    ('hold-person', 'BARD'),
    ('hold-person', 'CLERIC'),
    ('hold-person', 'DRUID'),
    ('hold-person', 'SORCERER'),
    ('hold-person', 'WARLOCK'),
    ('hold-person', 'WIZARD'),
    ('holy-aura', 'CLERIC'),
    ('hunters-mark', 'RANGER'),
    ('hypnotic-pattern', 'BARD'),
    ('hypnotic-pattern', 'SORCERER'),
    ('hypnotic-pattern', 'WARLOCK'),
    ('hypnotic-pattern', 'WIZARD'),
    ('ice-storm', 'DRUID'),
    ('ice-storm', 'SORCERER'),
    ('ice-storm', 'WIZARD'),
    ('identify', 'BARD'),
    ('identify', 'WIZARD'),
    ('illusory-script', 'BARD'),
    ('illusory-script', 'WARLOCK'),
    ('illusory-script', 'WIZARD'),
    ('imprisonment', 'WARLOCK'),
    ('imprisonment', 'WIZARD'),
    ('incendiary-cloud', 'SORCERER');
INSERT INTO srd_spell_classes (spell_key, character_class) VALUES
    ('incendiary-cloud', 'WIZARD'),
    ('inflict-wounds', 'CLERIC'),
    ('insect-plague', 'CLERIC'),
    ('insect-plague', 'DRUID'),
    ('insect-plague', 'SORCERER'),
    ('instant-summons', 'WIZARD'),
    ('invisibility', 'BARD'),
    ('invisibility', 'SORCERER'),
    ('invisibility', 'WARLOCK'),
    ('invisibility', 'WIZARD'),
    ('irresistible-dance', 'BARD'),
    ('irresistible-dance', 'WIZARD'),
    ('jump', 'DRUID'),
    ('jump', 'RANGER'),
    ('jump', 'SORCERER'),
    ('jump', 'WIZARD'),
    ('knock', 'BARD'),
    ('knock', 'SORCERER'),
    ('knock', 'WIZARD'),
    ('legend-lore', 'BARD'),
    ('legend-lore', 'CLERIC'),
    ('legend-lore', 'WIZARD'),
    ('lesser-restoration', 'BARD'),
    ('lesser-restoration', 'CLERIC'),
    ('lesser-restoration', 'DRUID'),
    ('lesser-restoration', 'PALADIN'),
    ('lesser-restoration', 'RANGER'),
    ('levitate', 'SORCERER'),
    ('levitate', 'WIZARD'),
    ('light', 'BARD'),
    ('light', 'CLERIC'),
    ('light', 'SORCERER'),
    ('light', 'WIZARD'),
    ('lightning-bolt', 'SORCERER'),
    ('lightning-bolt', 'WIZARD'),
    ('locate-animals-or-plants', 'BARD'),
    ('locate-animals-or-plants', 'DRUID'),
    ('locate-animals-or-plants', 'RANGER'),
    ('locate-creature', 'BARD'),
    ('locate-creature', 'CLERIC'),
    ('locate-creature', 'DRUID'),
    ('locate-creature', 'PALADIN'),
    ('locate-creature', 'RANGER'),
    ('locate-creature', 'WIZARD'),
    ('locate-object', 'BARD'),
    ('locate-object', 'CLERIC'),
    ('locate-object', 'DRUID'),
    ('locate-object', 'PALADIN'),
    ('locate-object', 'RANGER'),
    ('locate-object', 'WIZARD'),
    ('longstrider', 'BARD'),
    ('longstrider', 'DRUID'),
    ('longstrider', 'RANGER'),
    ('longstrider', 'WIZARD'),
    ('mage-armor', 'SORCERER'),
    ('mage-armor', 'WIZARD'),
    ('mage-hand', 'BARD'),
    ('mage-hand', 'SORCERER'),
    ('mage-hand', 'WARLOCK'),
    ('mage-hand', 'WIZARD'),
    ('magic-circle', 'CLERIC'),
    ('magic-circle', 'PALADIN'),
    ('magic-circle', 'WARLOCK'),
    ('magic-circle', 'WIZARD'),
    ('magic-jar', 'WIZARD'),
    ('magic-missile', 'SORCERER'),
    ('magic-missile', 'WIZARD'),
    ('magic-mouth', 'BARD'),
    ('magic-mouth', 'WIZARD'),
    ('magic-weapon', 'PALADIN'),
    ('magic-weapon', 'WIZARD'),
    ('magnificent-mansion', 'BARD'),
    ('magnificent-mansion', 'WIZARD'),
    ('major-image', 'BARD'),
    ('major-image', 'SORCERER'),
    ('major-image', 'WARLOCK'),
    ('major-image', 'WIZARD'),
    ('mass-cure-wounds', 'BARD'),
    ('mass-cure-wounds', 'CLERIC'),
    ('mass-cure-wounds', 'DRUID'),
    ('mass-heal', 'CLERIC'),
    ('mass-healing-word', 'CLERIC'),
    ('mass-suggestion', 'BARD'),
    ('mass-suggestion', 'SORCERER'),
    ('mass-suggestion', 'WARLOCK'),
    ('mass-suggestion', 'WIZARD'),
    ('maze', 'WIZARD'),
    ('meld-into-stone', 'CLERIC'),
    ('mending', 'BARD'),
    ('mending', 'CLERIC'),
    ('mending', 'DRUID'),
    ('mending', 'SORCERER'),
    ('mending', 'WIZARD'),
    ('message', 'BARD'),
    ('message', 'SORCERER'),
    ('message', 'WIZARD'),
    ('meteor-swarm', 'SORCERER'),
    ('meteor-swarm', 'WIZARD'),
    ('mind-blank', 'BARD'),
    ('mind-blank', 'WIZARD');
INSERT INTO srd_spell_classes (spell_key, character_class) VALUES
    ('minor-illusion', 'BARD'),
    ('minor-illusion', 'SORCERER'),
    ('minor-illusion', 'WARLOCK'),
    ('minor-illusion', 'WIZARD'),
    ('mirage-arcane', 'BARD'),
    ('mirage-arcane', 'DRUID'),
    ('mirage-arcane', 'WIZARD'),
    ('mirror-image', 'SORCERER'),
    ('mirror-image', 'WARLOCK'),
    ('mirror-image', 'WIZARD'),
    ('mislead', 'BARD'),
    ('mislead', 'WIZARD'),
    ('misty-step', 'SORCERER'),
    ('misty-step', 'WARLOCK'),
    ('misty-step', 'WIZARD'),
    ('modify-memory', 'BARD'),
    ('modify-memory', 'WIZARD'),
    ('moonbeam', 'DRUID'),
    ('move-earth', 'DRUID'),
    ('move-earth', 'SORCERER'),
    ('move-earth', 'WIZARD'),
    ('nondetection', 'BARD'),
    ('nondetection', 'RANGER'),
    ('nondetection', 'WIZARD'),
    ('pass-without-trace', 'DRUID'),
    ('pass-without-trace', 'RANGER'),
    ('passwall', 'WIZARD'),
    ('phantasmal-killer', 'WIZARD'),
    ('phantom-steed', 'WIZARD'),
    ('planar-ally', 'CLERIC'),
    ('planar-binding', 'BARD'),
    ('planar-binding', 'CLERIC'),
    ('planar-binding', 'DRUID'),
    ('planar-binding', 'WIZARD'),
    ('plane-shift', 'CLERIC'),
    ('plane-shift', 'DRUID'),
    ('plane-shift', 'SORCERER'),
    ('plane-shift', 'WARLOCK'),
    ('plane-shift', 'WIZARD'),
    ('plant-growth', 'BARD'),
    ('plant-growth', 'DRUID'),
    ('plant-growth', 'RANGER'),
    ('poison-spray', 'DRUID'),
    ('poison-spray', 'SORCERER'),
    ('poison-spray', 'WARLOCK'),
    ('poison-spray', 'WIZARD'),
    ('polymorph', 'BARD'),
    ('polymorph', 'DRUID'),
    ('polymorph', 'SORCERER'),
    ('polymorph', 'WIZARD'),
    ('power-word-kill', 'BARD'),
    ('power-word-kill', 'SORCERER'),
    ('power-word-kill', 'WARLOCK'),
    ('power-word-kill', 'WIZARD'),
    ('power-word-stun', 'BARD'),
    ('power-word-stun', 'SORCERER'),
    ('power-word-stun', 'WARLOCK'),
    ('power-word-stun', 'WIZARD'),
    ('prayer-of-healing', 'CLERIC'),
    ('prestidigitation', 'BARD'),
    ('prestidigitation', 'SORCERER'),
    ('prestidigitation', 'WARLOCK'),
    ('prestidigitation', 'WIZARD'),
    ('prismatic-spray', 'SORCERER'),
    ('prismatic-spray', 'WIZARD'),
    ('prismatic-wall', 'WIZARD'),
    ('private-sanctum', 'WIZARD'),
    ('produce-flame', 'DRUID'),
    ('programmed-illusion', 'BARD'),
    ('programmed-illusion', 'WIZARD'),
    ('project-image', 'BARD'),
    ('project-image', 'WIZARD'),
    ('protection-from-energy', 'CLERIC'),
    ('protection-from-energy', 'DRUID'),
    ('protection-from-energy', 'RANGER'),
    ('protection-from-energy', 'SORCERER'),
    ('protection-from-energy', 'WIZARD'),
    ('protection-from-evil-and-good', 'CLERIC'),
    ('protection-from-evil-and-good', 'PALADIN'),
    ('protection-from-evil-and-good', 'WARLOCK'),
    ('protection-from-evil-and-good', 'WIZARD'),
    ('protection-from-poison', 'CLERIC'),
    ('protection-from-poison', 'DRUID'),
    ('protection-from-poison', 'PALADIN'),
    ('protection-from-poison', 'RANGER'),
    ('purify-food-and-drink', 'CLERIC'),
    ('purify-food-and-drink', 'DRUID'),
    ('purify-food-and-drink', 'PALADIN'),
    ('raise-dead', 'BARD'),
    ('raise-dead', 'CLERIC'),
    ('raise-dead', 'PALADIN'),
    ('ray-of-enfeeblement', 'WARLOCK'),
    ('ray-of-enfeeblement', 'WIZARD'),
    ('ray-of-frost', 'SORCERER'),
    ('ray-of-frost', 'WIZARD'),
    ('regenerate', 'BARD'),
    ('regenerate', 'CLERIC'),
    ('regenerate', 'DRUID'),
    ('reincarnate', 'DRUID'),
    ('remove-curse', 'CLERIC');
INSERT INTO srd_spell_classes (spell_key, character_class) VALUES
    ('remove-curse', 'PALADIN'),
    ('remove-curse', 'WARLOCK'),
    ('remove-curse', 'WIZARD'),
    ('resilient-sphere', 'WIZARD'),
    ('resistance', 'CLERIC'),
    ('resistance', 'DRUID'),
    ('resurrection', 'BARD'),
    ('resurrection', 'CLERIC'),
    ('reverse-gravity', 'DRUID'),
    ('reverse-gravity', 'SORCERER'),
    ('reverse-gravity', 'WIZARD'),
    ('revivify', 'CLERIC'),
    ('revivify', 'PALADIN'),
    ('rope-trick', 'WIZARD'),
    ('sacred-flame', 'CLERIC'),
    ('sanctuary', 'CLERIC'),
    ('scorching-ray', 'SORCERER'),
    ('scorching-ray', 'WIZARD'),
    ('scrying', 'BARD'),
    ('scrying', 'CLERIC'),
    ('scrying', 'DRUID'),
    ('scrying', 'WARLOCK'),
    ('scrying', 'WIZARD'),
    ('secret-chest', 'WIZARD'),
    ('see-invisibility', 'BARD'),
    ('see-invisibility', 'SORCERER'),
    ('see-invisibility', 'WIZARD'),
    ('seeming', 'BARD'),
    ('seeming', 'SORCERER'),
    ('seeming', 'WIZARD'),
    ('sending', 'BARD'),
    ('sending', 'CLERIC'),
    ('sending', 'WIZARD'),
    ('sequester', 'WIZARD'),
    ('shapechange', 'DRUID'),
    ('shapechange', 'WIZARD'),
    ('shatter', 'BARD'),
    ('shatter', 'SORCERER'),
    ('shatter', 'WARLOCK'),
    ('shatter', 'WIZARD'),
    ('shield', 'SORCERER'),
    ('shield', 'WIZARD'),
    ('shield-of-faith', 'CLERIC'),
    ('shield-of-faith', 'PALADIN'),
    ('shillelagh', 'DRUID'),
    ('shocking-grasp', 'SORCERER'),
    ('shocking-grasp', 'WIZARD'),
    ('silence', 'BARD'),
    ('silence', 'CLERIC'),
    ('silence', 'RANGER'),
    ('silent-image', 'BARD'),
    ('silent-image', 'SORCERER'),
    ('silent-image', 'WIZARD'),
    ('simulacrum', 'WIZARD'),
    ('sleep', 'BARD'),
    ('sleep', 'SORCERER'),
    ('sleep', 'WIZARD'),
    ('sleet-storm', 'DRUID'),
    ('sleet-storm', 'SORCERER'),
    ('sleet-storm', 'WIZARD'),
    ('slow', 'SORCERER'),
    ('slow', 'WIZARD'),
    ('spare-the-dying', 'CLERIC'),
    ('speak-with-animals', 'BARD'),
    ('speak-with-animals', 'DRUID'),
    ('speak-with-animals', 'RANGER'),
    ('speak-with-dead', 'BARD'),
    ('speak-with-dead', 'CLERIC'),
    ('speak-with-plants', 'BARD'),
    ('speak-with-plants', 'DRUID'),
    ('speak-with-plants', 'RANGER'),
    ('spider-climb', 'SORCERER'),
    ('spider-climb', 'WARLOCK'),
    ('spider-climb', 'WIZARD'),
    ('spike-growth', 'DRUID'),
    ('spike-growth', 'RANGER'),
    ('spirit-guardians', 'CLERIC'),
    ('spiritual-weapon', 'CLERIC'),
    ('stinking-cloud', 'BARD'),
    ('stinking-cloud', 'SORCERER'),
    ('stinking-cloud', 'WIZARD'),
    ('stone-shape', 'CLERIC'),
    ('stone-shape', 'DRUID'),
    ('stone-shape', 'WIZARD'),
    ('stoneskin', 'DRUID'),
    ('stoneskin', 'RANGER'),
    ('stoneskin', 'SORCERER'),
    ('stoneskin', 'WIZARD'),
    ('storm-of-vengeance', 'DRUID'),
    ('suggestion', 'BARD'),
    ('suggestion', 'SORCERER'),
    ('suggestion', 'WARLOCK'),
    ('suggestion', 'WIZARD'),
    ('sunbeam', 'DRUID'),
    ('sunbeam', 'SORCERER'),
    ('sunbeam', 'WIZARD'),
    ('sunburst', 'DRUID'),
    ('sunburst', 'SORCERER'),
    ('sunburst', 'WIZARD'),
    ('symbol', 'BARD');
INSERT INTO srd_spell_classes (spell_key, character_class) VALUES
    ('symbol', 'CLERIC'),
    ('symbol', 'WIZARD'),
    ('telekinesis', 'SORCERER'),
    ('telekinesis', 'WIZARD'),
    ('telepathic-bond', 'WIZARD'),
    ('teleport', 'BARD'),
    ('teleport', 'SORCERER'),
    ('teleport', 'WIZARD'),
    ('teleportation-circle', 'BARD'),
    ('teleportation-circle', 'SORCERER'),
    ('teleportation-circle', 'WIZARD'),
    ('thaumaturgy', 'CLERIC'),
    ('thunderwave', 'BARD'),
    ('thunderwave', 'DRUID'),
    ('thunderwave', 'SORCERER'),
    ('thunderwave', 'WIZARD'),
    ('time-stop', 'SORCERER'),
    ('time-stop', 'WIZARD'),
    ('tiny-hut', 'BARD'),
    ('tiny-hut', 'WIZARD'),
    ('tongues', 'BARD'),
    ('tongues', 'CLERIC'),
    ('tongues', 'SORCERER'),
    ('tongues', 'WARLOCK'),
    ('tongues', 'WIZARD'),
    ('transport-via-plants', 'DRUID'),
    ('tree-stride', 'DRUID'),
    ('tree-stride', 'RANGER'),
    ('true-polymorph', 'BARD'),
    ('true-polymorph', 'WARLOCK'),
    ('true-polymorph', 'WIZARD'),
    ('true-resurrection', 'CLERIC'),
    ('true-resurrection', 'DRUID'),
    ('true-seeing', 'BARD'),
    ('true-seeing', 'CLERIC'),
    ('true-seeing', 'SORCERER'),
    ('true-seeing', 'WARLOCK'),
    ('true-seeing', 'WIZARD'),
    ('true-strike', 'BARD'),
    ('true-strike', 'SORCERER'),
    ('true-strike', 'WARLOCK'),
    ('true-strike', 'WIZARD'),
    ('unseen-servant', 'BARD'),
    ('unseen-servant', 'WARLOCK'),
    ('unseen-servant', 'WIZARD'),
    ('vampiric-touch', 'WARLOCK'),
    ('vampiric-touch', 'WIZARD'),
    ('vicious-mockery', 'BARD'),
    ('wall-of-fire', 'DRUID'),
    ('wall-of-fire', 'SORCERER'),
    ('wall-of-fire', 'WIZARD'),
    ('wall-of-force', 'WIZARD'),
    ('wall-of-ice', 'WIZARD'),
    ('wall-of-stone', 'DRUID'),
    ('wall-of-stone', 'SORCERER'),
    ('wall-of-stone', 'WIZARD'),
    ('wall-of-thorns', 'DRUID'),
    ('warding-bond', 'CLERIC'),
    ('water-breathing', 'DRUID'),
    ('water-breathing', 'RANGER'),
    ('water-breathing', 'SORCERER'),
    ('water-breathing', 'WIZARD'),
    ('water-walk', 'CLERIC'),
    ('water-walk', 'DRUID'),
    ('water-walk', 'RANGER'),
    ('water-walk', 'SORCERER'),
    ('web', 'SORCERER'),
    ('web', 'WIZARD'),
    ('weird', 'WIZARD'),
    ('wind-walk', 'DRUID'),
    ('wind-wall', 'DRUID'),
    ('wind-wall', 'RANGER'),
    ('wish', 'SORCERER'),
    ('wish', 'WIZARD'),
    ('word-of-recall', 'CLERIC'),
    ('zone-of-truth', 'BARD'),
    ('zone-of-truth', 'CLERIC'),
    ('zone-of-truth', 'PALADIN');

INSERT INTO srd_spell_subclasses (spell_key, subclass) VALUES
    ('acid-arrow', 'LAND'),
    ('acid-arrow', 'LORE'),
    ('acid-splash', 'LORE'),
    ('aid', 'LORE'),
    ('alarm', 'LORE'),
    ('alter-self', 'LORE'),
    ('animal-messenger', 'LORE'),
    ('animate-dead', 'LORE'),
    ('arcane-lock', 'LORE'),
    ('arcanists-magic-aura', 'LORE'),
    ('augury', 'LORE'),
    ('bane', 'LORE'),
    ('barkskin', 'LAND'),
    ('barkskin', 'LORE'),
    ('beacon-of-hope', 'DEVOTION'),
    ('beacon-of-hope', 'LIFE'),
    ('beacon-of-hope', 'LORE'),
    ('bestow-curse', 'LORE'),
    ('bless', 'LIFE'),
    ('bless', 'LORE'),
    ('blight', 'LAND'),
    ('blindness-deafness', 'FIEND'),
    ('blindness-deafness', 'LORE'),
    ('blink', 'LORE'),
    ('blur', 'LAND'),
    ('blur', 'LORE'),
    ('burning-hands', 'FIEND'),
    ('burning-hands', 'LORE'),
    ('call-lightning', 'LAND'),
    ('call-lightning', 'LORE'),
    ('calm-emotions', 'LORE'),
    ('charm-person', 'LORE'),
    ('chill-touch', 'LORE'),
    ('clairvoyance', 'LORE'),
    ('cloudkill', 'LAND'),
    ('color-spray', 'LORE'),
    ('command', 'FIEND'),
    ('command', 'LORE'),
    ('commune', 'DEVOTION'),
    ('commune-with-nature', 'LAND'),
    ('comprehend-languages', 'LORE'),
    ('cone-of-cold', 'LAND'),
    ('conjure-animals', 'LORE'),
    ('conjure-elemental', 'LAND'),
    ('continual-flame', 'LORE'),
    ('control-weather', 'LAND'),
    ('create-food-and-water', 'LAND'),
    ('create-food-and-water', 'LORE'),
    ('create-or-destroy-water', 'LORE'),
    ('cure-wounds', 'LIFE'),
    ('cure-wounds', 'LORE'),
    ('dancing-lights', 'LORE'),
    ('darkness', 'LAND'),
    ('darkness', 'LORE'),
    ('darkvision', 'LORE'),
    ('daylight', 'LAND'),
    ('daylight', 'LORE'),
    ('death-ward', 'LIFE'),
    ('detect-evil-and-good', 'LORE'),
    ('detect-magic', 'LORE'),
    ('detect-poison-and-disease', 'LORE'),
    ('detect-thoughts', 'LORE'),
    ('disguise-self', 'LORE'),
    ('dispel-magic', 'DEVOTION'),
    ('dispel-magic', 'LORE'),
    ('divination', 'LAND'),
    ('divine-favor', 'LORE'),
    ('dream', 'LAND'),
    ('eldritch-blast', 'LORE'),
    ('enhance-ability', 'LORE'),
    ('enlarge-reduce', 'LORE'),
    ('entangle', 'LORE'),
    ('enthrall', 'LORE'),
    ('expeditious-retreat', 'LORE'),
    ('faerie-fire', 'LORE'),
    ('false-life', 'LORE'),
    ('fear', 'LORE'),
    ('feather-fall', 'LORE'),
    ('find-steed', 'LORE'),
    ('find-traps', 'LORE'),
    ('fire-shield', 'FIEND'),
    ('fireball', 'FIEND'),
    ('fireball', 'LORE'),
    ('flame-blade', 'LORE'),
    ('flame-strike', 'DEVOTION'),
    ('flame-strike', 'FIEND'),
    ('flaming-sphere', 'LORE'),
    ('floating-disk', 'LORE'),
    ('fly', 'LORE'),
    ('fog-cloud', 'LORE'),
    ('freedom-of-movement', 'DEVOTION'),
    ('freedom-of-movement', 'LAND'),
    ('gaseous-form', 'LAND'),
    ('gaseous-form', 'LORE'),
    ('gentle-repose', 'LORE'),
    ('glyph-of-warding', 'LORE'),
    ('grease', 'LORE'),
    ('greater-invisibility', 'LAND'),
    ('guidance', 'LORE'),
    ('guiding-bolt', 'LORE');
INSERT INTO srd_spell_subclasses (spell_key, subclass) VALUES
    ('gust-of-wind', 'LORE'),
    ('hallow', 'FIEND'),
    ('hallucinatory-terrain', 'LAND'),
    ('haste', 'LAND'),
    ('haste', 'LORE'),
    ('healing-word', 'LORE'),
    ('heat-metal', 'LORE'),
    ('heroism', 'LORE'),
    ('hideous-laughter', 'LORE'),
    ('hold-person', 'LAND'),
    ('hold-person', 'LORE'),
    ('hypnotic-pattern', 'LORE'),
    ('ice-storm', 'LAND'),
    ('identify', 'LORE'),
    ('illusory-script', 'LORE'),
    ('inflict-wounds', 'LORE'),
    ('insect-plague', 'LAND'),
    ('invisibility', 'LAND'),
    ('invisibility', 'LORE'),
    ('jump', 'LORE'),
    ('knock', 'LORE'),
    ('lesser-restoration', 'DEVOTION'),
    ('lesser-restoration', 'LIFE'),
    ('lesser-restoration', 'LORE'),
    ('levitate', 'LORE'),
    ('light', 'LORE'),
    ('lightning-bolt', 'LAND'),
    ('lightning-bolt', 'LORE'),
    ('locate-animals-or-plants', 'LORE'),
    ('locate-creature', 'LAND'),
    ('locate-object', 'LORE'),
    ('longstrider', 'LORE'),
    ('mage-armor', 'LORE'),
    ('mage-hand', 'LORE'),
    ('magic-circle', 'LORE'),
    ('magic-missile', 'LORE'),
    ('magic-mouth', 'LORE'),
    ('magic-weapon', 'LORE'),
    ('major-image', 'LORE'),
    ('mass-cure-wounds', 'LIFE'),
    ('mass-healing-word', 'LORE'),
    ('meld-into-stone', 'LAND'),
    ('meld-into-stone', 'LORE'),
    ('mending', 'LORE'),
    ('message', 'LORE'),
    ('minor-illusion', 'LORE'),
    ('mirror-image', 'LAND'),
    ('mirror-image', 'LORE'),
    ('misty-step', 'LAND'),
    ('misty-step', 'LORE'),
    ('moonbeam', 'LORE'),
    ('nondetection', 'LORE'),
    ('pass-without-trace', 'LAND'),
    ('pass-without-trace', 'LORE'),
    ('passwall', 'LAND'),
    ('phantom-steed', 'LORE'),
    ('plant-growth', 'LAND'),
    ('plant-growth', 'LORE'),
    ('prayer-of-healing', 'LORE'),
    ('prestidigitation', 'LORE'),
    ('produce-flame', 'LORE'),
    ('protection-from-energy', 'LAND'),
    ('protection-from-energy', 'LORE'),
    ('protection-from-evil-and-good', 'DEVOTION'),
    ('protection-from-evil-and-good', 'LORE'),
    ('protection-from-poison', 'LORE'),
    ('purify-food-and-drink', 'LORE'),
    ('raise-dead', 'LIFE'),
    ('ray-of-enfeeblement', 'LORE'),
    ('ray-of-frost', 'LORE'),
    ('remove-curse', 'LORE'),
    ('resistance', 'LORE'),
    ('revivify', 'LIFE'),
    ('revivify', 'LORE'),
    ('rope-trick', 'LORE'),
    ('sacred-flame', 'LORE'),
    ('sanctuary', 'DEVOTION'),
    ('sanctuary', 'LORE'),
    ('scorching-ray', 'FIEND'),
    ('scorching-ray', 'LORE'),
    ('scrying', 'LAND'),
    ('see-invisibility', 'LORE'),
    ('sending', 'LORE'),
    ('shatter', 'LORE'),
    ('shield', 'LORE'),
    ('shield-of-faith', 'LORE'),
    ('shillelagh', 'LORE'),
    ('shocking-grasp', 'LORE'),
    ('silence', 'LAND'),
    ('silence', 'LORE'),
    ('silent-image', 'LORE'),
    ('sleep', 'LORE'),
    ('sleet-storm', 'LAND'),
    ('sleet-storm', 'LORE'),
    ('slow', 'LAND'),
    ('slow', 'LORE'),
    ('speak-with-animals', 'LORE'),
    ('speak-with-dead', 'LORE'),
    ('speak-with-plants', 'LORE'),
    ('spider-climb', 'LAND');
INSERT INTO srd_spell_subclasses (spell_key, subclass) VALUES
    ('spider-climb', 'LORE'),
    ('spike-growth', 'LAND'),
    ('spike-growth', 'LORE'),
    ('spirit-guardians', 'LORE'),
    ('spiritual-weapon', 'LIFE'),
    ('spiritual-weapon', 'LORE'),
    ('stinking-cloud', 'FIEND'),
    ('stinking-cloud', 'LAND'),
    ('stinking-cloud', 'LORE'),
    ('stone-shape', 'LAND'),
    ('stoneskin', 'LAND'),
    ('suggestion', 'LORE'),
    ('thaumaturgy', 'LORE'),
    ('thunderwave', 'LORE'),
    ('tiny-hut', 'LORE'),
    ('tongues', 'LORE'),
    ('tree-stride', 'LAND'),
    ('true-strike', 'LORE'),
    ('unseen-servant', 'LORE'),
    ('vampiric-touch', 'LORE'),
    ('wall-of-fire', 'FIEND'),
    ('wall-of-stone', 'LAND'),
    ('warding-bond', 'LORE'),
    ('water-breathing', 'LAND'),
    ('water-breathing', 'LORE'),
    ('water-walk', 'LAND'),
    ('water-walk', 'LORE'),
    ('web', 'LAND'),
    ('web', 'LORE'),
    ('wind-wall', 'LORE'),
    ('zone-of-truth', 'DEVOTION'),
    ('zone-of-truth', 'LORE');

INSERT INTO srd_spell_dice (spell_key, effect, position, damage_type, scaling, level, dice_count, die, bonus, adds_modifier) VALUES
    ('acid-arrow', 'DAMAGE', 0, 'ACID', 'SLOT', 2, 4, 'D4', 0, false),
    ('acid-arrow', 'DAMAGE', 0, 'ACID', 'SLOT', 3, 5, 'D4', 0, false),
    ('acid-arrow', 'DAMAGE', 0, 'ACID', 'SLOT', 4, 6, 'D4', 0, false),
    ('acid-arrow', 'DAMAGE', 0, 'ACID', 'SLOT', 5, 7, 'D4', 0, false),
    ('acid-arrow', 'DAMAGE', 0, 'ACID', 'SLOT', 6, 8, 'D4', 0, false),
    ('acid-arrow', 'DAMAGE', 0, 'ACID', 'SLOT', 7, 9, 'D4', 0, false),
    ('acid-arrow', 'DAMAGE', 0, 'ACID', 'SLOT', 8, 10, 'D4', 0, false),
    ('acid-arrow', 'DAMAGE', 0, 'ACID', 'SLOT', 9, 11, 'D4', 0, false),
    ('acid-splash', 'DAMAGE', 0, 'ACID', 'CHARACTER', 1, 1, 'D6', 0, false),
    ('acid-splash', 'DAMAGE', 0, 'ACID', 'CHARACTER', 5, 2, 'D6', 0, false),
    ('acid-splash', 'DAMAGE', 0, 'ACID', 'CHARACTER', 11, 3, 'D6', 0, false),
    ('acid-splash', 'DAMAGE', 0, 'ACID', 'CHARACTER', 17, 4, 'D6', 0, false),
    ('aid', 'HEALING', 0, NULL, 'SLOT', 2, 0, NULL, 5, false),
    ('aid', 'HEALING', 0, NULL, 'SLOT', 3, 0, NULL, 10, false),
    ('aid', 'HEALING', 0, NULL, 'SLOT', 4, 0, NULL, 15, false),
    ('aid', 'HEALING', 0, NULL, 'SLOT', 5, 0, NULL, 20, false),
    ('aid', 'HEALING', 0, NULL, 'SLOT', 6, 0, NULL, 25, false),
    ('aid', 'HEALING', 0, NULL, 'SLOT', 7, 0, NULL, 30, false),
    ('aid', 'HEALING', 0, NULL, 'SLOT', 8, 0, NULL, 35, false),
    ('aid', 'HEALING', 0, NULL, 'SLOT', 9, 0, NULL, 40, false),
    ('arcane-sword', 'DAMAGE', 0, 'FORCE', 'SLOT', 7, 3, 'D10', 0, false),
    ('black-tentacles', 'DAMAGE', 0, 'BLUDGEONING', 'SLOT', 4, 3, 'D6', 0, false),
    ('blade-barrier', 'DAMAGE', 0, 'SLASHING', 'SLOT', 6, 6, 'D10', 0, false),
    ('blight', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 4, 8, 'D8', 0, false),
    ('blight', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 5, 9, 'D8', 0, false),
    ('blight', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 6, 10, 'D8', 0, false),
    ('blight', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 7, 11, 'D8', 0, false),
    ('blight', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 8, 12, 'D8', 0, false),
    ('blight', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 9, 13, 'D8', 0, false),
    ('branding-smite', 'DAMAGE', 0, 'RADIANT', 'SLOT', 2, 2, 'D6', 0, false),
    ('branding-smite', 'DAMAGE', 0, 'RADIANT', 'SLOT', 3, 3, 'D6', 0, false),
    ('branding-smite', 'DAMAGE', 0, 'RADIANT', 'SLOT', 4, 4, 'D6', 0, false),
    ('branding-smite', 'DAMAGE', 0, 'RADIANT', 'SLOT', 5, 5, 'D6', 0, false),
    ('branding-smite', 'DAMAGE', 0, 'RADIANT', 'SLOT', 6, 6, 'D6', 0, false),
    ('branding-smite', 'DAMAGE', 0, 'RADIANT', 'SLOT', 7, 7, 'D6', 0, false),
    ('branding-smite', 'DAMAGE', 0, 'RADIANT', 'SLOT', 8, 8, 'D6', 0, false),
    ('branding-smite', 'DAMAGE', 0, 'RADIANT', 'SLOT', 9, 9, 'D6', 0, false),
    ('burning-hands', 'DAMAGE', 0, 'FIRE', 'SLOT', 1, 3, 'D6', 0, false),
    ('burning-hands', 'DAMAGE', 0, 'FIRE', 'SLOT', 2, 4, 'D6', 0, false),
    ('burning-hands', 'DAMAGE', 0, 'FIRE', 'SLOT', 3, 5, 'D6', 0, false),
    ('burning-hands', 'DAMAGE', 0, 'FIRE', 'SLOT', 4, 6, 'D6', 0, false),
    ('burning-hands', 'DAMAGE', 0, 'FIRE', 'SLOT', 5, 7, 'D6', 0, false),
    ('burning-hands', 'DAMAGE', 0, 'FIRE', 'SLOT', 6, 8, 'D6', 0, false),
    ('burning-hands', 'DAMAGE', 0, 'FIRE', 'SLOT', 7, 9, 'D6', 0, false),
    ('burning-hands', 'DAMAGE', 0, 'FIRE', 'SLOT', 8, 10, 'D6', 0, false),
    ('burning-hands', 'DAMAGE', 0, 'FIRE', 'SLOT', 9, 11, 'D6', 0, false),
    ('call-lightning', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 3, 3, 'D10', 0, false),
    ('call-lightning', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 4, 4, 'D10', 0, false),
    ('call-lightning', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 5, 5, 'D10', 0, false),
    ('call-lightning', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 6, 6, 'D10', 0, false),
    ('call-lightning', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 7, 7, 'D10', 0, false),
    ('call-lightning', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 8, 8, 'D10', 0, false),
    ('call-lightning', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 9, 9, 'D10', 0, false),
    ('chain-lightning', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 6, 10, 'D8', 0, false),
    ('chill-touch', 'DAMAGE', 0, 'NECROTIC', 'CHARACTER', 1, 1, 'D8', 0, false),
    ('chill-touch', 'DAMAGE', 0, 'NECROTIC', 'CHARACTER', 5, 2, 'D8', 0, false),
    ('chill-touch', 'DAMAGE', 0, 'NECROTIC', 'CHARACTER', 11, 3, 'D8', 0, false),
    ('chill-touch', 'DAMAGE', 0, 'NECROTIC', 'CHARACTER', 17, 4, 'D8', 0, false),
    ('circle-of-death', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 6, 8, 'D6', 0, false),
    ('circle-of-death', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 7, 10, 'D6', 0, false),
    ('circle-of-death', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 8, 12, 'D6', 0, false),
    ('circle-of-death', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 9, 14, 'D6', 0, false),
    ('cloudkill', 'DAMAGE', 0, 'POISON', 'SLOT', 5, 5, 'D8', 0, false),
    ('cloudkill', 'DAMAGE', 0, 'POISON', 'SLOT', 6, 6, 'D8', 0, false),
    ('cloudkill', 'DAMAGE', 0, 'POISON', 'SLOT', 7, 7, 'D8', 0, false),
    ('cloudkill', 'DAMAGE', 0, 'POISON', 'SLOT', 8, 8, 'D8', 0, false),
    ('cloudkill', 'DAMAGE', 0, 'POISON', 'SLOT', 9, 9, 'D8', 0, false),
    ('cone-of-cold', 'DAMAGE', 0, 'COLD', 'SLOT', 5, 8, 'D8', 0, false),
    ('cone-of-cold', 'DAMAGE', 0, 'COLD', 'SLOT', 6, 9, 'D8', 0, false),
    ('cone-of-cold', 'DAMAGE', 0, 'COLD', 'SLOT', 7, 10, 'D8', 0, false),
    ('cone-of-cold', 'DAMAGE', 0, 'COLD', 'SLOT', 8, 11, 'D8', 0, false),
    ('cone-of-cold', 'DAMAGE', 0, 'COLD', 'SLOT', 9, 12, 'D8', 0, false),
    ('control-water', 'DAMAGE', 0, 'BLUDGEONING', 'SLOT', 4, 2, 'D8', 0, false),
    ('cure-wounds', 'HEALING', 0, NULL, 'SLOT', 1, 1, 'D8', 0, true),
    ('cure-wounds', 'HEALING', 0, NULL, 'SLOT', 2, 2, 'D8', 0, true),
    ('cure-wounds', 'HEALING', 0, NULL, 'SLOT', 3, 3, 'D8', 0, true),
    ('cure-wounds', 'HEALING', 0, NULL, 'SLOT', 4, 4, 'D8', 0, true),
    ('cure-wounds', 'HEALING', 0, NULL, 'SLOT', 5, 5, 'D8', 0, true),
    ('cure-wounds', 'HEALING', 0, NULL, 'SLOT', 6, 6, 'D8', 0, true),
    ('cure-wounds', 'HEALING', 0, NULL, 'SLOT', 7, 7, 'D8', 0, true),
    ('cure-wounds', 'HEALING', 0, NULL, 'SLOT', 8, 8, 'D8', 0, true),
    ('cure-wounds', 'HEALING', 0, NULL, 'SLOT', 9, 9, 'D8', 0, true),
    ('delayed-blast-fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 7, 12, 'D6', 0, false),
    ('delayed-blast-fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 8, 13, 'D6', 0, false),
    ('delayed-blast-fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 9, 14, 'D6', 0, false),
    ('dimension-door', 'DAMAGE', 0, 'FORCE', 'SLOT', 4, 4, 'D6', 0, false),
    ('disintegrate', 'DAMAGE', 0, 'FORCE', 'SLOT', 6, 10, 'D6', 40, false),
    ('divine-favor', 'DAMAGE', 0, 'RADIANT', 'SLOT', 1, 1, 'D4', 0, false),
    ('dream', 'DAMAGE', 0, 'PSYCHIC', 'SLOT', 5, 3, 'D6', 0, false),
    ('eldritch-blast', 'DAMAGE', 0, 'FORCE', 'CHARACTER', 1, 1, 'D10', 0, false),
    ('eldritch-blast', 'DAMAGE', 0, 'FORCE', 'CHARACTER', 5, 1, 'D10', 0, false),
    ('eldritch-blast', 'DAMAGE', 0, 'FORCE', 'CHARACTER', 11, 1, 'D10', 0, false),
    ('eldritch-blast', 'DAMAGE', 0, 'FORCE', 'CHARACTER', 17, 1, 'D10', 0, false),
    ('faithful-hound', 'DAMAGE', 0, 'PIERCING', 'SLOT', 4, 4, 'D8', 0, false),
    ('false-life', 'HEALING', 0, NULL, 'SLOT', 1, 1, 'D4', 4, false),
    ('false-life', 'HEALING', 0, NULL, 'SLOT', 2, 1, 'D4', 9, false),
    ('false-life', 'HEALING', 0, NULL, 'SLOT', 3, 1, 'D4', 14, false),
    ('false-life', 'HEALING', 0, NULL, 'SLOT', 4, 1, 'D4', 19, false),
    ('false-life', 'HEALING', 0, NULL, 'SLOT', 5, 1, 'D4', 24, false),
    ('false-life', 'HEALING', 0, NULL, 'SLOT', 6, 1, 'D4', 29, false);
INSERT INTO srd_spell_dice (spell_key, effect, position, damage_type, scaling, level, dice_count, die, bonus, adds_modifier) VALUES
    ('false-life', 'HEALING', 0, NULL, 'SLOT', 7, 1, 'D4', 34, false),
    ('false-life', 'HEALING', 0, NULL, 'SLOT', 8, 1, 'D4', 39, false),
    ('false-life', 'HEALING', 0, NULL, 'SLOT', 9, 1, 'D4', 44, false),
    ('feeblemind', 'DAMAGE', 0, 'PSYCHIC', 'SLOT', 8, 4, 'D6', 0, false),
    ('finger-of-death', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 7, 7, 'D8', 30, false),
    ('fire-bolt', 'DAMAGE', 0, 'FIRE', 'CHARACTER', 1, 1, 'D10', 0, false),
    ('fire-bolt', 'DAMAGE', 0, 'FIRE', 'CHARACTER', 5, 2, 'D10', 0, false),
    ('fire-bolt', 'DAMAGE', 0, 'FIRE', 'CHARACTER', 11, 3, 'D10', 0, false),
    ('fire-bolt', 'DAMAGE', 0, 'FIRE', 'CHARACTER', 17, 4, 'D10', 0, false),
    ('fire-shield', 'DAMAGE', 0, 'FIRE', 'SLOT', 4, 2, 'D8', 0, false),
    ('fire-storm', 'DAMAGE', 0, 'FIRE', 'SLOT', 7, 7, 'D10', 0, false),
    ('fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 3, 8, 'D6', 0, false),
    ('fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 4, 9, 'D6', 0, false),
    ('fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 5, 10, 'D6', 0, false),
    ('fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 6, 11, 'D6', 0, false),
    ('fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 7, 12, 'D6', 0, false),
    ('fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 8, 13, 'D6', 0, false),
    ('fireball', 'DAMAGE', 0, 'FIRE', 'SLOT', 9, 14, 'D6', 0, false),
    ('flame-blade', 'DAMAGE', 0, 'FIRE', 'SLOT', 2, 3, 'D6', 0, false),
    ('flame-blade', 'DAMAGE', 0, 'FIRE', 'SLOT', 4, 4, 'D6', 0, false),
    ('flame-blade', 'DAMAGE', 0, 'FIRE', 'SLOT', 6, 5, 'D6', 0, false),
    ('flame-blade', 'DAMAGE', 0, 'FIRE', 'SLOT', 8, 6, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 0, 'FIRE', 'SLOT', 5, 4, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 0, 'FIRE', 'SLOT', 6, 5, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 0, 'FIRE', 'SLOT', 7, 6, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 0, 'FIRE', 'SLOT', 8, 7, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 0, 'FIRE', 'SLOT', 9, 8, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 1, 'RADIANT', 'SLOT', 5, 4, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 1, 'RADIANT', 'SLOT', 6, 4, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 1, 'RADIANT', 'SLOT', 7, 4, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 1, 'RADIANT', 'SLOT', 8, 4, 'D6', 0, false),
    ('flame-strike', 'DAMAGE', 1, 'RADIANT', 'SLOT', 9, 4, 'D6', 0, false),
    ('flaming-sphere', 'DAMAGE', 0, 'FIRE', 'SLOT', 2, 2, 'D6', 0, false),
    ('flaming-sphere', 'DAMAGE', 0, 'FIRE', 'SLOT', 3, 3, 'D6', 0, false),
    ('flaming-sphere', 'DAMAGE', 0, 'FIRE', 'SLOT', 4, 4, 'D6', 0, false),
    ('flaming-sphere', 'DAMAGE', 0, 'FIRE', 'SLOT', 5, 5, 'D6', 0, false),
    ('flaming-sphere', 'DAMAGE', 0, 'FIRE', 'SLOT', 6, 6, 'D6', 0, false),
    ('flaming-sphere', 'DAMAGE', 0, 'FIRE', 'SLOT', 7, 7, 'D6', 0, false),
    ('flaming-sphere', 'DAMAGE', 0, 'FIRE', 'SLOT', 8, 8, 'D6', 0, false),
    ('flaming-sphere', 'DAMAGE', 0, 'FIRE', 'SLOT', 9, 9, 'D6', 0, false),
    ('freezing-sphere', 'DAMAGE', 0, 'COLD', 'SLOT', 6, 10, 'D6', 0, false),
    ('guardian-of-faith', 'DAMAGE', 0, 'RADIANT', 'SLOT', 4, 0, NULL, 20, false),
    ('guiding-bolt', 'DAMAGE', 0, 'RADIANT', 'SLOT', 1, 4, 'D6', 0, false),
    ('guiding-bolt', 'DAMAGE', 0, 'RADIANT', 'SLOT', 2, 5, 'D6', 0, false),
    ('guiding-bolt', 'DAMAGE', 0, 'RADIANT', 'SLOT', 3, 6, 'D6', 0, false),
    ('guiding-bolt', 'DAMAGE', 0, 'RADIANT', 'SLOT', 4, 7, 'D6', 0, false),
    ('guiding-bolt', 'DAMAGE', 0, 'RADIANT', 'SLOT', 5, 8, 'D6', 0, false),
    ('guiding-bolt', 'DAMAGE', 0, 'RADIANT', 'SLOT', 6, 9, 'D6', 0, false),
    ('guiding-bolt', 'DAMAGE', 0, 'RADIANT', 'SLOT', 7, 10, 'D6', 0, false),
    ('guiding-bolt', 'DAMAGE', 0, 'RADIANT', 'SLOT', 8, 11, 'D6', 0, false),
    ('guiding-bolt', 'DAMAGE', 0, 'RADIANT', 'SLOT', 9, 12, 'D6', 0, false),
    ('harm', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 6, 14, 'D6', 0, false),
    ('heal', 'HEALING', 0, NULL, 'SLOT', 6, 0, NULL, 70, false),
    ('heal', 'HEALING', 0, NULL, 'SLOT', 7, 0, NULL, 80, false),
    ('heal', 'HEALING', 0, NULL, 'SLOT', 8, 0, NULL, 90, false),
    ('heal', 'HEALING', 0, NULL, 'SLOT', 9, 0, NULL, 100, false),
    ('healing-word', 'HEALING', 0, NULL, 'SLOT', 1, 1, 'D4', 0, true),
    ('healing-word', 'HEALING', 0, NULL, 'SLOT', 2, 2, 'D4', 0, true),
    ('healing-word', 'HEALING', 0, NULL, 'SLOT', 3, 3, 'D4', 0, true),
    ('healing-word', 'HEALING', 0, NULL, 'SLOT', 4, 4, 'D4', 0, true),
    ('healing-word', 'HEALING', 0, NULL, 'SLOT', 5, 5, 'D4', 0, true),
    ('healing-word', 'HEALING', 0, NULL, 'SLOT', 6, 6, 'D4', 0, true),
    ('healing-word', 'HEALING', 0, NULL, 'SLOT', 7, 7, 'D4', 0, true),
    ('healing-word', 'HEALING', 0, NULL, 'SLOT', 8, 8, 'D4', 0, true),
    ('healing-word', 'HEALING', 0, NULL, 'SLOT', 9, 9, 'D4', 0, true),
    ('heat-metal', 'DAMAGE', 0, 'FIRE', 'SLOT', 2, 2, 'D8', 0, false),
    ('heat-metal', 'DAMAGE', 0, 'FIRE', 'SLOT', 3, 3, 'D8', 0, false),
    ('heat-metal', 'DAMAGE', 0, 'FIRE', 'SLOT', 4, 4, 'D8', 0, false),
    ('heat-metal', 'DAMAGE', 0, 'FIRE', 'SLOT', 5, 5, 'D8', 0, false),
    ('heat-metal', 'DAMAGE', 0, 'FIRE', 'SLOT', 6, 6, 'D8', 0, false),
    ('heat-metal', 'DAMAGE', 0, 'FIRE', 'SLOT', 7, 7, 'D8', 0, false),
    ('heat-metal', 'DAMAGE', 0, 'FIRE', 'SLOT', 8, 8, 'D8', 0, false),
    ('heat-metal', 'DAMAGE', 0, 'FIRE', 'SLOT', 9, 9, 'D8', 0, false),
    ('hellish-rebuke', 'DAMAGE', 0, 'FIRE', 'SLOT', 1, 2, 'D10', 0, false),
    ('hellish-rebuke', 'DAMAGE', 0, 'FIRE', 'SLOT', 2, 3, 'D10', 0, false),
    ('hellish-rebuke', 'DAMAGE', 0, 'FIRE', 'SLOT', 3, 4, 'D10', 0, false),
    ('hellish-rebuke', 'DAMAGE', 0, 'FIRE', 'SLOT', 4, 5, 'D10', 0, false),
    ('hellish-rebuke', 'DAMAGE', 0, 'FIRE', 'SLOT', 5, 6, 'D10', 0, false),
    ('hellish-rebuke', 'DAMAGE', 0, 'FIRE', 'SLOT', 6, 7, 'D10', 0, false),
    ('hellish-rebuke', 'DAMAGE', 0, 'FIRE', 'SLOT', 7, 8, 'D10', 0, false),
    ('hellish-rebuke', 'DAMAGE', 0, 'FIRE', 'SLOT', 8, 9, 'D10', 0, false),
    ('hellish-rebuke', 'DAMAGE', 0, 'FIRE', 'SLOT', 9, 10, 'D10', 0, false),
    ('ice-storm', 'DAMAGE', 0, 'BLUDGEONING', 'SLOT', 4, 2, 'D8', 0, false),
    ('ice-storm', 'DAMAGE', 0, 'BLUDGEONING', 'SLOT', 5, 3, 'D8', 0, false),
    ('ice-storm', 'DAMAGE', 0, 'BLUDGEONING', 'SLOT', 6, 4, 'D8', 0, false),
    ('ice-storm', 'DAMAGE', 0, 'BLUDGEONING', 'SLOT', 7, 5, 'D8', 0, false),
    ('ice-storm', 'DAMAGE', 0, 'BLUDGEONING', 'SLOT', 8, 6, 'D8', 0, false),
    ('ice-storm', 'DAMAGE', 0, 'BLUDGEONING', 'SLOT', 9, 7, 'D8', 0, false),
    ('ice-storm', 'DAMAGE', 1, 'COLD', 'SLOT', 4, 4, 'D6', 0, false),
    ('ice-storm', 'DAMAGE', 1, 'COLD', 'SLOT', 5, 4, 'D6', 0, false),
    ('ice-storm', 'DAMAGE', 1, 'COLD', 'SLOT', 6, 4, 'D6', 0, false),
    ('ice-storm', 'DAMAGE', 1, 'COLD', 'SLOT', 7, 4, 'D6', 0, false),
    ('ice-storm', 'DAMAGE', 1, 'COLD', 'SLOT', 8, 4, 'D6', 0, false),
    ('ice-storm', 'DAMAGE', 1, 'COLD', 'SLOT', 9, 4, 'D6', 0, false),
    ('incendiary-cloud', 'DAMAGE', 0, 'FIRE', 'SLOT', 8, 10, 'D8', 0, false),
    ('inflict-wounds', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 1, 3, 'D10', 0, false),
    ('inflict-wounds', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 2, 4, 'D10', 0, false),
    ('inflict-wounds', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 3, 5, 'D10', 0, false),
    ('inflict-wounds', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 4, 6, 'D10', 0, false),
    ('inflict-wounds', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 5, 7, 'D10', 0, false);
INSERT INTO srd_spell_dice (spell_key, effect, position, damage_type, scaling, level, dice_count, die, bonus, adds_modifier) VALUES
    ('inflict-wounds', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 6, 8, 'D10', 0, false),
    ('inflict-wounds', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 7, 9, 'D10', 0, false),
    ('inflict-wounds', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 8, 10, 'D10', 0, false),
    ('inflict-wounds', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 9, 11, 'D10', 0, false),
    ('insect-plague', 'DAMAGE', 0, 'PIERCING', 'SLOT', 5, 4, 'D10', 0, false),
    ('insect-plague', 'DAMAGE', 0, 'PIERCING', 'SLOT', 6, 5, 'D10', 0, false),
    ('insect-plague', 'DAMAGE', 0, 'PIERCING', 'SLOT', 7, 6, 'D10', 0, false),
    ('insect-plague', 'DAMAGE', 0, 'PIERCING', 'SLOT', 8, 7, 'D10', 0, false),
    ('insect-plague', 'DAMAGE', 0, 'PIERCING', 'SLOT', 9, 8, 'D10', 0, false),
    ('lightning-bolt', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 3, 8, 'D6', 0, false),
    ('lightning-bolt', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 4, 9, 'D6', 0, false),
    ('lightning-bolt', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 5, 10, 'D6', 0, false),
    ('lightning-bolt', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 6, 11, 'D6', 0, false),
    ('lightning-bolt', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 7, 12, 'D6', 0, false),
    ('lightning-bolt', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 8, 13, 'D6', 0, false),
    ('lightning-bolt', 'DAMAGE', 0, 'LIGHTNING', 'SLOT', 9, 14, 'D6', 0, false),
    ('magic-missile', 'DAMAGE', 0, 'FORCE', 'SLOT', 1, 3, 'D4', 3, false),
    ('magic-missile', 'DAMAGE', 0, 'FORCE', 'SLOT', 2, 4, 'D4', 4, false),
    ('magic-missile', 'DAMAGE', 0, 'FORCE', 'SLOT', 3, 5, 'D4', 5, false),
    ('magic-missile', 'DAMAGE', 0, 'FORCE', 'SLOT', 4, 6, 'D4', 6, false),
    ('magic-missile', 'DAMAGE', 0, 'FORCE', 'SLOT', 5, 7, 'D4', 7, false),
    ('magic-missile', 'DAMAGE', 0, 'FORCE', 'SLOT', 6, 8, 'D4', 8, false),
    ('magic-missile', 'DAMAGE', 0, 'FORCE', 'SLOT', 7, 9, 'D4', 9, false),
    ('magic-missile', 'DAMAGE', 0, 'FORCE', 'SLOT', 8, 10, 'D4', 10, false),
    ('magic-missile', 'DAMAGE', 0, 'FORCE', 'SLOT', 9, 11, 'D4', 11, false),
    ('mass-cure-wounds', 'HEALING', 0, NULL, 'SLOT', 5, 3, 'D8', 0, true),
    ('mass-cure-wounds', 'HEALING', 0, NULL, 'SLOT', 6, 4, 'D8', 0, true),
    ('mass-cure-wounds', 'HEALING', 0, NULL, 'SLOT', 7, 5, 'D8', 0, true),
    ('mass-cure-wounds', 'HEALING', 0, NULL, 'SLOT', 8, 6, 'D8', 0, true),
    ('mass-cure-wounds', 'HEALING', 0, NULL, 'SLOT', 9, 7, 'D8', 0, true),
    ('mass-heal', 'HEALING', 0, NULL, 'SLOT', 9, 0, NULL, 700, false),
    ('mass-healing-word', 'HEALING', 0, NULL, 'SLOT', 3, 1, 'D4', 0, true),
    ('mass-healing-word', 'HEALING', 0, NULL, 'SLOT', 4, 2, 'D4', 0, true),
    ('mass-healing-word', 'HEALING', 0, NULL, 'SLOT', 5, 3, 'D4', 0, true),
    ('mass-healing-word', 'HEALING', 0, NULL, 'SLOT', 6, 4, 'D4', 0, true),
    ('mass-healing-word', 'HEALING', 0, NULL, 'SLOT', 7, 5, 'D4', 0, true),
    ('mass-healing-word', 'HEALING', 0, NULL, 'SLOT', 8, 6, 'D4', 0, true),
    ('mass-healing-word', 'HEALING', 0, NULL, 'SLOT', 9, 7, 'D4', 0, true),
    ('meteor-swarm', 'DAMAGE', 0, 'FIRE', 'SLOT', 9, 20, 'D6', 0, false),
    ('meteor-swarm', 'DAMAGE', 1, 'BLUDGEONING', 'SLOT', 9, 20, 'D6', 0, false),
    ('moonbeam', 'DAMAGE', 0, 'RADIANT', 'SLOT', 2, 2, 'D10', 0, false),
    ('moonbeam', 'DAMAGE', 0, 'RADIANT', 'SLOT', 3, 3, 'D10', 0, false),
    ('moonbeam', 'DAMAGE', 0, 'RADIANT', 'SLOT', 4, 4, 'D10', 0, false),
    ('moonbeam', 'DAMAGE', 0, 'RADIANT', 'SLOT', 5, 5, 'D10', 0, false),
    ('moonbeam', 'DAMAGE', 0, 'RADIANT', 'SLOT', 6, 6, 'D10', 0, false),
    ('moonbeam', 'DAMAGE', 0, 'RADIANT', 'SLOT', 7, 7, 'D10', 0, false),
    ('moonbeam', 'DAMAGE', 0, 'RADIANT', 'SLOT', 8, 8, 'D10', 0, false),
    ('moonbeam', 'DAMAGE', 0, 'RADIANT', 'SLOT', 9, 9, 'D10', 0, false),
    ('phantasmal-killer', 'DAMAGE', 0, 'PSYCHIC', 'SLOT', 4, 4, 'D10', 0, false),
    ('poison-spray', 'DAMAGE', 0, 'POISON', 'CHARACTER', 1, 1, 'D12', 0, false),
    ('poison-spray', 'DAMAGE', 0, 'POISON', 'CHARACTER', 5, 2, 'D12', 0, false),
    ('poison-spray', 'DAMAGE', 0, 'POISON', 'CHARACTER', 11, 3, 'D12', 0, false),
    ('poison-spray', 'DAMAGE', 0, 'POISON', 'CHARACTER', 17, 4, 'D12', 0, false),
    ('prayer-of-healing', 'HEALING', 0, NULL, 'SLOT', 2, 2, 'D8', 0, true),
    ('prayer-of-healing', 'HEALING', 0, NULL, 'SLOT', 3, 3, 'D8', 0, true),
    ('prayer-of-healing', 'HEALING', 0, NULL, 'SLOT', 4, 4, 'D8', 0, true),
    ('prayer-of-healing', 'HEALING', 0, NULL, 'SLOT', 5, 5, 'D8', 0, true),
    ('prayer-of-healing', 'HEALING', 0, NULL, 'SLOT', 6, 6, 'D8', 0, true),
    ('prayer-of-healing', 'HEALING', 0, NULL, 'SLOT', 7, 7, 'D8', 0, true),
    ('prayer-of-healing', 'HEALING', 0, NULL, 'SLOT', 8, 8, 'D8', 0, true),
    ('prayer-of-healing', 'HEALING', 0, NULL, 'SLOT', 9, 9, 'D8', 0, true),
    ('prismatic-spray', 'DAMAGE', 0, NULL, 'SLOT', 7, 10, 'D6', 0, false),
    ('produce-flame', 'DAMAGE', 0, 'FIRE', 'CHARACTER', 1, 1, 'D8', 0, false),
    ('produce-flame', 'DAMAGE', 0, 'FIRE', 'CHARACTER', 5, 2, 'D8', 0, false),
    ('produce-flame', 'DAMAGE', 0, 'FIRE', 'CHARACTER', 11, 3, 'D8', 0, false),
    ('produce-flame', 'DAMAGE', 0, 'FIRE', 'CHARACTER', 17, 4, 'D8', 0, false),
    ('ray-of-frost', 'DAMAGE', 0, 'COLD', 'CHARACTER', 1, 1, 'D8', 0, false),
    ('ray-of-frost', 'DAMAGE', 0, 'COLD', 'CHARACTER', 5, 2, 'D8', 0, false),
    ('ray-of-frost', 'DAMAGE', 0, 'COLD', 'CHARACTER', 11, 3, 'D8', 0, false),
    ('ray-of-frost', 'DAMAGE', 0, 'COLD', 'CHARACTER', 17, 4, 'D8', 0, false),
    ('regenerate', 'HEALING', 0, NULL, 'SLOT', 7, 4, 'D8', 15, false),
    ('sacred-flame', 'DAMAGE', 0, 'RADIANT', 'CHARACTER', 1, 1, 'D8', 0, false),
    ('sacred-flame', 'DAMAGE', 0, 'RADIANT', 'CHARACTER', 5, 2, 'D8', 0, false),
    ('sacred-flame', 'DAMAGE', 0, 'RADIANT', 'CHARACTER', 11, 3, 'D8', 0, false),
    ('sacred-flame', 'DAMAGE', 0, 'RADIANT', 'CHARACTER', 17, 4, 'D8', 0, false),
    ('scorching-ray', 'DAMAGE', 0, 'FIRE', 'SLOT', 2, 2, 'D6', 0, false),
    ('shatter', 'DAMAGE', 0, 'THUNDER', 'SLOT', 2, 3, 'D8', 0, false),
    ('shatter', 'DAMAGE', 0, 'THUNDER', 'SLOT', 3, 4, 'D8', 0, false),
    ('shatter', 'DAMAGE', 0, 'THUNDER', 'SLOT', 4, 5, 'D8', 0, false),
    ('shatter', 'DAMAGE', 0, 'THUNDER', 'SLOT', 5, 6, 'D8', 0, false),
    ('shatter', 'DAMAGE', 0, 'THUNDER', 'SLOT', 6, 7, 'D8', 0, false),
    ('shatter', 'DAMAGE', 0, 'THUNDER', 'SLOT', 7, 8, 'D8', 0, false),
    ('shatter', 'DAMAGE', 0, 'THUNDER', 'SLOT', 8, 9, 'D8', 0, false),
    ('shatter', 'DAMAGE', 0, 'THUNDER', 'SLOT', 9, 10, 'D8', 0, false),
    ('shocking-grasp', 'DAMAGE', 0, 'LIGHTNING', 'CHARACTER', 1, 1, 'D8', 0, false),
    ('shocking-grasp', 'DAMAGE', 0, 'LIGHTNING', 'CHARACTER', 5, 2, 'D8', 0, false),
    ('shocking-grasp', 'DAMAGE', 0, 'LIGHTNING', 'CHARACTER', 11, 3, 'D8', 0, false),
    ('shocking-grasp', 'DAMAGE', 0, 'LIGHTNING', 'CHARACTER', 17, 4, 'D8', 0, false),
    ('spiritual-weapon', 'DAMAGE', 0, 'FORCE', 'SLOT', 2, 1, 'D8', 0, true),
    ('spiritual-weapon', 'DAMAGE', 0, 'FORCE', 'SLOT', 3, 1, 'D8', 0, true),
    ('spiritual-weapon', 'DAMAGE', 0, 'FORCE', 'SLOT', 4, 2, 'D8', 0, true),
    ('spiritual-weapon', 'DAMAGE', 0, 'FORCE', 'SLOT', 5, 2, 'D8', 0, true),
    ('spiritual-weapon', 'DAMAGE', 0, 'FORCE', 'SLOT', 6, 3, 'D8', 0, true),
    ('spiritual-weapon', 'DAMAGE', 0, 'FORCE', 'SLOT', 7, 3, 'D8', 0, true),
    ('spiritual-weapon', 'DAMAGE', 0, 'FORCE', 'SLOT', 8, 4, 'D8', 0, true),
    ('spiritual-weapon', 'DAMAGE', 0, 'FORCE', 'SLOT', 9, 4, 'D8', 0, true),
    ('storm-of-vengeance', 'DAMAGE', 0, 'THUNDER', 'SLOT', 9, 2, 'D6', 0, false),
    ('sunbeam', 'DAMAGE', 0, 'RADIANT', 'SLOT', 6, 6, 'D8', 0, false),
    ('sunburst', 'DAMAGE', 0, 'RADIANT', 'SLOT', 8, 12, 'D6', 0, false),
    ('thunderwave', 'DAMAGE', 0, 'THUNDER', 'SLOT', 1, 2, 'D8', 0, false);
INSERT INTO srd_spell_dice (spell_key, effect, position, damage_type, scaling, level, dice_count, die, bonus, adds_modifier) VALUES
    ('thunderwave', 'DAMAGE', 0, 'THUNDER', 'SLOT', 2, 3, 'D8', 0, false),
    ('thunderwave', 'DAMAGE', 0, 'THUNDER', 'SLOT', 3, 4, 'D8', 0, false),
    ('thunderwave', 'DAMAGE', 0, 'THUNDER', 'SLOT', 4, 5, 'D8', 0, false),
    ('thunderwave', 'DAMAGE', 0, 'THUNDER', 'SLOT', 5, 6, 'D8', 0, false),
    ('thunderwave', 'DAMAGE', 0, 'THUNDER', 'SLOT', 6, 7, 'D8', 0, false),
    ('thunderwave', 'DAMAGE', 0, 'THUNDER', 'SLOT', 7, 8, 'D8', 0, false),
    ('thunderwave', 'DAMAGE', 0, 'THUNDER', 'SLOT', 8, 9, 'D8', 0, false),
    ('thunderwave', 'DAMAGE', 0, 'THUNDER', 'SLOT', 9, 10, 'D8', 0, false),
    ('vampiric-touch', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 3, 3, 'D6', 0, false),
    ('vampiric-touch', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 4, 4, 'D6', 0, false),
    ('vampiric-touch', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 5, 5, 'D6', 0, false),
    ('vampiric-touch', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 6, 6, 'D6', 0, false),
    ('vampiric-touch', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 7, 7, 'D6', 0, false),
    ('vampiric-touch', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 8, 8, 'D6', 0, false),
    ('vampiric-touch', 'DAMAGE', 0, 'NECROTIC', 'SLOT', 9, 9, 'D6', 0, false),
    ('vicious-mockery', 'DAMAGE', 0, 'PSYCHIC', 'CHARACTER', 1, 1, 'D4', 0, false),
    ('vicious-mockery', 'DAMAGE', 0, 'PSYCHIC', 'CHARACTER', 5, 2, 'D4', 0, false),
    ('vicious-mockery', 'DAMAGE', 0, 'PSYCHIC', 'CHARACTER', 11, 3, 'D4', 0, false),
    ('vicious-mockery', 'DAMAGE', 0, 'PSYCHIC', 'CHARACTER', 17, 4, 'D4', 0, false),
    ('wall-of-fire', 'DAMAGE', 0, 'FIRE', 'SLOT', 4, 5, 'D8', 0, false),
    ('wall-of-ice', 'DAMAGE', 0, 'COLD', 'SLOT', 6, 10, 'D6', 0, false),
    ('wall-of-ice', 'DAMAGE', 0, 'COLD', 'SLOT', 7, 12, 'D6', 0, false),
    ('wall-of-ice', 'DAMAGE', 0, 'COLD', 'SLOT', 8, 14, 'D6', 0, false),
    ('wall-of-ice', 'DAMAGE', 0, 'COLD', 'SLOT', 9, 16, 'D6', 0, false),
    ('wall-of-thorns', 'DAMAGE', 0, 'PIERCING', 'SLOT', 6, 7, 'D8', 0, false),
    ('wall-of-thorns', 'DAMAGE', 0, 'PIERCING', 'SLOT', 7, 8, 'D8', 0, false),
    ('wall-of-thorns', 'DAMAGE', 0, 'PIERCING', 'SLOT', 8, 9, 'D8', 0, false),
    ('wall-of-thorns', 'DAMAGE', 0, 'PIERCING', 'SLOT', 9, 10, 'D8', 0, false),
    ('wind-wall', 'DAMAGE', 0, 'BLUDGEONING', 'SLOT', 3, 3, 'D8', 0, false);

INSERT INTO srd_features (key, name, character_class, subclass, level, description, parent_key) VALUES
    ('action-surge-1-use', 'Action Surge (1 use)', 'FIGHTER', NULL, 2, 'Starting at 2nd level, you can push yourself beyond your normal limits for a moment. On your turn, you can take one additional action on top of your regular action and a possible bonus action.

Once you use this feature, you must finish a short or long rest before you can use it again. Starting at 17th level, you can use it twice before a rest, but only once on the same turn.', NULL),
    ('action-surge-2-uses', 'Action Surge (2 uses)', 'FIGHTER', NULL, 17, 'Starting at 2nd level, you can push yourself beyond your normal limits for a moment. On your turn, you can take one additional action on top of your regular action and a possible bonus action.

Once you use this feature, you must finish a short or long rest before you can use it again. Starting at 17th level, you can use it twice before a rest, but only once on the same turn.', NULL),
    ('additional-fighting-style', 'Additional Fighting Style', 'FIGHTER', 'CHAMPION', 10, 'At 10th level, you can choose a second option from the Fighting Style class feature.', NULL),
    ('additional-magical-secrets', 'Additional Magical Secrets', 'BARD', 'LORE', 6, 'At 6th level, you learn two spells of your choice from any class. A spell you choose must be of a level you can cast, as shown on the Bard table, or a cantrip. The chosen spells count as bard spells for you but don''t count against the number of bard spells you know.', NULL),
    ('arcane-recovery', 'Arcane Recovery', 'WIZARD', NULL, 1, 'You have learned to regain some of your magical energy by studying your spellbook. Once per day when you finish a short rest, you can choose expended spell slots to recover. The spell slots can have a combined level that is equal to or less than half your wizard level (rounded up), and none of the slots can be 6th level or higher.

For example, if you''re a 4th-level wizard, you can recover up to two levels worth of spell slots. You can recover either a 2nd-level spell slot or two 1st-level spell slots.', NULL),
    ('arcane-tradition', 'Arcane Tradition', 'WIZARD', NULL, 2, 'When you reach 2nd level, you choose an arcane tradition, shaping your practice of magic through one of eight schools, such as Evocation.

Your choice grants you features at 2nd level and again at 6th, 10th, and 14th level.', NULL),
    ('arcane-tradition-improvement-1', 'Arcane Tradition feature', 'WIZARD', NULL, 6, 'When you reach 2nd level, you choose an arcane tradition, shaping your practice of magic through one of eight schools, such as Evocation.

Your choice grants you features at 2nd level and again at 6th, 10th, and 14th level.', NULL),
    ('arcane-tradition-improvement-2', 'Arcane Tradition feature', 'WIZARD', NULL, 10, 'When you reach 2nd level, you choose an arcane tradition, shaping your practice of magic through one of eight schools, such as Evocation.

Your choice grants you features at 2nd level and again at 6th, 10th, and 14th level.', NULL),
    ('arcane-tradition-improvement-3', 'Arcane Tradition feature', 'WIZARD', NULL, 14, 'When you reach 2nd level, you choose an arcane tradition, shaping your practice of magic through one of eight schools, such as Evocation.

Your choice grants you features at 2nd level and again at 6th, 10th, and 14th level.', NULL),
    ('archdruid', 'Archdruid', 'DRUID', NULL, 20, 'At 20th level, you can use your Wild Shape an unlimited number of times.

Additionally, you can ignore the verbal and somatic components of your druid spells, as well as any material components that lack a cost and aren''t consumed by a spell. You gain this benefit in both your normal shape and your beast shape from Wild Shape.', NULL),
    ('aura-improvements', 'Aura improvements', 'PALADIN', NULL, 18, 'At 18th level, the range of your auras increase to 30 feet.', NULL),
    ('aura-of-courage', 'Aura of Courage', 'PALADIN', NULL, 10, 'Starting at 10th level, you and friendly creatures within 10 feet of you can''t be frightened while you are conscious.

At 18th level, the range of this aura increases to 30 feet.', NULL),
    ('aura-of-devotion', 'Aura of Devotion', 'PALADIN', 'DEVOTION', 7, 'Starting at 7th level, you and friendly creatures within 10 feet of you can''t be charmed while you are conscious.

At 18th level, the range of this aura increases to 30 feet.', NULL),
    ('aura-of-protection', 'Aura of Protection', 'PALADIN', NULL, 6, 'Starting at 6th level, whenever you or a friendly creature within 10 feet of you must make a saving throw, the creature gains a bonus to the saving throw equal to your Charisma modifier (with a minimum bonus of +1). You must be conscious to grant this bonus.

At 18th level, the range of this aura increases to 30 feet.', NULL),
    ('barbarian-ability-score-improvement-1', 'Ability Score Improvement', 'BARBARIAN', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('barbarian-ability-score-improvement-2', 'Ability Score Improvement', 'BARBARIAN', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('barbarian-ability-score-improvement-3', 'Ability Score Improvement', 'BARBARIAN', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('barbarian-ability-score-improvement-4', 'Ability Score Improvement', 'BARBARIAN', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('barbarian-ability-score-improvement-5', 'Ability Score Improvement', 'BARBARIAN', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('barbarian-extra-attack', 'Extra Attack', 'BARBARIAN', NULL, 5, 'Beginning at 5th level, you can attack twice, instead of once, whenever you take the Attack action on your turn.', NULL),
    ('barbarian-unarmored-defense', 'Unarmored Defense', 'BARBARIAN', NULL, 1, 'While you are not wearing any armor, your Armor Class equals 10 + your Dexterity modifier + your Constitution modifier. You can use a shield and still gain this benefit.', NULL),
    ('bard-ability-score-improvement-1', 'Ability Score Improvement', 'BARD', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('bard-ability-score-improvement-2', 'Ability Score Improvement', 'BARD', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('bard-ability-score-improvement-3', 'Ability Score Improvement', 'BARD', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('bard-ability-score-improvement-4', 'Ability Score Improvement', 'BARD', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('bard-ability-score-improvement-5', 'Ability Score Improvement', 'BARD', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('bard-college', 'Bard College', 'BARD', NULL, 3, 'At 3rd level, you delve into the advanced techniques of a bard college of your choice, such as the College of Lore. Your choice grants you features at 3rd level and again at 6th and 14th level.', NULL),
    ('bard-college-improvement-1', 'Bard College feature', 'BARD', NULL, 6, 'At 3rd level, you delve into the advanced techniques of a bard college of your choice, such as the College of Lore. Your choice grants you features at 3rd level and again at 6th and 14th level.', NULL),
    ('bard-college-improvement-2', 'Bard College feature', 'BARD', NULL, 14, 'At 3rd level, you delve into the advanced techniques of a bard college of your choice, such as the College of Lore. Your choice grants you features at 3rd level and again at 6th and 14th level.', NULL),
    ('bard-expertise-1', 'Expertise', 'BARD', NULL, 3, 'At 3rd level, choose two of your skill proficiencies. Your proficiency bonus is doubled for any ability check you make that uses either of the chosen proficiencies. At 10th level, you can choose another two skill proficiencies to gain this benefit.', NULL),
    ('bard-expertise-2', 'Expertise', 'BARD', NULL, 10, 'At 3rd level, choose two of your skill proficiencies. Your proficiency bonus is doubled for any ability check you make that uses either of the chosen proficiencies. At 10th level, you can choose another two skill proficiencies to gain this benefit.', NULL),
    ('bardic-inspiration-d10', 'Bardic Inspiration (d10)', 'BARD', NULL, 10, 'You can inspire others through stirring words or music. To do so, you use a bonus action on your turn to choose one creature other than yourself within 60 feet of you who can hear you. That creature gains one Bardic Inspiration die, a d6. Once within the next 10 minutes, the creature can roll the die and add the number rolled to one ability check, attack roll, or saving throw it makes. The creature can wait until after it rolls the d20 before deciding to use the Bardic Inspiration die, but must decide before the GM says whether the roll succeeds or fails. Once the Bardic Inspiration die is rolled, it is lost. A creature can have only one Bardic Inspiration die at a time.

You can use this feature a number of times equal to your Charisma modifier (a minimum of once). You regain any expended uses when you finish a long rest. 

Your Bardic Inspiration die changes when you reach certain levels in this class. The die becomes a d8 at 5th level, a d10 at 10th level, and a d12 at 15th level.', NULL),
    ('bardic-inspiration-d12', 'Bardic Inspiration (d12)', 'BARD', NULL, 15, 'You can inspire others through stirring words or music. To do so, you use a bonus action on your turn to choose one creature other than yourself within 60 feet of you who can hear you. That creature gains one Bardic Inspiration die, a d6. Once within the next 10 minutes, the creature can roll the die and add the number rolled to one ability check, attack roll, or saving throw it makes. The creature can wait until after it rolls the d20 before deciding to use the Bardic Inspiration die, but must decide before the GM says whether the roll succeeds or fails. Once the Bardic Inspiration die is rolled, it is lost. A creature can have only one Bardic Inspiration die at a time.

You can use this feature a number of times equal to your Charisma modifier (a minimum of once). You regain any expended uses when you finish a long rest. 

Your Bardic Inspiration die changes when you reach certain levels in this class. The die becomes a d8 at 5th level, a d10 at 10th level, and a d12 at 15th level.', NULL),
    ('bardic-inspiration-d6', 'Bardic Inspiration (d6)', 'BARD', NULL, 1, 'You can inspire others through stirring words or music. To do so, you use a bonus action on your turn to choose one creature other than yourself within 60 feet of you who can hear you. That creature gains one Bardic Inspiration die, a d6. Once within the next 10 minutes, the creature can roll the die and add the number rolled to one ability check, attack roll, or saving throw it makes. The creature can wait until after it rolls the d20 before deciding to use the Bardic Inspiration die, but must decide before the GM says whether the roll succeeds or fails. Once the Bardic Inspiration die is rolled, it is lost. A creature can have only one Bardic Inspiration die at a time.

You can use this feature a number of times equal to your Charisma modifier (a minimum of once). You regain any expended uses when you finish a long rest. 

Your Bardic Inspiration die changes when you reach certain levels in this class. The die becomes a d8 at 5th level, a d10 at 10th level, and a d12 at 15th level.', NULL),
    ('bardic-inspiration-d8', 'Bardic Inspiration (d8)', 'BARD', NULL, 5, 'You can inspire others through stirring words or music. To do so, you use a bonus action on your turn to choose one creature other than yourself within 60 feet of you who can hear you. That creature gains one Bardic Inspiration die, a d6. Once within the next 10 minutes, the creature can roll the die and add the number rolled to one ability check, attack roll, or saving throw it makes. The creature can wait until after it rolls the d20 before deciding to use the Bardic Inspiration die, but must decide before the GM says whether the roll succeeds or fails. Once the Bardic Inspiration die is rolled, it is lost. A creature can have only one Bardic Inspiration die at a time.

You can use this feature a number of times equal to your Charisma modifier (a minimum of once). You regain any expended uses when you finish a long rest. 

Your Bardic Inspiration die changes when you reach certain levels in this class. The die becomes a d8 at 5th level, a d10 at 10th level, and a d12 at 15th level.', NULL),
    ('beast-spells', 'Beast Spells', 'DRUID', NULL, 18, 'Beginning at 18th level, you can cast many of your druid spells in any shape you assume using Wild Shape. You can perform the somatic and verbal components of a druid spell while in a beast shape, but you aren''t able to provide material components.', NULL),
    ('blessed-healer', 'Blessed Healer', 'CLERIC', 'LIFE', 6, 'Beginning at 6th level, the healing spells you cast on others heal you as well. When you cast a spell of 1st level or higher that restores hit points to a creature other than you, you regain hit points equal to 2 + the spell''s level.', NULL),
    ('blindsense', 'Blindsense', 'ROGUE', NULL, 14, 'Starting at 14th level, if you are able to hear, you are aware of the location of any hidden or invisible creature within 10 feet of you.', NULL),
    ('bonus-cantrip', 'Bonus Cantrip', 'DRUID', 'LAND', 2, 'When you choose this circle at 2nd level, you learn one additional druid cantrip of your choice.', NULL),
    ('bonus-proficiencies', 'Bonus Proficiencies', 'BARD', 'LORE', 3, 'When you join the College of Lore at 3rd level, you gain proficiency with three skills of your choice.', NULL),
    ('bonus-proficiency', 'Bonus Proficiency', 'CLERIC', 'LIFE', 1, 'When you choose this domain at 1st level, you gain proficiency with heavy armor.', NULL),
    ('brutal-critical-1-die', 'Brutal Critical (1 die)', 'BARBARIAN', NULL, 9, 'Beginning at 9th level, you can roll one additional weapon damage die when determining the extra damage for a critical hit with a melee attack. This increases to two additional dice at 13th level and three additional dice at 17th level.', NULL),
    ('brutal-critical-2-dice', 'Brutal Critical (2 dice)', 'BARBARIAN', NULL, 13, 'Beginning at 9th level, you can roll one additional weapon damage die when determining the extra damage for a critical hit with a melee attack. This increases to two additional dice at 13th level and three additional dice at 17th level.', NULL),
    ('brutal-critical-3-dice', 'Brutal Critical (3 dice)', 'BARBARIAN', NULL, 17, 'Beginning at 9th level, you can roll one additional weapon damage die when determining the extra damage for a critical hit with a melee attack. This increases to two additional dice at 13th level and three additional dice at 17th level.', NULL),
    ('channel-divinity', 'Channel Divinity', 'PALADIN', NULL, 3, 'Your oath allows you to channel divine energy to fuel magical effects. Each Channel Divinity option provided by your oath explains how to use it.

When you use your Channel Divinity, you choose which option to use. You must then finish a short or long rest to use your Channel Divinity again.

Some Channel Divinity effects require saving throws. When you use such an effect from this class, the DC equals your paladin spell save DC.', NULL),
    ('channel-divinity-1-rest', 'Channel Divinity (1/rest)', 'CLERIC', NULL, 2, 'At 2nd level, you gain the ability to channel divine energy directly from your deity, using that energy to fuel magical effects. You start with two such effects: Turn Undead and an effect determined by your domain. Some domains grant you additional effects as you advance in levels, as noted in the domain description.

When you use your Channel Divinity, you choose which effect to create. You must then finish a short or long rest to use your Channel Divinity again.

Some Channel Divinity effects require saving throws. When you use such an effect from this class, the DC equals your cleric spell save DC.

Beginning at 6th level, you can use your Channel Divinity twice between rests, and beginning at 18th level, you can use it three times between rests. When you finish a short or long rest, you regain your expended uses.', NULL),
    ('channel-divinity-2-rest', 'Channel Divinity (2/rest)', 'CLERIC', NULL, 6, 'Beginning at 6th level, you can use your Channel Divinity twice between rests, and beginning at 18th level, you can use it three times between rests. When you finish a short or long rest, you regain your expended uses.', NULL),
    ('channel-divinity-3-rest', 'Channel Divinity (3/rest)', 'CLERIC', NULL, 18, 'Beginning at 6th level, you can use your Channel Divinity twice between rests, and beginning at 18th level, you can use it three times between rests. When you finish a short or long rest, you regain your expended uses.', NULL),
    ('channel-divinity-preserve-life', 'Channel Divinity: Preserve Life', 'CLERIC', 'LIFE', 2, 'Starting at 2nd level, you can use your Channel Divinity to heal the badly injured.

As an action, you present your holy symbol and evoke healing energy that can restore a number of hit points equal to five times your cleric level.

Choose any creatures within 30 feet of you, and divide those hit points among them. This feature can restore a creature to no more than half of its hit point maximum. You can''t use this feature on an undead or a construct.', NULL),
    ('channel-divinity-sacred-weapon', 'Channel Divinity: Sacred Weapon', 'PALADIN', 'DEVOTION', 3, 'As an action, you can imbue one weapon that you are holding with positive energy, using your Channel Divinity. For 1 minute, you add your Charisma modifier to attack rolls made with that weapon (with a minimum bonus of +1). The weapon also emits bright light in a 20-foot radius and dim light 20 feet beyond that. If the weapon is not already magical, it becomes magical for the duration.

You can end this effect on your turn as part of any other action. If you are no longer holding or carrying this weapon, or if you fall unconscious, this effect ends.', NULL),
    ('channel-divinity-turn-the-unholy', 'Channel Divinity: Turn the Unholy', 'PALADIN', 'DEVOTION', 3, 'As an action, you present your holy symbol and speak a prayer censuring fiends and undead, using your Channel Divinity. Each fiend or undead that can see or hear you within 30 feet of you must make a Wisdom saving throw. If the creature fails its saving throw, it is turned for 1 minute or until it takes damage.

A turned creature must spend its turns trying to move as far away from you as it can, and it can''t willingly move to a space within 30 feet of you. It also can''t take reactions. For its action, it can use only the Dash action or try to escape from an effect that prevents it from moving. If there''s nowhere to move, the creature can use the Dodge action.', NULL),
    ('channel-divinity-turn-undead', 'Channel Divinity: Turn Undead', 'CLERIC', NULL, 2, 'As an action, you present your holy symbol and speak a prayer censuring the undead. Each undead that can see or hear you within 30 feet of you must make a Wisdom saving throw. If the creature fails its saving throw, it is turned for 1 minute or until it takes any damage.

A turned creature must spend its turns trying to move as far away from you as it can, and it can''t willingly move to a space within 30 feet of you. It also can''t take reactions. For its action, it can use only the Dash action or try to escape from an effect that prevents it from moving. If there''s nowhere to move, the creature can use the Dodge action.', NULL),
    ('circle-of-the-land', 'Circle of the Land', 'DRUID', 'LAND', 2, 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', NULL),
    ('circle-spells-1', 'Circle Spells', 'DRUID', 'LAND', 3, 'Your mystical connection to the land infuses you with the ability to cast certain spells. At 3rd, 5th, 7th, and 9th level you gain access to circle spells connected to the land where you became a druid.

Choose that land--arctic, coast, desert, forest, grassland, mountain, or swamp--and consult the associated list of spells.

Once you gain access to a circle spell, you always have it prepared, and it doesn''t count against the number of spells you can prepare each day. If you gain access to a spell that doesn''t appear on the druid spell list, the spell is nonetheless a druid spell for you.', NULL),
    ('circle-spells-2', 'Circle Spells', 'DRUID', 'LAND', 5, 'Your mystical connection to the land infuses you with the ability to cast certain spells. At 3rd, 5th, 7th, and 9th level you gain access to circle spells connected to the land where you became a druid.

Choose that land--arctic, coast, desert, forest, grassland, mountain, or swamp--and consult the associated list of spells.

Once you gain access to a circle spell, you always have it prepared, and it doesn''t count against the number of spells you can prepare each day. If you gain access to a spell that doesn''t appear on the druid spell list, the spell is nonetheless a druid spell for you.', NULL),
    ('circle-spells-3', 'Circle Spells', 'DRUID', 'LAND', 7, 'Your mystical connection to the land infuses you with the ability to cast certain spells. At 3rd, 5th, 7th, and 9th level you gain access to circle spells connected to the land where you became a druid.

Choose that land--arctic, coast, desert, forest, grassland, mountain, or swamp--and consult the associated list of spells.

Once you gain access to a circle spell, you always have it prepared, and it doesn''t count against the number of spells you can prepare each day. If you gain access to a spell that doesn''t appear on the druid spell list, the spell is nonetheless a druid spell for you.', NULL),
    ('circle-spells-4', 'Circle Spells', 'DRUID', 'LAND', 9, 'Your mystical connection to the land infuses you with the ability to cast certain spells. At 3rd, 5th, 7th, and 9th level you gain access to circle spells connected to the land where you became a druid.

Choose that land--arctic, coast, desert, forest, grassland, mountain, or swamp--and consult the associated list of spells.

Once you gain access to a circle spell, you always have it prepared, and it doesn''t count against the number of spells you can prepare each day. If you gain access to a spell that doesn''t appear on the druid spell list, the spell is nonetheless a druid spell for you.', NULL),
    ('cleansing-touch', 'Cleansing Touch', 'PALADIN', NULL, 14, 'Beginning at 14th level, you can use your action to end one spell on yourself or on one willing creature that you touch.

You can use this feature a number of times equal to your Charisma modifier (a minimum of once). You regain expended uses when you finish a long rest.', NULL),
    ('cleric-ability-score-improvement-1', 'Ability Score Improvement', 'CLERIC', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('cleric-ability-score-improvement-2', 'Ability Score Improvement', 'CLERIC', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('cleric-ability-score-improvement-3', 'Ability Score Improvement', 'CLERIC', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('cleric-ability-score-improvement-4', 'Ability Score Improvement', 'CLERIC', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('cleric-ability-score-improvement-5', 'Ability Score Improvement', 'CLERIC', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('countercharm', 'Countercharm', 'BARD', NULL, 6, 'At 6th level, you gain the ability to use musical notes or words of power to disrupt mind-influencing effects. As an action, you can start a performance that lasts until the end of your next turn. During that time, you and any friendly creatures within 30 feet of you have advantage on saving throws against being frightened or charmed. A creature must be able to hear you to gain this benefit. The performance ends early if you are incapacitated or silenced or if you voluntarily end it (no action required).', NULL),
    ('cunning-action', 'Cunning Action', 'ROGUE', NULL, 2, 'Starting at 2nd level, your quick thinking and agility allow you to move and act quickly. You can take a bonus action on each of your turns in combat. This action can be used only to take the Dash, Disengage, or Hide action.', NULL),
    ('cutting-words', 'Cutting Words', 'BARD', 'LORE', 3, 'Also at 3rd level, you learn how to use your wit to distract, confuse, and otherwise sap the confidence and competence of others.

When a creature that you can see within 60 feet of you makes an attack roll, an ability check, or a damage roll, you can use your reaction to expend one of your uses of Bardic Inspiration, rolling a Bardic Inspiration die and subtracting the number rolled from the creature''s roll.

You can choose to use this feature after the creature makes its roll, but before the GM determines whether the attack roll or ability check succeeds or fails, or before the creature deals its damage. The creature is immune if it can''t hear you or if it''s immune to being charmed.', NULL),
    ('danger-sense', 'Danger Sense', 'BARBARIAN', NULL, 2, 'At 2nd level, you gain an uncanny sense of when things nearby aren''t as they should be, giving you an edge when you dodge away from danger. You have advantage on Dexterity saving throws against effects that you can see, such as traps and spells. To gain this benefit, you can''t be blinded, deafened, or incapacitated.', NULL),
    ('dark-ones-blessing', 'Dark One''s Blessing', 'WARLOCK', 'FIEND', 1, 'Starting at 1st level, when you reduce a hostile creature to 0 hit points, you gain temporary hit points equal to your Charisma modifier + your warlock level (minimum of 1).', NULL),
    ('dark-ones-own-luck', 'Dark One''s Own Luck', 'WARLOCK', 'FIEND', 6, 'Starting at 6th level, you can call on your patron to alter fate in your favor. When you make an ability check or a saving throw, you can use this feature to add a d10 to your roll. You can do so after seeing the initial roll but before any of the roll''s effects occur.

Once you use this feature, you can''t use it again until you finish a short or long rest.', NULL),
    ('defensive-tactics', 'Defensive Tactics', 'RANGER', 'HUNTER', 7, 'At 7th level, you gain one of the following features of your choice.

Escape the Horde

Multiattack Defense

Steel Will', NULL),
    ('deflect-missiles', 'Deflect Missiles', 'MONK', NULL, 3, 'Starting at 3rd level, you can use your reaction to deflect or catch the missile when you are hit by a ranged weapon attack. When you do so, the damage you take from the attack is reduced by 1d10 + your Dexterity modifier + your monk level.

If you reduce the damage to 0, you can catch the missile if it is small enough for you to hold in one hand and you have at least one hand free. If you catch a missile in this way, you can spend 1 ki point to make a ranged attack with the weapon or piece of ammunition you just caught, as part of the same reaction. You make this attack with proficiency, regardless of your weapon proficiencies, and the missile counts as a monk weapon for the attack, which has a normal range of 20 feet and a long range of 60 feet.', NULL),
    ('destroy-undead-cr-1-2-or-below', 'Destroy Undead (CR 1/2 or below)', 'CLERIC', NULL, 5, 'Starting at 5th level, when an undead fails its saving throw against your Turn Undead feature, the creature is instantly destroyed if its challenge rating is at or below a certain threshold.', NULL),
    ('destroy-undead-cr-1-or-below', 'Destroy Undead (CR 1 or below)', 'CLERIC', NULL, 8, 'Starting at 5th level, when an undead fails its saving throw against your Turn Undead feature, the creature is instantly destroyed if its challenge rating is at or below a certain threshold.', NULL),
    ('destroy-undead-cr-2-or-below', 'Destroy Undead (CR 2 or below)', 'CLERIC', NULL, 11, 'Starting at 5th level, when an undead fails its saving throw against your Turn Undead feature, the creature is instantly destroyed if its challenge rating is at or below a certain threshold.', NULL),
    ('destroy-undead-cr-3-or-below', 'Destroy Undead (CR 3 or below)', 'CLERIC', NULL, 14, 'Starting at 5th level, when an undead fails its saving throw against your Turn Undead feature, the creature is instantly destroyed if its challenge rating is at or below a certain threshold.', NULL),
    ('destroy-undead-cr-4-or-below', 'Destroy Undead (CR 4 or below)', 'CLERIC', NULL, 17, 'Starting at 5th level, when an undead fails its saving throw against your Turn Undead feature, the creature is instantly destroyed if its challenge rating is at or below a certain threshold.', NULL),
    ('diamond-soul', 'Diamond Soul', 'MONK', NULL, 14, 'Beginning at 14th level, your mastery of ki grants you proficiency in all saving throws.

Additionally, whenever you make a saving throw and fail, you can spend 1 ki point to reroll it and take the second result.', NULL),
    ('disciple-of-life', 'Disciple of Life', 'CLERIC', 'LIFE', 1, 'Also starting at 1st level, your healing spells are more effective. Whenever you use a spell of 1st level or higher to restore hit points to a creature, the creature regains additional hit points equal to 2 + the spell''s level.', NULL),
    ('divine-domain', 'Divine Domain', 'CLERIC', NULL, 1, 'Choose one domain related to your deity, such as Knowledge, Life, Light, Nature, Tempest, Trickery, or War. Only the Life domain is detailed in the Open Game Licensed SRD. Additional Domains are described in the official rulebooks or products from other publishers.

Your domain grants you domain spells and other features when you choose it at 1st level. It also grants you additional ways to use Channel Divinity when you gain that feature at 2nd level, and additional benefits at 6th, 8th, and 17th levels.', NULL),
    ('divine-domain-improvement-1', 'Divine Domain feature', 'CLERIC', NULL, 2, 'Choose one domain related to your deity, such as Knowledge, Life, Light, Nature, Tempest, Trickery, or War. Only the Life domain is detailed in the Open Game Licensed SRD. Additional Domains are described in the official rulebooks or products from other publishers.

Your domain grants you domain spells and other features when you choose it at 1st level. It also grants you additional ways to use Channel Divinity when you gain that feature at 2nd level, and additional benefits at 6th, 8th, and 17th levels.', NULL),
    ('divine-domain-improvement-2', 'Divine Domain feature', 'CLERIC', NULL, 6, 'Choose one domain related to your deity, such as Knowledge, Life, Light, Nature, Tempest, Trickery, or War. Only the Life domain is detailed in the Open Game Licensed SRD. Additional Domains are described in the official rulebooks or products from other publishers.

Your domain grants you domain spells and other features when you choose it at 1st level. It also grants you additional ways to use Channel Divinity when you gain that feature at 2nd level, and additional benefits at 6th, 8th, and 17th levels.', NULL),
    ('divine-domain-improvement-3', 'Divine Domain feature', 'CLERIC', NULL, 8, 'Choose one domain related to your deity, such as Knowledge, Life, Light, Nature, Tempest, Trickery, or War. Only the Life domain is detailed in the Open Game Licensed SRD. Additional Domains are described in the official rulebooks or products from other publishers.

Your domain grants you domain spells and other features when you choose it at 1st level. It also grants you additional ways to use Channel Divinity when you gain that feature at 2nd level, and additional benefits at 6th, 8th, and 17th levels.', NULL),
    ('divine-domain-improvement-4', 'Divine Domain feature', 'CLERIC', NULL, 17, 'Choose one domain related to your deity, such as Knowledge, Life, Light, Nature, Tempest, Trickery, or War. Only the Life domain is detailed in the Open Game Licensed SRD. Additional Domains are described in the official rulebooks or products from other publishers.

Your domain grants you domain spells and other features when you choose it at 1st level. It also grants you additional ways to use Channel Divinity when you gain that feature at 2nd level, and additional benefits at 6th, 8th, and 17th levels.', NULL),
    ('divine-health', 'Divine Health', 'PALADIN', NULL, 3, 'By 3rd level, the divine magic flowing through you makes you immune to disease.', NULL),
    ('divine-intervention', 'Divine Intervention', 'CLERIC', NULL, 10, 'Beginning at 10th level, you can call on your deity to intervene on your behalf when your need is great.

Imploring your deity''s aid requires you to use your action. Describe the assistance you seek, and roll percentile dice. If you roll a number equal to or lower than your cleric level, your deity intervenes. The GM chooses the nature of the intervention; the effect of any cleric spell or cleric domain spell would be appropriate.

If your deity intervenes, you can''t use this feature again for 7 days. Otherwise, you can use it again after you finish a long rest.

At 20th level, your call for intervention succeeds automatically, no roll required.', NULL),
    ('divine-intervention-improvement', 'Divine Intervention Improvement', 'CLERIC', NULL, 20, 'At 20th level, your call for intervention succeeds automatically, no roll required.', NULL),
    ('divine-sense', 'Divine Sense', 'PALADIN', NULL, 1, 'The presence of strong evil registers on your senses like a noxious odor, and powerful good rings like heavenly music in your ears. As an action, you can open your awareness to detect such forces. Until the end of your next turn, you know the location of any celestial, fiend, or undead within 60 feet of you that is not behind total cover. You know the type (celestial, fiend, or undead) of any being whose presence you sense, but not its identity. Within the same radius, you also detect the presence of any place or object that has been consecrated or desecrated, as with the hallow spell.

You can use this feature a number of times equal to 1 + your Charisma modifier. When you finish a long rest, you regain all expended uses.', NULL),
    ('divine-smite', 'Divine Smite', 'PALADIN', NULL, 2, 'Starting at 2nd level, when you hit a creature with a melee weapon attack, you can expend one spell slot to deal radiant damage to the target, in addition to the weapon''s damage. The extra damage is 2d8 for a 1st-level spell slot, plus 1d8 for each spell level higher than 1st, to a maximum of 5d8. The damage increases by 1d8 if the target is an undead or a fiend.', NULL),
    ('divine-strike', 'Divine Strike', 'CLERIC', 'LIFE', 8, 'At 8th level, you gain the ability to infuse your weapon strikes with divine energy. Once on each of your turns when you hit a creature with a weapon attack, you can cause the attack to deal an extra 1d8 radiant damage to the target. When you reach 14th level, the extra damage increases to 2d8.', NULL),
    ('domain-spells-1', 'Domain Spells', 'CLERIC', NULL, 1, 'Each domain has a list of spells--its domain spells--that you gain at the cleric levels noted in the domain description. Once you gain a domain spell, you always have it prepared, and it doesn''t count against the number of spells you can prepare each day.

If you have a domain spell that doesn''t appear on the cleric spell list, the spell is nonetheless a cleric spell for you.', NULL),
    ('domain-spells-2', 'Domain Spells', 'CLERIC', NULL, 3, 'Each domain has a list of spells--its domain spells--that you gain at the cleric levels noted in the domain description. Once you gain a domain spell, you always have it prepared, and it doesn''t count against the number of spells you can prepare each day.

If you have a domain spell that doesn''t appear on the cleric spell list, the spell is nonetheless a cleric spell for you.', NULL),
    ('domain-spells-3', 'Domain Spells', 'CLERIC', NULL, 5, 'Each domain has a list of spells--its domain spells--that you gain at the cleric levels noted in the domain description. Once you gain a domain spell, you always have it prepared, and it doesn''t count against the number of spells you can prepare each day.

If you have a domain spell that doesn''t appear on the cleric spell list, the spell is nonetheless a cleric spell for you.', NULL),
    ('domain-spells-4', 'Domain Spells', 'CLERIC', NULL, 7, 'Each domain has a list of spells--its domain spells--that you gain at the cleric levels noted in the domain description. Once you gain a domain spell, you always have it prepared, and it doesn''t count against the number of spells you can prepare each day.

If you have a domain spell that doesn''t appear on the cleric spell list, the spell is nonetheless a cleric spell for you.', NULL),
    ('domain-spells-5', 'Domain Spells', 'CLERIC', NULL, 9, 'Each domain has a list of spells--its domain spells--that you gain at the cleric levels noted in the domain description. Once you gain a domain spell, you always have it prepared, and it doesn''t count against the number of spells you can prepare each day.

If you have a domain spell that doesn''t appear on the cleric spell list, the spell is nonetheless a cleric spell for you.', NULL),
    ('draconic-presence', 'Draconic Presence', 'SORCERER', 'DRACONIC', 18, 'Beginning at 18th level, you can channel the dread presence of your dragon ancestor, causing those around you to become awestruck or frightened. As an action, you can spend 5 sorcery points to draw on this power and exude an aura of awe or fear (your choice) to a distance of 60 feet. For 1 minute or until you lose your concentration (as if you were casting a concentration spell), each hostile creature that starts its turn in this aura must succeed on a Wisdom saving throw or be charmed (if you chose awe) or frightened (if you chose fear) until the aura ends. A creature that succeeds on this saving throw is immune to your aura for 24 hours.', NULL),
    ('draconic-resilience', 'Draconic Resilience', 'SORCERER', 'DRACONIC', 1, 'As magic flows through your body, it causes physical traits of your dragon ancestors to emerge. At 1st level, your hit point maximum increases by 1 and increases by 1 again whenever you gain a level in this class.

Additionally, parts of your skin are covered by a thin sheen of dragon-like scales. When you aren''t wearing armor, your AC equals 13 + your Dexterity modifier.', NULL),
    ('dragon-ancestor', 'Dragon Ancestor', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL),
    ('dragon-wings', 'Dragon Wings', 'SORCERER', 'DRACONIC', 14, 'At 14th level, you gain the ability to sprout a pair of dragon wings from your back, gaining a flying speed equal to your current speed. You can create these wings as a bonus action on your turn. They last until you dismiss them as a bonus action on your turn.

You can''t manifest your wings while wearing armor unless the armor is made to accommodate them, and clothing not made to accommodate your wings might be destroyed when you manifest them.', NULL),
    ('druid-ability-score-improvement-1', 'Ability Score Improvement', 'DRUID', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('druid-ability-score-improvement-2', 'Ability Score Improvement', 'DRUID', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL);
INSERT INTO srd_features (key, name, character_class, subclass, level, description, parent_key) VALUES
    ('druid-ability-score-improvement-3', 'Ability Score Improvement', 'DRUID', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('druid-ability-score-improvement-4', 'Ability Score Improvement', 'DRUID', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('druid-ability-score-improvement-5', 'Ability Score Improvement', 'DRUID', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('druid-circle', 'Druid Circle', 'DRUID', NULL, 2, 'At 2nd level, you choose to identify with a circle of druids, such as the Circle of the Land. Your choice grants you features at 2nd level and again at 6th, 10th, and 14th level.', NULL),
    ('druid-circle-improvement-1', 'Druid Circle feature', 'DRUID', NULL, 6, 'At 2nd level, you choose to identify with a circle of druids, such as the Circle of the Land. Your choice grants you features at 2nd level and again at 6th, 10th, and 14th level.', NULL),
    ('druid-circle-improvement-2', 'Druid Circle feature', 'DRUID', NULL, 10, 'At 2nd level, you choose to identify with a circle of druids, such as the Circle of the Land. Your choice grants you features at 2nd level and again at 6th, 10th, and 14th level.', NULL),
    ('druid-circle-improvement-3', 'Druid Circle feature', 'DRUID', NULL, 14, 'At 2nd level, you choose to identify with a circle of druids, such as the Circle of the Land. Your choice grants you features at 2nd level and again at 6th, 10th, and 14th level.', NULL),
    ('druid-lands-stride', 'Land''s Stride', 'DRUID', 'LAND', 6, 'Starting at 6th level, moving through nonmagical difficult terrain costs you no extra movement. You can also pass through nonmagical plants without being slowed by them and without taking damage from them if they have thorns, spines, or a similar hazard.

In addition, you have advantage on saving throws against plants that are magically created or manipulated to impede movement, such those created by the entangle spell.', NULL),
    ('druid-timeless-body', 'Timeless Body', 'DRUID', NULL, 18, 'Starting at 18th level, the primal magic that you wield causes you to age more slowly. For every 10 years that pass, your body ages only 1 year.', NULL),
    ('druidic', 'Druidic', 'DRUID', NULL, 1, 'You know Druidic, the secret language of druids. You can speak the language and use it to leave hidden messages. You and others who know this language automatically spot such a message. Others spot the message''s presence with a successful DC 15 Wisdom (Perception) check but can''t decipher it without magic.', NULL),
    ('eldritch-invocations', 'Eldritch Invocations', 'WARLOCK', NULL, 2, 'In your study of occult lore, you have unearthed eldritch invocations, fragments of forbidden knowledge that imbue you with an abiding magical ability.

At 2nd level, you gain two eldritch invocations of your choice. Your invocation options are detailed at the end of the class description. When you gain certain warlock levels, you gain additional invocations of your choice, as shown in the Invocations Known column of the Warlock table.

Additionally, when you gain a level in this class, you can choose one of the invocations you know and replace it with another invocation that you could learn at that level.', NULL),
    ('eldritch-master', 'Eldritch Master', 'WARLOCK', NULL, 20, 'At 20th level, you can draw on your inner reserve of mystical power while entreating your patron to regain expended spell slots. You can spend 1 minute entreating your patron for aid to regain all your expended spell slots from your Pact Magic feature.

Once you regain spell slots with this feature, you must finish a long rest before you can do so again.', NULL),
    ('elemental-affinity', 'Elemental Affinity', 'SORCERER', 'DRACONIC', 6, 'Starting at 6th level, when you cast a spell that deals damage of the type associated with your draconic ancestry, you can add your Charisma modifier to one damage roll of that spell. At the same time, you can spend 1 sorcery point to gain resistance to that damage type for 1 hour.', NULL),
    ('elusive', 'Elusive', 'ROGUE', NULL, 18, 'Beginning at 18th level, you are so evasive that attackers rarely gain the upper hand against you. No attack roll has advantage against you while you aren''t incapacitated.', NULL),
    ('empowered-evocation', 'Empowered Evocation', 'WIZARD', 'EVOCATION', 10, 'Beginning at 10th level, you can add your Intelligence modifier to one damage roll of any wizard evocation spell you cast.', NULL),
    ('empty-body', 'Empty Body', 'MONK', NULL, 18, 'Beginning at 18th level, you can use your action to spend 4 ki points to become invisible for 1 minute. During that time, you also have resistance to all damage but force damage.

Additionally, you can spend 8 ki points to cast the astral projection spell, without needing material components. When you do so, you can''t take any other creatures with you.', NULL),
    ('evocation-savant', 'Evocation Savant', 'WIZARD', 'EVOCATION', 2, 'Beginning when you select this school at 2nd level, the gold and time you must spend to copy an evocation spell into your spellbook is halved.', NULL),
    ('extra-attack-1', 'Extra Attack', 'FIGHTER', NULL, 5, 'Beginning at 5th level, you can attack twice, instead of once, whenever you take the Attack action on your turn. The number of attacks increases to three when you reach 11th level in this class and to four when you reach 20th level in this class.', NULL),
    ('extra-attack-2', 'Extra Attack (2)', 'FIGHTER', NULL, 11, 'Beginning at 5th level, you can attack twice, instead of once, whenever you take the Attack action on your turn. The number of attacks increases to three when you reach 11th level in this class and to four when you reach 20th level in this class.', NULL),
    ('extra-attack-3', 'Extra Attack (3)', 'FIGHTER', NULL, 20, 'Beginning at 5th level, you can attack twice, instead of once, whenever you take the Attack action on your turn. The number of attacks increases to three when you reach 11th level in this class and to four when you reach 20th level in this class.', NULL),
    ('fast-hands', 'Fast Hands', 'ROGUE', 'THIEF', 3, 'Starting at 3rd level, you can use the bonus action granted by your Cunning Action to make a Dexterity (Sleight of Hand) check, use your thieves'' tools to disarm a trap or open a lock, or take the Use an Object action.', NULL),
    ('fast-movement', 'Fast Movement', 'BARBARIAN', NULL, 5, 'Starting at 5th level, your speed increases by 10 feet while you aren''t wearing heavy armor.', NULL),
    ('favored-enemy-1-type', 'Favored Enemy (1 type)', 'RANGER', NULL, 1, 'Beginning at 1st level, you have significant experience studying, tracking, hunting, and even talking to a certain type of enemy.

Choose a type of favored enemy: aberrations, beasts, celestials, constructs, dragons, elementals, fey, fiends, giants, monstrosities, oozes, plants, or undead. Alternatively, you can select two races of humanoid (such as gnolls and orcs) as favored enemies.

You have advantage on Wisdom (Survival) checks to track your favored enemies, as well as on Intelligence checks to recall information about them.

When you gain this feature, you also learn one language of your choice that is spoken by your favored enemies, if they speak one at all.

You choose one additional favored enemy, as well as an associated language, at 6th and 14th level. As you gain levels, your choices should reflect the types of monsters you have encountered on your adventures.', NULL),
    ('favored-enemy-2-types', 'Favored Enemy (2 types)', 'RANGER', NULL, 6, 'Beginning at 1st level, you have significant experience studying, tracking, hunting, and even talking to a certain type of enemy.

Choose a type of favored enemy: aberrations, beasts, celestials, constructs, dragons, elementals, fey, fiends, giants, monstrosities, oozes, plants, or undead. Alternatively, you can select two races of humanoid (such as gnolls and orcs) as favored enemies.

You have advantage on Wisdom (Survival) checks to track your favored enemies, as well as on Intelligence checks to recall information about them.

When you gain this feature, you also learn one language of your choice that is spoken by your favored enemies, if they speak one at all.

You choose one additional favored enemy, as well as an associated language, at 6th and 14th level. As you gain levels, your choices should reflect the types of monsters you have encountered on your adventures.', NULL),
    ('favored-enemy-3-enemies', 'Favored Enemy (3 enemies)', 'RANGER', NULL, 14, 'Beginning at 1st level, you have significant experience studying, tracking, hunting, and even talking to a certain type of enemy.

Choose a type of favored enemy: aberrations, beasts, celestials, constructs, dragons, elementals, fey, fiends, giants, monstrosities, oozes, plants, or undead. Alternatively, you can select two races of humanoid (such as gnolls and orcs) as favored enemies.

You have advantage on Wisdom (Survival) checks to track your favored enemies, as well as on Intelligence checks to recall information about them.

When you gain this feature, you also learn one language of your choice that is spoken by your favored enemies, if they speak one at all.

You choose one additional favored enemy, as well as an associated language, at 6th and 14th level. As you gain levels, your choices should reflect the types of monsters you have encountered on your adventures.', NULL),
    ('feral-instinct', 'Feral Instinct', 'BARBARIAN', NULL, 7, 'By 7th level, your instincts are so honed that you have advantage on initiative rolls.

Additionally, if you are surprised at the beginning of combat and aren''t incapacitated, you can act normally on your first turn, but only if you enter your rage before doing anything else on that turn.', NULL),
    ('feral-senses', 'Feral Senses', 'RANGER', NULL, 18, 'At 18th level, you gain preternatural senses that help you fight creatures you can''t see. When you attack a creature you can''t see, your inability to see it doesn''t impose disadvantage on your attack rolls against it.

You are also aware of the location of any invisible creature within 30 feet of you, provided that the creature isn''t hidden from you and you aren''t blinded or deafened.', NULL),
    ('fiendish-resilience', 'Fiendish Resilience', 'WARLOCK', 'FIEND', 10, 'Starting at 10th level, you can choose one damage type when you finish a short or long rest. You gain resistance to that damage type until you choose a different one with this feature. Damage from magical weapons or silver weapons ignores this resistance.', NULL),
    ('fighter-ability-score-improvement-1', 'Ability Score Improvement', 'FIGHTER', NULL, 4, 'When you reach 4th level, and again at 6th, 8th, 12th, 14th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('fighter-ability-score-improvement-2', 'Ability Score Improvement', 'FIGHTER', NULL, 6, 'When you reach 4th level, and again at 6th, 8th, 12th, 14th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('fighter-ability-score-improvement-3', 'Ability Score Improvement', 'FIGHTER', NULL, 8, 'When you reach 4th level, and again at 6th, 8th, 12th, 14th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('fighter-ability-score-improvement-4', 'Ability Score Improvement', 'FIGHTER', NULL, 12, 'When you reach 4th level, and again at 6th, 8th, 12th, 14th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('fighter-ability-score-improvement-5', 'Ability Score Improvement', 'FIGHTER', NULL, 14, 'When you reach 4th level, and again at 6th, 8th, 12th, 14th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('fighter-ability-score-improvement-6', 'Ability Score Improvement', 'FIGHTER', NULL, 16, 'When you reach 4th level, and again at 6th, 8th, 12th, 14th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('fighter-ability-score-improvement-7', 'Ability Score Improvement', 'FIGHTER', NULL, 19, 'When you reach 4th level, and again at 6th, 8th, 12th, 14th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('fighter-fighting-style', 'Fighting Style', 'FIGHTER', NULL, 1, 'You adopt a particular style of fighting as your specialty. Choose one of the following options. You can''t take a Fighting Style option more than once, even if you later get to choose again.', NULL),
    ('flexible-casting-converting-spell-slot', 'Flexible Casting: Converting Spell Slot', 'SORCERER', NULL, 2, 'As a bonus action on your turn, you can expend one spell slot and gain a number of sorcery points equal to the slot''s level..', NULL),
    ('flexible-casting-creating-spell-slots', 'Flexible Casting: Creating Spell Slots', 'SORCERER', NULL, 2, 'You can transform unexpended sorcery points into one spell slot as a bonus action on your turn. The Creating Spell Slots table shows the cost of creating a spell slot of a given level. You can create spell slots no higher in level than 5th. 

Any spell slot you create with this feature vanishes when you finish a long rest.', NULL),
    ('flurry-of-blows', 'Flurry of Blows', 'MONK', NULL, 2, 'Immediately after you take the Attack action on your turn, you can spend 1 ki point to make two unarmed strikes as a bonus action.', NULL),
    ('foe-slayer', 'Foe Slayer', 'RANGER', NULL, 20, 'At 20th level, you become an unparalleled hunter of your enemies. Once on each of your turns, you can add your Wisdom modifier to the attack roll or the damage roll of an attack you make against one of your favored enemies. You can choose to use this feature before or after the roll, but before any effects of the roll are applied.', NULL),
    ('font-of-inspiration', 'Font of Inspiration', 'BARD', NULL, 5, 'Beginning when you reach 5th level, you regain all of your expended uses of Bardic Inspiration when you finish a short or long rest.', NULL),
    ('font-of-magic', 'Font of Magic', 'SORCERER', NULL, 2, 'At 2nd level, you tap into a deep wellspring of magic within yourself. This wellspring is represented by sorcery points, which allow you to create a variety of magical effects.

Sorcery Points

You have 2 sorcery points, and you gain more as you reach higher levels, as shown in the Sorcery Points column of the Sorcerer table. You can never have more sorcery points than shown on the table for your level. You regain all spent sorcery points when you finish a long rest.', NULL),
    ('frenzy', 'Frenzy', 'BARBARIAN', 'BERSERKER', 3, 'Starting when you choose this path at 3rd level, you can go into a frenzy when you rage. If you do so, for the duration of your rage you can make a single melee weapon attack as a bonus action on each of your turns after this one. When your rage ends, you suffer one level of exhaustion (as described in appendix A).', NULL),
    ('hide-in-plain-sight', 'Hide in Plain Sight', 'RANGER', NULL, 10, 'Starting at 10th level, you can spend 1 minute creating camouflage for yourself. You must have access to fresh mud, dirt, plants, soot, and other naturally occurring materials with which to create your camouflage.

Once you are camouflaged in this way, you can try to hide by pressing yourself up against a solid surface, such as a tree or wall, that is at least as tall and wide as you are. You gain a +10 bonus to Dexterity (Stealth) checks as long as you remain there without moving or taking actions. Once you move or take an action or a reaction, you must camouflage yourself again to gain this benefit.', NULL),
    ('holy-nimbus', 'Holy Nimbus', 'PALADIN', 'DEVOTION', 20, 'At 20th level, as an action, you can emanate an aura of sunlight. For 1 minute, bright light shines from you in a 30-foot radius, and dim light shines 30 feet beyond that.

Whenever an enemy creature starts its turn in the bright light, the creature takes 10 radiant damage.

In addition, for the duration, you have advantage on saving throws against spells cast by fiends or undead.', NULL),
    ('hunters-prey', 'Hunter''s Prey', 'RANGER', 'HUNTER', 3, 'At 3rd level, you gain one of the following features of your choice.

Colossus Slayer

Giant Killer

Horde Breaker', NULL),
    ('hurl-through-hell', 'Hurl Through Hell', 'WARLOCK', 'FIEND', 14, 'Starting at 14th level, when you hit a creature with an attack, you can use this feature to instantly transport the target through the lower planes. The creature disappears and hurtles through a nightmare landscape.

At the end of your next turn, the target returns to the space it previously occupied, or the nearest unoccupied space. If the target is not a fiend, it takes 10d10 psychic damage as it reels from its horrific experience.

Once you use this feature, you can''t use it again until you finish a long rest.', NULL),
    ('improved-critical', 'Improved Critical', 'FIGHTER', 'CHAMPION', 3, 'Beginning when you choose this archetype at 3rd level, your weapon attacks score a critical hit on a roll of 19 or 20.', NULL),
    ('improved-divine-smite', 'Improved Divine Smite', 'PALADIN', NULL, 11, 'By 11th level, you are so suffused with righteous might that all your melee weapon strikes carry divine power with them. Whenever you hit a creature with a melee weapon, the creature takes an extra 1d8 radiant damage. If you also use your Divine Smite with an attack, you add this damage to the extra damage of your Divine Smite.', NULL),
    ('indomitable-1-use', 'Indomitable (1 use)', 'FIGHTER', NULL, 9, 'Beginning at 9th level, you can reroll a saving throw that you fail. If you do so, you must use the new roll, and you can''t use this feature again until you finish a long rest. You can use this feature twice between long rests starting at 13th level and three times between long rests starting at 17th level.', NULL),
    ('indomitable-2-uses', 'Indomitable (2 uses)', 'FIGHTER', NULL, 13, 'Beginning at 9th level, you can reroll a saving throw that you fail. If you do so, you must use the new roll, and you can''t use this feature again until you finish a long rest. You can use this feature twice between long rests starting at 13th level and three times between long rests starting at 17th level.', NULL),
    ('indomitable-3-uses', 'Indomitable (3 uses)', 'FIGHTER', NULL, 17, 'Beginning at 9th level, you can reroll a saving throw that you fail. If you do so, you must use the new roll, and you can''t use this feature again until you finish a long rest. You can use this feature twice between long rests starting at 13th level and three times between long rests starting at 17th level.', NULL),
    ('indomitable-might', 'Indomitable Might', 'BARBARIAN', NULL, 18, 'Beginning at 18th level, if your total for a Strength check is less than your Strength score, you can use that score in place of the total.', NULL),
    ('intimidating-presence', 'Intimidating Presence', 'BARBARIAN', 'BERSERKER', 10, 'Beginning at 10th level, you can use your action to frighten someone with your menacing presence. When you do so, choose one creature that you can see within 30 feet of you. If the creature can see or hear you, it must succeed on a Wisdom saving throw (DC equal to 8 + your proficiency bonus + your Charisma modifier) or be frightened of you until the end of your next turn. On subsequent turns, you can use your action to extend the duration of this effect on the frightened creature until the end of your next turn. This effect ends if the creature ends its turn out of line of sight or more than 60 feet away from you.

 If the creature succeeds on its saving throw, you can''t use this feature on that creature again for 24 hours.', NULL),
    ('jack-of-all-trades', 'Jack of All Trades', 'BARD', NULL, 2, 'Starting at 2nd level, you can add half your proficiency bonus, rounded down, to any ability check you make that doesn''t already include your proficiency bonus.', NULL),
    ('ki', 'Ki', 'MONK', NULL, 2, 'Starting at 2nd level, your training allows you to harness the mystic energy of ki. Your access to this energy is represented by a number of ki points. Your monk level determines the number of points you have, as shown in the Ki Points column of Table: The Monk.

You can spend these points to fuel various ki features. You start knowing three such features: Flurry of Blows, Patient Defense, and Step of the Wind. You learn more ki features as you gain levels in this class.

When you spend a ki point, it is unavailable until you finish a short or long rest, at the end of which you draw all of your expended ki back into yourself. You must spend at least 30 minutes of the rest meditating to regain your ki points.

Some of your ki features require your target to make a saving throw to resist the feature''s effects. The saving throw DC is calculated as follows:

Ki save DC = 8 + your proficiency bonus + your Wisdom modifier', NULL),
    ('ki-empowered-strikes', 'Ki Empowered Strikes', 'MONK', NULL, 6, 'Starting at 6th level, your unarmed strikes count as magical for the purpose of overcoming resistance and immunity to nonmagical attacks and damage.', NULL),
    ('lay-on-hands', 'Lay on Hands', 'PALADIN', NULL, 1, 'Your blessed touch can heal wounds. You have a pool of healing power that replenishes when you take a long rest. With that pool, you can restore a total number of hit points equal to your paladin level x 5.

As an action, you can touch a creature and draw power from the pool to restore a number of hit points to that creature, up to the maximum amount remaining in your pool.

Alternatively, you can expend 5 hit points from your pool of healing to cure the target of one disease or neutralize one poison affecting it. You can cure multiple diseases and neutralize multiple poisons with a single use of Lay on Hands, expending hit points separately for each one.

This feature has no effect on undead and constructs.', NULL),
    ('magical-secrets-1', 'Magical Secrets', 'BARD', NULL, 10, 'By 10th level, you have plundered magical knowledge from a wide spectrum of disciplines. Choose two spells from any class, including this one. A spell you choose must be of a level you can cast, as shown on the Bard table, or a cantrip. 

The chosen spells count as bard spells for you and are included in the number in the Spells Known column of the Bard table. 

You learn two additional spells from any class at 14th level and again at 18th level.', NULL),
    ('magical-secrets-2', 'Magical Secrets', 'BARD', NULL, 14, 'By 10th level, you have plundered magical knowledge from a wide spectrum of disciplines. Choose two spells from any class, including this one. A spell you choose must be of a level you can cast, as shown on the Bard table, or a cantrip. 

The chosen spells count as bard spells for you and are included in the number in the Spells Known column of the Bard table. 

You learn two additional spells from any class at 14th level and again at 18th level.', NULL),
    ('magical-secrets-3', 'Magical Secrets', 'BARD', NULL, 18, 'By 10th level, you have plundered magical knowledge from a wide spectrum of disciplines. Choose two spells from any class, including this one. A spell you choose must be of a level you can cast, as shown on the Bard table, or a cantrip. 

The chosen spells count as bard spells for you and are included in the number in the Spells Known column of the Bard table. 

You learn two additional spells from any class at 14th level and again at 18th level.', NULL),
    ('martial-archetype', 'Martial Archetype', 'FIGHTER', NULL, 3, 'At 3rd level, you choose an archetype that you strive to emulate in your combat styles and techniques, such as Champion. The archetype you choose grants you features at 3rd level and again at 7th, 10th, 15th, and 18th level.', NULL),
    ('martial-archetype-improvement-1', 'Martial Archetype feature', 'FIGHTER', NULL, 7, 'At 3rd level, you choose an archetype that you strive to emulate in your combat styles and techniques, such as Champion. The archetype you choose grants you features at 3rd level and again at 7th, 10th, 15th, and 18th level.', NULL),
    ('martial-archetype-improvement-2', 'Martial Archetype feature', 'FIGHTER', NULL, 10, 'At 3rd level, you choose an archetype that you strive to emulate in your combat styles and techniques, such as Champion. The archetype you choose grants you features at 3rd level and again at 7th, 10th, 15th, and 18th level.', NULL),
    ('martial-archetype-improvement-3', 'Martial Archetype feature', 'FIGHTER', NULL, 15, 'At 3rd level, you choose an archetype that you strive to emulate in your combat styles and techniques, such as Champion. The archetype you choose grants you features at 3rd level and again at 7th, 10th, 15th, and 18th level.', NULL),
    ('martial-archetype-improvement-4', 'Martial Archetype feature', 'FIGHTER', NULL, 18, 'At 3rd level, you choose an archetype that you strive to emulate in your combat styles and techniques, such as Champion. The archetype you choose grants you features at 3rd level and again at 7th, 10th, 15th, and 18th level.', NULL),
    ('martial-arts', 'Martial Arts', 'MONK', NULL, 1, 'At 1st level, your practice of martial arts gives you mastery of combat styles that use unarmed strikes and monk weapons, which are shortswords and any simple melee weapons that don''t have the two- handed or heavy property.

You gain the following benefits while you are unarmed or wielding only monk weapons and you aren''t wearing armor or wielding a shield:

- You can use Dexterity instead of Strength for the attack and damage rolls of your unarmed strikes and monk weapons.

- You can roll a d4 in place of the normal damage of your unarmed strike or monk weapon. This die changes as you gain monk levels, as shown in the Martial Arts column of Table: The Monk.

- When you use the Attack action with an unarmed strike or a monk weapon on your turn, you can make one unarmed strike as a bonus action. For example, if you take the Attack action and attack with a quarterstaff, you can also make an unarmed strike as a bonus action, assuming you haven''t already taken a bonus action this turn.

Certain monasteries use specialized forms of the monk weapons. For example, you might use a club that is two lengths of wood connected by a short chain (called a nunchaku) or a sickle with a shorter, straighter blade (called a kama). Whatever name you use for a monk weapon, you can use the game statistics provided for the weapon.', NULL),
    ('metamagic-1', 'Metamagic', 'SORCERER', NULL, 3, 'At 3rd level, you gain the ability to twist your spells to suit your needs. You gain two of the following Metamagic options of your choice. You gain another one at 10th and 17th level.

You can use only one Metamagic option on a spell when you cast it, unless otherwise noted.', NULL),
    ('metamagic-2', 'Metamagic', 'SORCERER', NULL, 10, 'At 3rd level, you gain the ability to twist your spells to suit your needs. You gain two of the following Metamagic options of your choice. You gain another one at 10th and 17th level.

You can use only one Metamagic option on a spell when you cast it, unless otherwise noted.', NULL),
    ('metamagic-3', 'Metamagic', 'SORCERER', NULL, 17, 'At 3rd level, you gain the ability to twist your spells to suit your needs. You gain two of the following Metamagic options of your choice. You gain another one at 10th and 17th level.

You can use only one Metamagic option on a spell when you cast it, unless otherwise noted.', NULL),
    ('metamagic-twinned-spell', 'Metamagic: Twinned Spell', 'SORCERER', NULL, 3, 'When you cast a spell that targets only one creature and doesn''t have a range of self, you can spend a number of sorcery points equal to the spell''s level to target a second creature in range with the same spell (1 sorcery point if the spell is a cantrip).

To be eligible, a spell must be incapable of targeting more than one creature at the spell''s current level. For example, magic missile and scorching ray aren''t eligible, but ray of frost is.', NULL),
    ('mindless-rage', 'Mindless Rage', 'BARBARIAN', 'BERSERKER', 6, 'Beginning at 6th level, you can''t be charmed or frightened while raging. If you are charmed or frightened when you enter your rage, the effect is suspended for the duration of the rage.', NULL),
    ('monastic-tradition', 'Monastic Tradition', 'MONK', NULL, 3, 'When you reach 3rd level, you commit yourself to a monastic tradition, such as the Way of the Open Hand. Your tradition grants you features at 3rd level and again at 6th, 11th, and 17th level.', NULL),
    ('monastic-tradition-improvement-1', 'Monastic Tradition feature', 'MONK', NULL, 6, 'When you reach 3rd level, you commit yourself to a monastic tradition, such as the Way of the Open Hand. Your tradition grants you features at 3rd level and again at 6th, 11th, and 17th level.', NULL),
    ('monastic-tradition-improvement-2', 'Monastic Tradition feature', 'MONK', NULL, 11, 'When you reach 3rd level, you commit yourself to a monastic tradition, such as the Way of the Open Hand. Your tradition grants you features at 3rd level and again at 6th, 11th, and 17th level.', NULL),
    ('monastic-tradition-improvement-3', 'Monastic Tradition feature', 'MONK', NULL, 17, 'When you reach 3rd level, you commit yourself to a monastic tradition, such as the Way of the Open Hand. Your tradition grants you features at 3rd level and again at 6th, 11th, and 17th level.', NULL),
    ('monk-ability-score-improvement-1', 'Ability Score Improvement', 'MONK', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('monk-ability-score-improvement-2', 'Ability Score Improvement', 'MONK', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('monk-ability-score-improvement-3', 'Ability Score Improvement', 'MONK', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('monk-ability-score-improvement-4', 'Ability Score Improvement', 'MONK', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('monk-ability-score-improvement-5', 'Ability Score Improvement', 'MONK', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('monk-evasion', 'Evasion', 'MONK', NULL, 7, 'At 7th level, your instinctive agility lets you dodge out of the way of certain area effects, such as a blue dragon''s lightning breath or a fireball spell. When you are subjected to an effect that allows you to make a Dexterity saving throw to take only half damage, you instead take no damage if you succeed on the saving throw, and only half damage if you fail.', NULL),
    ('monk-extra-attack', 'Extra Attack', 'MONK', NULL, 5, 'Beginning at 5th level, you can attack twice, instead of once, whenever you take the Attack action on your turn.', NULL),
    ('monk-timeless-body', 'Timeless Body', 'MONK', NULL, 15, 'At 15th level, your ki sustains you so that you suffer none of the frailty of old age, and you can''t be aged magically. You can still die of old age, however. In addition, you no longer need food or water.', NULL),
    ('monk-unarmored-defense', 'Unarmored Defense', 'MONK', NULL, 1, 'Beginning at 1st level, while you are wearing no armor and not wielding a shield, your AC equals 10 + your Dexterity modifier + your Wisdom modifier.', NULL),
    ('multiattack', 'Multiattack', 'RANGER', 'HUNTER', 11, 'At 11th level, you gain one of the following features of your choice.

Volley

Whirlwind Attack', NULL),
    ('mystic-arcanum-6th-level', 'Mystic Arcanum (6th level)', 'WARLOCK', NULL, 11, 'At 11th level, your patron bestows upon you a magical secret called an arcanum. Choose one 6th- level spell from the warlock spell list as this arcanum.

You can cast your arcanum spell once without expending a spell slot. You must finish a long rest before you can do so again.

At higher levels, you gain more warlock spells of your choice that can be cast in this way: one 7th- level spell at 13th level, one 8th-level spell at 15th level, and one 9th-level spell at 17th level. You regain all uses of your Mystic Arcanum when you finish a long rest.', NULL),
    ('mystic-arcanum-7th-level', 'Mystic Arcanum (7th level)', 'WARLOCK', NULL, 13, 'At 11th level, your patron bestows upon you a magical secret called an arcanum. Choose one 6th- level spell from the warlock spell list as this arcanum.

You can cast your arcanum spell once without expending a spell slot. You must finish a long rest before you can do so again.

At higher levels, you gain more warlock spells of your choice that can be cast in this way: one 7th- level spell at 13th level, one 8th-level spell at 15th level, and one 9th-level spell at 17th level. You regain all uses of your Mystic Arcanum when you finish a long rest.', NULL),
    ('mystic-arcanum-8th-level', 'Mystic Arcanum (8th level)', 'WARLOCK', NULL, 15, 'At 11th level, your patron bestows upon you a magical secret called an arcanum. Choose one 6th- level spell from the warlock spell list as this arcanum.

You can cast your arcanum spell once without expending a spell slot. You must finish a long rest before you can do so again.

At higher levels, you gain more warlock spells of your choice that can be cast in this way: one 7th- level spell at 13th level, one 8th-level spell at 15th level, and one 9th-level spell at 17th level. You regain all uses of your Mystic Arcanum when you finish a long rest.', NULL),
    ('mystic-arcanum-9th-level', 'Mystic Arcanum (9th level)', 'WARLOCK', NULL, 17, 'At 11th level, your patron bestows upon you a magical secret called an arcanum. Choose one 6th- level spell from the warlock spell list as this arcanum.

You can cast your arcanum spell once without expending a spell slot. You must finish a long rest before you can do so again.

At higher levels, you gain more warlock spells of your choice that can be cast in this way: one 7th- level spell at 13th level, one 8th-level spell at 15th level, and one 9th-level spell at 17th level. You regain all uses of your Mystic Arcanum when you finish a long rest.', NULL),
    ('natural-explorer-1-terrain-type', 'Natural Explorer (1 terrain type)', 'RANGER', NULL, 1, 'You are particularly familiar with one type of natural environment and are adept at traveling and surviving in such regions. Choose one type of favored terrain: arctic, coast, desert, forest, grassland, mountain, or swamp. When you make an Intelligence or Wisdom check related to your favored terrain, your proficiency bonus is doubled if you are using a skill that you''re proficient in.

While traveling for an hour or more in your favored terrain, you gain the following benefits:

- Difficult terrain doesn''t slow your group''s travel.

- Your group can''t become lost except by magical means.

- Even when you are engaged in another activity while traveling (such as foraging, navigating, or tracking), you remain alert to danger.

- If you are traveling alone, you can move stealthily at a normal pace.

- When you forage, you find twice as much food as you normally would.

- While tracking other creatures, you also learn their exact number, their sizes, and how long ago they passed through the area.

You choose additional favored terrain types at 6th and 10th level.', NULL),
    ('natural-explorer-2-terrain-types', 'Natural Explorer (2 terrain types)', 'RANGER', NULL, 6, 'You are particularly familiar with one type of natural environment and are adept at traveling and surviving in such regions. Choose one type of favored terrain: arctic, coast, desert, forest, grassland, mountain, or swamp. When you make an Intelligence or Wisdom check related to your favored terrain, your proficiency bonus is doubled if you are using a skill that you''re proficient in.

While traveling for an hour or more in your favored terrain, you gain the following benefits:

- Difficult terrain doesn''t slow your group''s travel.

- Your group can''t become lost except by magical means.

- Even when you are engaged in another activity while traveling (such as foraging, navigating, or tracking), you remain alert to danger.

- If you are traveling alone, you can move stealthily at a normal pace.

- When you forage, you find twice as much food as you normally would.

- While tracking other creatures, you also learn their exact number, their sizes, and how long ago they passed through the area.

You choose additional favored terrain types at 6th and 10th level.', NULL),
    ('natural-explorer-3-terrain-types', 'Natural Explorer (3 terrain types)', 'RANGER', NULL, 10, 'You are particularly familiar with one type of natural environment and are adept at traveling and surviving in such regions. Choose one type of favored terrain: arctic, coast, desert, forest, grassland, mountain, or swamp. When you make an Intelligence or Wisdom check related to your favored terrain, your proficiency bonus is doubled if you are using a skill that you''re proficient in.

While traveling for an hour or more in your favored terrain, you gain the following benefits:

- Difficult terrain doesn''t slow your group''s travel.

- Your group can''t become lost except by magical means.

- Even when you are engaged in another activity while traveling (such as foraging, navigating, or tracking), you remain alert to danger.

- If you are traveling alone, you can move stealthily at a normal pace.

- When you forage, you find twice as much food as you normally would.

- While tracking other creatures, you also learn their exact number, their sizes, and how long ago they passed through the area.

You choose additional favored terrain types at 6th and 10th level.', NULL),
    ('natural-recovery', 'Natural Recovery', 'DRUID', 'LAND', 2, 'Starting at 2nd level, you can regain some of your magical energy by sitting in meditation and communing with nature. During a short rest, you choose expended spell slots to recover. The spell slots can have a combined level that is equal to or less than half your druid level (rounded up), and none of the slots can be 6th level or higher. You can''t use this feature again until you finish a long rest.

For example, when you are a 4th-level druid, you can recover up to two levels worth of spell slots. You can recover either a 2nd-level slot or two 1st-level slots.', NULL),
    ('natures-sanctuary', 'Nature''s Sanctuary', 'DRUID', 'LAND', 14, 'When you reach 14th level, creatures of the natural world sense your connection to nature and become hesitant to attack you. When a beast or plant creature attacks you, that creature must make a Wisdom saving throw against your druid spell save DC. On a failed save, the creature must choose a different target, or the attack automatically misses. On a successful save, the creature is immune to this effect for 24 hours. The creature is aware of this effect before it makes its attack against you.', NULL),
    ('natures-ward', 'Nature''s Ward', 'DRUID', 'LAND', 10, 'When you reach 10th level, you can''t be charmed or frightened by elementals or fey, and you are immune to poison and disease.', NULL),
    ('oath-spells', 'Oath Spells', 'PALADIN', NULL, 3, 'Each oath has a list of associated spells. You gain access to these spells at the levels specified in the oath description. Once you gain access to an oath spell, you always have it prepared. Oath spells don''t count against the number of spells you can prepare each day.

If you gain an oath spell that doesn''t appear on the paladin spell list, the spell is nonetheless a paladin spell for you.', NULL),
    ('open-hand-technique', 'Open Hand Technique', 'MONK', 'OPEN_HAND', 3, 'Starting when you choose this tradition at 3rd level, you can manipulate your enemy''s ki when you harness your own. Whenever you hit a creature with one of the attacks granted by your Flurry of Blows, you can impose one of the following effects on that target:

- It must succeed on a Dexterity saving throw or be knocked prone.

- It must make a Strength saving throw. If it fails, you can push it up to 15 feet away from you.

- It can''t take reactions until the end of your next turn.', NULL),
    ('otherworldly-patron', 'Otherworldly Patron', 'WARLOCK', NULL, 1, 'At 1st level, you have struck a bargain with an otherworldly being of your choice, such as the Fiend. Your choice grants you features at 1st level and again at 6th, 10th, and 14th level.', NULL),
    ('otherworldly-patron-improvement-1', 'Otherworldly Patron feature', 'WARLOCK', NULL, 6, 'At 1st level, you have struck a bargain with an otherworldly being of your choice, such as the Fiend. Your choice grants you features at 1st level and again at 6th, 10th, and 14th level.', NULL);
INSERT INTO srd_features (key, name, character_class, subclass, level, description, parent_key) VALUES
    ('otherworldly-patron-improvement-2', 'Otherworldly Patron feature', 'WARLOCK', NULL, 10, 'At 1st level, you have struck a bargain with an otherworldly being of your choice, such as the Fiend. Your choice grants you features at 1st level and again at 6th, 10th, and 14th level.', NULL),
    ('otherworldly-patron-improvement-3', 'Otherworldly Patron feature', 'WARLOCK', NULL, 14, 'At 1st level, you have struck a bargain with an otherworldly being of your choice, such as the Fiend. Your choice grants you features at 1st level and again at 6th, 10th, and 14th level.', NULL),
    ('overchannel', 'Overchannel', 'WIZARD', 'EVOCATION', 14, 'Starting at 14th level, you can increase the power of your simpler spells. When you cast a wizard spell of 1st through 5th level that deals damage, you can deal maximum damage with that spell.

The first time you do so, you suffer no adverse effect. If you use this feature again before you finish a long rest, you take 2d12 necrotic damage for each level of the spell, immediately after you cast it. Each time you use this feature again before finishing a long rest, the necrotic damage per spell level increases by 1d12. This damage ignores resistance and immunity.', NULL),
    ('pact-boon', 'Pact Boon', 'WARLOCK', NULL, 3, 'At 3rd level, your otherworldly patron bestows a gift upon you for your loyal service. You gain one of the following features of your choice.', NULL),
    ('pact-magic', 'Pact Magic', 'WARLOCK', NULL, 1, 'Your arcane research and the magic bestowed on you by your patron have given you facility with spells.', NULL),
    ('paladin-ability-score-improvement-1', 'Ability Score Improvement', 'PALADIN', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('paladin-ability-score-improvement-2', 'Ability Score Improvement', 'PALADIN', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('paladin-ability-score-improvement-3', 'Ability Score Improvement', 'PALADIN', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('paladin-ability-score-improvement-4', 'Ability Score Improvement', 'PALADIN', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('paladin-ability-score-improvement-5', 'Ability Score Improvement', 'PALADIN', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('paladin-extra-attack', 'Extra Attack', 'PALADIN', NULL, 5, 'Beginning at 5th level, you can attack twice, instead of once, whenever you take the Attack action on your turn.', NULL),
    ('paladin-fighting-style', 'Fighting Style', 'PALADIN', NULL, 2, 'At 2nd level, you adopt a style of fighting as your specialty. Choose one of the following options. You can''t take a Fighting Style option more than once, even if you later get to choose again.', NULL),
    ('patient-defense', 'Patient Defense', 'MONK', NULL, 2, 'You can spend 1 ki point to take the Dodge action as a bonus action on your turn.', NULL),
    ('peerless-skill', 'Peerless Skill', 'BARD', 'LORE', 14, 'Starting at 14th level, when you make an ability check, you can expend one use of Bardic Inspiration. Roll a Bardic Inspiration die and add the number rolled to your ability check. You can choose to do so after you roll the die for the ability check, but before the GM tells you whether you succeed or fail.', NULL),
    ('perfect-self', 'Perfect Self', 'MONK', NULL, 20, 'At 20th level, when you roll for initiative and have no ki points remaining, you regain 4 ki points.', NULL),
    ('persistent-rage', 'Persistent Rage', 'BARBARIAN', NULL, 15, 'Beginning at 15th level, your rage is so fierce that it ends early only if you fall unconscious or if you choose to end it.', NULL),
    ('potent-cantrip', 'Potent Cantrip', 'WIZARD', 'EVOCATION', 6, 'Starting at 6th level, your damaging cantrips affect even creatures that avoid the brunt of the effect. When a creature succeeds on a saving throw against your cantrip, the creature takes half the cantrip''s damage (if any) but suffers no additional effect from the cantrip.', NULL),
    ('primal-champion', 'Primal Champion', 'BARBARIAN', NULL, 20, 'At 20th level, you embody the power of the wilds. Your Strength and Constitution scores increase by 4. Your maximum for those scores is now 24.', NULL),
    ('primal-path', 'Primal Path', 'BARBARIAN', NULL, 3, 'At 3rd level, you choose a path that shapes the nature of your rage. Choose the Path of the Berserker or the Path of the Totem Warrior, both detailed at the end of the class description. Your choice grants you features at 3rd level and again at 6th, 10th, and 14th levels.', NULL),
    ('primal-path-improvement-1', 'Path feature', 'BARBARIAN', NULL, 6, 'At 3rd level, you choose a path that shapes the nature of your rage. Choose the Path of the Berserker or the Path of the Totem Warrior, both detailed at the end of the class description. Your choice grants you features at 3rd level and again at 6th, 10th, and 14th levels.', NULL),
    ('primal-path-improvement-2', 'Path feature', 'BARBARIAN', NULL, 10, 'At 3rd level, you choose a path that shapes the nature of your rage. Choose the Path of the Berserker or the Path of the Totem Warrior, both detailed at the end of the class description. Your choice grants you features at 3rd level and again at 6th, 10th, and 14th levels.', NULL),
    ('primal-path-improvement-3', 'Path feature', 'BARBARIAN', NULL, 14, 'At 3rd level, you choose a path that shapes the nature of your rage. Choose the Path of the Berserker or the Path of the Totem Warrior, both detailed at the end of the class description. Your choice grants you features at 3rd level and again at 6th, 10th, and 14th levels.', NULL),
    ('primeval-awareness', 'Primeval Awareness', 'RANGER', NULL, 3, 'Beginning at 3rd level, you can use your action and expend one ranger spell slot to focus your awareness on the region around you. For 1 minute per level of the spell slot you expend, you can sense whether the following types of creatures are present within 1 mile of you (or within up to 6 miles if you are in your favored terrain): aberrations, celestials, dragons, elementals, fey, fiends, and undead. This feature doesn''t reveal the creatures'' location or number.', NULL),
    ('purity-of-body', 'Purity of Body', 'MONK', NULL, 10, 'At 10th level, your mastery of the ki flowing through you makes you immune to disease and poison.', NULL),
    ('purity-of-spirit', 'Purity of Spirit', 'PALADIN', 'DEVOTION', 15, 'Beginning at 15th level, you are always under the effects of a protection from evil and good spell.', NULL),
    ('quivering-palm', 'Quivering Palm', 'MONK', 'OPEN_HAND', 17, 'At 17th level, you gain the ability to set up lethal vibrations in someone''s body. When you hit a creature with an unarmed strike, you can spend 3 ki points to start these imperceptible vibrations, which last for a number of days equal to your monk level. The vibrations are harmless unless you use your action to end them. To do so, you and the target must be on the same plane of existence. When you use this action, the creature must make a Constitution saving throw. If it fails, it is reduced to 0 hit points. If it succeeds, it takes 10d10 necrotic damage.

You can have only one creature under the effect of this feature at a time. You can choose to end the vibrations harmlessly without using an action.', NULL),
    ('rage', 'Rage', 'BARBARIAN', NULL, 1, 'In battle, you fight with primal ferocity. On your turn, you can enter a rage as a bonus action. While raging, you gain the following benefits if you aren''t wearing heavy armor:

- You have advantage on Strength checks and Strength saving throws.

- When you make a melee weapon Attack using Strength, you gain a +2 bonus to the damage roll. This bonus increases as you level.

- You have Resistance to bludgeoning, piercing, and slashing damage.

If you are able to cast Spells, you can''t cast them or concentrate on them while raging.

Your rage lasts for 1 minute. It ends early if you are knocked Unconscious or if Your Turn ends and you haven''t attacked a hostile creature since your last turn or taken damage since then. You can also end your rage on Your Turn as a Bonus Action.

Once you have raged the maximum number of times for your barbarian level, you must finish a Long Rest before you can rage again. You may rage 2 times at 1st level, 3 at 3rd, 4 at 6th, 5 at 12th, and 6 at 17th.', NULL),
    ('ranger-ability-score-improvement-1', 'Ability Score Improvement', 'RANGER', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('ranger-ability-score-improvement-2', 'Ability Score Improvement', 'RANGER', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('ranger-ability-score-improvement-3', 'Ability Score Improvement', 'RANGER', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('ranger-ability-score-improvement-4', 'Ability Score Improvement', 'RANGER', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('ranger-ability-score-improvement-5', 'Ability Score Improvement', 'RANGER', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('ranger-archetype', 'Ranger Archetype', 'RANGER', NULL, 3, 'At 3rd level, you choose an archetype that you strive to emulate, such as the Hunter. Your choice grants you features at 3rd level and again at 7th, 11th, and 15th level.', NULL),
    ('ranger-archetype-improvement-1', 'Ranger Archetype feature', 'RANGER', NULL, 7, 'At 3rd level, you choose an archetype that you strive to emulate, such as the Hunter. Your choice grants you features at 3rd level and again at 7th, 11th, and 15th level.', NULL),
    ('ranger-archetype-improvement-2', 'Ranger Archetype feature', 'RANGER', NULL, 11, 'At 3rd level, you choose an archetype that you strive to emulate, such as the Hunter. Your choice grants you features at 3rd level and again at 7th, 11th, and 15th level.', NULL),
    ('ranger-archetype-improvement-3', 'Ranger Archetype feature', 'RANGER', NULL, 15, 'At 3rd level, you choose an archetype that you strive to emulate, such as the Hunter. Your choice grants you features at 3rd level and again at 7th, 11th, and 15th level.', NULL),
    ('ranger-extra-attack', 'Extra Attack', 'RANGER', NULL, 5, 'Beginning at 5th level, you can attack twice, instead of once, whenever you take the Attack action on your turn.', NULL),
    ('ranger-fighting-style', 'Fighting Style', 'RANGER', NULL, 2, 'At 2nd level, you adopt a particular style of fighting as your specialty. Choose one of the following options. You can''t take a Fighting Style option more than once, even if you later get to choose again.', NULL),
    ('ranger-lands-stride', 'Land''s Stride', 'RANGER', NULL, 8, 'Starting at 8th level, moving through nonmagical difficult terrain costs you no extra movement. You can also pass through nonmagical plants without being slowed by them and without taking damage from them if they have thorns, spines, or a similar hazard.

In addition, you have advantage on saving throws against plants that are magically created or manipulated to impede movement, such those created by the entangle spell.', NULL),
    ('reckless-attack', 'Reckless Attack', 'BARBARIAN', NULL, 2, 'Starting at 2nd level, you can throw aside all concern for defense to attack with fierce desperation. When you make your first attack on your turn, you can decide to attack recklessly. Doing so gives you advantage on melee weapon attack rolls using Strength during this turn, but attack rolls against you have advantage until your next turn.', NULL),
    ('relentless-rage', 'Relentless Rage', 'BARBARIAN', NULL, 11, 'Starting at 11th level, your rage can keep you fighting despite grievous wounds. If you drop to 0 hit points while you''re raging and don''t die outright, you can make a DC 10 Constitution saving throw. If you succeed, you drop to 1 hit point instead.

Each time you use this feature after the first, the DC increases by 5. When you finish a short or long rest, the DC resets to 10.', NULL),
    ('reliable-talent', 'Reliable Talent', 'ROGUE', NULL, 11, 'By 11th level, you have refined your chosen skills until they approach perfection. Whenever you make an ability check that lets you add your proficiency bonus, you can treat a d20 roll of 9 or lower as a 10.', NULL),
    ('remarkable-athlete', 'Remarkable Athlete', 'FIGHTER', 'CHAMPION', 7, 'Starting at 7th level, you can add half your proficiency bonus (round up) to any Strength, Dexterity, or Constitution check you make that doesn''t already use your proficiency bonus. In addition, when you make a running long jump, the distance you can cover increases by a number of feet equal to your Strength modifier.', NULL),
    ('retaliation', 'Retaliation', 'BARBARIAN', 'BERSERKER', 14, 'Starting at 14th level, when you take damage from a creature that is within 5 feet of you, you can use your reaction to make a melee weapon Attack against that creature.', NULL),
    ('rogue-ability-score-improvement-1', 'Ability Score Improvement', 'ROGUE', NULL, 4, 'When you reach 4th level, and again at 8th, 10th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('rogue-ability-score-improvement-2', 'Ability Score Improvement', 'ROGUE', NULL, 8, 'When you reach 4th level, and again at 8th, 10th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('rogue-ability-score-improvement-3', 'Ability Score Improvement', 'ROGUE', NULL, 10, 'When you reach 4th level, and again at 8th, 10th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('rogue-ability-score-improvement-4', 'Ability Score Improvement', 'ROGUE', NULL, 12, 'When you reach 4th level, and again at 8th, 10th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('rogue-ability-score-improvement-5', 'Ability Score Improvement', 'ROGUE', NULL, 16, 'When you reach 4th level, and again at 8th, 10th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('rogue-ability-score-improvement-6', 'Ability Score Improvement', 'ROGUE', NULL, 19, 'When you reach 4th level, and again at 8th, 10th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('rogue-evasion', 'Evasion', 'ROGUE', NULL, 7, 'Beginning at 7th level, you can nimbly dodge out of the way of certain area effects, such as a red dragon''s fiery breath or an ice storm spell. When you are subjected to an effect that allows you to make a Dexterity saving throw to take only half damage, you instead take no damage if you succeed on the saving throw, and only half damage if you fail.', NULL),
    ('rogue-expertise-1', 'Expertise', 'ROGUE', NULL, 1, 'At 1st level, choose two of your skill proficiencies, or one of your skill proficiencies and your proficiency with thieves'' tools. Your proficiency bonus is doubled for any ability check you make that uses either of the chosen proficiencies.

At 6th level, you can choose two more of your proficiencies (in skills or with thieves'' tools) to gain this benefit', NULL),
    ('rogue-expertise-2', 'Expertise', 'ROGUE', NULL, 6, 'At 1st level, choose two of your skill proficiencies, or one of your skill proficiencies and your proficiency with thieves'' tools. Your proficiency bonus is doubled for any ability check you make that uses either of the chosen proficiencies.

At 6th level, you can choose two more of your proficiencies (in skills or with thieves'' tools) to gain this benefit', NULL),
    ('roguish-archetype', 'Roguish Archetype', 'ROGUE', NULL, 3, 'At 3rd level, you choose an archetype that you emulate in the exercise of your rogue abilities, such as Thief. Additional archetypes are available in the original source material. Your archetype choice grants you features at 3rd level and then again at 9th, 13th, and 17th level.', NULL),
    ('roguish-archetype-improvement-1', 'Roguish Archetype feature', 'ROGUE', NULL, 9, 'At 3rd level, you choose an archetype that you emulate in the exercise of your rogue abilities, such as Thief. Additional archetypes are available in the original source material. Your archetype choice grants you features at 3rd level and then again at 9th, 13th, and 17th level.', NULL),
    ('roguish-archetype-improvement-2', 'Roguish Archetype feature', 'ROGUE', NULL, 13, 'At 3rd level, you choose an archetype that you emulate in the exercise of your rogue abilities, such as Thief. Additional archetypes are available in the original source material. Your archetype choice grants you features at 3rd level and then again at 9th, 13th, and 17th level.', NULL),
    ('roguish-archetype-improvement-3', 'Roguish Archetype feature', 'ROGUE', NULL, 17, 'At 3rd level, you choose an archetype that you emulate in the exercise of your rogue abilities, such as Thief. Additional archetypes are available in the original source material. Your archetype choice grants you features at 3rd level and then again at 9th, 13th, and 17th level.', NULL),
    ('sacred-oath', 'Sacred Oath', 'PALADIN', NULL, 3, 'When you reach 3rd level, you swear the oath that binds you as a paladin forever. Up to this time you have been in a preparatory stage, committed to the path but not yet sworn to it. Now you choose an oath, such as the Oath of Devotion.

Your choice grants you features at 3rd level and again at 7th, 15th, and 20th level. Those features include oath spells and the Channel Divinity feature.', NULL),
    ('sacred-oath-improvement-1', 'Sacred Oath feature', 'PALADIN', NULL, 7, 'When you reach 3rd level, you swear the oath that binds you as a paladin forever. Up to this time you have been in a preparatory stage, committed to the path but not yet sworn to it. Now you choose an oath, such as the Oath of Devotion.

Your choice grants you features at 3rd level and again at 7th, 15th, and 20th level. Those features include oath spells and the Channel Divinity feature.', NULL),
    ('sacred-oath-improvement-2', 'Sacred Oath feature', 'PALADIN', NULL, 15, 'When you reach 3rd level, you swear the oath that binds you as a paladin forever. Up to this time you have been in a preparatory stage, committed to the path but not yet sworn to it. Now you choose an oath, such as the Oath of Devotion.

Your choice grants you features at 3rd level and again at 7th, 15th, and 20th level. Those features include oath spells and the Channel Divinity feature.', NULL),
    ('sacred-oath-improvement-3', 'Sacred Oath feature', 'PALADIN', NULL, 20, 'When you reach 3rd level, you swear the oath that binds you as a paladin forever. Up to this time you have been in a preparatory stage, committed to the path but not yet sworn to it. Now you choose an oath, such as the Oath of Devotion.

Your choice grants you features at 3rd level and again at 7th, 15th, and 20th level. Those features include oath spells and the Channel Divinity feature.', NULL),
    ('sculpt-spells', 'Sculpt Spells', 'WIZARD', 'EVOCATION', 2, 'Beginning at 2nd level, you can create pockets of relative safety within the effects of your evocation spells. When you cast an evocation spell that affects other creatures that you can see, you can choose a number of them equal to 1 + the spell''s level. The chosen creatures automatically succeed on their saving throws against the spell, and they take no damage if they would normally take half damage on a successful save.', NULL),
    ('second-story-work', 'Second-Story Work', 'ROGUE', 'THIEF', 3, 'When you choose this archetype at 3rd level, you gain the ability to climb faster than normal; climbing no longer costs you extra movement.

In addition, when you make a running jump, the distance you cover increases by a number of feet equal to your Dexterity modifier.', NULL),
    ('second-wind', 'Second Wind', 'FIGHTER', NULL, 1, 'You have a limited well of stamina that you can draw on to protect yourself from harm. On your turn, you can use a bonus action to regain hit points equal to 1d10 + your fighter level. Once you use this feature, you must finish a short or long rest before you can use it again.', NULL),
    ('signature-spell', 'Signature Spell', 'WIZARD', NULL, 20, 'When you reach 20th level, you gain mastery over two powerful spells and can cast them with little effort. Choose two 3rd-level wizard spells in your spellbook as your signature spells. You always have these spells prepared, they don''t count against the number of spells you have prepared, and you can cast each of them once at 3rd level without expending a spell slot. When you do so, you can''t do so again until you finish a short or long rest.

If you want to cast either spell at a higher level, you must expend a spell slot as normal.', NULL),
    ('slippery-mind', 'Slippery Mind', 'ROGUE', NULL, 15, 'By 15th level, you have acquired greater mental strength. You gain proficiency in Wisdom saving throws.', NULL),
    ('slow-fall', 'Slow Fall', 'MONK', NULL, 4, 'Beginning at 4th level, you can use your reaction when you fall to reduce any falling damage you take by an amount equal to five times your monk level.', NULL),
    ('sneak-attack', 'Sneak Attack', 'ROGUE', NULL, 1, 'Beginning at 1st level, you know how to strike subtly and exploit a foe''s distraction. Once per turn, you can deal an extra 1d6 damage to one creature you hit with an attack if you have advantage on the attack roll. The attack must use a finesse or a ranged weapon.

You don''t need advantage on the attack roll if another enemy of the target is within 5 feet of it, that enemy isn''t incapacitated, and you don''t have disadvantage on the attack roll.

The amount of the extra damage increases as you gain levels in this class, as shown in the Sneak Attack column of the Rogue table.', NULL),
    ('song-of-rest-d10', 'Song of Rest (d10)', 'BARD', NULL, 13, 'Beginning at 2nd level, you can use soothing music or oration to help revitalize your wounded allies during a short rest. If you or any friendly creatures who can hear your performance regain hit points at the end of the short rest by spending one or more Hit Dice, each of those creatures regains an extra 1d6 hit points. 

The extra hit points increase when you reach certain levels in this class: to 1d8 at 9th level, to 1d10 at 13th level, and to 1d12 at 17th level.', NULL),
    ('song-of-rest-d12', 'Song of Rest (d12)', 'BARD', NULL, 17, 'Beginning at 2nd level, you can use soothing music or oration to help revitalize your wounded allies during a short rest. If you or any friendly creatures who can hear your performance regain hit points at the end of the short rest by spending one or more Hit Dice, each of those creatures regains an extra 1d6 hit points. 

The extra hit points increase when you reach certain levels in this class: to 1d8 at 9th level, to 1d10 at 13th level, and to 1d12 at 17th level.', NULL),
    ('song-of-rest-d6', 'Song of Rest (d6)', 'BARD', NULL, 2, 'Beginning at 2nd level, you can use soothing music or oration to help revitalize your wounded allies during a short rest. If you or any friendly creatures who can hear your performance regain hit points at the end of the short rest by spending one or more Hit Dice, each of those creatures regains an extra 1d6 hit points. 

The extra hit points increase when you reach certain levels in this class: to 1d8 at 9th level, to 1d10 at 13th level, and to 1d12 at 17th level.', NULL),
    ('song-of-rest-d8', 'Song of Rest (d8)', 'BARD', NULL, 9, 'Beginning at 2nd level, you can use soothing music or oration to help revitalize your wounded allies during a short rest. If you or any friendly creatures who can hear your performance regain hit points at the end of the short rest by spending one or more Hit Dice, each of those creatures regains an extra 1d6 hit points. 

The extra hit points increase when you reach certain levels in this class: to 1d8 at 9th level, to 1d10 at 13th level, and to 1d12 at 17th level.', NULL),
    ('sorcerer-ability-score-improvement-1', 'Ability Score Improvement', 'SORCERER', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('sorcerer-ability-score-improvement-2', 'Ability Score Improvement', 'SORCERER', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('sorcerer-ability-score-improvement-3', 'Ability Score Improvement', 'SORCERER', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('sorcerer-ability-score-improvement-4', 'Ability Score Improvement', 'SORCERER', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('sorcerer-ability-score-improvement-5', 'Ability Score Improvement', 'SORCERER', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('sorcerous-origin', 'Sorcerous Origin', 'SORCERER', NULL, 1, 'Choose a sorcerous origin, which describes the source of your innate magical power, such as Draconic Bloodline.

Your choice grants you features when you choose it at 1st level and again at 6th, 14th, and 18th level.', NULL),
    ('sorcerous-origin-improvement-1', 'Sorcerous Origin feature', 'SORCERER', NULL, 6, 'Choose a sorcerous origin, which describes the source of your innate magical power, such as Draconic Bloodline.

Your choice grants you features when you choose it at 1st level and again at 6th, 14th, and 18th level.', NULL),
    ('sorcerous-origin-improvement-2', 'Sorcerous Origin feature', 'SORCERER', NULL, 14, 'Choose a sorcerous origin, which describes the source of your innate magical power, such as Draconic Bloodline.

Your choice grants you features when you choose it at 1st level and again at 6th, 14th, and 18th level.', NULL),
    ('sorcerous-origin-improvement-3', 'Sorcerous Origin feature', 'SORCERER', NULL, 18, 'Choose a sorcerous origin, which describes the source of your innate magical power, such as Draconic Bloodline.

Your choice grants you features when you choose it at 1st level and again at 6th, 14th, and 18th level.', NULL),
    ('sorcerous-restoration', 'Sorcerous Restoration', 'SORCERER', NULL, 20, 'At 20th level, you regain 4 expended sorcery points whenever you finish a short rest.', NULL),
    ('spell-mastery', 'Spell Mastery', 'WIZARD', NULL, 18, 'At 18th level, you have achieved such mastery over certain spells that you can cast them at will. Choose a 1st-level wizard spell and a 2nd-level wizard spell that are in your spellbook. You can cast those spells at their lowest level without expending a spell slot when you have them prepared. If you want to cast either spell at a higher level, you must expend a spell slot as normal.

By spending 8 hours in study, you can exchange one or both of the spells you chose for different spells of the same levels.', NULL),
    ('spellcasting-bard', 'Spellcasting: Bard', 'BARD', NULL, 1, 'You have learned to untangle and reshape the fabric of reality in harmony with your wishes and music. Your spells are part of your vast repertoire, magic that you can tune to different situations.', NULL),
    ('spellcasting-cleric', 'Spellcasting: Cleric', 'CLERIC', NULL, 1, 'As a conduit for divine power, you can cast cleric spells.', NULL),
    ('spellcasting-druid', 'Spellcasting: Druid', 'DRUID', NULL, 1, 'Drawing on the divine essence of nature itself, you can cast spells to shape that essence to your will.', NULL),
    ('spellcasting-paladin', 'Spellcasting: Paladin', 'PALADIN', NULL, 2, 'By 2nd level, you have learned to draw on divine magic through meditation and prayer to cast spells as a cleric does.', NULL),
    ('spellcasting-ranger', 'Spellcasting: Ranger', 'RANGER', NULL, 2, 'By the time you reach 2nd level, you have learned to use the magical essence of nature to cast spells, much as a druid does.', NULL),
    ('spellcasting-sorcerer', 'Spellcasting: Sorcerer', 'SORCERER', NULL, 1, 'An event in your past, or in the life of a parent or ancestor, left an indelible mark on you, infusing you with arcane magic. This font of magic, whatever its origin, fuels your spells.', NULL),
    ('spellcasting-wizard', 'Spellcasting: Wizard', 'WIZARD', NULL, 1, 'As a student of arcane magic, you have a spellbook containing spells that show the first glimmerings of your true power.', NULL),
    ('step-of-the-wind', 'Step of the Wind', 'MONK', NULL, 2, 'You can spend 1 ki point to take the Disengage or Dash action as a bonus action on your turn, and your jump distance is doubled for the turn.', NULL),
    ('stillness-of-mind', 'Stillness of Mind', 'MONK', NULL, 7, 'Starting at 7th level, you can use your action to end one effect on yourself that is causing you to be charmed or frightened.', NULL),
    ('stroke-of-luck', 'Stroke of Luck', 'ROGUE', NULL, 20, 'At 20th level, you have an uncanny knack for succeeding when you need to. If your attack misses a target within range, you can turn the miss into a hit. Alternatively, if you fail an ability check, you can treat the d20 roll as a 20.

Once you use this feature, you can''t use it again until you finish a short or long rest.', NULL),
    ('stunning-strike', 'Stunning Strike', 'MONK', NULL, 5, 'Starting at 5th level, you can interfere with the flow of ki in an opponent''s body. When you hit another creature with a melee weapon attack, you can spend 1 ki point to attempt a stunning strike. The target must succeed on a Constitution saving throw or be stunned until the end of your next turn.', NULL),
    ('superior-critical', 'Superior Critical', 'FIGHTER', 'CHAMPION', 15, 'Starting at 15th level, your weapon attacks score a critical hit on a roll of 18-20.', NULL),
    ('superior-hunters-defense', 'Superior Hunter''s Defense', 'RANGER', 'HUNTER', 15, 'At 15th level, you gain one of the following features of your choice.

Evasion

Stand Against the Tide

Uncanny Dodge', NULL),
    ('superior-inspiration', 'Superior Inspiration', 'BARD', NULL, 20, 'At 20th level, when you roll initiative and have no uses of Bardic Inspiration left, you regain one use.', NULL),
    ('supreme-healing', 'Supreme Healing', 'CLERIC', NULL, 17, 'Starting at 17th level, when you would normally roll one or more dice to restore hit points with a spell, you instead use the highest number possible for each die. For example, instead of restoring 2d6 hit points to a creature, you restore 12.', NULL),
    ('supreme-sneak', 'Supreme Sneak', 'ROGUE', 'THIEF', 9, 'Starting at 9th level, you have advantage on a Dexterity (Stealth) check if you move no more than half your speed on the same turn.', NULL),
    ('survivor', 'Survivor', 'FIGHTER', 'CHAMPION', 18, 'At 18th level, you attain the pinnacle of resilience in battle. At the start of each of your turns, you regain hit points equal to 5 + your Constitution modifier if you have no more than half of your hit points left. You don''t gain this benefit if you have 0 hit points.', NULL);
INSERT INTO srd_features (key, name, character_class, subclass, level, description, parent_key) VALUES
    ('thiefs-reflexes', 'Thief''s Reflexes', 'ROGUE', 'THIEF', 17, 'When you reach 17th level, you have become adept at laying ambushes and quickly escaping danger. You can take two turns during the first round of any combat. You take your first turn at your normal initiative and your second turn at your initiative minus 10. You can''t use this feature when you are surprised.', NULL),
    ('thieves-cant', 'Thieves'' Cant', 'ROGUE', NULL, 1, 'During your rogue training you learned thieves'' cant, a secret mix of dialect, jargon, and code that allows you to hide messages in seemingly normal conversation. Only another creature that knows thieves'' cant understands such messages. It takes four times longer to convey such a message than it does to speak the same idea plainly.

In addition, you understand a set of secret signs and symbols used to convey short, simple messages, such as whether an area is dangerous or the territory of a thieves'' guild, whether loot is nearby, or whether the people in an area are easy marks or will provide a safe house for thieves on the run.', NULL),
    ('tongue-of-the-sun-and-moon', 'Tongue of the Sun and Moon', 'MONK', NULL, 13, 'Starting at 13th level, you learn to touch the ki of other minds so that you understand all spoken languages. Moreover, any creature that can understand a language can understand what you say.', NULL),
    ('tranquility', 'Tranquility', 'MONK', 'OPEN_HAND', 11, 'Beginning at 11th level, you can enter a special meditation that surrounds you with an aura of peace. At the end of a long rest, you gain the effect of a sanctuary spell that lasts until the start of your next long rest (the spell can end early as normal). The saving throw DC for the spell equals 8 + your Wisdom modifier + your proficiency bonus.', NULL),
    ('unarmored-movement-1', 'Unarmored Movement', 'MONK', NULL, 2, 'Starting at 2nd level, your speed increases by 10 feet while you are not wearing armor or wielding a shield. This bonus increases when you reach certain monk levels, as shown in Table: The Monk.

At 9th level, you gain the ability to move along vertical surfaces and across liquids on your turn without falling during the move.', NULL),
    ('unarmored-movement-2', 'Unarmored Movement', 'MONK', NULL, 9, 'Starting at 2nd level, your speed increases by 10 feet while you are not wearing armor or wielding a shield. This bonus increases when you reach certain monk levels, as shown in Table: The Monk.

At 9th level, you gain the ability to move along vertical surfaces and across liquids on your turn without falling during the move.', NULL),
    ('uncanny-dodge', 'Uncanny Dodge', 'ROGUE', NULL, 5, 'Starting at 5th level, when an attacker that you can see hits you with an attack, you can use your reaction to halve the attack''s damage against you.', NULL),
    ('use-magic-device', 'Use Magic Device', 'ROGUE', 'THIEF', 13, 'By 13th level, you have learned enough about the workings of magic that you can improvise the use of items even when they are not intended for you. You ignore all class, race, and level requirements on the use of magic items.', NULL),
    ('vanish', 'Vanish', 'RANGER', NULL, 14, 'Starting at 14th level, you can use the Hide action as a bonus action on your turn. Also, you can''t be tracked by nonmagical means, unless you choose to leave a trail.', NULL),
    ('warlock-ability-score-improvement-1', 'Ability Score Improvement', 'WARLOCK', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('warlock-ability-score-improvement-2', 'Ability Score Improvement', 'WARLOCK', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('warlock-ability-score-improvement-3', 'Ability Score Improvement', 'WARLOCK', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('warlock-ability-score-improvement-4', 'Ability Score Improvement', 'WARLOCK', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('warlock-ability-score-improvement-5', 'Ability Score Improvement', 'WARLOCK', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('wholeness-of-body', 'Wholeness of Body', 'MONK', 'OPEN_HAND', 6, 'At 6th level, you gain the ability to heal yourself. As an action, you can regain hit points equal to three times your monk level. You must finish a long rest before you can use this feature again.', NULL),
    ('wild-shape-cr-1-2-or-below-no-flying-speed', 'Wild Shape (CR 1/2 or below, no flying speed)', 'DRUID', NULL, 4, 'Starting at 2nd level, you can use your action to magically assume the shape of a beast that you have seen before. You can use this feature twice. You regain expended uses when you finish a short or long rest.

Your druid level determines the beasts you can transform into, as shown in the Beast Shapes table. At 2nd level, for example, you can transform into any beast that has a challenge rating of 1/4 or lower that doesn''t have a flying or swimming speed.

You can stay in a beast shape for a number of hours equal to half your druid level (rounded down). You then revert to your normal form unless you expend another use of this feature. You can revert to your normal form earlier by using a bonus action on your turn. You automatically revert if you fall unconscious, drop to 0 hit points, or die.

While you are transformed, the following rules apply:

- Your game statistics are replaced by the statistics of the beast, but you retain your alignment, personality, and Intelligence, Wisdom, and Charisma scores. You also retain all of your skill and saving throw proficiencies, in addition to gaining those of the creature. If the creature has the same proficiency as you and the bonus in its stat block is higher than yours, use the creature''s bonus instead of yours. If the creature has any legendary or lair actions, you can''t use them.

- When you transform, you assume the beast''s hit points and Hit Dice. When you revert to your normal form, you return to the number of hit points you had before you transformed. However, if you revert as a result of dropping to 0 hit points, any excess damage carries over to your normal form. For example, if you take 10 damage in animal form and have only 1 hit point left, you revert and take 9 damage. As long as the excess damage doesn''t reduce your normal form to 0 hit points, you aren''t knocked unconscious.

- You can''t cast spells, and your ability to speak or take any action that requires hands is limited to the capabilities of your beast form. Transforming doesn''t break your concentration on a spell you''ve already cast, however, or prevent you from taking actions that are part of a spell, such as call lightning, that you''ve already cast.

- You retain the benefit of any features from your class, race, or other source and can use them if the new form is physically capable of doing so. However, you can''t use any of your special senses, such as darkvision, unless your new form also has that sense.

- You choose whether your equipment falls to the ground in your space, merges into your new form, or is worn by it. Worn equipment functions as normal, but the GM decides whether it is practical for the new form to wear a piece of equipment, based on the creature''s shape and size. Your equipment doesn''t change size or shape to match the new form, and any equipment that the new form can''t wear must either fall to the ground or merge with it. Equipment that merges with the form has no effect until you leave the form.', NULL),
    ('wild-shape-cr-1-4-or-below-no-flying-or-swim-speed', 'Wild Shape (CR 1/4 or below, no flying or swim speed)', 'DRUID', NULL, 2, 'Starting at 2nd level, you can use your action to magically assume the shape of a beast that you have seen before. You can use this feature twice. You regain expended uses when you finish a short or long rest.

Your druid level determines the beasts you can transform into, as shown in the Beast Shapes table. At 2nd level, for example, you can transform into any beast that has a challenge rating of 1/4 or lower that doesn''t have a flying or swimming speed.

You can stay in a beast shape for a number of hours equal to half your druid level (rounded down). You then revert to your normal form unless you expend another use of this feature. You can revert to your normal form earlier by using a bonus action on your turn. You automatically revert if you fall unconscious, drop to 0 hit points, or die.

While you are transformed, the following rules apply:

- Your game statistics are replaced by the statistics of the beast, but you retain your alignment, personality, and Intelligence, Wisdom, and Charisma scores. You also retain all of your skill and saving throw proficiencies, in addition to gaining those of the creature. If the creature has the same proficiency as you and the bonus in its stat block is higher than yours, use the creature''s bonus instead of yours. If the creature has any legendary or lair actions, you can''t use them.

- When you transform, you assume the beast''s hit points and Hit Dice. When you revert to your normal form, you return to the number of hit points you had before you transformed. However, if you revert as a result of dropping to 0 hit points, any excess damage carries over to your normal form. For example, if you take 10 damage in animal form and have only 1 hit point left, you revert and take 9 damage. As long as the excess damage doesn''t reduce your normal form to 0 hit points, you aren''t knocked unconscious.

- You can''t cast spells, and your ability to speak or take any action that requires hands is limited to the capabilities of your beast form. Transforming doesn''t break your concentration on a spell you''ve already cast, however, or prevent you from taking actions that are part of a spell, such as call lightning, that you''ve already cast.

- You retain the benefit of any features from your class, race, or other source and can use them if the new form is physically capable of doing so. However, you can''t use any of your special senses, such as darkvision, unless your new form also has that sense.

- You choose whether your equipment falls to the ground in your space, merges into your new form, or is worn by it. Worn equipment functions as normal, but the GM decides whether it is practical for the new form to wear a piece of equipment, based on the creature''s shape and size. Your equipment doesn''t change size or shape to match the new form, and any equipment that the new form can''t wear must either fall to the ground or merge with it. Equipment that merges with the form has no effect until you leave the form.', NULL),
    ('wild-shape-cr-1-or-below', 'Wild Shape (CR 1 or below)', 'DRUID', NULL, 8, 'Starting at 2nd level, you can use your action to magically assume the shape of a beast that you have seen before. You can use this feature twice. You regain expended uses when you finish a short or long rest.

Your druid level determines the beasts you can transform into, as shown in the Beast Shapes table. At 2nd level, for example, you can transform into any beast that has a challenge rating of 1/4 or lower that doesn''t have a flying or swimming speed.

You can stay in a beast shape for a number of hours equal to half your druid level (rounded down). You then revert to your normal form unless you expend another use of this feature. You can revert to your normal form earlier by using a bonus action on your turn. You automatically revert if you fall unconscious, drop to 0 hit points, or die.

While you are transformed, the following rules apply:

- Your game statistics are replaced by the statistics of the beast, but you retain your alignment, personality, and Intelligence, Wisdom, and Charisma scores. You also retain all of your skill and saving throw proficiencies, in addition to gaining those of the creature. If the creature has the same proficiency as you and the bonus in its stat block is higher than yours, use the creature''s bonus instead of yours. If the creature has any legendary or lair actions, you can''t use them.

- When you transform, you assume the beast''s hit points and Hit Dice. When you revert to your normal form, you return to the number of hit points you had before you transformed. However, if you revert as a result of dropping to 0 hit points, any excess damage carries over to your normal form. For example, if you take 10 damage in animal form and have only 1 hit point left, you revert and take 9 damage. As long as the excess damage doesn''t reduce your normal form to 0 hit points, you aren''t knocked unconscious.

- You can''t cast spells, and your ability to speak or take any action that requires hands is limited to the capabilities of your beast form. Transforming doesn''t break your concentration on a spell you''ve already cast, however, or prevent you from taking actions that are part of a spell, such as call lightning, that you''ve already cast.

- You retain the benefit of any features from your class, race, or other source and can use them if the new form is physically capable of doing so. However, you can''t use any of your special senses, such as darkvision, unless your new form also has that sense.

- You choose whether your equipment falls to the ground in your space, merges into your new form, or is worn by it. Worn equipment functions as normal, but the GM decides whether it is practical for the new form to wear a piece of equipment, based on the creature''s shape and size. Your equipment doesn''t change size or shape to match the new form, and any equipment that the new form can''t wear must either fall to the ground or merge with it. Equipment that merges with the form has no effect until you leave the form.', NULL),
    ('wizard-ability-score-improvement-1', 'Ability Score Improvement', 'WIZARD', NULL, 4, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('wizard-ability-score-improvement-2', 'Ability Score Improvement', 'WIZARD', NULL, 8, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('wizard-ability-score-improvement-3', 'Ability Score Improvement', 'WIZARD', NULL, 12, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('wizard-ability-score-improvement-4', 'Ability Score Improvement', 'WIZARD', NULL, 16, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('wizard-ability-score-improvement-5', 'Ability Score Improvement', 'WIZARD', NULL, 19, 'When you reach 4th level, and again at 8th, 12th, 16th, and 19th level, you can increase one ability score of your choice by 2, or you can increase two ability scores of your choice by 1. As normal, you can''t increase an ability score above 20 using this feature.', NULL),
    ('circle-of-the-land-arctic', 'Circle of the Land: Arctic', 'DRUID', 'LAND', 2, 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', 'circle-of-the-land'),
    ('circle-of-the-land-coast', 'Circle of the Land: Coast', 'DRUID', 'LAND', 2, 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', 'circle-of-the-land'),
    ('circle-of-the-land-desert', 'Circle of the Land: Desert', 'DRUID', 'LAND', 2, 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', 'circle-of-the-land'),
    ('circle-of-the-land-forest', 'Circle of the Land: Forest', 'DRUID', 'LAND', 2, 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', 'circle-of-the-land'),
    ('circle-of-the-land-grassland', 'Circle of the Land: Grassland', 'DRUID', 'LAND', 2, 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', 'circle-of-the-land'),
    ('circle-of-the-land-mountain', 'Circle of the Land: Mountain', 'DRUID', 'LAND', 2, 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', 'circle-of-the-land'),
    ('circle-of-the-land-swamp', 'Circle of the Land: Swamp', 'DRUID', 'LAND', 2, 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', 'circle-of-the-land'),
    ('defensive-tactics-escape-the-horde', 'Defensive Tactics: Escape the Horde', 'RANGER', 'HUNTER', 7, 'Opportunity attacks against you are made with disadvantage.', 'defensive-tactics'),
    ('defensive-tactics-multiattack-defense', 'Defensive Tactics: Multiattack Defense', 'RANGER', 'HUNTER', 7, 'When a creature hits you with an attack, you gain a +4 bonus to AC against all subsequent attacks made by that creature for the rest of the turn.', 'defensive-tactics'),
    ('defensive-tactics-steel-will', 'Defensive Tactics: Steel Will', 'RANGER', 'HUNTER', 7, 'You have advantage on saving throws against being frightened.', 'defensive-tactics'),
    ('dragon-ancestor-black---acid-damage', 'Dragon Ancestor: Black - Acid Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('dragon-ancestor-blue---lightning-damage', 'Dragon Ancestor: Blue - Lightning Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('dragon-ancestor-brass---fire-damage', 'Dragon Ancestor: Brass - Fire Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('dragon-ancestor-bronze---lightning-damage', 'Dragon Ancestor: Bronze - Lightning Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('dragon-ancestor-copper---acid-damage', 'Dragon Ancestor: Copper - Acid Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('dragon-ancestor-gold---fire-damage', 'Dragon Ancestor: Gold - Fire Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('dragon-ancestor-green---poison-damage', 'Dragon Ancestor: Green - Poison Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('dragon-ancestor-red---fire-damage', 'Dragon Ancestor: Red - Fire Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('dragon-ancestor-silver---cold-damage', 'Dragon Ancestor: Silver - Cold Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('dragon-ancestor-white---cold-damage', 'Dragon Ancestor: White - Cold Damage', 'SORCERER', 'DRACONIC', 1, 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', 'dragon-ancestor'),
    ('eldritch-invocation-agonizing-blast', 'Eldritch Invocation: Agonizing Blast', 'WARLOCK', NULL, 2, 'When you cast eldritch blast, add your Charisma modifier to the damage it deals on a hit.', 'eldritch-invocations'),
    ('eldritch-invocation-armor-of-shadows', 'Eldritch Invocation: Armor of Shadows', 'WARLOCK', NULL, 2, 'You can cast mage armor on yourself at will, without expending a spell slot or material components.', 'eldritch-invocations'),
    ('eldritch-invocation-ascendant-step', 'Eldritch Invocation: Ascendant Step', 'WARLOCK', NULL, 9, 'You can cast levitate on yourself at will, without expending a spell slot or material components.', 'eldritch-invocations'),
    ('eldritch-invocation-beast-speech', 'Eldritch Invocation: Beast Speech', 'WARLOCK', NULL, 2, 'You can cast speak with animals at will, without expending a spell slot.', 'eldritch-invocations'),
    ('eldritch-invocation-beguiling-influence', 'Eldritch Invocation: Beguiling Influence', 'WARLOCK', NULL, 2, 'You gain proficiency in the Deception and Persuasion skills.', 'eldritch-invocations'),
    ('eldritch-invocation-bewitching-whispers', 'Eldritch Invocation: Bewitching Whispers', 'WARLOCK', NULL, 7, 'You can cast compulsion once using a warlock spell slot. You can''t do so again until you finish a long rest.', 'eldritch-invocations'),
    ('eldritch-invocation-book-of-ancient-secrets', 'Eldritch Invocation: Book of Ancient Secrets', 'WARLOCK', NULL, 2, 'You can now inscribe magical rituals in your Book of Shadows. Choose two 1st-level spells that have the ritual tag from any class''s spell list (the two needn''t be from the same list). The spells appear in the book and don''t count against the number of spells you know. With your Book of Shadows in hand, you can cast the chosen spells as rituals. You can''t cast the spells except as rituals, unless you''ve learned them by some other means. You can also cast a warlock spell you know as a ritual if it has the ritual tag.

On your adventures, you can add other ritual spells to your Book of Shadows. When you find such a spell, you can add it to the book if the spell''s level is equal to or less than half your warlock level (rounded up) and if you can spare the time to transcribe the spell. For each level of the spell, the transcription process takes 2 hours and costs 50 gp for the rare inks needed to inscribe it.', 'eldritch-invocations'),
    ('eldritch-invocation-chains-of-carceri', 'Eldritch Invocation: Chains of Carceri', 'WARLOCK', NULL, 15, 'You can cast hold monster at will--targeting a celestial, fiend, or elemental--without expending a spell slot or material components. You must finish a long rest before you can use this invocation on the same creature again.', 'eldritch-invocations'),
    ('eldritch-invocation-devils-sight', 'Eldritch Invocation: Devil''s Sight', 'WARLOCK', NULL, 2, 'You can see normally in darkness, both magical and nonmagical, to a distance of 120 feet.', 'eldritch-invocations'),
    ('eldritch-invocation-dreadful-word', 'Eldritch Invocation: Dreadful Word', 'WARLOCK', NULL, 7, 'You can cast confusion once using a warlock spell slot. You can''t do so again until you finish a long rest.', 'eldritch-invocations'),
    ('eldritch-invocation-eldritch-sight', 'Eldritch Invocation: Eldritch Sight', 'WARLOCK', NULL, 2, 'You can cast detect magic at will, without expending a spell slot.', 'eldritch-invocations'),
    ('eldritch-invocation-eldritch-spear', 'Eldritch Invocation: Eldritch Spear', 'WARLOCK', NULL, 2, 'When you cast eldritch blast, its range is 300 feet.', 'eldritch-invocations'),
    ('eldritch-invocation-eyes-of-the-rune-keeper', 'Eldritch Invocation: Eyes of the Rune Keeper', 'WARLOCK', NULL, 2, 'You can read all writing.', 'eldritch-invocations'),
    ('eldritch-invocation-fiendish-vigor', 'Eldritch Invocation: Fiendish Vigor', 'WARLOCK', NULL, 2, 'You can cast false life on yourself at will as a 1st-level spell, without expending a spell slot or material components.', 'eldritch-invocations'),
    ('eldritch-invocation-gaze-of-two-minds', 'Eldritch Invocation: Gaze of Two Minds', 'WARLOCK', NULL, 2, 'You can use your action to touch a willing humanoid and perceive through its senses until the end of your next turn. As long as the creature is on the same plane of existence as you, you can use your action on subsequent turns to maintain this connection, extending the duration until the end of your next turn. While perceiving through the other creature''s senses, you benefit from any special senses possessed by that creature, and you are blinded and deafened to your own surroundings.', 'eldritch-invocations'),
    ('eldritch-invocation-lifedrinker', 'Eldritch Invocation: Lifedrinker', 'WARLOCK', NULL, 12, 'When you hit a creature with your pact weapon, the creature takes extra necrotic damage equal to your Charisma modifier (minimum 1).', 'eldritch-invocations'),
    ('eldritch-invocation-mask-of-many-faces', 'Eldritch Invocation: Mask of Many Faces', 'WARLOCK', NULL, 2, 'You can cast disguise self at will, without expending a spell slot.', 'eldritch-invocations'),
    ('eldritch-invocation-master-of-myriad-forms', 'Eldritch Invocation: Master of Myriad Forms', 'WARLOCK', NULL, 15, 'You can cast alter self at will, without expending a spell slot.', 'eldritch-invocations'),
    ('eldritch-invocation-minions-of-chaos', 'Eldritch Invocation: Minions of Chaos', 'WARLOCK', NULL, 9, 'You can cast conjure elemental once using a warlock spell slot. You can''t do so again until you finish a long rest.', 'eldritch-invocations'),
    ('eldritch-invocation-mire-the-mind', 'Eldritch Invocation: Mire the Mind', 'WARLOCK', NULL, 5, 'You can cast slow once using a warlock spell slot. You can''t do so again until you finish a long rest.', 'eldritch-invocations'),
    ('eldritch-invocation-misty-visions', 'Eldritch Invocation: Misty Visions', 'WARLOCK', NULL, 2, 'You can cast silent image at will, without expending a spell slot or material components.', 'eldritch-invocations'),
    ('eldritch-invocation-one-with-shadows', 'Eldritch Invocation: One with Shadows', 'WARLOCK', NULL, 5, 'When you are in an area of dim light or darkness, you can use your action to become invisible until you move or take an action or a reaction.', 'eldritch-invocations'),
    ('eldritch-invocation-otherworldly-leap', 'Eldritch Invocation: Otherworldly Leap', 'WARLOCK', NULL, 9, 'You can cast jump on yourself at will, without expending a spell slot or material components.', 'eldritch-invocations'),
    ('eldritch-invocation-repelling-blast', 'Eldritch Invocation: Repelling Blast', 'WARLOCK', NULL, 2, 'When you hit a creature with eldritch blast, you can push the creature up to 10 feet away from you in a straight line.', 'eldritch-invocations'),
    ('eldritch-invocation-sculptor-of-flesh', 'Eldritch Invocation: Sculptor of Flesh', 'WARLOCK', NULL, 7, 'You can cast polymorph once using a warlock spell slot. You can''t do so again until you finish a long rest.', 'eldritch-invocations'),
    ('eldritch-invocation-sign-of-ill-omen', 'Eldritch Invocation: Sign of Ill Omen', 'WARLOCK', NULL, 5, 'You can cast bestow curse once using a warlock spell slot. You can''t do so again until you finish a long rest.', 'eldritch-invocations'),
    ('eldritch-invocation-thief-of-five-fates', 'Eldritch Invocation: Thief of Five Fates', 'WARLOCK', NULL, 2, 'You can cast bane once using a warlock spell slot. You can''t do so again until you finish a long rest.', 'eldritch-invocations'),
    ('eldritch-invocation-thirsting-blade', 'Eldritch Invocation: Thirsting Blade', 'WARLOCK', NULL, 5, 'You can attack with your pact weapon twice, instead of once, whenever you take the Attack action on your turn.', 'eldritch-invocations'),
    ('eldritch-invocation-visions-of-distant-realms', 'Eldritch Invocation: Visions of Distant Realms', 'WARLOCK', NULL, 15, 'You can cast arcane eye at will, without expending a spell slot.', 'eldritch-invocations'),
    ('eldritch-invocation-voice-of-the-chain-master', 'Eldritch Invocation: Voice of the Chain Master', 'WARLOCK', NULL, 2, 'You can communicate telepathically with your familiar and perceive through your familiar''s senses as long as you are on the same plane of existence.

Additionally, while perceiving through your familiar''s senses, you can also speak through your familiar in your own voice, even if your familiar is normally incapable of speech.', 'eldritch-invocations'),
    ('eldritch-invocation-whispers-of-the-grave', 'Eldritch Invocation: Whispers of the Grave', 'WARLOCK', NULL, 9, 'You can cast speak with dead at will, without expending a spell slot.', 'eldritch-invocations'),
    ('eldritch-invocation-witch-sight', 'Eldritch Invocation: Witch Sight', 'WARLOCK', NULL, 15, 'You can see the true form of any shapechanger or creature concealed by illusion or transmutation magic while the creature is within 30 feet of you and within line of sight.', 'eldritch-invocations'),
    ('fighter-fighting-style-archery', 'Fighting Style: Archery', 'FIGHTER', NULL, 1, 'You gain a +2 bonus to attack rolls you make with ranged weapons.', 'fighter-fighting-style'),
    ('fighter-fighting-style-defense', 'Fighting Style: Defense', 'FIGHTER', NULL, 1, 'While you are wearing armor, you gain a +1 bonus to AC.', 'fighter-fighting-style'),
    ('fighter-fighting-style-dueling', 'Fighting Style: Dueling', 'FIGHTER', NULL, 1, 'When you are wielding a melee weapon in one hand and no other weapons, you gain a +2 bonus to damage rolls with that weapon.', 'fighter-fighting-style'),
    ('fighter-fighting-style-great-weapon-fighting', 'Fighting Style: Great Weapon Fighting', 'FIGHTER', NULL, 1, 'When you roll a 1 or 2 on a damage die for an attack you make with a melee weapon that you are wielding with two hands, you can reroll the die and must use the new roll, even if the new roll is a 1 or a 2. The weapon must have the two-handed or versatile property for you to gain this benefit.', 'fighter-fighting-style'),
    ('fighter-fighting-style-protection', 'Fighting Style: Protection', 'FIGHTER', NULL, 1, 'When a creature you can see attacks a target other than you that is within 5 feet of you, you can use your reaction to impose disadvantage on the attack roll. You must be wielding a shield.', 'fighter-fighting-style'),
    ('fighter-fighting-style-two-weapon-fighting', 'Fighting Style: Two-Weapon Fighting', 'FIGHTER', NULL, 1, 'When you engage in two-weapon fighting, you can add your ability modifier to the damage of the second attack.', 'fighter-fighting-style'),
    ('fighting-style-defense', 'Fighting Style: Defense', 'PALADIN', NULL, 2, 'While you are wearing armor, you gain a +1 bonus to AC.', 'paladin-fighting-style'),
    ('fighting-style-dueling', 'Fighting Style: Dueling', 'PALADIN', NULL, 2, 'When you are wielding a melee weapon in one hand and no other weapons, you gain a +2 bonus to damage rolls with that weapon.', 'paladin-fighting-style'),
    ('fighting-style-great-weapon-fighting', 'Fighting Style: Great Weapon Fighting', 'PALADIN', NULL, 2, 'When you roll a 1 or 2 on a damage die for an attack you make with a melee weapon that you are wielding with two hands, you can reroll the die and must use the new roll. The weapon must have the two-handed or versatile property for you to gain this benefit.', 'paladin-fighting-style'),
    ('fighting-style-protection', 'Fighting Style: Protection', 'PALADIN', NULL, 2, 'When a creature you can see attacks a target other than you that is within 5 feet of you, you can use your reaction to impose disadvantage on the attack roll. You must be wielding a shield.', 'paladin-fighting-style'),
    ('hunters-prey-colossus-slayer', 'Hunter''s Prey: Colossus Slayer', 'RANGER', 'HUNTER', 3, 'Your tenacity can wear down the most potent foes. When you hit a creature with a weapon attack, the creature takes an extra 1d8 damage if it''s below its hit point maximum. You can deal this extra damage only once per turn.', 'hunters-prey'),
    ('hunters-prey-giant-killer', 'Hunter''s Prey: Giant Killer', 'RANGER', 'HUNTER', 3, 'When a Large or larger creature within 5 feet of you hits or misses you with an attack, you can use your reaction to attack that creature immediately after its attack, provided that you can see the creature.', 'hunters-prey'),
    ('hunters-prey-horde-breaker', 'Hunter''s Prey: Horde Breaker', 'RANGER', 'HUNTER', 3, 'Once on each of your turns when you make a weapon attack, you can make another attack with the same weapon against a different creature that is within 5 feet of the original target and within range of your weapon.', 'hunters-prey'),
    ('metamagic-careful-spell', 'Metamagic: Careful Spell', 'SORCERER', NULL, 3, 'When you cast a spell that forces other creatures to make a saving throw, you can protect some of those creatures from the spell''s full force. To do so, you spend 1 sorcery point and choose a number of those creatures up to your Charisma modifier (minimum of one creature). A chosen creature automatically succeeds on its saving throw against the spell.', 'metamagic-1'),
    ('metamagic-distant-spell', 'Metamagic: Distant Spell', 'SORCERER', NULL, 3, 'When you cast a spell that has a range of 5 feet or greater, you can spend 1 sorcery point to double the range of the spell.

When you cast a spell that has a range of touch, you can spend 1 sorcery point to make the range of the spell 30 feet.', 'metamagic-1'),
    ('metamagic-empowered-spell', 'Metamagic: Empowered Spell', 'SORCERER', NULL, 3, 'When you roll damage for a spell, you can spend 1 sorcery point to reroll a number of the damage dice up to your Charisma modifier (minimum of one). You must use the new rolls.

You can use Empowered Spell even if you have already used a different Metamagic option during the casting of the spell.', 'metamagic-1'),
    ('metamagic-extended-spell', 'Metamagic: Extended Spell', 'SORCERER', NULL, 3, 'When you cast a spell that has a duration of 1 minute or longer, you can spend 1 sorcery point to double its duration, to a maximum duration of 24 hours.', 'metamagic-1'),
    ('metamagic-heightened-spell', 'Metamagic: Heightened Spell', 'SORCERER', NULL, 3, 'When you cast a spell that forces a creature to make a saving throw to resist its effects, you can spend 3 sorcery points to give one target of the spell disadvantage on its first saving throw made against the spell.', 'metamagic-1'),
    ('metamagic-quickened-spell', 'Metamagic: Quickened Spell', 'SORCERER', NULL, 3, 'When you cast a spell that has a casting time of 1 action, you can spend 2 sorcery points to change the casting time to 1 bonus action for this casting.', 'metamagic-1'),
    ('metamagic-subtle-spell', 'Metamagic: Subtle Spell', 'SORCERER', NULL, 3, 'When you cast a spell, you can spend 1 sorcery point to cast it without any somatic or verbal components.', 'metamagic-1'),
    ('multiattack-volley', 'Multiattack: Volley', 'RANGER', 'HUNTER', 11, 'You can use your action to make a ranged attack against any number of creatures within 10 feet of a point you can see within your weapon''s range. You must have ammunition for each target, as normal, and you make a separate attack roll for each target.', 'multiattack'),
    ('multiattack-whirlwind-attack', 'Multiattack: Whirlwind Attack', 'RANGER', 'HUNTER', 11, 'You can use your action to make a melee attack against any number of creatures within 5 feet of you, with a separate attack roll for each target.', 'multiattack'),
    ('pact-of-the-blade', 'Pact of the Blade', 'WARLOCK', NULL, 3, 'You can use your action to create a pact weapon in your empty hand. You can choose the form that this melee weapon takes each time you create it. You are proficient with it while you wield it. This weapon counts as magical for the purpose of overcoming resistance and immunity to nonmagical attacks and damage.

Your pact weapon disappears if it is more than 5 feet away from you for 1 minute or more. It also disappears if you use this feature again, if you dismiss the weapon (no action required), or if you die.

You can transform one magic weapon into your pact weapon by performing a special ritual while you hold the weapon. You perform the ritual over the course of 1 hour, which can be done during a short rest. You can then dismiss the weapon, shunting it into an extradimensional space, and it appears whenever you create your pact weapon thereafter. You can''t affect an artifact or a sentient weapon in this way. The weapon ceases being your pact weapon if you die, if you perform the 1-hour ritual on a different weapon, or if you use a 1-hour ritual to break your bond to it. The weapon appears at your feet if it is in the extradimensional space when the bond breaks.

If you serve the Fiend, your weapon could be an axe made of black metal and adorned with decorative flames.', 'pact-boon'),
    ('pact-of-the-chain', 'Pact of the Chain', 'WARLOCK', NULL, 3, 'You learn the find familiar spell and can cast it as a ritual. The spell doesn''t count against your number of spells known.

When you cast the spell, you can choose one of the normal forms for your familiar or one of the following special forms: imp, pseudodragon, quasit, or sprite.

Additionally, when you take the Attack action, you can forgo one of your own attacks to allow your familiar to make one attack of its own with its reaction.

Your familiar is more cunning than a typical familiar. Its default form can be a reflection of your patron, with imps and quasits tied to the Fiend.', 'pact-boon'),
    ('pact-of-the-tome', 'Pact of the Tome', 'WARLOCK', NULL, 3, 'Your patron gives you a grimoire called a Book of Shadows. When you gain this feature, choose three cantrips from any class''s spell list (the three needn''t be from the same list). While the book is on your person, you can cast those cantrips at will. They don''t count against your number of cantrips known. If they don''t appear on the warlock spell list, they are nonetheless warlock spells for you.

If you lose your Book of Shadows, you can perform a 1-hour ceremony to receive a replacement from your patron. This ceremony can be performed during a short or long rest, and it destroys the previous book. The book turns to ash when you die.

Your Book of Shadows could be a weighty tome bound in demon hide studded with iron, holding spells of conjuration and a wealth of forbidden lore about the sinister regions of the cosmos, a gift of the Fiend.', 'pact-boon');
INSERT INTO srd_features (key, name, character_class, subclass, level, description, parent_key) VALUES
    ('ranger-fighting-style-archery', 'Fighting Style: Archery', 'RANGER', NULL, 2, 'You gain a +2 bonus to attack rolls you make with ranged weapons.', 'ranger-fighting-style'),
    ('ranger-fighting-style-defense', 'Fighting Style: Defense', 'RANGER', NULL, 2, 'While you are wearing armor, you gain a +1 bonus to AC.', 'ranger-fighting-style'),
    ('ranger-fighting-style-dueling', 'Fighting Style: Dueling', 'RANGER', NULL, 2, 'When you are wielding a melee weapon in one hand and no other weapons, you gain a +2 bonus to damage rolls with that weapon.', 'ranger-fighting-style'),
    ('ranger-fighting-style-two-weapon-fighting', 'Fighting Style: Two-Weapon Fighting', 'RANGER', NULL, 2, 'When you engage in two-weapon fighting, you can add your ability modifier to the damage of the second attack.', 'ranger-fighting-style'),
    ('superior-hunters-defense-evasion', 'Superior Hunter''s Defense: Evasion', 'RANGER', 'HUNTER', 15, 'When you are subjected to an effect, such as a red dragon''s fiery breath or a lightning bolt spell, that allows you to make a Dexterity saving throw to take only half damage, you instead take no damage if you succeed on the saving throw, and only half damage if you fail.', 'superior-hunters-defense'),
    ('superior-hunters-defense-stand-against-the-tide', 'Superior Hunter''s Defense: Stand Against the Tide', 'RANGER', 'HUNTER', 15, 'When a hostile creature misses you with a melee attack, you can use your reaction to force that creature to repeat the same attack against another creature (other than itself) of your choice.', 'superior-hunters-defense'),
    ('superior-hunters-defense-uncanny-dodge', 'Superior Hunter''s Defense: Uncanny Dodge', 'RANGER', 'HUNTER', 15, 'When an attacker that you can see hits you with an attack, you can use your reaction to halve the attack''s damage against you.', 'superior-hunters-defense');

INSERT INTO srd_feature_choice_counts (feature_key, level, count) VALUES
    ('additional-fighting-style', 10, 1),
    ('circle-of-the-land', 2, 1),
    ('defensive-tactics', 7, 1),
    ('dragon-ancestor', 1, 1),
    ('eldritch-invocations', 2, 2),
    ('eldritch-invocations', 5, 3),
    ('eldritch-invocations', 7, 4),
    ('eldritch-invocations', 9, 5),
    ('eldritch-invocations', 12, 6),
    ('eldritch-invocations', 15, 7),
    ('eldritch-invocations', 18, 8),
    ('favored-enemy-1-type', 1, 1),
    ('favored-enemy-2-types', 6, 1),
    ('favored-enemy-3-enemies', 14, 1),
    ('fighter-fighting-style', 1, 1),
    ('hunters-prey', 3, 1),
    ('metamagic-1', 3, 2),
    ('metamagic-2', 10, 1),
    ('metamagic-3', 17, 1),
    ('multiattack', 11, 1),
    ('natural-explorer-1-terrain-type', 1, 1),
    ('natural-explorer-2-terrain-types', 6, 1),
    ('natural-explorer-3-terrain-types', 10, 1),
    ('pact-boon', 3, 1),
    ('paladin-fighting-style', 2, 1),
    ('ranger-fighting-style', 2, 1),
    ('superior-hunters-defense', 15, 1);

INSERT INTO srd_feature_options (feature_key, option_key, position, name, description, min_level, required_feature, required_spell) VALUES
    ('additional-fighting-style', 'fighter-fighting-style-archery', 0, 'Fighting Style: Archery', 'You gain a +2 bonus to attack rolls you make with ranged weapons.', NULL, NULL, NULL),
    ('additional-fighting-style', 'fighter-fighting-style-defense', 1, 'Fighting Style: Defense', 'While you are wearing armor, you gain a +1 bonus to AC.', NULL, NULL, NULL),
    ('additional-fighting-style', 'fighter-fighting-style-dueling', 2, 'Fighting Style: Dueling', 'When you are wielding a melee weapon in one hand and no other weapons, you gain a +2 bonus to damage rolls with that weapon.', NULL, NULL, NULL),
    ('additional-fighting-style', 'fighter-fighting-style-great-weapon-fighting', 3, 'Fighting Style: Great Weapon Fighting', 'When you roll a 1 or 2 on a damage die for an attack you make with a melee weapon that you are wielding with two hands, you can reroll the die and must use the new roll, even if the new roll is a 1 or a 2. The weapon must have the two-handed or versatile property for you to gain this benefit.', NULL, NULL, NULL),
    ('additional-fighting-style', 'fighter-fighting-style-protection', 4, 'Fighting Style: Protection', 'When a creature you can see attacks a target other than you that is within 5 feet of you, you can use your reaction to impose disadvantage on the attack roll. You must be wielding a shield.', NULL, NULL, NULL),
    ('additional-fighting-style', 'fighter-fighting-style-two-weapon-fighting', 5, 'Fighting Style: Two-Weapon Fighting', 'When you engage in two-weapon fighting, you can add your ability modifier to the damage of the second attack.', NULL, NULL, NULL),
    ('circle-of-the-land', 'circle-of-the-land-arctic', 0, 'Circle of the Land: Arctic', 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', NULL, NULL, NULL),
    ('circle-of-the-land', 'circle-of-the-land-coast', 1, 'Circle of the Land: Coast', 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', NULL, NULL, NULL),
    ('circle-of-the-land', 'circle-of-the-land-desert', 2, 'Circle of the Land: Desert', 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', NULL, NULL, NULL),
    ('circle-of-the-land', 'circle-of-the-land-forest', 3, 'Circle of the Land: Forest', 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', NULL, NULL, NULL),
    ('circle-of-the-land', 'circle-of-the-land-grassland', 4, 'Circle of the Land: Grassland', 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', NULL, NULL, NULL),
    ('circle-of-the-land', 'circle-of-the-land-mountain', 5, 'Circle of the Land: Mountain', 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', NULL, NULL, NULL),
    ('circle-of-the-land', 'circle-of-the-land-swamp', 6, 'Circle of the Land: Swamp', 'The Circle of the Land is made up of mystics and sages who safeguard ancient knowledge and rites through a vast oral tradition. These druids meet within sacred circles of trees or standing stones to whisper primal secrets in Druidic. The circle''s wisest members preside as the chief priests of communities that hold to the Old Faith and serve as advisors to the rulers of those folk. As a member of this circle, your magic is influenced by the land where you were initiated into the circle''s mysterious rites.', NULL, NULL, NULL),
    ('defensive-tactics', 'defensive-tactics-escape-the-horde', 0, 'Defensive Tactics: Escape the Horde', 'Opportunity attacks against you are made with disadvantage.', NULL, NULL, NULL),
    ('defensive-tactics', 'defensive-tactics-multiattack-defense', 1, 'Defensive Tactics: Multiattack Defense', 'When a creature hits you with an attack, you gain a +4 bonus to AC against all subsequent attacks made by that creature for the rest of the turn.', NULL, NULL, NULL),
    ('defensive-tactics', 'defensive-tactics-steel-will', 2, 'Defensive Tactics: Steel Will', 'You have advantage on saving throws against being frightened.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-black---acid-damage', 0, 'Dragon Ancestor: Black - Acid Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-blue---lightning-damage', 1, 'Dragon Ancestor: Blue - Lightning Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-brass---fire-damage', 2, 'Dragon Ancestor: Brass - Fire Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-bronze---lightning-damage', 3, 'Dragon Ancestor: Bronze - Lightning Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-copper---acid-damage', 4, 'Dragon Ancestor: Copper - Acid Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-gold---fire-damage', 5, 'Dragon Ancestor: Gold - Fire Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-green---poison-damage', 6, 'Dragon Ancestor: Green - Poison Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-red---fire-damage', 7, 'Dragon Ancestor: Red - Fire Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-silver---cold-damage', 8, 'Dragon Ancestor: Silver - Cold Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('dragon-ancestor', 'dragon-ancestor-white---cold-damage', 9, 'Dragon Ancestor: White - Cold Damage', 'At 1st level, you choose one type of dragon as your ancestor. The damage type associated with each dragon is used by features you gain later.

You can speak, read, and write Draconic. Additionally, whenever you make a Charisma check when interacting with dragons, your proficiency bonus is doubled if it applies to the check.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-agonizing-blast', 0, 'Eldritch Invocation: Agonizing Blast', 'When you cast eldritch blast, add your Charisma modifier to the damage it deals on a hit.', NULL, NULL, 'eldritch-blast'),
    ('eldritch-invocations', 'eldritch-invocation-armor-of-shadows', 1, 'Eldritch Invocation: Armor of Shadows', 'You can cast mage armor on yourself at will, without expending a spell slot or material components.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-ascendant-step', 23, 'Eldritch Invocation: Ascendant Step', 'You can cast levitate on yourself at will, without expending a spell slot or material components.', 9, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-beast-speech', 2, 'Eldritch Invocation: Beast Speech', 'You can cast speak with animals at will, without expending a spell slot.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-beguiling-influence', 3, 'Eldritch Invocation: Beguiling Influence', 'You gain proficiency in the Deception and Persuasion skills.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-bewitching-whispers', 20, 'Eldritch Invocation: Bewitching Whispers', 'You can cast compulsion once using a warlock spell slot. You can''t do so again until you finish a long rest.', 7, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-book-of-ancient-secrets', 4, 'Eldritch Invocation: Book of Ancient Secrets', 'You can now inscribe magical rituals in your Book of Shadows. Choose two 1st-level spells that have the ritual tag from any class''s spell list (the two needn''t be from the same list). The spells appear in the book and don''t count against the number of spells you know. With your Book of Shadows in hand, you can cast the chosen spells as rituals. You can''t cast the spells except as rituals, unless you''ve learned them by some other means. You can also cast a warlock spell you know as a ritual if it has the ritual tag.

On your adventures, you can add other ritual spells to your Book of Shadows. When you find such a spell, you can add it to the book if the spell''s level is equal to or less than half your warlock level (rounded up) and if you can spare the time to transcribe the spell. For each level of the spell, the transcription process takes 2 hours and costs 50 gp for the rare inks needed to inscribe it.', NULL, 'pact-of-the-tome', NULL),
    ('eldritch-invocations', 'eldritch-invocation-chains-of-carceri', 28, 'Eldritch Invocation: Chains of Carceri', 'You can cast hold monster at will--targeting a celestial, fiend, or elemental--without expending a spell slot or material components. You must finish a long rest before you can use this invocation on the same creature again.', 15, 'pact-of-the-chain', NULL),
    ('eldritch-invocations', 'eldritch-invocation-devils-sight', 5, 'Eldritch Invocation: Devil''s Sight', 'You can see normally in darkness, both magical and nonmagical, to a distance of 120 feet.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-dreadful-word', 21, 'Eldritch Invocation: Dreadful Word', 'You can cast confusion once using a warlock spell slot. You can''t do so again until you finish a long rest.', 7, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-eldritch-sight', 6, 'Eldritch Invocation: Eldritch Sight', 'You can cast detect magic at will, without expending a spell slot.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-eldritch-spear', 7, 'Eldritch Invocation: Eldritch Spear', 'When you cast eldritch blast, its range is 300 feet.', NULL, NULL, 'eldritch-blast'),
    ('eldritch-invocations', 'eldritch-invocation-eyes-of-the-rune-keeper', 8, 'Eldritch Invocation: Eyes of the Rune Keeper', 'You can read all writing.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-fiendish-vigor', 9, 'Eldritch Invocation: Fiendish Vigor', 'You can cast false life on yourself at will as a 1st-level spell, without expending a spell slot or material components.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-gaze-of-two-minds', 10, 'Eldritch Invocation: Gaze of Two Minds', 'You can use your action to touch a willing humanoid and perceive through its senses until the end of your next turn. As long as the creature is on the same plane of existence as you, you can use your action on subsequent turns to maintain this connection, extending the duration until the end of your next turn. While perceiving through the other creature''s senses, you benefit from any special senses possessed by that creature, and you are blinded and deafened to your own surroundings.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-lifedrinker', 27, 'Eldritch Invocation: Lifedrinker', 'When you hit a creature with your pact weapon, the creature takes extra necrotic damage equal to your Charisma modifier (minimum 1).', 12, 'pact-of-the-blade', NULL),
    ('eldritch-invocations', 'eldritch-invocation-mask-of-many-faces', 11, 'Eldritch Invocation: Mask of Many Faces', 'You can cast disguise self at will, without expending a spell slot.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-master-of-myriad-forms', 29, 'Eldritch Invocation: Master of Myriad Forms', 'You can cast alter self at will, without expending a spell slot.', 15, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-minions-of-chaos', 24, 'Eldritch Invocation: Minions of Chaos', 'You can cast conjure elemental once using a warlock spell slot. You can''t do so again until you finish a long rest.', 9, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-mire-the-mind', 16, 'Eldritch Invocation: Mire the Mind', 'You can cast slow once using a warlock spell slot. You can''t do so again until you finish a long rest.', 5, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-misty-visions', 12, 'Eldritch Invocation: Misty Visions', 'You can cast silent image at will, without expending a spell slot or material components.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-one-with-shadows', 17, 'Eldritch Invocation: One with Shadows', 'When you are in an area of dim light or darkness, you can use your action to become invisible until you move or take an action or a reaction.', 5, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-otherworldly-leap', 25, 'Eldritch Invocation: Otherworldly Leap', 'You can cast jump on yourself at will, without expending a spell slot or material components.', 9, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-repelling-blast', 13, 'Eldritch Invocation: Repelling Blast', 'When you hit a creature with eldritch blast, you can push the creature up to 10 feet away from you in a straight line.', NULL, NULL, 'eldritch-blast'),
    ('eldritch-invocations', 'eldritch-invocation-sculptor-of-flesh', 22, 'Eldritch Invocation: Sculptor of Flesh', 'You can cast polymorph once using a warlock spell slot. You can''t do so again until you finish a long rest.', 7, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-sign-of-ill-omen', 18, 'Eldritch Invocation: Sign of Ill Omen', 'You can cast bestow curse once using a warlock spell slot. You can''t do so again until you finish a long rest.', 5, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-thief-of-five-fates', 14, 'Eldritch Invocation: Thief of Five Fates', 'You can cast bane once using a warlock spell slot. You can''t do so again until you finish a long rest.', NULL, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-thirsting-blade', 19, 'Eldritch Invocation: Thirsting Blade', 'You can attack with your pact weapon twice, instead of once, whenever you take the Attack action on your turn.', 5, 'pact-of-the-blade', NULL),
    ('eldritch-invocations', 'eldritch-invocation-visions-of-distant-realms', 30, 'Eldritch Invocation: Visions of Distant Realms', 'You can cast arcane eye at will, without expending a spell slot.', 15, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-voice-of-the-chain-master', 15, 'Eldritch Invocation: Voice of the Chain Master', 'You can communicate telepathically with your familiar and perceive through your familiar''s senses as long as you are on the same plane of existence.

Additionally, while perceiving through your familiar''s senses, you can also speak through your familiar in your own voice, even if your familiar is normally incapable of speech.', NULL, 'pact-of-the-chain', NULL),
    ('eldritch-invocations', 'eldritch-invocation-whispers-of-the-grave', 26, 'Eldritch Invocation: Whispers of the Grave', 'You can cast speak with dead at will, without expending a spell slot.', 9, NULL, NULL),
    ('eldritch-invocations', 'eldritch-invocation-witch-sight', 31, 'Eldritch Invocation: Witch Sight', 'You can see the true form of any shapechanger or creature concealed by illusion or transmutation magic while the creature is within 30 feet of you and within line of sight.', 15, NULL, NULL),
    ('favored-enemy-1-type', 'aberrations', 0, 'Aberrations', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'beasts', 1, 'Beasts', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'celestials', 2, 'Celestials', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'constructs', 3, 'Constructs', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'dragons', 4, 'Dragons', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'elementals', 5, 'Elementals', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'fey', 6, 'Fey', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'fiends', 7, 'Fiends', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'giants', 8, 'Giants', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'humanoids', 13, 'Humanoids', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'monstrosities', 9, 'Monstrosities', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'oozes', 10, 'Oozes', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'plants', 11, 'Plants', '', NULL, NULL, NULL),
    ('favored-enemy-1-type', 'undead', 12, 'Undead', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'aberrations', 0, 'Aberrations', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'beasts', 1, 'Beasts', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'celestials', 2, 'Celestials', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'constructs', 3, 'Constructs', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'dragons', 4, 'Dragons', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'elementals', 5, 'Elementals', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'fey', 6, 'Fey', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'fiends', 7, 'Fiends', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'giants', 8, 'Giants', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'humanoids', 13, 'Humanoids', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'monstrosities', 9, 'Monstrosities', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'oozes', 10, 'Oozes', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'plants', 11, 'Plants', '', NULL, NULL, NULL),
    ('favored-enemy-2-types', 'undead', 12, 'Undead', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'aberrations', 0, 'Aberrations', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'beasts', 1, 'Beasts', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'celestials', 2, 'Celestials', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'constructs', 3, 'Constructs', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'dragons', 4, 'Dragons', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'elementals', 5, 'Elementals', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'fey', 6, 'Fey', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'fiends', 7, 'Fiends', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'giants', 8, 'Giants', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'humanoids', 13, 'Humanoids', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'monstrosities', 9, 'Monstrosities', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'oozes', 10, 'Oozes', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'plants', 11, 'Plants', '', NULL, NULL, NULL),
    ('favored-enemy-3-enemies', 'undead', 12, 'Undead', '', NULL, NULL, NULL);
INSERT INTO srd_feature_options (feature_key, option_key, position, name, description, min_level, required_feature, required_spell) VALUES
    ('fighter-fighting-style', 'fighter-fighting-style-archery', 0, 'Fighting Style: Archery', 'You gain a +2 bonus to attack rolls you make with ranged weapons.', NULL, NULL, NULL),
    ('fighter-fighting-style', 'fighter-fighting-style-defense', 1, 'Fighting Style: Defense', 'While you are wearing armor, you gain a +1 bonus to AC.', NULL, NULL, NULL),
    ('fighter-fighting-style', 'fighter-fighting-style-dueling', 2, 'Fighting Style: Dueling', 'When you are wielding a melee weapon in one hand and no other weapons, you gain a +2 bonus to damage rolls with that weapon.', NULL, NULL, NULL),
    ('fighter-fighting-style', 'fighter-fighting-style-great-weapon-fighting', 3, 'Fighting Style: Great Weapon Fighting', 'When you roll a 1 or 2 on a damage die for an attack you make with a melee weapon that you are wielding with two hands, you can reroll the die and must use the new roll, even if the new roll is a 1 or a 2. The weapon must have the two-handed or versatile property for you to gain this benefit.', NULL, NULL, NULL),
    ('fighter-fighting-style', 'fighter-fighting-style-protection', 4, 'Fighting Style: Protection', 'When a creature you can see attacks a target other than you that is within 5 feet of you, you can use your reaction to impose disadvantage on the attack roll. You must be wielding a shield.', NULL, NULL, NULL),
    ('fighter-fighting-style', 'fighter-fighting-style-two-weapon-fighting', 5, 'Fighting Style: Two-Weapon Fighting', 'When you engage in two-weapon fighting, you can add your ability modifier to the damage of the second attack.', NULL, NULL, NULL),
    ('hunters-prey', 'hunters-prey-colossus-slayer', 0, 'Hunter''s Prey: Colossus Slayer', 'Your tenacity can wear down the most potent foes. When you hit a creature with a weapon attack, the creature takes an extra 1d8 damage if it''s below its hit point maximum. You can deal this extra damage only once per turn.', NULL, NULL, NULL),
    ('hunters-prey', 'hunters-prey-giant-killer', 1, 'Hunter''s Prey: Giant Killer', 'When a Large or larger creature within 5 feet of you hits or misses you with an attack, you can use your reaction to attack that creature immediately after its attack, provided that you can see the creature.', NULL, NULL, NULL),
    ('hunters-prey', 'hunters-prey-horde-breaker', 2, 'Hunter''s Prey: Horde Breaker', 'Once on each of your turns when you make a weapon attack, you can make another attack with the same weapon against a different creature that is within 5 feet of the original target and within range of your weapon.', NULL, NULL, NULL),
    ('metamagic-1', 'metamagic-careful-spell', 0, 'Metamagic: Careful Spell', 'When you cast a spell that forces other creatures to make a saving throw, you can protect some of those creatures from the spell''s full force. To do so, you spend 1 sorcery point and choose a number of those creatures up to your Charisma modifier (minimum of one creature). A chosen creature automatically succeeds on its saving throw against the spell.', NULL, NULL, NULL),
    ('metamagic-1', 'metamagic-distant-spell', 1, 'Metamagic: Distant Spell', 'When you cast a spell that has a range of 5 feet or greater, you can spend 1 sorcery point to double the range of the spell.

When you cast a spell that has a range of touch, you can spend 1 sorcery point to make the range of the spell 30 feet.', NULL, NULL, NULL),
    ('metamagic-1', 'metamagic-empowered-spell', 2, 'Metamagic: Empowered Spell', 'When you roll damage for a spell, you can spend 1 sorcery point to reroll a number of the damage dice up to your Charisma modifier (minimum of one). You must use the new rolls.

You can use Empowered Spell even if you have already used a different Metamagic option during the casting of the spell.', NULL, NULL, NULL),
    ('metamagic-1', 'metamagic-extended-spell', 3, 'Metamagic: Extended Spell', 'When you cast a spell that has a duration of 1 minute or longer, you can spend 1 sorcery point to double its duration, to a maximum duration of 24 hours.', NULL, NULL, NULL),
    ('metamagic-1', 'metamagic-heightened-spell', 4, 'Metamagic: Heightened Spell', 'When you cast a spell that forces a creature to make a saving throw to resist its effects, you can spend 3 sorcery points to give one target of the spell disadvantage on its first saving throw made against the spell.', NULL, NULL, NULL),
    ('metamagic-1', 'metamagic-quickened-spell', 5, 'Metamagic: Quickened Spell', 'When you cast a spell that has a casting time of 1 action, you can spend 2 sorcery points to change the casting time to 1 bonus action for this casting.', NULL, NULL, NULL),
    ('metamagic-1', 'metamagic-subtle-spell', 6, 'Metamagic: Subtle Spell', 'When you cast a spell, you can spend 1 sorcery point to cast it without any somatic or verbal components.', NULL, NULL, NULL),
    ('metamagic-1', 'metamagic-twinned-spell', 7, 'Metamagic: Twinned Spell', 'When you cast a spell that targets only one creature and doesn''t have a range of self, you can spend a number of sorcery points equal to the spell''s level to target a second creature in range with the same spell (1 sorcery point if the spell is a cantrip).

To be eligible, a spell must be incapable of targeting more than one creature at the spell''s current level. For example, magic missile and scorching ray aren''t eligible, but ray of frost is.', NULL, NULL, NULL),
    ('metamagic-2', 'metamagic-careful-spell', 0, 'Metamagic: Careful Spell', 'When you cast a spell that forces other creatures to make a saving throw, you can protect some of those creatures from the spell''s full force. To do so, you spend 1 sorcery point and choose a number of those creatures up to your Charisma modifier (minimum of one creature). A chosen creature automatically succeeds on its saving throw against the spell.', NULL, NULL, NULL),
    ('metamagic-2', 'metamagic-distant-spell', 1, 'Metamagic: Distant Spell', 'When you cast a spell that has a range of 5 feet or greater, you can spend 1 sorcery point to double the range of the spell.

When you cast a spell that has a range of touch, you can spend 1 sorcery point to make the range of the spell 30 feet.', NULL, NULL, NULL),
    ('metamagic-2', 'metamagic-empowered-spell', 2, 'Metamagic: Empowered Spell', 'When you roll damage for a spell, you can spend 1 sorcery point to reroll a number of the damage dice up to your Charisma modifier (minimum of one). You must use the new rolls.

You can use Empowered Spell even if you have already used a different Metamagic option during the casting of the spell.', NULL, NULL, NULL),
    ('metamagic-2', 'metamagic-extended-spell', 3, 'Metamagic: Extended Spell', 'When you cast a spell that has a duration of 1 minute or longer, you can spend 1 sorcery point to double its duration, to a maximum duration of 24 hours.', NULL, NULL, NULL),
    ('metamagic-2', 'metamagic-heightened-spell', 4, 'Metamagic: Heightened Spell', 'When you cast a spell that forces a creature to make a saving throw to resist its effects, you can spend 3 sorcery points to give one target of the spell disadvantage on its first saving throw made against the spell.', NULL, NULL, NULL),
    ('metamagic-2', 'metamagic-quickened-spell', 5, 'Metamagic: Quickened Spell', 'When you cast a spell that has a casting time of 1 action, you can spend 2 sorcery points to change the casting time to 1 bonus action for this casting.', NULL, NULL, NULL),
    ('metamagic-2', 'metamagic-subtle-spell', 6, 'Metamagic: Subtle Spell', 'When you cast a spell, you can spend 1 sorcery point to cast it without any somatic or verbal components.', NULL, NULL, NULL),
    ('metamagic-2', 'metamagic-twinned-spell', 7, 'Metamagic: Twinned Spell', 'When you cast a spell that targets only one creature and doesn''t have a range of self, you can spend a number of sorcery points equal to the spell''s level to target a second creature in range with the same spell (1 sorcery point if the spell is a cantrip).

To be eligible, a spell must be incapable of targeting more than one creature at the spell''s current level. For example, magic missile and scorching ray aren''t eligible, but ray of frost is.', NULL, NULL, NULL),
    ('metamagic-3', 'metamagic-careful-spell', 0, 'Metamagic: Careful Spell', 'When you cast a spell that forces other creatures to make a saving throw, you can protect some of those creatures from the spell''s full force. To do so, you spend 1 sorcery point and choose a number of those creatures up to your Charisma modifier (minimum of one creature). A chosen creature automatically succeeds on its saving throw against the spell.', NULL, NULL, NULL),
    ('metamagic-3', 'metamagic-distant-spell', 1, 'Metamagic: Distant Spell', 'When you cast a spell that has a range of 5 feet or greater, you can spend 1 sorcery point to double the range of the spell.

When you cast a spell that has a range of touch, you can spend 1 sorcery point to make the range of the spell 30 feet.', NULL, NULL, NULL),
    ('metamagic-3', 'metamagic-empowered-spell', 2, 'Metamagic: Empowered Spell', 'When you roll damage for a spell, you can spend 1 sorcery point to reroll a number of the damage dice up to your Charisma modifier (minimum of one). You must use the new rolls.

You can use Empowered Spell even if you have already used a different Metamagic option during the casting of the spell.', NULL, NULL, NULL),
    ('metamagic-3', 'metamagic-extended-spell', 3, 'Metamagic: Extended Spell', 'When you cast a spell that has a duration of 1 minute or longer, you can spend 1 sorcery point to double its duration, to a maximum duration of 24 hours.', NULL, NULL, NULL),
    ('metamagic-3', 'metamagic-heightened-spell', 4, 'Metamagic: Heightened Spell', 'When you cast a spell that forces a creature to make a saving throw to resist its effects, you can spend 3 sorcery points to give one target of the spell disadvantage on its first saving throw made against the spell.', NULL, NULL, NULL),
    ('metamagic-3', 'metamagic-quickened-spell', 5, 'Metamagic: Quickened Spell', 'When you cast a spell that has a casting time of 1 action, you can spend 2 sorcery points to change the casting time to 1 bonus action for this casting.', NULL, NULL, NULL),
    ('metamagic-3', 'metamagic-subtle-spell', 6, 'Metamagic: Subtle Spell', 'When you cast a spell, you can spend 1 sorcery point to cast it without any somatic or verbal components.', NULL, NULL, NULL),
    ('metamagic-3', 'metamagic-twinned-spell', 7, 'Metamagic: Twinned Spell', 'When you cast a spell that targets only one creature and doesn''t have a range of self, you can spend a number of sorcery points equal to the spell''s level to target a second creature in range with the same spell (1 sorcery point if the spell is a cantrip).

To be eligible, a spell must be incapable of targeting more than one creature at the spell''s current level. For example, magic missile and scorching ray aren''t eligible, but ray of frost is.', NULL, NULL, NULL),
    ('multiattack', 'multiattack-volley', 0, 'Multiattack: Volley', 'You can use your action to make a ranged attack against any number of creatures within 10 feet of a point you can see within your weapon''s range. You must have ammunition for each target, as normal, and you make a separate attack roll for each target.', NULL, NULL, NULL),
    ('multiattack', 'multiattack-whirlwind-attack', 1, 'Multiattack: Whirlwind Attack', 'You can use your action to make a melee attack against any number of creatures within 5 feet of you, with a separate attack roll for each target.', NULL, NULL, NULL),
    ('natural-explorer-1-terrain-type', 'arctic', 0, 'Arctic', '', NULL, NULL, NULL),
    ('natural-explorer-1-terrain-type', 'coast', 1, 'Coast', '', NULL, NULL, NULL),
    ('natural-explorer-1-terrain-type', 'desert', 2, 'Desert', '', NULL, NULL, NULL),
    ('natural-explorer-1-terrain-type', 'forest', 3, 'Forest', '', NULL, NULL, NULL),
    ('natural-explorer-1-terrain-type', 'grassland', 4, 'Grassland', '', NULL, NULL, NULL),
    ('natural-explorer-1-terrain-type', 'mountain', 5, 'Mountain', '', NULL, NULL, NULL),
    ('natural-explorer-1-terrain-type', 'swamp', 6, 'Swamp', '', NULL, NULL, NULL),
    ('natural-explorer-2-terrain-types', 'arctic', 0, 'Arctic', '', NULL, NULL, NULL),
    ('natural-explorer-2-terrain-types', 'coast', 1, 'Coast', '', NULL, NULL, NULL),
    ('natural-explorer-2-terrain-types', 'desert', 2, 'Desert', '', NULL, NULL, NULL),
    ('natural-explorer-2-terrain-types', 'forest', 3, 'Forest', '', NULL, NULL, NULL),
    ('natural-explorer-2-terrain-types', 'grassland', 4, 'Grassland', '', NULL, NULL, NULL),
    ('natural-explorer-2-terrain-types', 'mountain', 5, 'Mountain', '', NULL, NULL, NULL),
    ('natural-explorer-2-terrain-types', 'swamp', 6, 'Swamp', '', NULL, NULL, NULL),
    ('natural-explorer-3-terrain-types', 'arctic', 0, 'Arctic', '', NULL, NULL, NULL),
    ('natural-explorer-3-terrain-types', 'coast', 1, 'Coast', '', NULL, NULL, NULL),
    ('natural-explorer-3-terrain-types', 'desert', 2, 'Desert', '', NULL, NULL, NULL),
    ('natural-explorer-3-terrain-types', 'forest', 3, 'Forest', '', NULL, NULL, NULL),
    ('natural-explorer-3-terrain-types', 'grassland', 4, 'Grassland', '', NULL, NULL, NULL),
    ('natural-explorer-3-terrain-types', 'mountain', 5, 'Mountain', '', NULL, NULL, NULL),
    ('natural-explorer-3-terrain-types', 'swamp', 6, 'Swamp', '', NULL, NULL, NULL),
    ('pact-boon', 'pact-of-the-blade', 1, 'Pact of the Blade', 'You can use your action to create a pact weapon in your empty hand. You can choose the form that this melee weapon takes each time you create it. You are proficient with it while you wield it. This weapon counts as magical for the purpose of overcoming resistance and immunity to nonmagical attacks and damage.

Your pact weapon disappears if it is more than 5 feet away from you for 1 minute or more. It also disappears if you use this feature again, if you dismiss the weapon (no action required), or if you die.

You can transform one magic weapon into your pact weapon by performing a special ritual while you hold the weapon. You perform the ritual over the course of 1 hour, which can be done during a short rest. You can then dismiss the weapon, shunting it into an extradimensional space, and it appears whenever you create your pact weapon thereafter. You can''t affect an artifact or a sentient weapon in this way. The weapon ceases being your pact weapon if you die, if you perform the 1-hour ritual on a different weapon, or if you use a 1-hour ritual to break your bond to it. The weapon appears at your feet if it is in the extradimensional space when the bond breaks.

If you serve the Fiend, your weapon could be an axe made of black metal and adorned with decorative flames.', NULL, NULL, NULL),
    ('pact-boon', 'pact-of-the-chain', 0, 'Pact of the Chain', 'You learn the find familiar spell and can cast it as a ritual. The spell doesn''t count against your number of spells known.

When you cast the spell, you can choose one of the normal forms for your familiar or one of the following special forms: imp, pseudodragon, quasit, or sprite.

Additionally, when you take the Attack action, you can forgo one of your own attacks to allow your familiar to make one attack of its own with its reaction.

Your familiar is more cunning than a typical familiar. Its default form can be a reflection of your patron, with imps and quasits tied to the Fiend.', NULL, NULL, NULL),
    ('pact-boon', 'pact-of-the-tome', 2, 'Pact of the Tome', 'Your patron gives you a grimoire called a Book of Shadows. When you gain this feature, choose three cantrips from any class''s spell list (the three needn''t be from the same list). While the book is on your person, you can cast those cantrips at will. They don''t count against your number of cantrips known. If they don''t appear on the warlock spell list, they are nonetheless warlock spells for you.

If you lose your Book of Shadows, you can perform a 1-hour ceremony to receive a replacement from your patron. This ceremony can be performed during a short or long rest, and it destroys the previous book. The book turns to ash when you die.

Your Book of Shadows could be a weighty tome bound in demon hide studded with iron, holding spells of conjuration and a wealth of forbidden lore about the sinister regions of the cosmos, a gift of the Fiend.', NULL, NULL, NULL),
    ('paladin-fighting-style', 'fighting-style-defense', 0, 'Fighting Style: Defense', 'While you are wearing armor, you gain a +1 bonus to AC.', NULL, NULL, NULL),
    ('paladin-fighting-style', 'fighting-style-dueling', 1, 'Fighting Style: Dueling', 'When you are wielding a melee weapon in one hand and no other weapons, you gain a +2 bonus to damage rolls with that weapon.', NULL, NULL, NULL),
    ('paladin-fighting-style', 'fighting-style-great-weapon-fighting', 2, 'Fighting Style: Great Weapon Fighting', 'When you roll a 1 or 2 on a damage die for an attack you make with a melee weapon that you are wielding with two hands, you can reroll the die and must use the new roll. The weapon must have the two-handed or versatile property for you to gain this benefit.', NULL, NULL, NULL),
    ('paladin-fighting-style', 'fighting-style-protection', 3, 'Fighting Style: Protection', 'When a creature you can see attacks a target other than you that is within 5 feet of you, you can use your reaction to impose disadvantage on the attack roll. You must be wielding a shield.', NULL, NULL, NULL),
    ('ranger-fighting-style', 'ranger-fighting-style-archery', 0, 'Fighting Style: Archery', 'You gain a +2 bonus to attack rolls you make with ranged weapons.', NULL, NULL, NULL),
    ('ranger-fighting-style', 'ranger-fighting-style-defense', 1, 'Fighting Style: Defense', 'While you are wearing armor, you gain a +1 bonus to AC.', NULL, NULL, NULL),
    ('ranger-fighting-style', 'ranger-fighting-style-dueling', 2, 'Fighting Style: Dueling', 'When you are wielding a melee weapon in one hand and no other weapons, you gain a +2 bonus to damage rolls with that weapon.', NULL, NULL, NULL),
    ('ranger-fighting-style', 'ranger-fighting-style-two-weapon-fighting', 3, 'Fighting Style: Two-Weapon Fighting', 'When you engage in two-weapon fighting, you can add your ability modifier to the damage of the second attack.', NULL, NULL, NULL),
    ('superior-hunters-defense', 'superior-hunters-defense-evasion', 0, 'Superior Hunter''s Defense: Evasion', 'When you are subjected to an effect, such as a red dragon''s fiery breath or a lightning bolt spell, that allows you to make a Dexterity saving throw to take only half damage, you instead take no damage if you succeed on the saving throw, and only half damage if you fail.', NULL, NULL, NULL),
    ('superior-hunters-defense', 'superior-hunters-defense-stand-against-the-tide', 1, 'Superior Hunter''s Defense: Stand Against the Tide', 'When a hostile creature misses you with a melee attack, you can use your reaction to force that creature to repeat the same attack against another creature (other than itself) of your choice.', NULL, NULL, NULL),
    ('superior-hunters-defense', 'superior-hunters-defense-uncanny-dodge', 2, 'Superior Hunter''s Defense: Uncanny Dodge', 'When an attacker that you can see hits you with an attack, you can use your reaction to halve the attack''s damage against you.', NULL, NULL, NULL);

INSERT INTO srd_subclass_spells (subclass, spell_key, min_level, required_feature) VALUES
    ('DEVOTION', 'beacon-of-hope', 9, NULL),
    ('DEVOTION', 'commune', 17, NULL),
    ('DEVOTION', 'dispel-magic', 9, NULL),
    ('DEVOTION', 'flame-strike', 17, NULL),
    ('DEVOTION', 'freedom-of-movement', 13, NULL),
    ('DEVOTION', 'guardian-of-faith', 13, NULL),
    ('DEVOTION', 'lesser-restoration', 5, NULL),
    ('DEVOTION', 'protection-from-evil-and-good', 3, NULL),
    ('DEVOTION', 'sanctuary', 3, NULL),
    ('DEVOTION', 'zone-of-truth', 5, NULL),
    ('FIEND', 'blindness-deafness', 3, NULL),
    ('FIEND', 'burning-hands', 1, NULL),
    ('FIEND', 'command', 1, NULL),
    ('FIEND', 'fire-shield', 7, NULL),
    ('FIEND', 'fireball', 5, NULL),
    ('FIEND', 'flame-strike', 9, NULL),
    ('FIEND', 'hallow', 9, NULL),
    ('FIEND', 'scorching-ray', 3, NULL),
    ('FIEND', 'stinking-cloud', 5, NULL),
    ('FIEND', 'wall-of-fire', 7, NULL),
    ('LAND', 'acid-arrow', 3, 'circle-of-the-land-swamp'),
    ('LAND', 'barkskin', 3, 'circle-of-the-land-forest'),
    ('LAND', 'blight', 7, 'circle-of-the-land-desert'),
    ('LAND', 'blur', 3, 'circle-of-the-land-desert'),
    ('LAND', 'call-lightning', 5, 'circle-of-the-land-forest'),
    ('LAND', 'commune-with-nature', 9, 'circle-of-the-land-arctic'),
    ('LAND', 'commune-with-nature', 9, 'circle-of-the-land-forest'),
    ('LAND', 'cone-of-cold', 9, 'circle-of-the-land-arctic'),
    ('LAND', 'conjure-elemental', 9, 'circle-of-the-land-coast'),
    ('LAND', 'control-water', 7, 'circle-of-the-land-coast'),
    ('LAND', 'create-food-and-water', 5, 'circle-of-the-land-desert'),
    ('LAND', 'darkness', 3, 'circle-of-the-land-swamp'),
    ('LAND', 'daylight', 5, 'circle-of-the-land-grassland'),
    ('LAND', 'divination', 7, 'circle-of-the-land-forest'),
    ('LAND', 'divination', 7, 'circle-of-the-land-grassland'),
    ('LAND', 'dream', 9, 'circle-of-the-land-grassland'),
    ('LAND', 'freedom-of-movement', 7, 'circle-of-the-land-arctic'),
    ('LAND', 'freedom-of-movement', 7, 'circle-of-the-land-coast'),
    ('LAND', 'freedom-of-movement', 7, 'circle-of-the-land-forest'),
    ('LAND', 'freedom-of-movement', 7, 'circle-of-the-land-grassland'),
    ('LAND', 'freedom-of-movement', 7, 'circle-of-the-land-swamp'),
    ('LAND', 'hallucinatory-terrain', 7, 'circle-of-the-land-desert'),
    ('LAND', 'haste', 5, 'circle-of-the-land-grassland'),
    ('LAND', 'hold-person', 3, 'circle-of-the-land-arctic'),
    ('LAND', 'ice-storm', 7, 'circle-of-the-land-arctic'),
    ('LAND', 'insect-plague', 9, 'circle-of-the-land-desert'),
    ('LAND', 'insect-plague', 9, 'circle-of-the-land-grassland'),
    ('LAND', 'insect-plague', 9, 'circle-of-the-land-swamp'),
    ('LAND', 'invisibility', 3, 'circle-of-the-land-grassland'),
    ('LAND', 'lightning-bolt', 5, 'circle-of-the-land-mountain'),
    ('LAND', 'locate-creature', 7, 'circle-of-the-land-swamp'),
    ('LAND', 'meld-into-stone', 5, 'circle-of-the-land-mountain'),
    ('LAND', 'mirror-image', 3, 'circle-of-the-land-coast'),
    ('LAND', 'misty-step', 3, 'circle-of-the-land-coast'),
    ('LAND', 'pass-without-trace', 3, 'circle-of-the-land-grassland'),
    ('LAND', 'passwall', 9, 'circle-of-the-land-mountain'),
    ('LAND', 'plant-growth', 5, 'circle-of-the-land-forest'),
    ('LAND', 'protection-from-energy', 5, 'circle-of-the-land-desert'),
    ('LAND', 'scrying', 9, 'circle-of-the-land-coast'),
    ('LAND', 'scrying', 9, 'circle-of-the-land-swamp'),
    ('LAND', 'silence', 3, 'circle-of-the-land-desert'),
    ('LAND', 'sleet-storm', 5, 'circle-of-the-land-arctic'),
    ('LAND', 'slow', 5, 'circle-of-the-land-arctic'),
    ('LAND', 'spider-climb', 3, 'circle-of-the-land-forest'),
    ('LAND', 'spider-climb', 3, 'circle-of-the-land-mountain'),
    ('LAND', 'spike-growth', 3, 'circle-of-the-land-arctic'),
    ('LAND', 'spike-growth', 3, 'circle-of-the-land-mountain'),
    ('LAND', 'stinking-cloud', 5, 'circle-of-the-land-swamp'),
    ('LAND', 'stone-shape', 7, 'circle-of-the-land-mountain'),
    ('LAND', 'stoneskin', 7, 'circle-of-the-land-mountain'),
    ('LAND', 'tree-stride', 9, 'circle-of-the-land-forest'),
    ('LAND', 'wall-of-stone', 9, 'circle-of-the-land-desert'),
    ('LAND', 'wall-of-stone', 9, 'circle-of-the-land-mountain'),
    ('LAND', 'water-breathing', 5, 'circle-of-the-land-coast'),
    ('LAND', 'water-walk', 5, 'circle-of-the-land-coast'),
    ('LAND', 'water-walk', 5, 'circle-of-the-land-swamp'),
    ('LIFE', 'beacon-of-hope', 5, NULL),
    ('LIFE', 'bless', 1, NULL),
    ('LIFE', 'cure-wounds', 1, NULL),
    ('LIFE', 'death-ward', 7, NULL),
    ('LIFE', 'guardian-of-faith', 7, NULL),
    ('LIFE', 'lesser-restoration', 3, NULL),
    ('LIFE', 'mass-cure-wounds', 9, NULL),
    ('LIFE', 'raise-dead', 9, NULL),
    ('LIFE', 'revivify', 5, NULL),
    ('LIFE', 'spiritual-weapon', 3, NULL);

INSERT INTO srd_class_spellcasting (character_class, level, cantrips_known, spells_known, slots_level_1, slots_level_2, slots_level_3, slots_level_4, slots_level_5, slots_level_6, slots_level_7, slots_level_8, slots_level_9) VALUES
    ('BARD', 1, 2, 4, 2, 0, 0, 0, 0, 0, 0, 0, 0),
    ('BARD', 2, 2, 5, 3, 0, 0, 0, 0, 0, 0, 0, 0),
    ('BARD', 3, 2, 6, 4, 2, 0, 0, 0, 0, 0, 0, 0),
    ('BARD', 4, 3, 7, 4, 3, 0, 0, 0, 0, 0, 0, 0),
    ('BARD', 5, 3, 8, 4, 3, 2, 0, 0, 0, 0, 0, 0),
    ('BARD', 6, 3, 9, 4, 3, 3, 0, 0, 0, 0, 0, 0),
    ('BARD', 7, 3, 10, 4, 3, 3, 1, 0, 0, 0, 0, 0),
    ('BARD', 8, 3, 11, 4, 3, 3, 2, 0, 0, 0, 0, 0),
    ('BARD', 9, 3, 12, 4, 3, 3, 3, 1, 0, 0, 0, 0),
    ('BARD', 10, 4, 14, 4, 3, 3, 3, 2, 0, 0, 0, 0),
    ('BARD', 11, 4, 15, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('BARD', 12, 4, 15, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('BARD', 13, 4, 16, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('BARD', 14, 4, 18, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('BARD', 15, 4, 19, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('BARD', 16, 4, 19, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('BARD', 17, 4, 20, 4, 3, 3, 3, 2, 1, 1, 1, 1),
    ('BARD', 18, 4, 22, 4, 3, 3, 3, 3, 1, 1, 1, 1),
    ('BARD', 19, 4, 22, 4, 3, 3, 3, 3, 2, 1, 1, 1),
    ('BARD', 20, 4, 22, 4, 3, 3, 3, 3, 2, 2, 1, 1),
    ('CLERIC', 1, 3, NULL, 2, 0, 0, 0, 0, 0, 0, 0, 0),
    ('CLERIC', 2, 3, NULL, 3, 0, 0, 0, 0, 0, 0, 0, 0),
    ('CLERIC', 3, 3, NULL, 4, 2, 0, 0, 0, 0, 0, 0, 0),
    ('CLERIC', 4, 4, NULL, 4, 3, 0, 0, 0, 0, 0, 0, 0),
    ('CLERIC', 5, 4, NULL, 4, 3, 2, 0, 0, 0, 0, 0, 0),
    ('CLERIC', 6, 4, NULL, 4, 3, 3, 0, 0, 0, 0, 0, 0),
    ('CLERIC', 7, 4, NULL, 4, 3, 3, 1, 0, 0, 0, 0, 0),
    ('CLERIC', 8, 4, NULL, 4, 3, 3, 2, 0, 0, 0, 0, 0),
    ('CLERIC', 9, 4, NULL, 4, 3, 3, 3, 1, 0, 0, 0, 0),
    ('CLERIC', 10, 5, NULL, 4, 3, 3, 3, 2, 0, 0, 0, 0),
    ('CLERIC', 11, 5, NULL, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('CLERIC', 12, 5, NULL, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('CLERIC', 13, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('CLERIC', 14, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('CLERIC', 15, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('CLERIC', 16, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('CLERIC', 17, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 1, 1),
    ('CLERIC', 18, 5, NULL, 4, 3, 3, 3, 3, 1, 1, 1, 1),
    ('CLERIC', 19, 5, NULL, 4, 3, 3, 3, 3, 2, 1, 1, 1),
    ('CLERIC', 20, 5, NULL, 4, 3, 3, 3, 3, 2, 2, 1, 1),
    ('DRUID', 1, 2, NULL, 2, 0, 0, 0, 0, 0, 0, 0, 0),
    ('DRUID', 2, 2, NULL, 3, 0, 0, 0, 0, 0, 0, 0, 0),
    ('DRUID', 3, 2, NULL, 4, 2, 0, 0, 0, 0, 0, 0, 0),
    ('DRUID', 4, 3, NULL, 4, 3, 0, 0, 0, 0, 0, 0, 0),
    ('DRUID', 5, 3, NULL, 4, 3, 2, 0, 0, 0, 0, 0, 0),
    ('DRUID', 6, 3, NULL, 4, 3, 3, 0, 0, 0, 0, 0, 0),
    ('DRUID', 7, 3, NULL, 4, 3, 3, 1, 0, 0, 0, 0, 0),
    ('DRUID', 8, 3, NULL, 4, 3, 3, 2, 0, 0, 0, 0, 0),
    ('DRUID', 9, 3, NULL, 4, 3, 3, 3, 1, 0, 0, 0, 0),
    ('DRUID', 10, 4, NULL, 4, 3, 3, 3, 2, 0, 0, 0, 0),
    ('DRUID', 11, 4, NULL, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('DRUID', 12, 4, NULL, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('DRUID', 13, 4, NULL, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('DRUID', 14, 4, NULL, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('DRUID', 15, 4, NULL, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('DRUID', 16, 4, NULL, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('DRUID', 17, 4, NULL, 4, 3, 3, 3, 2, 1, 1, 1, 1),
    ('DRUID', 18, 4, NULL, 4, 3, 3, 3, 3, 1, 1, 1, 1),
    ('DRUID', 19, 4, NULL, 4, 3, 3, 3, 3, 2, 1, 1, 1),
    ('DRUID', 20, 4, NULL, 4, 3, 3, 3, 3, 2, 2, 1, 1),
    ('PALADIN', 1, NULL, NULL, 0, 0, 0, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 2, NULL, NULL, 2, 0, 0, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 3, NULL, NULL, 3, 0, 0, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 4, NULL, NULL, 3, 0, 0, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 5, NULL, NULL, 4, 2, 0, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 6, NULL, NULL, 4, 2, 0, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 7, NULL, NULL, 4, 3, 0, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 8, NULL, NULL, 4, 3, 0, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 9, NULL, NULL, 4, 3, 2, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 10, NULL, NULL, 4, 3, 2, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 11, NULL, NULL, 4, 3, 3, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 12, NULL, NULL, 4, 3, 3, 0, 0, 0, 0, 0, 0),
    ('PALADIN', 13, NULL, NULL, 4, 3, 3, 1, 0, 0, 0, 0, 0),
    ('PALADIN', 14, NULL, NULL, 4, 3, 3, 1, 0, 0, 0, 0, 0),
    ('PALADIN', 15, NULL, NULL, 4, 3, 3, 2, 0, 0, 0, 0, 0),
    ('PALADIN', 16, NULL, NULL, 4, 3, 3, 2, 0, 0, 0, 0, 0),
    ('PALADIN', 17, NULL, NULL, 4, 3, 3, 3, 1, 0, 0, 0, 0),
    ('PALADIN', 18, NULL, NULL, 4, 3, 3, 3, 1, 0, 0, 0, 0),
    ('PALADIN', 19, NULL, NULL, 4, 3, 3, 3, 2, 0, 0, 0, 0),
    ('PALADIN', 20, NULL, NULL, 4, 3, 3, 3, 2, 0, 0, 0, 0),
    ('RANGER', 1, NULL, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
    ('RANGER', 2, NULL, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0),
    ('RANGER', 3, NULL, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0),
    ('RANGER', 4, NULL, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0),
    ('RANGER', 5, NULL, 4, 4, 2, 0, 0, 0, 0, 0, 0, 0),
    ('RANGER', 6, NULL, 4, 4, 2, 0, 0, 0, 0, 0, 0, 0),
    ('RANGER', 7, NULL, 5, 4, 3, 0, 0, 0, 0, 0, 0, 0),
    ('RANGER', 8, NULL, 5, 4, 3, 0, 0, 0, 0, 0, 0, 0),
    ('RANGER', 9, NULL, 6, 4, 3, 2, 0, 0, 0, 0, 0, 0),
    ('RANGER', 10, NULL, 6, 4, 3, 2, 0, 0, 0, 0, 0, 0),
    ('RANGER', 11, NULL, 7, 4, 3, 3, 0, 0, 0, 0, 0, 0),
    ('RANGER', 12, NULL, 7, 4, 3, 3, 0, 0, 0, 0, 0, 0),
    ('RANGER', 13, NULL, 8, 4, 3, 3, 1, 0, 0, 0, 0, 0),
    ('RANGER', 14, NULL, 8, 4, 3, 3, 1, 0, 0, 0, 0, 0),
    ('RANGER', 15, NULL, 9, 4, 3, 3, 2, 0, 0, 0, 0, 0),
    ('RANGER', 16, NULL, 9, 4, 3, 3, 2, 0, 0, 0, 0, 0),
    ('RANGER', 17, NULL, 10, 4, 3, 3, 3, 1, 0, 0, 0, 0),
    ('RANGER', 18, NULL, 10, 4, 3, 3, 3, 1, 0, 0, 0, 0),
    ('RANGER', 19, NULL, 11, 4, 3, 3, 3, 2, 0, 0, 0, 0),
    ('RANGER', 20, NULL, 11, 4, 3, 3, 3, 2, 0, 0, 0, 0);
INSERT INTO srd_class_spellcasting (character_class, level, cantrips_known, spells_known, slots_level_1, slots_level_2, slots_level_3, slots_level_4, slots_level_5, slots_level_6, slots_level_7, slots_level_8, slots_level_9) VALUES
    ('SORCERER', 1, 4, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0),
    ('SORCERER', 2, 4, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0),
    ('SORCERER', 3, 4, 4, 4, 2, 0, 0, 0, 0, 0, 0, 0),
    ('SORCERER', 4, 5, 5, 4, 3, 0, 0, 0, 0, 0, 0, 0),
    ('SORCERER', 5, 5, 6, 4, 3, 2, 0, 0, 0, 0, 0, 0),
    ('SORCERER', 6, 5, 7, 4, 3, 3, 0, 0, 0, 0, 0, 0),
    ('SORCERER', 7, 5, 8, 4, 3, 3, 1, 0, 0, 0, 0, 0),
    ('SORCERER', 8, 5, 9, 4, 3, 3, 2, 0, 0, 0, 0, 0),
    ('SORCERER', 9, 5, 10, 4, 3, 3, 3, 1, 0, 0, 0, 0),
    ('SORCERER', 10, 6, 11, 4, 3, 3, 3, 2, 0, 0, 0, 0),
    ('SORCERER', 11, 6, 12, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('SORCERER', 12, 6, 12, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('SORCERER', 13, 6, 13, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('SORCERER', 14, 6, 13, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('SORCERER', 15, 6, 14, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('SORCERER', 16, 6, 14, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('SORCERER', 17, 6, 15, 4, 3, 3, 3, 2, 1, 1, 1, 1),
    ('SORCERER', 18, 6, 15, 4, 3, 3, 3, 3, 1, 1, 1, 1),
    ('SORCERER', 19, 6, 15, 4, 3, 3, 3, 3, 2, 1, 1, 1),
    ('SORCERER', 20, 6, 15, 4, 3, 3, 3, 3, 2, 2, 1, 1),
    ('WARLOCK', 1, 2, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0),
    ('WARLOCK', 2, 2, 3, 2, 0, 0, 0, 0, 0, 0, 0, 0),
    ('WARLOCK', 3, 2, 4, 0, 2, 0, 0, 0, 0, 0, 0, 0),
    ('WARLOCK', 4, 3, 5, 0, 2, 0, 0, 0, 0, 0, 0, 0),
    ('WARLOCK', 5, 3, 6, 0, 0, 2, 0, 0, 0, 0, 0, 0),
    ('WARLOCK', 6, 3, 7, 0, 0, 2, 0, 0, 0, 0, 0, 0),
    ('WARLOCK', 7, 3, 8, 0, 0, 0, 2, 0, 0, 0, 0, 0),
    ('WARLOCK', 8, 3, 9, 0, 0, 0, 2, 0, 0, 0, 0, 0),
    ('WARLOCK', 9, 3, 10, 0, 0, 0, 0, 2, 0, 0, 0, 0),
    ('WARLOCK', 10, 4, 10, 0, 0, 0, 0, 2, 0, 0, 0, 0),
    ('WARLOCK', 11, 4, 11, 0, 0, 0, 0, 3, 0, 0, 0, 0),
    ('WARLOCK', 12, 4, 11, 0, 0, 0, 0, 3, 0, 0, 0, 0),
    ('WARLOCK', 13, 4, 12, 0, 0, 0, 0, 3, 0, 0, 0, 0),
    ('WARLOCK', 14, 4, 12, 0, 0, 0, 0, 3, 0, 0, 0, 0),
    ('WARLOCK', 15, 4, 13, 0, 0, 0, 0, 3, 0, 0, 0, 0),
    ('WARLOCK', 16, 4, 13, 0, 0, 0, 0, 3, 0, 0, 0, 0),
    ('WARLOCK', 17, 4, 14, 0, 0, 0, 0, 4, 0, 0, 0, 0),
    ('WARLOCK', 18, 4, 14, 0, 0, 0, 0, 4, 0, 0, 0, 0),
    ('WARLOCK', 19, 4, 15, 0, 0, 0, 0, 4, 0, 0, 0, 0),
    ('WARLOCK', 20, 4, 15, 0, 0, 0, 0, 4, 0, 0, 0, 0),
    ('WIZARD', 1, 3, NULL, 2, 0, 0, 0, 0, 0, 0, 0, 0),
    ('WIZARD', 2, 3, NULL, 3, 0, 0, 0, 0, 0, 0, 0, 0),
    ('WIZARD', 3, 3, NULL, 4, 2, 0, 0, 0, 0, 0, 0, 0),
    ('WIZARD', 4, 4, NULL, 4, 3, 0, 0, 0, 0, 0, 0, 0),
    ('WIZARD', 5, 4, NULL, 4, 3, 2, 0, 0, 0, 0, 0, 0),
    ('WIZARD', 6, 4, NULL, 4, 3, 3, 0, 0, 0, 0, 0, 0),
    ('WIZARD', 7, 4, NULL, 4, 3, 3, 1, 0, 0, 0, 0, 0),
    ('WIZARD', 8, 4, NULL, 4, 3, 3, 2, 0, 0, 0, 0, 0),
    ('WIZARD', 9, 4, NULL, 4, 3, 3, 3, 1, 0, 0, 0, 0),
    ('WIZARD', 10, 5, NULL, 4, 3, 3, 3, 2, 0, 0, 0, 0),
    ('WIZARD', 11, 5, NULL, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('WIZARD', 12, 5, NULL, 4, 3, 3, 3, 2, 1, 0, 0, 0),
    ('WIZARD', 13, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('WIZARD', 14, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 0, 0),
    ('WIZARD', 15, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('WIZARD', 16, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 1, 0),
    ('WIZARD', 17, 5, NULL, 4, 3, 3, 3, 2, 1, 1, 1, 1),
    ('WIZARD', 18, 5, NULL, 4, 3, 3, 3, 3, 1, 1, 1, 1),
    ('WIZARD', 19, 5, NULL, 4, 3, 3, 3, 3, 2, 1, 1, 1),
    ('WIZARD', 20, 5, NULL, 4, 3, 3, 3, 3, 2, 2, 1, 1);

INSERT INTO srd_weapons (key, name, category, kind, damage_dice_count, damage_die, versatile_die, damage_type, normal_range, long_range) VALUES
    ('battleaxe', 'Battleaxe', 'MARTIAL', 'MELEE', 1, 'D8', 'D10', 'SLASHING', NULL, NULL),
    ('club', 'Club', 'SIMPLE', 'MELEE', 1, 'D4', NULL, 'BLUDGEONING', NULL, NULL),
    ('crossbow-hand', 'Crossbow, hand', 'MARTIAL', 'RANGED', 1, 'D6', NULL, 'PIERCING', 30, 120),
    ('crossbow-heavy', 'Crossbow, heavy', 'MARTIAL', 'RANGED', 1, 'D10', NULL, 'PIERCING', 100, 400),
    ('crossbow-light', 'Crossbow, light', 'SIMPLE', 'RANGED', 1, 'D8', NULL, 'PIERCING', 80, 320),
    ('dagger', 'Dagger', 'SIMPLE', 'MELEE', 1, 'D4', NULL, 'PIERCING', 20, 60),
    ('dart', 'Dart', 'SIMPLE', 'RANGED', 1, 'D4', NULL, 'PIERCING', 20, 60),
    ('flail', 'Flail', 'MARTIAL', 'MELEE', 1, 'D8', NULL, 'BLUDGEONING', NULL, NULL),
    ('glaive', 'Glaive', 'MARTIAL', 'MELEE', 1, 'D10', NULL, 'SLASHING', NULL, NULL),
    ('greataxe', 'Greataxe', 'MARTIAL', 'MELEE', 1, 'D12', NULL, 'SLASHING', NULL, NULL),
    ('greatclub', 'Greatclub', 'SIMPLE', 'MELEE', 1, 'D8', NULL, 'BLUDGEONING', NULL, NULL),
    ('greatsword', 'Greatsword', 'MARTIAL', 'MELEE', 2, 'D6', NULL, 'SLASHING', NULL, NULL),
    ('halberd', 'Halberd', 'MARTIAL', 'MELEE', 1, 'D10', NULL, 'SLASHING', NULL, NULL),
    ('handaxe', 'Handaxe', 'SIMPLE', 'MELEE', 1, 'D6', NULL, 'SLASHING', 20, 60),
    ('javelin', 'Javelin', 'SIMPLE', 'MELEE', 1, 'D6', NULL, 'PIERCING', 30, 120),
    ('lance', 'Lance', 'MARTIAL', 'MELEE', 1, 'D12', NULL, 'PIERCING', NULL, NULL),
    ('light-hammer', 'Light hammer', 'SIMPLE', 'MELEE', 1, 'D4', NULL, 'BLUDGEONING', 20, 60),
    ('longbow', 'Longbow', 'MARTIAL', 'RANGED', 1, 'D8', NULL, 'PIERCING', 150, 600),
    ('longsword', 'Longsword', 'MARTIAL', 'MELEE', 1, 'D8', 'D10', 'SLASHING', NULL, NULL),
    ('mace', 'Mace', 'SIMPLE', 'MELEE', 1, 'D6', NULL, 'BLUDGEONING', NULL, NULL),
    ('maul', 'Maul', 'MARTIAL', 'MELEE', 2, 'D6', NULL, 'BLUDGEONING', NULL, NULL),
    ('morningstar', 'Morningstar', 'MARTIAL', 'MELEE', 1, 'D8', NULL, 'PIERCING', NULL, NULL),
    ('pike', 'Pike', 'MARTIAL', 'MELEE', 1, 'D10', NULL, 'PIERCING', NULL, NULL),
    ('quarterstaff', 'Quarterstaff', 'SIMPLE', 'MELEE', 1, 'D6', 'D8', 'BLUDGEONING', NULL, NULL),
    ('rapier', 'Rapier', 'MARTIAL', 'MELEE', 1, 'D8', NULL, 'PIERCING', NULL, NULL),
    ('scimitar', 'Scimitar', 'MARTIAL', 'MELEE', 1, 'D6', NULL, 'SLASHING', NULL, NULL),
    ('shortbow', 'Shortbow', 'SIMPLE', 'RANGED', 1, 'D6', NULL, 'PIERCING', 80, 320),
    ('shortsword', 'Shortsword', 'MARTIAL', 'MELEE', 1, 'D6', NULL, 'PIERCING', NULL, NULL),
    ('sickle', 'Sickle', 'SIMPLE', 'MELEE', 1, 'D4', NULL, 'SLASHING', NULL, NULL),
    ('sling', 'Sling', 'SIMPLE', 'RANGED', 1, 'D4', NULL, 'BLUDGEONING', 30, 120),
    ('spear', 'Spear', 'SIMPLE', 'MELEE', 1, 'D6', 'D8', 'PIERCING', 20, 60),
    ('trident', 'Trident', 'MARTIAL', 'MELEE', 1, 'D6', 'D8', 'PIERCING', 20, 60),
    ('war-pick', 'War pick', 'MARTIAL', 'MELEE', 1, 'D8', NULL, 'PIERCING', NULL, NULL),
    ('warhammer', 'Warhammer', 'MARTIAL', 'MELEE', 1, 'D8', 'D10', 'BLUDGEONING', NULL, NULL),
    ('whip', 'Whip', 'MARTIAL', 'MELEE', 1, 'D4', NULL, 'SLASHING', NULL, NULL);

INSERT INTO srd_weapon_properties (weapon_key, property) VALUES
    ('battleaxe', 'VERSATILE'),
    ('club', 'LIGHT'),
    ('crossbow-hand', 'AMMUNITION'),
    ('crossbow-hand', 'LIGHT'),
    ('crossbow-hand', 'LOADING'),
    ('crossbow-heavy', 'AMMUNITION'),
    ('crossbow-heavy', 'HEAVY'),
    ('crossbow-heavy', 'LOADING'),
    ('crossbow-heavy', 'TWO_HANDED'),
    ('crossbow-light', 'AMMUNITION'),
    ('crossbow-light', 'LOADING'),
    ('crossbow-light', 'TWO_HANDED'),
    ('dagger', 'FINESSE'),
    ('dagger', 'LIGHT'),
    ('dagger', 'THROWN'),
    ('dart', 'FINESSE'),
    ('dart', 'THROWN'),
    ('glaive', 'HEAVY'),
    ('glaive', 'REACH'),
    ('glaive', 'TWO_HANDED'),
    ('greataxe', 'HEAVY'),
    ('greataxe', 'TWO_HANDED'),
    ('greatclub', 'TWO_HANDED'),
    ('greatsword', 'HEAVY'),
    ('greatsword', 'TWO_HANDED'),
    ('halberd', 'HEAVY'),
    ('halberd', 'REACH'),
    ('halberd', 'TWO_HANDED'),
    ('handaxe', 'LIGHT'),
    ('handaxe', 'THROWN'),
    ('javelin', 'THROWN'),
    ('lance', 'REACH'),
    ('lance', 'SPECIAL'),
    ('light-hammer', 'LIGHT'),
    ('light-hammer', 'THROWN'),
    ('longbow', 'AMMUNITION'),
    ('longbow', 'HEAVY'),
    ('longbow', 'TWO_HANDED'),
    ('longsword', 'VERSATILE'),
    ('maul', 'HEAVY'),
    ('maul', 'TWO_HANDED'),
    ('pike', 'HEAVY'),
    ('pike', 'REACH'),
    ('pike', 'TWO_HANDED'),
    ('quarterstaff', 'VERSATILE'),
    ('rapier', 'FINESSE'),
    ('scimitar', 'FINESSE'),
    ('scimitar', 'LIGHT'),
    ('shortbow', 'AMMUNITION'),
    ('shortbow', 'TWO_HANDED'),
    ('shortsword', 'FINESSE'),
    ('shortsword', 'LIGHT'),
    ('sickle', 'LIGHT'),
    ('sling', 'AMMUNITION'),
    ('spear', 'THROWN'),
    ('spear', 'VERSATILE'),
    ('trident', 'THROWN'),
    ('trident', 'VERSATILE'),
    ('warhammer', 'VERSATILE'),
    ('whip', 'FINESSE'),
    ('whip', 'REACH');
