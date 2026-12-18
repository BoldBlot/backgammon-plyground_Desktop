#!/usr/bin/env bash
# Builds the single-file Linux package: build/dist/Backgammon_PlyGround-<version>-x86_64.AppImage
# Gradle's packageAppImage only makes the app folder, with its own Java; appimagetool turns that into the one file.
#   scripts/package-appimage.sh   (appimagetool from tools/, kept out of git; APPIMAGETOOL=/path overrides)
# appimagetool: https://github.com/AppImage/appimagetool/releases
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
TOOL="${APPIMAGETOOL:-$ROOT/tools/appimagetool-x86_64.AppImage}"
[ -x "$TOOL" ] || { echo "appimagetool not found at $TOOL: set APPIMAGETOOL" >&2; exit 1; }
cd "$ROOT"
VERSION=$(sed -n 's/^desktopVersion=//p' gradle.properties)
./gradlew packageAppImage --console=plain > build/package-appimage.log 2>&1 || { tail -30 build/package-appimage.log; exit 1; }
DIR=build/dist/AppDir
rm -rf "$DIR"
mkdir -p "$DIR"
cp -a build/compose/binaries/main/app/BackgammonPlyGround "$DIR/BackgammonPlyGround"
# The video player's libmpv, so that the AppImage needs no package installed: the LGPL build (no GPL code) of
# scripts/build-libmpv-lgpl.sh, built here if LIBMPV_PREFIX is not given, and checked before it goes in.
LIBMPV_PREFIX=${LIBMPV_PREFIX:-build/libmpv-lgpl/prefix}
[ -f "$LIBMPV_PREFIX/lib/libmpv.so.2" ] || scripts/build-libmpv-lgpl.sh "$LIBMPV_PREFIX" > build/build-libmpv-lgpl.log 2>&1 \
    || { tail -30 build/build-libmpv-lgpl.log; exit 1; }
LIBMPV_PREFIX=$LIBMPV_PREFIX scripts/bundle-libmpv.sh "$DIR/BackgammonPlyGround/lib/app/resources/native/mpv"
scripts/check-libmpv-lgpl.sh "$DIR/BackgammonPlyGround/lib/app/resources/native/mpv"
cp src/main/composeResources/drawable/plyground_logo.png "$DIR/backgammon-plyground.png"
ln -s backgammon-plyground.png "$DIR/.DirIcon"
cat > "$DIR/AppRun" <<'RUN'
#!/bin/sh
HERE=$(dirname "$(readlink -f "$0")")
exec "$HERE/BackgammonPlyGround/bin/BackgammonPlyGround" "$@"
RUN
chmod +x "$DIR/AppRun"
cat > "$DIR/backgammon-plyground.desktop" <<DESKTOP
[Desktop Entry]
Type=Application
Name=Backgammon PlyGround
Comment=Play a world-class backgammon engine, review every game, learn from every mistake
Exec=AppRun %F
Icon=backgammon-plyground
Terminal=false
Categories=Game;BoardGame;
StartupWMClass=com-boldblot-backgammonplyground-MainKt
DESKTOP
desktop-file-validate "$DIR/backgammon-plyground.desktop"
OUT="build/dist/Backgammon_PlyGround-$VERSION-x86_64.AppImage"
rm -f "$OUT"
ARCH=x86_64 APPIMAGE_EXTRACT_AND_RUN=1 "$TOOL" --no-appstream "$DIR" "$OUT" > build/dist/appimagetool.log 2>&1 || { tail -30 build/dist/appimagetool.log; exit 1; }
ls -l "$OUT"
