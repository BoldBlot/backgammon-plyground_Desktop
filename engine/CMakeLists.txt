cmake_minimum_required(VERSION 3.22)
project(engines C)

set(BG_MARCH "x86-64" CACHE STRING "CPU level for -march: x86-64 (baseline) or x86-64-v3 (AVX2 and FMA)")
add_compile_options(-march=${BG_MARCH})

# The PureTD engine, used by the desktop app through JNI (one library, bgjni) and by the host tests:
# PureTD's move generator (MIT, puretd/bg_engine.c) and our own network evaluation, bear-off database
# and search (puretd/ptd.c).
# Build once per CPU level: cmake -S engine -B <dir> -DBG_MARCH=x86-64 (or x86-64-v3). The library is
# libbgjni-<BG_MARCH>.so; the app picks one at start by CPU detection.

add_library(ptdengine STATIC puretd/ptd.c puretd/bg_engine.c)
target_include_directories(ptdengine PUBLIC ${CMAKE_CURRENT_LIST_DIR}/puretd)
set_target_properties(ptdengine PROPERTIES C_STANDARD 11 POSITION_INDEPENDENT_CODE ON)
# -ffp-contract=off: no fused multiply-add, so that the CPU's arithmetic is the GPU path's bit for bit (vkgames; on arm64 the
# compiler would otherwise fuse, and some GPUs' fma() rounds differently). Values move by about 1e-6.
# -fvisibility=hidden: bgjni exports only JNI_OnLoad and Java_* (see bgjni_link_options below).
target_compile_options(ptdengine PRIVATE -O3 -ffp-contract=off -fvisibility=hidden -Wall -Wextra -Wno-unused-parameter)

find_package(Threads REQUIRED)
target_link_libraries(ptdengine PUBLIC Threads::Threads)
find_library(MATH_LIB m)
if(MATH_LIB)
    target_link_libraries(ptdengine PUBLIC ${MATH_LIB})
endif()

# bgjni (the app's library, also used by the JVM tests) exports only JNI_OnLoad and the Java_* functions:
# hidden visibility, a version script, and no exports from the static libraries linked into it.
# Windows (MinGW-w64): a DLL exports only what is marked __declspec(dllexport), which JNIEXPORT is, so no version script;
# the C runtime and winpthreads are linked in, so the DLL needs nothing beside it.
function(bgjni_link_options target)
    target_compile_options(${target} PRIVATE -fvisibility=hidden)
    if(WIN32)
        target_link_options(${target} PRIVATE -static -static-libgcc -Wl,--exclude-libs,ALL)
        set_target_properties(${target} PROPERTIES PREFIX "")   # bgjni-<level>.dll, as System.mapLibraryName names it
    else()
        target_link_options(${target} PRIVATE
            -Wl,--version-script=${CMAKE_CURRENT_FUNCTION_LIST_DIR}/bgjni.map -Wl,--exclude-libs,ALL)
        set_target_properties(${target} PROPERTIES LINK_DEPENDS ${CMAKE_CURRENT_FUNCTION_LIST_DIR}/bgjni.map)
    endif()
endfunction()

# Only the JNI headers are needed (the library doesn't link libjvm); on Windows the JVM component's jvm.lib is for MSVC.
if(WIN32)
    file(TO_CMAKE_PATH "$ENV{JAVA_HOME}" BG_JAVA_HOME)
    find_path(JNI_INCLUDE_DIR jni.h HINTS ${BG_JAVA_HOME}/include)
    find_path(JNI_MD_DIR jni_md.h HINTS ${BG_JAVA_HOME}/include/win32)
    if(JNI_INCLUDE_DIR AND JNI_MD_DIR)
        set(JNI_FOUND TRUE)
        set(JNI_INCLUDE_DIRS ${JNI_INCLUDE_DIR} ${JNI_MD_DIR})
    endif()
else()
    find_package(JNI COMPONENTS JVM)
endif()
if(JNI_FOUND)
    set(JNI_SRC ${CMAKE_CURRENT_LIST_DIR}/jni)
    add_library(bgjni SHARED ${JNI_SRC}/ptd_jni.c)
    target_include_directories(bgjni PRIVATE ${JNI_INCLUDE_DIRS})
    set_target_properties(bgjni PROPERTIES OUTPUT_NAME bgjni-${BG_MARCH})
    target_link_libraries(bgjni PRIVATE ptdengine)
    bgjni_link_options(bgjni)
else()
    message(WARNING "JNI not found (is JAVA_HOME set?): bgjni will not be built")
endif()

# vkgames (experimental, Android 0.9.21): T-Roller's played-out games with the network on the GPU (Vulkan 1.1), a library of its own
# (libvkgames-<level>.so, loaded only when the GPU path is used). It compiles PureTD's ptd.c into itself (vkgames.c includes it).
# Built only where libvulkan is installed and JNI is found; the Khronos headers it needs are in vkgames/include.
# Windows: MinGW's import library for vulkan-1.dll (MSYS2's vulkan-loader); the GPU's driver installs the DLL itself.
find_library(VULKAN_LIB NAMES vulkan libvulkan.so.1 vulkan-1)
if(VULKAN_LIB AND JNI_FOUND)
    add_library(vkgames SHARED vkgames/vkg_selftest.c vkgames/vk_mlp.c puretd/bg_engine.c)
    set_target_properties(vkgames PROPERTIES C_STANDARD 11 OUTPUT_NAME vkgames-${BG_MARCH})
    target_compile_definitions(vkgames PRIVATE VKG_JNI NDEBUG)
    target_include_directories(vkgames PRIVATE ${CMAKE_CURRENT_LIST_DIR}/puretd ${CMAKE_CURRENT_LIST_DIR}/vkgames
        ${JNI_INCLUDE_DIRS} ${CMAKE_CURRENT_LIST_DIR}/vkgames/include)
    target_compile_options(vkgames PRIVATE -O3 -ffp-contract=off -fvisibility=hidden -Wno-unused-parameter -Wno-unused-function)
    target_link_libraries(vkgames PRIVATE Threads::Threads ${VULKAN_LIB})
    if(MATH_LIB)
        target_link_libraries(vkgames PRIVATE ${MATH_LIB})
    endif()
    # It contains the engine too: the same exports as bgjni (JNI entry points only).
    bgjni_link_options(vkgames)
else()
    message(STATUS "vkgames not built (needs libvulkan and JNI): the GPU games stay off")
endif()

add_executable(ptd_check puretd/ptd_check.c)
target_link_libraries(ptd_check PRIVATE ptdengine)
set_target_properties(ptd_check PROPERTIES C_STANDARD 11)

if(NOT WIN32)
    add_executable(pool_prio_check puretd/pool_prio_check.c)
    target_link_libraries(pool_prio_check PRIVATE ptdengine)
    set_target_properties(pool_prio_check PROPERTIES C_STANDARD 11)
endif()
