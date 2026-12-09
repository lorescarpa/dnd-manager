import type { Meta, StoryObj } from '@storybook/angular';
import { Alert } from './alert';

type AlertStory = Alert & { text: string };

const meta: Meta<AlertStory> = {
  title: 'Componenti/Alert',
  component: Alert,
  args: { variant: 'error', title: 'Accesso non riuscito', text: 'Email o password non validi.' },
  argTypes: { variant: { control: 'select', options: ['error', 'warning', 'success', 'info'] } },
  render: (args) => ({
    props: args,
    template: `<ui-alert [variant]="variant" [title]="title">{{ text }}</ui-alert>`,
  }),
};

export default meta;
type Story = StoryObj<AlertStory>;

export const ErrorVariant: Story = { name: 'Error' };

export const Warning: Story = {
  args: {
    variant: 'warning',
    title: 'Sessione in scadenza',
    text: 'Salva le modifiche e accedi di nuovo.',
  },
};

export const Success: Story = {
  args: { variant: 'success', title: 'Registrazione completata', text: 'Ora puoi accedere.' },
};

export const Info: Story = {
  args: { variant: 'info', title: 'Riposo breve', text: 'Puoi spendere i dadi vita rimasti.' },
};

export const WithoutTitle: Story = { args: { title: undefined } };
