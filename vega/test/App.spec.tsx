import * as React from 'react';
import {render, waitFor} from '@testing-library/react-native';
import {App} from '../src/App';

jest.mock('@amazon-devices/webview', () => ({
  WebView: 'WebView',
}));

jest.mock('@amazon-devices/react-native-kepler', () => ({
  usePreventHideSplashScreen: jest.fn(),
  useHideSplashScreenCallback: jest.fn(() => jest.fn()),
  useTVEventHandler: jest.fn(),
  AsyncStorage: {
    getItem: jest.fn(() => Promise.resolve(null)),
    setItem: jest.fn(() => Promise.resolve()),
  },
  StyleSheet: {
    create: (styles: unknown) => styles,
    flatten: (style: unknown) => style,
    absoluteFillObject: {},
  },
  View: 'View',
  Text: 'Text',
  TextInput: 'TextInput',
  Pressable: 'Pressable',
  BackHandler: {addEventListener: jest.fn(() => ({remove: jest.fn()}))},
}));

describe('App', () => {
  it('renders without crashing', () => {
    const {toJSON} = render(<App />);
    expect(toJSON()).toBeTruthy();
  });

  it('opens set-up on first run, when no link is saved', async () => {
    const {toJSON} = render(<App />);
    await waitFor(() =>
      expect(JSON.stringify(toJSON())).toContain('Set up this sign'),
    );
  });
});
