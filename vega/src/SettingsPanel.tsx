import * as React from 'react';
import {useState} from 'react';
import {
  Pressable,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import {Settings, isValidUrl, normalizeUrl} from './settings';

type Props = {
  initial: Settings;
  /** First run: there is no page yet, so there is nothing to cancel back to. */
  firstRun: boolean;
  onSave: (s: Settings) => void;
  onCancel: () => void;
};

/** Full-screen settings, opened with the remote's Menu (≡) button. */
export const SettingsPanel = ({initial, firstRun, onSave, onCancel}: Props) => {
  const [url, setUrl] = useState(initial.url);
  const [reload, setReload] = useState(String(initial.reloadMinutes));
  const [desktopMode, setDesktopMode] = useState(initial.desktopMode);
  const [error, setError] = useState('');

  const save = () => {
    const link = normalizeUrl(url);
    if (!isValidUrl(link)) {
      setError('Enter a link such as https://example.com');
      return;
    }
    const minutes = parseInt(reload, 10);
    onSave({
      url: link,
      reloadMinutes: Number.isFinite(minutes) && minutes >= 0 ? minutes : 0,
      desktopMode,
    });
  };

  return (
    <View style={styles.screen}>
      <View style={styles.panel}>
        <Text style={styles.title}>
          {firstRun ? 'Set up this sign' : 'Sign settings'}
        </Text>
        {firstRun && (
          <Text style={styles.lede}>
            Enter the link to the page this TV should show. You can change it
            later with the remote's Menu (≡) button.
          </Text>
        )}

        <Text style={styles.label}>Page link</Text>
        <TextInput
          style={styles.input}
          value={url}
          onChangeText={t => {
            setUrl(t);
            setError('');
          }}
          placeholder="https://example.com/sign"
          placeholderTextColor="#7d7468"
          autoCapitalize="none"
          autoCorrect={false}
          keyboardType="url"
          hasTVPreferredFocus
        />
        {error ? <Text style={styles.error}>{error}</Text> : null}

        <Text style={styles.label}>Reload every … minutes (0 = never)</Text>
        <TextInput
          style={[styles.input, styles.short]}
          value={reload}
          onChangeText={setReload}
          keyboardType="numeric"
        />

        <FocusButton
          label={`Desktop version of the page: ${desktopMode ? 'On' : 'Off'}`}
          onPress={() => setDesktopMode(d => !d)}
          wide
        />

        <View style={styles.row}>
          <FocusButton label="Save" onPress={save} primary />
          {!firstRun && <FocusButton label="Cancel" onPress={onCancel} />}
        </View>

        <Text style={styles.hint}>
          Back is ignored while the sign is showing. Press Back three times
          quickly to close the app.
        </Text>
      </View>
    </View>
  );
};

const FocusButton = ({
  label,
  onPress,
  primary,
  wide,
}: {
  label: string;
  onPress: () => void;
  primary?: boolean;
  wide?: boolean;
}) => {
  const [focused, setFocused] = useState(false);
  return (
    <Pressable
      onPress={onPress}
      onFocus={() => setFocused(true)}
      onBlur={() => setFocused(false)}
      style={[
        styles.button,
        primary && styles.buttonPrimary,
        wide && styles.buttonWide,
        focused && styles.buttonFocused,
      ]}>
      <Text style={[styles.buttonText, primary && styles.buttonTextPrimary]}>
        {label}
      </Text>
    </Pressable>
  );
};

// Same look as the download site: warm paper, near-black ink, burnt orange.
const INK = '#1a1714';
const PAPER = '#f3eee3';
const ACCENT = '#c2410c';
const FOCUS = '#2563eb';

const styles = StyleSheet.create({
  screen: {
    ...StyleSheet.absoluteFillObject,
    backgroundColor: 'rgba(10, 9, 8, 0.92)',
    alignItems: 'center',
    justifyContent: 'center',
  },
  panel: {
    width: 1100,
    backgroundColor: PAPER,
    borderColor: INK,
    borderWidth: 4,
    paddingVertical: 56,
    paddingHorizontal: 72,
  },
  title: {fontSize: 56, fontWeight: '700', color: INK, marginBottom: 12},
  lede: {fontSize: 28, color: '#4a443c', marginBottom: 16, lineHeight: 38},
  label: {fontSize: 26, fontWeight: '600', color: INK, marginTop: 28, marginBottom: 10},
  input: {
    fontSize: 32,
    color: INK,
    backgroundColor: '#ffffff',
    borderColor: INK,
    borderWidth: 3,
    paddingVertical: 14,
    paddingHorizontal: 18,
  },
  short: {width: 220},
  error: {fontSize: 24, color: '#b91c1c', marginTop: 8},
  row: {flexDirection: 'row', marginTop: 36},
  button: {
    borderColor: INK,
    borderWidth: 3,
    paddingVertical: 16,
    paddingHorizontal: 36,
    marginRight: 20,
    backgroundColor: PAPER,
  },
  buttonWide: {marginTop: 32, alignSelf: 'flex-start'},
  buttonPrimary: {backgroundColor: ACCENT, borderColor: INK},
  buttonFocused: {borderColor: FOCUS, borderWidth: 6, transform: [{scale: 1.04}]},
  buttonText: {fontSize: 30, fontWeight: '600', color: INK},
  buttonTextPrimary: {color: '#ffffff'},
  hint: {fontSize: 22, color: '#5c554b', marginTop: 32},
});
