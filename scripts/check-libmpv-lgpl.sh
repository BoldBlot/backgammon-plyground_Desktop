#!/usr/bin/env bash
# Checks that the libmpv libraries in PATH (a folder with libmpv.so.2 and the libav*/libsw* beside it, like the AppImage's
# native/mpv or the build's lib/, or a libmpv-2.dll) carry no GPL: FFmpeg built without --enable-gpl, --enable-nonfree and
# --enable-version3, none of the GPL libraries linked in, and (Windows) no vulkan-1.dll import. Fails with a list.
#   scripts/check-libmpv-lgpl.sh PATH...
set -uo pipefail
[ $# -ge 1 ] || { echo "usage: scripts/check-libmpv-lgpl.sh PATH..." >&2; exit 2; }
BAD='^(libx264|libx265|libxvid|libpostproc|libdvdread|libdvdnav|libcdio|libsmbclient|libfdk-aac|libvidstab|librubberband|libzimg|libmysofa)'
fail=0; n=0
say() { echo "FAIL: $*"; fail=1; }
check() {
    local f=$1 base; base=$(basename "$f"); n=$((n + 1))
    case "$base" in
        *.dll)
            objdump -p "$f" | awk '/DLL Name/ { print $3 }' | tr 'A-Z' 'a-z' | grep -qE '^(vulkan-1|libx264|libx265|libpostproc|libdvd)' && say "$base imports a GPU-driver or GPL library" ;;
        *.so*)
            readelf -d "$f" 2>/dev/null | sed -n 's/.*(NEEDED).*\[\(.*\)\]/\1/p' | grep -E "$BAD" | sed "s/^/FAIL: $base needs /" | grep . && fail=1 ;;
    esac
    # FFmpeg's own build line and licence text, in libavutil. (The text is read once: grep -q would cut strings off.)
    local txt; txt=$(strings "$f")
    if grep -qE -- '--enable-(gpl|nonfree|version3)' <<< "$txt"; then say "$base was configured with --enable-gpl, --enable-nonfree or --enable-version3"; fi
    if grep -qE '^(GPL version|nonfree and unredistributable)' <<< "$txt"; then say "$base says it is GPL"; fi
    case "$base" in libavutil*|avutil*) grep -q 'LGPL version 2.1 or later' <<< "$txt" || say "$base does not say LGPL 2.1 or later" ;; esac
    case "$base" in libmpv*) grep -q -- '-Dgpl=false' <<< "$txt" || say "$base was not configured with -Dgpl=false" ;; esac
}
while IFS= read -r f; do check "$f"; done < <(
    for p in "$@"; do
        if [ -d "$p" ]; then find "$p" -maxdepth 1 \( -name '*.so*' -o -name '*.dll' \) -type f; else echo "$p"; fi
    done)
[ "$n" -gt 0 ] || { echo "no libraries found"; exit 1; }
[ "$fail" = 0 ] && echo "OK: $n libraries, no GPL"
exit "$fail"
