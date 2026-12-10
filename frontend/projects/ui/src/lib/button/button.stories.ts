import type { Meta, StoryObj } from '@storybook/angular';
import { Button } from './button';

/** `loading` and `disabled` are inputs of the `ngpButton` host directive, not of the class. */
type ButtonStory = Button & { label: string; loading: boolean; disabled: boolean };

const meta: Meta<ButtonStory> = {
  title: 'Componenti/Button',
  component: Button,
  args: { variant: 'primary', loading: false, disabled: false, label: 'Salva' },
  argTypes: {
    variant: { control: 'select', options: ['primary', 'secondary', 'accent', 'danger', 'ghost'] },
  },
  render: (args) => ({
    props: args,
    template: `<button uiButton [variant]="variant" [loading]="loading" [disabled]="disabled">{{ label }}</button>`,
  }),
};

export default meta;
type Story = StoryObj<ButtonStory>;

export const Primary: Story = {};

export const Secondary: Story = { args: { variant: 'secondary', label: 'Annulla' } };

export const Accent: Story = { args: { variant: 'accent', label: 'Lancia' } };

export const Danger: Story = { args: { variant: 'danger', label: 'Elimina' } };

export const Ghost: Story = { args: { variant: 'ghost', label: 'Altro' } };

export const Disabled: Story = { args: { disabled: true } };

/** While a request is running: spinner, aria-busy, and the clicks ignored. */
export const Loading: Story = { args: { loading: true, label: 'Accesso…' } };

export const AllVariants: Story = {
  render: () => ({
    template: `
      <div class="flex flex-wrap gap-2">
        <button uiButton>Salva</button>
        <button uiButton variant="secondary">Annulla</button>
        <button uiButton variant="accent">Lancia</button>
        <button uiButton variant="danger">Elimina</button>
        <button uiButton variant="ghost">Altro</button>
        <a uiButton variant="secondary" href="#">Link</a>
      </div>
    `,
  }),
};
