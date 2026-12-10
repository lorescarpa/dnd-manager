import {
  Component,
  computed,
  effect,
  inject,
  input,
  linkedSignal,
  signal,
  untracked,
} from '@angular/core';
import { FieldTree, FormField, FormRoot, form } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import {
  Alert,
  Button,
  Checkbox,
  Fieldset,
  Icon,
  NumberField,
  Select,
  SelectOption,
  TextField,
} from '@dnd/ui';
import { lucideArrowLeft } from '@ng-icons/lucide';
import { firstValueFrom } from 'rxjs';
import { CharacterClass, CharacterSheet, CharactersService, Race, SkillKey } from '../../api';
import { HasUnsavedChanges } from '../../core/navigation/unsaved-changes.guard';
import { genericMessage, toProblem } from '../../core/http/problem';
import {
  ABILITY_LABELS,
  ABILITY_SHORT_LABELS,
  ALIGNMENT_LABELS,
  ARMOR_CATEGORY_LABELS,
  CLASS_LABELS,
  DRACONIC_ANCESTRY_LABELS,
  RACE_LABELS,
  SKILL_LABELS,
  SUBCLASS_LABELS,
  SUBRACE_LABELS,
  optionsOf,
} from '../../core/i18n/labels';
import {
  CharacterFormModel,
  FormMode,
  characterSchema,
  emptyCharacter,
  fieldOf,
  fromSheet,
  toCreateRequest,
  toUpdateRequest,
} from './character-form';
import {
  ABILITIES,
  SKILLS,
  SKILL_ABILITY,
  abilityModifier,
  effectiveMaxHp,
  expertiseLimit,
  formatModifier,
  needsDraconicAncestry,
  needsSubrace,
  subclassLevel,
  subclassesOf,
  subracesOf,
} from './character-rules';

type ServerError = { kind: 'server'; message: string; fieldTree: FieldTree<unknown> };

/** Skills sorted by their Italian name, with the ability: "Acrobazia (Des)". */
const SKILL_OPTIONS = SKILLS.map((skill) => ({
  skill,
  label: `${SKILL_LABELS[skill]} (${ABILITY_SHORT_LABELS[SKILL_ABILITY[skill]]})`,
})).sort((a, b) => a.label.localeCompare(b.label, 'it'));

/**
 * Creation and editing of the main data of a character, in one page of sections. Mobile first:
 * one column, then two or three; the save bar stays at the bottom of the screen.
 */
