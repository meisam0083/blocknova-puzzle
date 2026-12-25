#!/usr/bin/env sh
set -eu
VERSION=8.9
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/wrapper/dists"
INSTALL="$BASE/gradle-$VERSION-bin/gradle-$VERSION"
if [ ! -x "$INSTALL/bin/gradle" ]; then
  mkdir -p "$BASE/gradle-$VERSION-bin"
  TMP="$BASE/gradle-$VERSION-bin/gradle-$VERSION-bin.zip"
  curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$TMP"
  unzip -q -o "$TMP" -d "$BASE/gradle-$VERSION-bin"
  rm -f "$TMP"
fi
exec "$INSTALL/bin/gradle" "$@"
