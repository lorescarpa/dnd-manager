import type { Meta, StoryObj } from '@storybook/angular';
import { Button } from '../button/button';
import { Dialog } from './dialog';

const meta: Meta<Dialog> = {
  title: 'Componenti/Dialog',
  component: Dialog,
  render: () => ({
    props: { open: false },
    moduleMetadata: { imports: [Button] },
    template: `
      <button uiButton variant="danger" type="button" (click)="open = true">Elimina</button>
      <ui-dialog heading="Eliminare Thorin?" [(open)]="open">
        Verranno eliminati anche inventario, attacchi e incantesimi. L'operazione non si può annullare.
        <button dialogActions uiButton variant="secondary" type="button" autofocus (click)="open = false">Annulla</button>
        <button dialogActions uiButton variant="danger" type="button" (click)="open = false">Elimina</button>
      </ui-dialog>
    `,
  }),
};

export default meta;
type Story = StoryObj<Dialog>;

/** Destructive confirmation: the focus starts on Annulla (autofocus). */
export const Confirm: Story = {};