@Component({
  selector: 'dnd-character-form-page',
  imports: [
    Alert,
    Button,
    Checkbox,
    Fieldset,
    FormField,
    FormRoot,
    Icon,
    NumberField,
    RouterLink,
    Select,
    TextField,
  ],
  host: { '(window:beforeunload)': 'warnBeforeUnload($event)' },
  template: `
    <a
      routerLink="/"
      class="inline-flex min-h-11 items-center gap-2 text-primary-soft underline-offset-2 hover:underline"
    >
      <ui-icon [svg]="backIcon" />
      I miei personaggi
    </a>
    <h1 class="mt-2 text-2xl wrap-break-word">{{ heading() }}</h1>

    @if (mode() === 'edit' && sheet.error()) {
      @if (notFound()) {
        <ui-alert class="mt-4" variant="error" title="Personaggio non trovato">
          Il personaggio non esiste o non è visibile al tuo account.
        </ui-alert>
      } @else {
        <ui-alert class="mt-4" variant="error" title="Scheda non disponibile">
          Non è stato possibile caricare il personaggio.
          <button
            uiButton
            variant="secondary"
            type="button"
            class="mt-3 w-full sm:w-auto"
            (click)="sheet.reload()"
          >
            Riprova
          </button>
        </ui-alert>
      }
    } @else if (mode() === 'edit' && !sheet.hasValue()) {
      <p class="mt-4 text-fg-muted" role="status">Caricamento del personaggio…</p>
    } @else {
      @if (conflict()) {
        <ui-alert class="mt-4" variant="warning" title="La scheda è cambiata">
          Il personaggio è stato modificato altrove, per esempio da un'azione di combattimento.
          Ricarica la scheda per vedere i dati attuali: le modifiche non salvate andranno perse.
          <button
            uiButton
            variant="secondary"
            type="button"
            class="mt-3 w-full sm:w-auto"
            (click)="reloadAfterConflict()"
          >
            Ricarica la scheda
          </button>
        </ui-alert>
      }
      @if (formErrors().length > 0) {
        <ui-alert class="mt-4" variant="error" title="Salvataggio non riuscito">
          @for (message of formErrors(); track $index) {
            <p>{{ message }}</p>
          }
        </ui-alert>
      }
      @if (saved()) {
        <ui-alert class="mt-4" variant="success">Modifiche salvate.</ui-alert>
      }

      <form class="mt-6 grid gap-6" [formRoot]="characterForm">
        <ui-fieldset legend="Identità">
          <div class="grid gap-4 sm:grid-cols-2">
            <ui-text-field class="sm:col-span-2" label="Nome" [formField]="characterForm.name" />
            <ui-select label="Razza" [options]="raceOptions" [formField]="characterForm.race" />
            @if (showSubrace()) {
              <ui-select
                label="Sottorazza"
                [options]="subraceOptions()"
                [formField]="characterForm.subrace"
              />
            }
            @if (showDraconicAncestry()) {
              <ui-select
                label="Discendenza draconica"
                [options]="ancestryOptions"
                [formField]="characterForm.draconicAncestry"
              />
            }
            <ui-select
              label="Classe"
              [options]="classOptions"
              [formField]="characterForm.characterClass"
            />
            <ui-number-field label="Livello" hint="Da 1 a 20." [formField]="characterForm.level" />
            <ui-select
              label="Sottoclasse"
              placeholder="Nessuna"
              [hint]="subclassHint()"
              [options]="subclassOptions()"
              [formField]="characterForm.subclass"
            />
            @if (model().subclass === 'CUSTOM') {
              <ui-text-field
                label="Nome della sottoclasse"
                [formField]="characterForm.customSubclassName"
              />
            }
            <ui-select
              label="Allineamento"
              [options]="alignmentOptions"
              [formField]="characterForm.alignment"
            />
          </div>
        </ui-fieldset>

        <ui-fieldset legend="Caratteristiche" description="Punteggi da 1 a 20.">
          <div class="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
            @for (ability of abilities; track ability) {
              <ui-number-field
                [label]="abilityLabels[ability]"
                [hint]="modifierHint(ability)"
                [formField]="characterForm.abilityScores[ability]"
              />
            }
          </div>
        </ui-fieldset>

        <ui-fieldset legend="Competenze">
          <fieldset>
            <legend class="font-semibold">Tiri salvezza</legend>
            <div class="mt-1 grid grid-cols-2 gap-x-4 sm:grid-cols-3">
              @for (ability of abilities; track ability) {
                <ui-checkbox
                  [label]="abilityLabels[ability]"
                  [formField]="characterForm.savingThrows[ability]"
                />
              }
            </div>
            @for (error of characterForm.savingThrows().errors(); track $index) {
              <p class="mt-1 text-sm text-danger-soft">{{ error.message }}</p>
            }
          </fieldset>

          <fieldset>
            <legend class="font-semibold">Abilità</legend>
            <div class="mt-1 grid gap-x-4 sm:grid-cols-2 lg:grid-cols-3">
              @for (option of skillOptions; track option.skill) {
                <ui-checkbox
                  [label]="option.label"
                  [formField]="characterForm.skills[option.skill]"
                />
              }
            </div>
            @for (error of characterForm.skills().errors(); track $index) {
              <p class="mt-1 text-sm text-danger-soft">{{ error.message }}</p>
            }
          </fieldset>

          @if (expertiseLimit() > 0) {
            <fieldset>
              <legend class="font-semibold">Maestria</legend>
              <p class="text-sm text-fg-muted">
                Fino a {{ expertiseLimit() }} abilità tra quelle con competenza: il bonus di
                competenza raddoppia.
              </p>
              @if (proficientSkills().length === 0) {
                <p class="mt-2">Segna prima le abilità con competenza.</p>
              } @else {
                <div class="mt-1 grid gap-x-4 sm:grid-cols-2 lg:grid-cols-3">
                  @for (option of proficientSkills(); track option.skill) {
                    <ui-checkbox
                      [label]="option.label"
                      [formField]="characterForm.expertise[option.skill]"
                    />
                  }
                </div>
              }
              @for (error of characterForm.expertise().errors(); track $index) {
                <p class="mt-1 text-sm text-danger-soft">{{ error.message }}</p>
              }
            </fieldset>
          }
        </ui-fieldset>

        <ui-fieldset legend="Combattimento">
          <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            <ui-number-field label="Classe armatura" [formField]="characterForm.armorClass" />
            <ui-select
              label="Armatura indossata"
              [options]="armorOptions"
              [formField]="characterForm.armorWorn"
            />
            <ui-checkbox
              class="sm:self-end"
              label="Scudo imbracciato"
              [formField]="characterForm.shieldEquipped"
            />
            <ui-number-field
              label="Velocità (ft)"
              [hint]="mode() === 'create' ? 'Vuota: la velocità della razza.' : undefined"
              [formField]="characterForm.speed"
            />
            <ui-number-field
              label="PF massimi"
              [hint]="mode() === 'edit' ? 'Cambiare il livello non li aggiorna.' : undefined"
              [formField]="characterForm.maxHp"
            />
            <ui-number-field
              label="PF attuali"
              [hint]="currentHpHint()"
              [formField]="characterForm.currentHp"
            />
            <ui-number-field label="PF temporanei" [formField]="characterForm.temporaryHp" />
          </div>
        </ui-fieldset>

        <div
          class="sticky bottom-0 -mx-4 flex flex-col-reverse gap-2 border-t border-divider bg-canvas/95 px-4 py-3 backdrop-blur-sm sm:flex-row sm:justify-end"
        >
          <a uiButton variant="secondary" routerLink="/">Annulla</a>
          <button
            uiButton
            type="submit"
            [loading]="characterForm().submitting()"
            [disabled]="characterForm().submitting()"
          >
            {{ mode() === 'create' ? 'Crea il personaggio' : 'Salva le modifiche' }}
          </button>
        </div>
      </form>
    }
  `,
})
export class CharacterFormPage implements HasUnsavedChanges {
  /** Route parameter: absent on /characters/new. */
  readonly id = input<string>();

