import type { Meta, StoryObj } from '@storybook/angular';
import {
  gameCrossedSwords,
  gameDiceTwentyFacesTwenty,
  gameHeartPlus,
  gameSkull,
  gameSpellBook,
} from '@ng-icons/game-icons';
import { lucideLogOut, lucidePencil, lucidePlus, lucideTrash2, lucideX } from '@ng-icons/lucide';
import { Button } from '../button/button';
import { Icon } from './icon';

const meta: Meta<Icon> = {
  title: 'Componenti/Icon',
  component: Icon,
  args: { svg: lucideTrash2, size: '1.25em' },
};

export default meta;
type Story = StoryObj<Icon>;

export const Default: Story = {};

/** Lucide: commands and navigation of the interface. */
export const Interface: Story = {
  render: () => ({
    props: { icons: [lucidePlus, lucidePencil, lucideTrash2, lucideLogOut, lucideX] },
    template: `<div class="flex gap-4 text-2xl">@for (icon of icons; track $index) { <ui-icon [svg]="icon" /> }</div>`,
  }),
};

/** Game-icons (CC BY 3.0, see the credits): game content only, not commands. */
export const Game: Story = {
  render: () => ({
    props: {
      icons: [
        gameDiceTwentyFacesTwenty,
        gameCrossedSwords,
        gameSpellBook,
        gameHeartPlus,
        gameSkull,
      ],
    },
    template: `<div class="flex gap-4 text-3xl text-accent">@for (icon of icons; track $index) { <ui-icon [svg]="icon" /> }</div>`,
  }),
};

/** An icon next to the text is decorative; an icon-only button needs a label (aria-label). */
export const InButtons: Story = {
  render: () => ({
    props: { lucidePlus, lucideTrash2 },
    moduleMetadata: { imports: [Button] },
    template: `
      <div class="flex flex-wrap gap-2">
        <button uiButton type="button"><ui-icon [svg]="lucidePlus" /> Nuovo personaggio</button>
        <button uiButton variant="ghost" type="button" aria-label="Elimina Thorin"><ui-icon [svg]="lucideTrash2" /></button>
      </div>
    `,
  }),
};
