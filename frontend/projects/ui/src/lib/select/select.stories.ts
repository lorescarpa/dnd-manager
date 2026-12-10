import { componentWrapperDecorator, type Meta, type StoryObj } from '@storybook/angular';
import { Select } from './select';

const CLASSES = [
  { value: 'BARBARIAN', label: 'Barbaro' },
  { value: 'BARD', label: 'Bardo' },
  { value: 'CLERIC', label: 'Chierico' },
  { value: 'WIZARD', label: 'Mago' },
];

const meta: Meta<Select> = {
  title: 'Componenti/Select',
  component: Select,
  args: {
    label: 'Classe',
    options: CLASSES,
    value: '',
    touched: false,
    disabled: false,
    required: false,
  },
  decorators: [componentWrapperDecorator((story) => `<div class="max-w-sm">${story}</div>`)],
  render: (args) => ({
    props: args,
    template: `
      <ui-select [label]="label" [options]="options" [placeholder]="placeholder" [hint]="hint"
        [(value)]="value" [errors]="errors" [touched]="touched" [disabled]="disabled" [required]="required" />
    `,
  }),
};

export default meta;
type Story = StoryObj<Select>;

export const Default: Story = {};

export const Selected: Story = { args: { value: 'WIZARD' } };

/** For an optional field the first option clears the choice. */
export const Optional: Story = {
  args: { label: 'Sottoclasse', placeholder: 'Nessuna', hint: 'Dal 2° livello.' },
};

export const WithErrors: Story = {
  args: {
    required: true,
    touched: true,
    errors: [{ kind: 'required', message: 'Scegli la classe.' }],
  },
};
