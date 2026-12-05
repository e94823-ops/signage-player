#!/usr/bin/env bash
# Creates the permanent signing key for Signage Player. Run it once, yourself, in a terminal:
#
#   bash ~/AndriodTV/tools/make-signing-key.sh
#
# It asks for a password without showing it, creates the key in ~/signage-player-keys/,
# and writes signing.properties (never committed) so release builds use the key.
#
# Keep the key file AND its password safe and backed up. If either is lost, existing
# installs can never be updated: everyone would have to uninstall and reinstall.
set -euo pipefail

JDK="$HOME/.local/share/signage-tools/jdk-17.0.21.1+2"
KEYTOOL="$JDK/bin/keytool"
DIR="$HOME/signage-player-keys"
STORE="$DIR/signage-release.jks"
PROJECT="$(cd "$(dirname "$0")/.." && pwd)"
PROPS="$PROJECT/signing.properties"

if [ -e "$STORE" ]; then
  echo "A key already exists at $STORE. Not replacing it." >&2
  exit 1
fi

read -rsp "Choose a password for the signing key (at least 12 characters): " P1; echo
read -rsp "Type it again: " P2; echo
if [ "$P1" != "$P2" ]; then echo "The two passwords don't match. Nothing was created." >&2; exit 1; fi
if [ ${#P1} -lt 12 ]; then echo "Use at least 12 characters. Nothing was created." >&2; exit 1; fi

umask 077
mkdir -p "$DIR"
chmod 700 "$DIR"

SIGNAGE_KEY_PASSWORD="$P1" "$KEYTOOL" -genkeypair -noprompt \
  -keystore "$STORE" -storetype PKCS12 \
  -alias signage -keyalg RSA -keysize 4096 -validity 10950 \
  -dname "CN=Signage Player, O=apptoolz.dev" \
  -storepass:env SIGNAGE_KEY_PASSWORD -keypass:env SIGNAGE_KEY_PASSWORD

# Java .properties format: escape backslashes so the password is read back exactly.
ESC="${P1//\\/\\\\}"
cat > "$PROPS" <<EOF
# Release signing for Signage Player. Never commit this file (it's in .gitignore).
storeFile=$STORE
storePassword=$ESC
keyAlias=signage
keyPassword=$ESC
EOF
chmod 600 "$PROPS"
unset P1 P2 ESC

echo
echo "Done."
echo "  Key:      $STORE"
echo "  Settings: $PROPS"
echo
echo "Now:"
echo "  1. Save the password in your password manager."
echo "  2. Copy $STORE somewhere safe too (a USB stick or your cloud storage)."
