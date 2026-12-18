#!/usr/bin/env bash
# Copies this machine's libmpv, and the libraries it needs that not every desktop has, into a folder of the AppImage.
# load-order.txt lists them with each one after those it needs: the app loads them in that order (video/LibMpv.kt), so
# no LD_LIBRARY_PATH is needed, which would leak into the browser and other programs the app starts.
# LIBMPV_PREFIX is the LGPL build of scripts/build-libmpv-lgpl.sh: its libraries are the ones copied, with the notices of
# packaging/ (the build has no GPL in it). Without it this computer's own libmpv is copied, which is the distribution's and
# may be GPL: only for trying, never for a package. copyright/ then holds the licence of each Debian package.
#   [LIBMPV_PREFIX=PREFIX] scripts/bundle-libmpv.sh DIR
set -euo pipefail
OUT="${1:?usage: scripts/bundle-libmpv.sh DIR}"
PREFIX=${LIBMPV_PREFIX:+$(realpath "$LIBMPV_PREFIX")}
if [ -n "$PREFIX" ]; then
    LIBMPV=$PREFIX/lib/libmpv.so.2
    [ -f "$LIBMPV" ] || { echo "no $LIBMPV (scripts/build-libmpv-lgpl.sh)" >&2; exit 1; }
    export LD_LIBRARY_PATH="$PREFIX/lib"   # for ldd and readelf here only, not exported to anything that stays
else
    LIBMPV=$(ldconfig -p | awk '$1 == "libmpv.so.2" && /x86-64/ { print $NF; exit }')
    [ -n "$LIBMPV" ] || { echo "libmpv.so.2 is not installed (sudo apt install libmpv2)" >&2; exit 1; }
fi

# The system's to provide: the C and C++ runtimes, graphics drivers, the display, sound servers, fonts, system services, and
# the GTK stack, which the app's file chooser loads too and which must not be older than the system's GTK.
SYSTEM='^(ld-linux.*|lib(c|m|dl|pthread|rt|resolv|util|anl|mvec|stdc\+\+|gcc_s))\.so'
SYSTEM+='|^lib(GL|EGL|GLX|GLdispatch|OpenGL|drm|gbm|glapi|vulkan)\.so'
SYSTEM+='|^lib(X11|X11-xcb|Xext|Xrender|Xi|Xrandr|Xfixes|Xcursor|Xau|Xdmcp|xcb|xcb-shm|xcb-render|xkbcommon)\.so|^libwayland-'
SYSTEM+='|^lib(asound|jack|pipewire-0\.3)\.so'
SYSTEM+='|^lib(fontconfig|freetype|harfbuzz|fribidi|thai|expat|z|com_err|gpg-error|gmp|usb-1\.0|uuid)\.so'
SYSTEM+='|^lib(glib|gobject|gio|gmodule|gthread)-2\.0\.so|^libcairo|^libpango|^libgdk_pixbuf'
SYSTEM+='|^lib(systemd|udev|dbus-1|selinux|mount|blkid|cap)\.so'

# Where the dynamic linker finds each name in libmpv's whole tree.
declare -A at seen
while read -r name arrow path _; do
    [ "$arrow" = "=>" ] && [ "${path:0:1}" = / ] && at[$name]=$path
done < <(ldd "$LIBMPV")
at[libmpv.so.2]=$LIBMPV

# Depth first, a library after those it needs. What only a system library needs is left to the system.
order=()
visit() {
    local name=$1 dep
    [ -z "${seen[$name]:-}" ] || return 0
    seen[$name]=1
    [[ $name =~ $SYSTEM ]] && return 0
    [ -n "${at[$name]:-}" ] || { echo "not found: $name" >&2; exit 1; }
    for dep in $(readelf -d "${at[$name]}" | sed -n 's/.*(NEEDED).*\[\(.*\)\]/\1/p'); do visit "$dep"; done
    order+=("$name")
}
visit libmpv.so.2

rm -rf "$OUT"
mkdir -p "$OUT/copyright"
for name in "${order[@]}"; do
    cp -L "${at[$name]}" "$OUT/$name"
    real=$(readlink -f "${at[$name]}")
    [ -n "$PREFIX" ] && [[ $real == "$PREFIX"/* ]] && continue   # ours: the notices of packaging/ below
    # Debian lists some files under /lib, some under /usr/lib.
    pkg=$( (dpkg -S "$real" 2>/dev/null || dpkg -S "${real#/usr}" 2>/dev/null) | head -1 | cut -d: -f1)
    [ -n "$pkg" ] && [ -f "/usr/share/doc/$pkg/copyright" ] || { echo "no copyright file for $name" >&2; exit 1; }
    cp -L "/usr/share/doc/$pkg/copyright" "$OUT/copyright/$pkg"
done
if [ -n "$PREFIX" ]; then
    cp -L "$(dirname "$0")/../packaging/"libmpv-*.txt "$OUT/copyright/"
fi
# The Debian files above refer to these by path, which other systems do not have.
mkdir "$OUT/copyright/common-licenses"
cp -L /usr/share/common-licenses/{GPL-2,GPL-3,LGPL-2,LGPL-2.1,LGPL-3,Apache-2.0} "$OUT/copyright/common-licenses/"
printf '%s\n' "${order[@]}" > "$OUT/load-order.txt"
echo "libmpv: ${#order[@]} libraries, $(du -sh "$OUT" | cut -f1)"
