#!/usr/bin/env bash
# The app ships only the Material icons it uses: the small "core" set from its library, and the rest as source files in
# src/main/kotlin/androidx/compose/material/icons. The full set (material-icons-extended, 38 MB) isn't packaged; its sources are
# kept in tools/material-icons (not committed; downloaded again if missing).
# Run this after adding or removing an icon import: it copies in what is missing and deletes what is no longer imported.
# The imports stay the same as on Android (androidx.compose.material.icons...).
set -euo pipefail
export LC_ALL=C
ROOT=$(cd "$(dirname "$0")/.." && pwd)
VERSION=1.7.3
MAVEN=https://repo1.maven.org/maven2/org/jetbrains/compose/material/material-icons-extended-desktop/$VERSION
JAR=$ROOT/tools/material-icons/material-icons-extended-desktop-$VERSION-sources.jar
SHA1=73231e910f3455995ea4fb54f33a02aa8b9bafb0
ICONS=androidx/compose/material/icons
OUT=$ROOT/src/main/kotlin/$ICONS

if [ ! -f "$JAR" ]; then
    mkdir -p "$(dirname "$JAR")"
    curl -fSL -o "$JAR" "$MAVEN/$(basename "$JAR")"
fi
echo "$SHA1  $JAR" | sha1sum -c --quiet

CORE=$(find "${GRADLE_USER_HOME:-$HOME/.gradle}/caches/modules-2" -name "material-icons-core-desktop-$VERSION.jar" -print -quit)
[ -n "$CORE" ] || { echo "material-icons-core isn't in the Gradle cache yet: run ./gradlew dependencies once" >&2; exit 1; }
CORE_LIST=$(unzip -Z1 "$CORE")

# filled/Palette, automirrored/filled/Undo, ...
USED=$(find "$ROOT/src" -name '*.kt' ! -path "$OUT/*" -exec \
    sed -nE 's/^import androidx\.compose\.material\.icons\.((automirrored\.)?[a-z]+)\.([A-Za-z0-9_]+)$/\1.\3/p' {} + |
    tr . / | sort -u)

rm -rf "$OUT"
copied=0
for icon in $USED; do
    grep -qxF "$ICONS/${icon}Kt.class" <<<"$CORE_LIST" && continue
    mkdir -p "$(dirname "$OUT/$icon")"
    unzip -p "$JAR" "commonMain/$ICONS/$icon.kt" > "$OUT/$icon.kt" || { echo "no such icon: $icon" >&2; exit 1; }
    copied=$((copied + 1))
done
echo "$(wc -w <<<"$USED") icons used, $copied copied from the full set"
