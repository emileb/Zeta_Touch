cmake_minimum_required(VERSION 4.1)
project(openblood2_builder)

# OpenBlood2 is an SDL3 engine: it links the libSDL3.so ndk-build makes from
# SDL2_OpenTouch/SDL-3.x (SDL3_ENABLED=1 in jni/Android.mk).
set(JNI_DIR "${CMAKE_SOURCE_DIR}/../..")
set(OPENTOUCH_LIBS_DIR "${JNI_DIR}/../libs/${ANDROID_ABI}")
set(OPENTOUCH_SDL3_LIBRARY "${OPENTOUCH_LIBS_DIR}/libSDL3.so")
set(OPENTOUCH_SDL3_SOURCE_DIR "${JNI_DIR}/SDL2_OpenTouch/SDL-3.x")
set(OPENTOUCH_CLIBS_DIR "${JNI_DIR}/Clibs_OpenTouch")
set(OPENTOUCH_TOUCH_CONTROLS_DIR "${JNI_DIR}/MobileTouchControls")

# Fail the build if the shared library has any unresolved symbols
set(CMAKE_SHARED_LINKER_FLAGS "${CMAKE_SHARED_LINKER_FLAGS} -Wl,--no-undefined")

add_subdirectory("src/main/jni/OpenBlood2")
