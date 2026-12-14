import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.shelfy.app',
  appName: 'Shelfy',
  webDir: 'dist',
  ios: {
    contentInset: 'always',
    backgroundColor: '#f2e8d5',
  },
};

export default config;
