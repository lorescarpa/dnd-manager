import { type Meta, type StoryObj } from '@storybook/angular';
import { Checkbox } from './checkbox';

const meta: Meta<Checkbox> = {
  title: 'Componenti/Checkbox',
  component: Checkbox,
  args: { label: 'Scudo imbracciato', checked: false, disabled: false },
  render: (args) => ({
    props: args,
    template: `
      <ui-checkbox [label]="label" [hint]="hint" [(checked)]="checked" [errors]="errors" [disabled]="disabled" />
    `,
  }),
};

export default meta;
type Story = StoryObj<Checkbox>;

export const Default: Story = {};

export const Checked: Story = { args: { checked: true } };

export const WithErrors: Story = {
  args: {
    label: 'Furtività',
    checked: true,
    errors: [{ kind: 'expertise', message: "Serve la competenza nell'abilità." }],
  },
};

export const Disabled: Story = { args: { disabled: true } };
