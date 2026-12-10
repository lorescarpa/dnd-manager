import { moduleMetadata, type Meta, type StoryObj } from '@storybook/angular';
import { NumberField } from '../number-field/number-field';
import { Fieldset } from './fieldset';

const meta: Meta<Fieldset> = {
  title: 'Componenti/Fieldset',
  component: Fieldset,
  decorators: [moduleMetadata({ imports: [NumberField] })],
  args: { legend: 'Caratteristiche', description: 'Punteggi da 1 a 20.' },
  render: (args) => ({
    props: args,
    template: `
      <ui-fieldset [legend]="legend" [description]="description">
        <div class="grid grid-cols-2 gap-4 sm:grid-cols-3">
          <ui-number-field label="Forza" [value]="15" />
          <ui-number-field label="Destrezza" [value]="14" />
          <ui-number-field label="Costituzione" [value]="13" />
        </div>
      </ui-fieldset>
    `,
  }),
};

export default meta;
type Story = StoryObj<Fieldset>;

export const Default: Story = {};
