#!/usr/bin/env bash
# Builds an LGPL-only libmpv for Linux x86-64: dav1d, FFmpeg (--disable-gpl), libplacebo and mpv (-Dgpl=false), from the
# sources pinned in packaging/libmpv-versions.env. Needs gcc, nasm, meson, ninja, pkg-config, git, curl, python3 with
# jinja2 and mako, and the development files of ALSA, PulseAudio, PipeWire and libass (what a distribution has as
# libasound2-dev libpulse-dev libpipewire-0.3-dev libass-dev). The Windows DLL is built by .github/workflows/libmpv-lgpl.yml.
#   scripts/build-libmpv-lgpl.sh [PREFIX [WORKDIR]]     PREFIX defaults to build/libmpv-lgpl/prefix
# Then: LIBMPV_PREFIX=PREFIX scripts/bundle-libmpv.sh DIR, and scripts/check-libmpv-lgpl.sh PREFIX/lib.
set -euo pipefail
cd "$(dirname "$0")/.."
. packaging/libmpv-versions.env
PREFIX=$(realpath -m "${1:-build/libmpv-lgpl/prefix}")
WORK=$(realpath -m "${2:-build/libmpv-lgpl/work}")
JOBS=${JOBS:-$(nproc)}
mkdir -p "$PREFIX" "$WORK"
export PKG_CONFIG_PATH="$PREFIX/lib/pkgconfig:$PREFIX/lib/x86_64-linux-gnu/pkgconfig${PKG_CONFIG_PATH:+:$PKG_CONFIG_PATH}"

# A part that was built is not built again (delete PREFIX/.built-NAME, or the whole folder, to force it).
built() { [ -f "$PREFIX/.built-$1" ]; }
done_() { touch "$PREFIX/.built-$1"; }
fetch() { # name url sha256
    local f="$WORK/${2##*/}"
    [ -f "$f" ] || curl -sSfL --retry 3 -o "$f" "$2"
    echo "$3  $f" | sha256sum -c --quiet - || { echo "wrong hash for $2" >&2; exit 1; }
    rm -rf "$WORK/$1"; mkdir "$WORK/$1"; tar -xf "$f" -C "$WORK/$1" --strip-components=1
}

built dav1d || { fetch dav1d "$DAV1D_URL" "$DAV1D_SHA256"
meson setup "$WORK/dav1d/b" "$WORK/dav1d" --prefix="$PREFIX" --libdir=lib --buildtype=release \
    -Ddefault_library=static -Denable_tools=false -Denable_tests=false -Denable_examples=false
ninja -C "$WORK/dav1d/b" install; done_ dav1d; }

built ffmpeg || { fetch ffmpeg "$FFMPEG_URL" "$FFMPEG_SHA256"
(cd "$WORK/ffmpeg" && ./configure --prefix="$PREFIX" --libdir="$PREFIX/lib" \
    --disable-gpl --disable-nonfree --disable-version3 --enable-shared --disable-static --enable-pic \
    --disable-programs --disable-doc --disable-devices --disable-network --disable-postproc \
    --enable-libdav1d --enable-zlib \
    && make -j"$JOBS" && make install); done_ ffmpeg; }

built libplacebo || { if [ ! -d "$WORK/libplacebo/.git" ]; then
    rm -rf "$WORK/libplacebo"
    git clone --quiet --branch "$PLACEBO_TAG" --depth 1 --recurse-submodules --shallow-submodules "$PLACEBO_GIT" "$WORK/libplacebo"
fi
[ "$(git -C "$WORK/libplacebo" rev-parse HEAD)" = "$PLACEBO_COMMIT" ] || { echo "libplacebo is not $PLACEBO_COMMIT" >&2; exit 1; }
meson setup "$WORK/libplacebo/b" "$WORK/libplacebo" --prefix="$PREFIX" --libdir=lib --buildtype=release \
    -Ddefault_library=static -Dvulkan=disabled -Dopengl=disabled -Dd3d11=disabled -Dshaderc=disabled -Dglslang=disabled \
    -Ddemos=false -Dtests=false -Dlcms=disabled -Ddovi=disabled -Dlibdovi=disabled
ninja -C "$WORK/libplacebo/b" install; done_ libplacebo; }

fetch mpv "$MPV_URL" "$MPV_SHA256"
meson setup "$WORK/mpv/b" "$WORK/mpv" --prefix="$PREFIX" --libdir=lib --buildtype=release \
    -Dgpl=false -Dlibmpv=true -Dcplayer=false -Dtests=false \
    -Dmanpage-build=disabled -Dhtml-build=disabled -Dpdf-build=disabled \
    -Dvulkan=disabled -Dgl=disabled -Degl=disabled -Dx11=disabled -Dwayland=disabled -Ddrm=disabled -Dgbm=disabled \
    -Dvaapi=disabled -Dvdpau=disabled -Dlua=disabled -Djavascript=disabled -Dzimg=disabled \
    -Dalsa=enabled -Dpulse=enabled -Dpipewire=enabled
ninja -C "$WORK/mpv/b" install
echo "libmpv: $(ls "$PREFIX"/lib/libmpv.so.* | head -1)"
