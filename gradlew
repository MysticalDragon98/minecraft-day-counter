#!/bin/sh
set -eu

GRADLE_VERSION="${GRADLE_VERSION:-9.5.0}"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
GRADLE_CACHE="$GRADLE_USER_HOME/mc-mods/gradle-$GRADLE_VERSION"
GRADLE_HOME="$GRADLE_CACHE/gradle-$GRADLE_VERSION"
GRADLE_ZIP="$GRADLE_CACHE/gradle-$GRADLE_VERSION-bin.zip"
GRADLE_URL="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
  mkdir -p "$GRADLE_CACHE"

  if [ ! -f "$GRADLE_ZIP" ]; then
    echo "Downloading Gradle $GRADLE_VERSION..."
    if command -v curl >/dev/null 2>&1; then
      curl -fL "$GRADLE_URL" -o "$GRADLE_ZIP"
    elif command -v wget >/dev/null 2>&1; then
      wget -O "$GRADLE_ZIP" "$GRADLE_URL"
    else
      echo "curl or wget is required to download Gradle." >&2
      exit 1
    fi
  fi

  if command -v unzip >/dev/null 2>&1; then
    unzip -q -o "$GRADLE_ZIP" -d "$GRADLE_CACHE"
  elif command -v jar >/dev/null 2>&1; then
    (cd "$GRADLE_CACHE" && jar xf "$GRADLE_ZIP")
  else
    echo "unzip or jar is required to extract Gradle." >&2
    exit 1
  fi
fi

exec "$GRADLE_HOME/bin/gradle" "$@"
