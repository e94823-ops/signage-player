import {AsyncStorage} from '@amazon-devices/react-native-kepler';

/** Settings kept on the stick. Same meaning as the Fire OS app's settings. */
export type Settings = {
  /** Page to show. Empty until the person setting up the stick enters one. */
  url: string;
  /** Reload the page every N minutes. 0 turns timed reloads off. */
  reloadMinutes: number;
  /** Ask sites for their desktop layout instead of a TV/mobile one. */
  desktopMode: boolean;
};

export const DEFAULT_SETTINGS: Settings = {
  url: '',
  reloadMinutes: 60,
  desktopMode: true,
};

const KEY = 'signage.settings.v1';

export async function loadSettings(): Promise<Settings> {
  try {
    const raw = await AsyncStorage.getItem(KEY);
    if (!raw) {
      return DEFAULT_SETTINGS;
    }
    const saved = JSON.parse(raw) as Partial<Settings>;
    return {
      url: typeof saved.url === 'string' ? saved.url : DEFAULT_SETTINGS.url,
      reloadMinutes:
        typeof saved.reloadMinutes === 'number' && saved.reloadMinutes >= 0
          ? saved.reloadMinutes
          : DEFAULT_SETTINGS.reloadMinutes,
      desktopMode:
        typeof saved.desktopMode === 'boolean'
          ? saved.desktopMode
          : DEFAULT_SETTINGS.desktopMode,
    };
  } catch (e) {
    console.error(`[settings] could not load: ${String(e)}`);
    return DEFAULT_SETTINGS;
  }
}

export async function saveSettings(s: Settings): Promise<void> {
  await AsyncStorage.setItem(KEY, JSON.stringify(s));
}

export function isValidUrl(url: string): boolean {
  const u = url.trim().toLowerCase();
  return (u.startsWith('http://') || u.startsWith('https://')) && u.length > 10;
}

/** Lets people type "example.com" with the remote and still get a working link. */
export function normalizeUrl(url: string): string {
  const u = url.trim();
  if (u && !/^https?:\/\//i.test(u)) {
    return `https://${u}`;
  }
  return u;
}
