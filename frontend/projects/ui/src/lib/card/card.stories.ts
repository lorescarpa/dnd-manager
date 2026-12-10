import type { Meta, StoryObj } from '@storybook/angular';
import { Card } from './card';

const meta: Meta<Card> = {
  title: 'Componenti/Card',
  component: Card,
  render: () => ({
    template: `
      <ui-card class="max-w-sm">
        <h2 class="text-lg">Thorin Barbaferrea</h2>
        <p class="text-fg-muted">Nano delle colline · Guerriero 5</p>
      </ui-card>
    `,
  }),
};

export default meta;
type Story = StoryObj<Card>;

export const Default: Story = {};

/** Mobile-first grid: one column on phones, two from sm, three from lg. */
export const Grid: Story = {
  render: () => ({
    template: `
      <div class="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
        @for (name of ['Thorin', 'Mira', 'Nyx', 'Kael']; track name) {
          <ui-card><h2 class="text-lg">{{ name }}</h2><p class="text-fg-muted">Livello 3</p></ui-card>
        }
      </div>
    `,
  }),
};
