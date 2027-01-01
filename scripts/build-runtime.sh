#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SOURCE_DIR="$ROOT/.runtime-src"
WINLATOR_REF="${WINLATOR_REF:-21fb449e9792825dfbaa220c307c0da7f18d074d}"

case "${1:-}" in
  prepare)
    rm -rf "$SOURCE_DIR"
    git clone https://github.com/brunodev85/winlator.git "$SOURCE_DIR"
    git -C "$SOURCE_DIR" checkout "$WINLATOR_REF"
    git -C "$SOURCE_DIR" submodule sync --recursive
    git -C "$SOURCE_DIR" submodule update --init --recursive

    APP_DIR="$SOURCE_DIR/app"
    test -f "$APP_DIR/app/build.gradle"
    test -f "$APP_DIR/app/src/main/cpp/CMakeLists.txt"

    # Keep upstream code namespace intact while giving this fork a distinct
    # Android package ID and launcher label.
    sed -i "s/applicationId 'com.winlator'/applicationId 'com.gamebox.nt'/" "$APP_DIR/app/build.gradle"
    sed -i 's/<string name="app_name">Winlator<\/string>/<string name="app_name">GAMEBOX-NT<\/string>/' "$APP_DIR/app/src/main/res/values/strings.xml"
    sed -i 's/com.winlator.FileProvider/com.gamebox.nt.FileProvider/g' "$APP_DIR/app/src/main/AndroidManifest.xml"
    echo "Prepared Winlator-based runtime source at $SOURCE_DIR"
    ;;

  build)
    APP_DIR="$SOURCE_DIR/app"
    test -f "$APP_DIR/app/build.gradle" || {
      echo "Runtime source missing. Run the prepare step first." >&2
      exit 1
    }
    cd "$APP_DIR"
    gradle --no-daemon assembleDebug
    ;;

  *)
    echo "Usage: $0 {prepare|build}" >&2
    exit 2
    ;;
esac
