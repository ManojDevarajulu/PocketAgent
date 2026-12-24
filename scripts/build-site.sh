#!/usr/bin/env bash
# Builds the whole GitHub Pages site: everything in docs/ plus the F-Droid repository under repo/.
# One Pages deployment replaces the entire site, so both must always be published together.
#
# Usage:   scripts/build-site.sh <folder with release APKs> <empty output folder>
# Needs:   fdroid (fdroidserver), keytool, apksigner, and these variables:
#   FDROID_KEYSTORE           path to the PKCS12 keystore that signs the repository index
#   FDROID_KEYSTORE_PASSWORD  its password (used for the store and the key)
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
apks="$(cd "$1" && pwd)"
mkdir -p "$2"
out="$(cd "$2" && pwd)"

if [ ! -s "${FDROID_KEYSTORE:-}" ] || [ -z "${FDROID_KEYSTORE_PASSWORD:-}" ]; then
  echo "error: set FDROID_KEYSTORE and FDROID_KEYSTORE_PASSWORD (see docs/FDROID_REPO.md)." >&2
  echo "Refusing to build: a new key on every run would break the repository for everyone who added it." >&2
  exit 1
fi

# fdroid works in a private folder; only its repo/ output is published, never the config or the keystore.
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/repo" "$work/metadata/dev.pocketagent"
cp "$apks"/*.apk "$work/repo/"
cp -r "$root/fastlane/metadata/android/en-US" "$work/metadata/dev.pocketagent/"
cp "$root/docs/assets/logo.png" "$work/icon.png"
cp "$FDROID_KEYSTORE" "$work/keystore.p12"

cat > "$work/config.yml" <<'CONFIG'
repo_name: "Pocket Agent F-Droid Repository"
repo_description: "Official F-Droid repository for Pocket Agent, an AI agent for Android."
repo_url: "https://manojdevarajulu.github.io/PocketAgent/repo"
repo_icon: "icon.png"
repo_keyalias: "pocketagent-fdroid"
keystore: "keystore.p12"
keystorepass: {env: FDROID_KEYSTORE_PASSWORD}
keypass: {env: FDROID_KEYSTORE_PASSWORD}
archive_older: 0
CONFIG
chmod 600 "$work/config.yml" "$work/keystore.p12"

(cd "$work" && fdroid update --create-metadata)

cp -r "$root/docs/." "$out/"
cp -r "$work/repo" "$out/repo"

# fdroid moves an APK with a bad signature to its archive and carries on, so check each one is really served.
for apk in "$apks"/*.apk; do
  [ -s "$out/repo/$(basename "$apk")" ] || { echo "error: $(basename "$apk") is not in the repository" >&2; exit 1; }
done
for required in index.html repo/index-v1.jar repo/entry.jar; do
  [ -s "$out/$required" ] || { echo "error: $required is missing from the site" >&2; exit 1; }
done
if find "$out" \( -name '*.p12' -o -name '*.jks' -o -name '*.keystore' -o -name 'config.yml' \) | grep -q .; then
  echo "error: a keystore or config file ended up in the public site" >&2
  exit 1
fi
