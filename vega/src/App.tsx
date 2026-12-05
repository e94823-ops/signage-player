import {WebView} from '@amazon-devices/webview';
import * as React from 'react';
import {useCallback, useEffect, useRef, useState} from 'react';
import {BackHandler, StyleSheet, Text, View} from 'react-native';
import {
  HWEvent,
  useHideSplashScreenCallback,
  usePreventHideSplashScreen,
  useTVEventHandler,
} from '@amazon-devices/react-native-kepler';
import {
  WebViewErrorEvent,
  WebViewHttpErrorEvent,
} from '@amazon-devices/webview/dist/types/WebViewTypes';
import {SettingsPanel} from './SettingsPanel';
import {Settings, loadSettings, saveSettings} from './settings';

const RETRY_MS = 30_000;
const BACK_PRESSES_TO_EXIT = 3;
const BACK_WINDOW_MS = 2_000;
const DESKTOP_USER_AGENT =
  'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 ' +
  '(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36';

/**
 * Signage Player for Vega OS: shows one web page full-screen and keeps it showing.
 *
 * Differences from the Fire OS app, because Vega doesn't offer the same hooks:
 * - It can't open itself when the stick powers on. After a power cut, open it again.
 * - Keeping the screen awake isn't built in yet: set the screensaver to Never.
 * - There is no network-change event to listen to, so a failed page is simply
 *   retried every 30 seconds, which also covers Wi-Fi coming back.
 */
export const App = () => {
  usePreventHideSplashScreen();
  const hideSplash = useHideSplashScreenCallback();

  const webRef = useRef<any>(null);
  const [settings, setSettings] = useState<Settings | null>(null);
  const [showSettings, setShowSettings] = useState(false);
  /** Changing this remounts the WebView: a clean restart of the page. */
  const [webKey, setWebKey] = useState(0);
  const [failure, setFailure] = useState('');
  const retryTimer = useRef<ReturnType<typeof setTimeout> | null>(null);
  const backPresses = useRef<number[]>([]);

  // --- Startup: load saved settings; first run goes straight to set-up. ---
  useEffect(() => {
    loadSettings().then(s => {
      setSettings(s);
      if (!s.url) {
        setShowSettings(true);
        hideSplash();
      }
    });
  }, [hideSplash]);

  const restartPage = useCallback(() => {
    if (retryTimer.current) {
      clearTimeout(retryTimer.current);
      retryTimer.current = null;
    }
    setFailure('');
    setWebKey(k => k + 1);
  }, []);

  const pageFailed = useCallback(
    (reason: string) => {
      console.error(`[signage] page failed: ${reason}`);
      setFailure(reason);
      hideSplash();
      if (retryTimer.current) {
        clearTimeout(retryTimer.current);
      }
      retryTimer.current = setTimeout(restartPage, RETRY_MS);
    },
    [hideSplash, restartPage],
  );

  // --- Timed reload. A soft reload keeps the page on screen while it refreshes. ---
  useEffect(() => {
    if (!settings?.url || settings.reloadMinutes <= 0) {
      return;
    }
    const id = setInterval(() => {
      console.info('[signage] timed reload');
      if (webRef.current?.injectJavaScript) {
        webRef.current.injectJavaScript('window.location.reload(); true;');
      } else {
        restartPage();
      }
    }, settings.reloadMinutes * 60_000);
    return () => clearInterval(id);
  }, [settings, restartPage]);

  useEffect(
    () => () => {
      if (retryTimer.current) {
        clearTimeout(retryTimer.current);
      }
    },
    [],
  );

  // --- Remote: Menu opens settings. ---
  useTVEventHandler((evt: HWEvent) => {
    // eventKeyAction 0 = key down; ignore the matching key-up.
    if (evt.eventKeyAction === 1) {
      return;
    }
    if (
      (evt.eventType === 'menu' || evt.eventType === 'context_menu') &&
      settings?.url
    ) {
      setShowSettings(true);
    }
  });

  // --- Remote: Back never closes the sign by accident. ---
  useEffect(() => {
    const sub = BackHandler.addEventListener('hardwareBackPress', () => {
      if (showSettings && settings?.url) {
        setShowSettings(false);
        return true;
      }
      // Three quick presses still let a person close the app on purpose.
      const now = Date.now();
      backPresses.current = backPresses.current
        .filter(t => now - t < BACK_WINDOW_MS)
        .concat(now);
      if (backPresses.current.length >= BACK_PRESSES_TO_EXIT) {
        backPresses.current = [];
        return false; // let the system close the app
      }
      return true;
    });
    return () => sub.remove();
  }, [showSettings, settings]);

  const onSave = async (s: Settings) => {
    try {
      await saveSettings(s);
    } catch (e) {
      console.error(`[signage] could not save settings: ${String(e)}`);
    }
    setSettings(s);
    setShowSettings(false);
    restartPage();
  };

  if (!settings) {
    return <View style={styles.container} />; // splash screen is still up
  }

  return (
    <View style={styles.container}>
      {settings.url ? (
        <WebView
          key={webKey}
          ref={webRef}
          style={styles.webview}
          source={{uri: settings.url}}
          userAgent={settings.desktopMode ? DESKTOP_USER_AGENT : undefined}
          javaScriptEnabled
          domStorageEnabled
          mediaPlaybackRequiresUserAction={false}
          allowsDefaultMediaControl
          allowSystemKeyEvents
          mixedContentMode="compatibility"
          hasTVPreferredFocus={!showSettings}
          onLoad={() => {
            hideSplash();
            setFailure('');
          }}
          onError={({nativeEvent: {code, description}}: WebViewErrorEvent) =>
            pageFailed(`${description} (${code})`)
          }
          onHttpError={({
            nativeEvent: {statusCode, isMainFrame},
          }: WebViewHttpErrorEvent) => {
            // Only the page itself matters, not one missing image on it.
            if (isMainFrame) {
              pageFailed(`the server answered ${statusCode}`);
            }
          }}
          onCloseWindow={restartPage}
        />
      ) : null}

      {failure && !showSettings ? (
        <View style={styles.failure}>
          <Text style={styles.failureTitle}>Can't load the page</Text>
          <Text style={styles.failureText}>{failure}</Text>
          <Text style={styles.failureText}>Trying again in 30 seconds…</Text>
        </View>
      ) : null}

      {showSettings ? (
        <SettingsPanel
          initial={settings}
          firstRun={!settings.url}
          onSave={onSave}
          onCancel={() => setShowSettings(false)}
        />
      ) : null}
    </View>
  );
};

const styles = StyleSheet.create({
  container: {flex: 1, backgroundColor: '#000000'},
  webview: {flex: 1, backgroundColor: '#000000'},
  failure: {
    ...StyleSheet.absoluteFillObject,
    backgroundColor: '#000000',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 80,
  },
  failureTitle: {fontSize: 56, fontWeight: '700', color: '#ffffff', marginBottom: 24},
  failureText: {fontSize: 30, color: '#c9c0b0', marginTop: 8, textAlign: 'center'},
});