  private readonly api = inject(CharactersService);
  private readonly router = inject(Router);

  protected readonly backIcon = lucideArrowLeft;
  protected readonly abilities = ABILITIES;
  protected readonly abilityLabels = ABILITY_LABELS;
  protected readonly skillOptions = SKILL_OPTIONS;
  protected readonly raceOptions = optionsOf(RACE_LABELS);
  protected readonly ancestryOptions = optionsOf(DRACONIC_ANCESTRY_LABELS);
  protected readonly classOptions = optionsOf(CLASS_LABELS);
  protected readonly alignmentOptions = optionsOf(ALIGNMENT_LABELS);
  protected readonly armorOptions = optionsOf(ARMOR_CATEGORY_LABELS);

  protected readonly mode = computed<FormMode>(() => (this.id() ? 'edit' : 'create'));

  protected readonly sheet = this.api.getCharacterResource(() => {
    const id = this.id();
    return id ? { id } : undefined;
  });
  private readonly loadedSheet = computed(() =>
    this.sheet.hasValue() ? this.sheet.value() : undefined,
  );

  /** The form starts from the loaded sheet, and again from each newer one (save, reload). */
  protected readonly model = linkedSignal<CharacterFormModel>(() => {
    const sheet = this.loadedSheet();
    return sheet ? fromSheet(sheet) : emptyCharacter();
  });

  protected readonly characterForm = form(
    this.model,
    characterSchema({
      mode: this.mode,
      exhaustion: () => this.loadedSheet()?.exhaustion ?? 0,
    }),
    {
      submission: {
        action: (fields) => this.save(fields),
        onInvalid: (fields) => fields().errorSummary()[0]?.fieldTree().focusBoundControl(),
      },
    },
  );

  protected readonly conflict = signal(false);
  protected readonly saved = signal(false);
  private leaving = false;

  protected readonly heading = computed(() => {
    const sheet = this.loadedSheet();
    if (this.mode() === 'create') {
      return 'Nuovo personaggio';
    }
    return sheet ? `Modifica ${sheet.name}` : 'Modifica personaggio';
  });
  protected readonly notFound = computed(() => {
    const error = this.sheet.error();
    return error !== undefined && toProblem(error).status === 404;
  });

  protected readonly formErrors = computed(() =>
    this.characterForm()
      .errors()
      .filter((error) => error.kind === 'server')
      .map((error) => error.message ?? ''),
  );

