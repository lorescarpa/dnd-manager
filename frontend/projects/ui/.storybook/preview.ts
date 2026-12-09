import type { Preview } from '@storybook/angular';

const preview: Preview = {
  parameters: {
    // Accessibility violations are shown as errors in the a11y panel.
    a11y: { test: 'error' },
  },
};

export default preview;
