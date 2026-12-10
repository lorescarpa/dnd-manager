import type { Meta, StoryObj } from '@storybook/angular';
import { Badge } from './badge';

type BadgeStory = Badge & { text: string };

const meta: Meta<BadgeStory> = {
  title: 'Componenti/Badge',
  component: Badge,
  args: { variant: 'neutral', text: 'In campagna' },
  argTypes: {
    variant: {
      control: 'select',
      options: ['neutral', 'primary', 'success', 'warning', 'danger', 'info', 'magic'],
    },
  },
  render: (args) => ({
    props: args,
    template: `<ui-badge [variant]="variant">{{ text }}</ui-badge>`,
  }),
};

export default meta;
type Story = StoryObj<BadgeStory>;

export const Default: Story = {};

export const AllVariants: Story = {
  render: () => ({
    template: `
      <div class="flex flex-wrap gap-2">
        <ui-badge>Neutro</ui-badge>
        <ui-badge variant="primary">Livello 5</ui-badge>
        <ui-badge variant="success">Ira</ui-badge>
        <ui-badge variant="warning">Prono</ui-badge>
        <ui-badge variant="danger">Avvelenato</ui-badge>
        <ui-badge variant="info">Ispirato</ui-badge>
        <ui-badge variant="magic">Concentrazione: Benedizione</ui-badge>
      </div>
    `,
  }),
};