  private readonly race = computed(() => this.model().race as Race | '');
  private readonly characterClass = computed(
    () => this.model().characterClass as CharacterClass | '',
  );
  protected readonly showSubrace = computed(() => needsSubrace(this.race()));
  protected readonly showDraconicAncestry = computed(() => needsDraconicAncestry(this.race()));
  protected readonly subraceOptions = computed<SelectOption[]>(() =>
    subracesOf(this.race()).map((value) => ({ value, label: SUBRACE_LABELS[value] })),
  );
  protected readonly subclassOptions = computed<SelectOption[]>(() =>
    subclassesOf(this.characterClass()).map((value) => ({
      value,
      label: SUBCLASS_LABELS[value],
    })),
  );
  protected readonly subclassHint = computed(() => {
    const characterClass = this.characterClass();
    return characterClass === ''
      ? 'Scegli prima la classe.'
      : `Dal ${subclassLevel(characterClass)}° livello.`;
  });
  protected readonly expertiseLimit = computed(() =>
    expertiseLimit(this.characterClass(), this.model().level ?? 1),
  );
  protected readonly proficientSkills = computed(() =>
    SKILL_OPTIONS.filter((option) => this.model().skills[option.skill]),
  );
  protected readonly currentHpHint = computed(() => {
    if (this.mode() === 'create') {
      return 'Vuoti: uguali ai PF massimi.';
    }
    const sheet = this.loadedSheet();
    const maxHp = this.model().maxHp;
    return sheet && sheet.exhaustion >= 4 && maxHp !== null
      ? `Con indebolimento ${sheet.exhaustion}: al massimo ${effectiveMaxHp(maxHp, sheet.exhaustion)}.`
      : undefined;
  });

  constructor() {
    // A new sheet (loaded, saved or reloaded) is the new starting point of the form.
    effect(() => {
      this.loadedSheet();
      untracked(() => this.characterForm().reset());
    });
  }

  hasUnsavedChanges(): boolean {
    return !this.leaving && this.characterForm().dirty();
  }

  protected warnBeforeUnload(event: BeforeUnloadEvent): void {
    if (this.hasUnsavedChanges()) {
      event.preventDefault();
    }
  }

  protected modifierHint(ability: (typeof ABILITIES)[number]): string | undefined {
    const score = this.model().abilityScores[ability];
    return score === null ? undefined : `Modificatore ${formatModifier(abilityModifier(score))}`;
  }

  protected reloadAfterConflict(): void {
    this.conflict.set(false);
    this.sheet.reload();
  }

  private async save(fields: FieldTree<CharacterFormModel>): Promise<ServerError[] | undefined> {
    this.saved.set(false);
    this.conflict.set(false);
    const model = fields().value();
    const id = this.id();
    const sheet = this.loadedSheet();
    try {
      if (id === undefined || sheet === undefined) {
        await firstValueFrom(
          this.api.createCharacter({ characterCreateRequest: toCreateRequest(model) }),
        );
        this.leaving = true;
        await this.router.navigateByUrl('/');
      } else {
        const updated: CharacterSheet = await firstValueFrom(
          this.api.updateCharacter({
            id,
            characterUpdateRequest: toUpdateRequest(model, sheet),
          }),
        );
        this.sheet.set(updated);
        this.saved.set(true);
      }
      return undefined;
    } catch (error) {
      return this.serverErrors(error, fields);
    }
  }

  private serverErrors(error: unknown, fields: FieldTree<CharacterFormModel>): ServerError[] {
    const problem = toProblem(error);
    const root = (message: string): ServerError => ({
      kind: 'server',
      message,
      fieldTree: fields as FieldTree<unknown>,
    });
    switch (problem.status) {
      case 409:
        this.conflict.set(true);
        return [];
      case 403:
        return [root('Solo il proprietario può modificare questo personaggio.')];
      case 404:
        return [root('Il personaggio non esiste più.')];
      case 400:
        return problem.fields.length === 0
          ? [root('Alcuni dati non rispettano le regole del personaggio.')]
          : this.validationErrors(problem.fields, fields).concat(
              root('Alcuni dati non sono stati accettati: controlla i campi segnalati.'),
            );
      default:
        return [root(genericMessage(problem))];
    }
  }

  private validationErrors(paths: string[], fields: FieldTree<CharacterFormModel>): ServerError[] {
    const errors: ServerError[] = [];
    let elsewhere = false;
    for (const path of paths) {
      const fieldTree = fieldOf(fields, path);
      if (fieldTree) {
        errors.push({ kind: 'server', message: 'Valore non accettato.', fieldTree });
      } else {
        elsewhere = true;
      }
    }
    if (elsewhere) {
      errors.push({
        kind: 'server',
        message:
          'Non sono più validi anche dati che qui non si modificano (scelte dei privilegi, ' +
          'incantesimi, attacchi, privilegi personalizzati), per esempio dopo un cambio di ' +
          'classe o di livello.',
        fieldTree: fields as FieldTree<unknown>,
      });
    }
    return errors;
  }
}
