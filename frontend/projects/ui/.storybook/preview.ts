import type { Preview } from '@storybook/angular';
import { themes } from 'storybook/theming';

const preview: Preview = {
  parameters: {
    // Accessibility violations are shown as errors in the a11y panel.
    a11y: { test: 'error' },
    // Dark docs pages, like the app: the components are always shown on the dark theme.
    docs: { theme: themes.dark },
  },
};

export default preview;
