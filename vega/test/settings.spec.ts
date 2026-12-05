import {isValidUrl, normalizeUrl} from '../src/settings';

jest.mock('@amazon-devices/react-native-kepler', () => ({AsyncStorage: {}}));

describe('normalizeUrl', () => {
  it('adds https:// when it is missing', () => {
    expect(normalizeUrl('example.com/sign')).toBe('https://example.com/sign');
  });
  it('keeps http and https links as they are', () => {
    expect(normalizeUrl('http://192.168.1.5/board')).toBe('http://192.168.1.5/board');
    expect(normalizeUrl(' https://example.com ')).toBe('https://example.com');
  });
  it('leaves an empty value empty', () => {
    expect(normalizeUrl('   ')).toBe('');
  });
});

describe('isValidUrl', () => {
  it('accepts web links', () => {
    expect(isValidUrl('https://example.com')).toBe(true);
  });
  it('rejects empty, too short and non-web links', () => {
    expect(isValidUrl('')).toBe(false);
    expect(isValidUrl('https://')).toBe(false);
    expect(isValidUrl('ftp://example.com')).toBe(false);
  });
});
