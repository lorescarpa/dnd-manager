import { componentWrapperDecorator, type Meta, type StoryObj } from '@storybook/angular';
import { TextField } from './text-field';

const meta: Meta<TextField> = {
  title: 'Componenti/TextField',
  component: TextField,
  args: {
    label: 'Email',
    type: 'email',
    value: '',
    touched: false,
    disabled: false,
    required: false,
  },
  argTypes: { type: { control: 'select', options: ['text', 'email', 'password'] } },
  decorators: [componentWrapperDecorator((story) => `<div class="max-w-sm">${story}</div>`)],
  render: (args) => ({
    props: args,
    template: `
      <ui-text-field [label]="label" [type]="type" [hint]="hint" [autocomplete]="autocomplete"
        [(value)]="value" [errors]="errors" [touched]="touched" [disabled]="disabled" [required]="required" />
    `,
  }),
};

export default meta;
type Story = StoryObj<TextField>;

export const Default: Story = {};

export const WithHint: Story = {
  args: { hint: 'Usata solo per accedere.', autocomplete: 'email' },
};

export const Required: Story = { args: { required: true } };

/** Errors appear once the field is touched: Signal Forms marks every field as touched on submit. */
export const WithErrors: Story = {
  args: {
    label: 'Password',
    type: 'password',
    value: 'abc',
    required: true,
    touched: true,
    hint: 'Almeno 8 caratteri.',
    errors: [{ kind: 'minLength', message: 'La password è troppo corta.' }],
  },
};

export const Disabled: Story = { args: { value: 'giulia@example.com', disabled: true } };
