#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SOURCE_DIR="$ROOT/.pocketnt-source"
POCKETNT_REF="${POCKETNT_REF:-38e45ef41648dc94b9eec4fc195b19626efd2572}"
REPO_URL="https://github.com/everettjf/PocketNT.git"

prepare() {
  if [[ ! -f "$SOURCE_DIR/.gamebox-source-ready" ]]; then
    rm -rf "$SOURCE_DIR"
    mkdir -p "$SOURCE_DIR"
    curl -fLsS "https://codeload.github.com/everettjf/PocketNT/tar.gz/$POCKETNT_REF" -o "$ROOT/pocketnt-source.tar.gz"
    tar -xzf "$ROOT/pocketnt-source.tar.gz" --strip-components=1 -C "$SOURCE_DIR"
    rm "$ROOT/pocketnt-source.tar.gz"
    touch "$SOURCE_DIR/.gamebox-source-ready"
  fi
  test -f "$SOURCE_DIR/scripts/build_apk.sh"
  test -f "$SOURCE_DIR/kernel/CMakeLists.txt"
  test -f "$SOURCE_DIR/LICENSE"
  test -f "$SOURCE_DIR/ADDITIONAL-TERMS.md"

  find "$SOURCE_DIR/app/res" -type f -name 'strings.xml' -exec sed -i 's/PocketNT/GAMEBOX-NT/g' {} +
  sed -i 's/PocketNT dev/GAMEBOX-NT/g' "$SOURCE_DIR/scripts/build_apk.sh"
  sed -i 's#everettjf/PocketNT#sameersk2808-max/GAMEBOX-NT#g' "$SOURCE_DIR/app/src/com/pocketnt/app/Updates.java"
  sed -i 's#https://pocketnt.com#https://github.com/sameersk2808-max/GAMEBOX-NT#g; s#https://github.com/everettjf/PocketNT#https://github.com/sameersk2808-max/GAMEBOX-NT#g' "$SOURCE_DIR/app/src/com/pocketnt/app/About.java"
  python3 - "$SOURCE_DIR/app/src/com/pocketnt/app/About.java" <<'PY'
import pathlib, sys
p = pathlib.Path(sys.argv[1])
s = p.read_text()
needle = "        words.addView(version);"
replacement = needle + """
        TextView origin = new TextView(b.getContext());
        origin.setText("Modified fork based on PocketNT (GPL-3.0)");
        origin.setTextSize(11);
        origin.setTextColor(a.getColor(R.color.faint));
        words.addView(origin);"""
if needle not in s:
    raise SystemExit("Could not add required modified-fork attribution to About screen")
p.write_text(s.replace(needle, replacement, 1))
PY
  sed -i 's#android:icon="@drawable/ic_launcher"#android:icon="@drawable/ic_gamebox_launcher"#' "$SOURCE_DIR/app/AndroidManifest.xml"
  sed -i 's/android:versionCode="66"/android:versionCode="67"/; s/android:versionName="0.6.3"/android:versionName="0.7.0"/' "$SOURCE_DIR/app/AndroidManifest.xml"

  mkdir -p "$SOURCE_DIR/app/res/drawable"
  cat > "$SOURCE_DIR/app/res/drawable/ic_gamebox_launcher.xml" <<'XML'
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#071426" android:pathData="M0,0h108v108h-108z"/>
    <path android:fillColor="#123D70" android:pathData="M14,18h80v72h-80z"/>
    <path android:fillColor="#19C5FF" android:pathData="M22,27h64v54h-64z"/>
    <path android:fillColor="#071426" android:pathData="M28,33h52v42h-52z"/>
    <path android:fillColor="#19C5FF" android:pathData="M34,39h40v4h-40zM34,48h26v4h-26zM34,57h32v4h-32z"/>
    <path android:fillColor="#FFFFFF" android:pathData="M39,68h30v4h-30z"/>
</vector>
XML
  echo "Prepared GAMEBOX-NT from PocketNT commit $POCKETNT_REF"
}

build() {
  [[ -f "$SOURCE_DIR/.gamebox-source-ready" ]] || prepare
  cd "$SOURCE_DIR"
  export POCKETNT_APP_ID=com.gamebox.nt
  export POCKETNT_REQUIRE_ARM64EC=1
  # PocketNT's build script signs with the standard Android debug keystore.
  # GitHub-hosted runners do not create that file automatically.
  mkdir -p "$HOME/.android"
  if [[ ! -f "$HOME/.android/debug.keystore" ]]; then
    keytool -genkeypair -noprompt \
      -keystore "$HOME/.android/debug.keystore" \
      -storepass android -keypass android \
      -alias androiddebugkey \
      -dname "CN=Android Debug,O=Android,C=US" \
      -keyalg RSA -keysize 2048 -validity 10000
  fi
  ./scripts/build_apk.sh
  test -s build-apk/PocketNT.apk
  mv build-apk/PocketNT.apk build-apk/GAMEBOX-NT.apk
  echo "Built $SOURCE_DIR/build-apk/GAMEBOX-NT.apk"
}

source_archive() {
  test -f "$SOURCE_DIR/.gamebox-source-ready" || prepare
  cat > "$SOURCE_DIR/GAMEBOX-NT-REBUILD.sh" <<'SH'
#!/usr/bin/env bash
set -euo pipefail
export POCKETNT_APP_ID=com.gamebox.nt
export POCKETNT_REQUIRE_ARM64EC=1
./scripts/build_apk.sh
mv build-apk/PocketNT.apk build-apk/GAMEBOX-NT.apk
SH
  chmod +x "$SOURCE_DIR/GAMEBOX-NT-REBUILD.sh"
  cat > "$SOURCE_DIR/GAMEBOX-NT-SOURCE-INFO.md" <<'INFO'
# GAMEBOX-NT corresponding source

This is a modified version of PocketNT, distributed under GPL-3.0 with the upstream additional terms.
Upstream: https://github.com/everettjf/PocketNT
Pinned commit: 38e45ef41648dc94b9eec4fc195b19626efd2572
Modified project: https://github.com/sameersk2808-max/GAMEBOX-NT

The app uses the package ID com.gamebox.nt and the GAMEBOX-NT name and launcher icon.
Build with the Android NDK, Android SDK, CMake, Ninja, Zig, llvm-mingw and JDK as described in docs/development.md.
Run ./GAMEBOX-NT-REBUILD.sh to build the APK.
INFO
  tar -czf "$ROOT/GAMEBOX-NT-corresponding-source.tar.gz" --exclude=.git --exclude=.gamebox-source-ready --exclude=build --exclude=build-apk -C "$SOURCE_DIR" .
  echo "Created GPL corresponding source archive"
}

case "${1:-}" in
  prepare) prepare ;;
  build) build ;;
  source-archive) source_archive ;;
  *) echo "Usage: $0 {prepare|build|source-archive}" >&2; exit 2 ;;
esac
