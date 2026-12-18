#!/usr/bin/env bash
# The Windows counterpart of build-libmpv-lgpl.sh, run in an MSYS2 UCRT64 shell (.github/workflows/windows.yml): the same
# pinned dav1d, FFmpeg (--disable-gpl), libplacebo and mpv (-Dgpl=false), as DLLs. libmpv-2.dll and the DLLs it needs that
# Windows does not have (FFmpeg's, libass and its libraries from MSYS2) end up together in OUT, with the notices of packaging/.
# Needs the MSYS2 packages: gcc make nasm meson ninja pkgconf git diffutils patch python-jinja python-mako libass zlib
#   scripts/build-libmpv-lgpl-windows.sh OUT [WORKDIR]
set -euo pipefail
cd "$(dirname "$0")/.."
. packaging/libmpv-versions.env
OUT=$(realpath -m "${1:?usage: scripts/build-libmpv-lgpl-windows.sh OUT [WORKDIR]}")
WORK=$(realpath -m "${2:-build/libmpv-lgpl-windows}")
PREFIX=$WORK/prefix
mkdir -p "$PREFIX" "$WORK"
export PKG_CONFIG_PATH="$PREFIX/lib/pkgconfig:${PKG_CONFIG_PATH:-}"

fetch() { # name url sha256
    local f="$WORK/${2##*/}"
    [ -f "$f" ] || curl -sSfL --retry 3 -o "$f" "$2"
    echo "$3  $f" | sha256sum -c --quiet - || { echo "wrong hash for $2" >&2; exit 1; }
    rm -rf "$WORK/$1"; mkdir "$WORK/$1"; tar -xf "$f" -C "$WORK/$1" --strip-components=1
}

fetch dav1d "$DAV1D_URL" "$DAV1D_SHA256"
meson setup "$WORK/dav1d/b" "$WORK/dav1d" --prefix="$PREFIX" --libdir=lib --buildtype=release \
    -Ddefault_library=static -Denable_tools=false -Denable_tests=false -Denable_examples=false
ninja -C "$WORK/dav1d/b" install

fetch ffmpeg "$FFMPEG_URL" "$FFMPEG_SHA256"
(cd "$WORK/ffmpeg" && ./configure --prefix="$PREFIX" --libdir="$PREFIX/lib" --target-os=mingw32 --arch=x86_64 \
    --disable-gpl --disable-nonfree --disable-version3 --enable-shared --disable-static \
    --disable-programs --disable-doc --disable-devices --disable-network --disable-postproc \
    --enable-libdav1d --enable-zlib && make -j"$(nproc)" && make install)

rm -rf "$WORK/libplacebo"
git clone --quiet --branch "$PLACEBO_TAG" --depth 1 --recurse-submodules --shallow-submodules "$PLACEBO_GIT" "$WORK/libplacebo"
[ "$(git -C "$WORK/libplacebo" rev-parse HEAD)" = "$PLACEBO_COMMIT" ] || { echo "libplacebo is not $PLACEBO_COMMIT" >&2; exit 1; }
meson setup "$WORK/libplacebo/b" "$WORK/libplacebo" --prefix="$PREFIX" --libdir=lib --buildtype=release \
    -Ddefault_library=static -Dvulkan=disabled -Dopengl=disabled -Dd3d11=disabled -Dshaderc=disabled -Dglslang=disabled \
    -Ddemos=false -Dtests=false -Dlcms=disabled -Ddovi=disabled -Dlibdovi=disabled
ninja -C "$WORK/libplacebo/b" install

fetch mpv "$MPV_URL" "$MPV_SHA256"
meson setup "$WORK/mpv/b" "$WORK/mpv" --prefix="$PREFIX" --libdir=lib --buildtype=release \
    -Dgpl=false -Dlibmpv=true -Dcplayer=false -Dtests=false \
    -Dmanpage-build=disabled -Dhtml-build=disabled -Dpdf-build=disabled \
    -Dvulkan=disabled -Dgl=disabled -Degl=disabled -Dd3d11=disabled -Dlua=disabled -Djavascript=disabled -Dzimg=disabled \
    -Dlcms2=disabled -Drubberband=disabled -Dwin32-smtc=disabled \
    -Dc_link_args=-lstdc++   # the static libplacebo has C++ in it, and mpv is linked as C
ninja -C "$WORK/mpv/b" install

# libmpv-2.dll, and every DLL of MSYS2's UCRT64 (not Windows') it needs, found by walking the imports.
rm -rf "$OUT"; mkdir -p "$OUT"
dll=$(ls "$PREFIX"/bin/*mpv*.dll | head -1)
cp "$dll" "$OUT/libmpv-2.dll"
cp "$PREFIX"/bin/*.dll "$OUT/" 2>/dev/null || true
UCRT=$(cygpath -u "${MSYSTEM_PREFIX:-/ucrt64}")/bin
changed=1
while [ "$changed" = 1 ]; do
    changed=0
    for f in "$OUT"/*.dll; do
        for need in $(objdump -p "$f" | awk '/DLL Name/ { print $3 }'); do
            if [ ! -f "$OUT/$need" ] && [ -f "$UCRT/$need" ]; then cp "$UCRT/$need" "$OUT/"; changed=1; fi
        done
    done
done
cp packaging/libmpv-*.txt "$OUT/"
ls "$OUT"
