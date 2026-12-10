import { componentWrapperDecorator, type Meta, type StoryObj } from '@storybook/angular';
import { NumberField } from './number-field';

const meta: Meta<NumberField> = {
  title: 'Componenti/NumberField',
  component: NumberField,
  args: { label: 'Livello', value: 1, touched: false, disabled: false, required: false },
  decorators: [componentWrapperDecorator((story) => `<div class="max-w-48">${story}</div>`)],
  render: (args) => ({
    props: args,
    template: `
      <ui-number-field [label]="label" [hint]="hint" [min]="min" [max]="max" [(value)]="value"
        [errors]="errors" [touched]="touched" [disabled]="disabled" [required]="required" />
    `,
  }),
};

export default meta;
type Story = StoryObj<NumberField>;

export const Default: Story = {};

export const WithLimits: Story = { args: { min: 1, max: 20, hint: 'Da 1 a 20.', required: true } };

export const WithErrors: Story = {
  args: {
    value: 25,
    min: 1,
    max: 20,
    touched: true,
    errors: [{ kind: 'max', message: 'Al massimo 20.' }],
  },
};

export const Empty: Story = {
  args: { label: 'PF attuali', value: null, hint: 'Vuoto: PF massimi.' },
};
