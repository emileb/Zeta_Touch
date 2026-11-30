# OpenBlood2 (Blood II: The Chosen)

Module `:OpenBlood2` (`RazeTouch/app/src/main/jni/Games/OpenBlood2/`), Zeta Touch's first CMake engine module. Upstream is [demonixis/OpenBlood2](https://github.com/demonixis/OpenBlood2), a C++20 rebuild of the LithTech game on SDL3 and SDL_GPU. Our fork is `emileb/OpenBlood2`, branch `master_mobile`. The generic porting guide is in [`../../../docs/porting/`](../../../docs/porting/).

## How it fits

- **SDL3, Vulkan or OpenGL ES 3.** The renderer is SDL_GPU. Our SDL fork adds a GLES driver (`src/gpu/gles/`, branch `gles_gpu` of `emileb/SDL`): it takes the same SPIR-V shaders and translates them to GLSL ES with a bundled SPIRV-Cross. It is last in SDL's driver list, so other SDL3 engines still get Vulkan.
- **Vulkan failure on Auto.** If the game stops on a Vulkan error with the renderer on Auto, the engine writes `user_files/openblood2/vulkan_failed.txt` and closes without its error dialog; `LauncherFragment.onResume()` sees the fresh file and relaunches, and from then on Auto uses GLES while the file exists (Xperia XZ, 2026-11-29). Delete the file, or pick Vulkan, to try Vulkan again.
- **Renderer choice.** The Blood II options have a Renderer setting: Auto, Vulkan, OpenGL ES 3. Vulkan and OpenGL ES 3 add `--opentouch-gpu vulkan|gles`, which `PortableInit` removes from the arguments and turns into `SDL_HINT_GPU_DRIVER`. On Android, `Runtime::initialize` tries the hinted driver, or Vulkan then GLES for Auto, each with and without anisotropy.
- **Touch controls on both renderers.** `EngineOptionsOpenBlood2` sets `sdlVersion = 3` (the `app3000` activity), `glesVersion = 4` and `touchSurfaceview = true` for both. MobileTouchControls draws on its own GLES surface view on top of the game, as GZDoom's Vulkan renderer does in Delta Touch, so it never touches the game's GL state. (`glesVersion = 4` only tells Clibs not to run its framebuffer code in the game's context.)
- **arm64 only, API 26+.** It is built with `-DANDROID_PLATFORM=android-26`. `LauncherFragment.openBlood2Supported()` refuses to launch on Android < 8, on 32-bit processes, when the Renderer is set to Vulkan on a device without it, and on devices with neither Vulkan 1.0 nor OpenGL ES 3.1.
- **ES 3.1 for characters.** The skinning shader reads bones from a vertex-stage storage buffer, and the composite and PBR shaders use `textureGather`, so ES 3.0 can't build them. Mali reports `GL_MAX_VERTEX_SHADER_STORAGE_BLOCKS = 0`; there the driver rewrites vertex storage buffers into texture buffers (`EXT_texture_buffer`), and `SDL_GPU_GLES_VERTEX_TEXEL_BUFFERS=1` forces that path for testing.
- **libSDL3.so** comes from `SDL2_OpenTouch/SDL-3.x` (3.5.0), built by ndk-build with `SDL3_ENABLED=1` in `jni/Android.mk`; SDL-3.x's `Android.mk` compiles the GLES driver and SPIRV-Cross (C++ exceptions on). Only the arm64 copy is in `libs/`. Rebuild it like any prebuilt: `ndk-build APP_MODULES=SDL3 NDK_LIBS_OUT=<scratch>`, then copy `arm64-v8a/libSDL3.so` in.
- **Mac development.** The GLES driver was written on the Mac against ANGLE (SwiftShader backend for ES 3.1); the engine's `gles` branch carries the one engine change (ImGui's SDL_GPU backend accepting "gles"), and `master_mobile` is rebased on it.
- **Upstream's own SDL3 and its two patches are not used.** The property-lookup fix in `cmake/PatchSdlProperties.cmake` also applies to our fork, which has the same `CHECK_PARAM(!properties)` bug, so watch for it.

## Engine changes (all behind `BLOOD2_OPENTOUCH`, desktop builds unchanged)

- `CMakeLists.txt`: the option; crash capture is compiled out (`BLOOD2_CRASH_SANITIZED`), since Clibs owns the crash signals; `mobile/opentouch.cmake` is included at the end.
- `cmake/Dependencies.cmake`: `mobile/opentouch_deps.cmake` replaces the SDL3 FetchContent. It imports our `libSDL3.so` as `SDL3::SDL3`, points `sdl3_SOURCE_DIR` at our checkout (the license copies read it), and force-includes `mobile/ndk_compat.h`.
- `cmake/Packaging.cmake`: the library is `libopenblood2.so`, and upstream's Gradle APK packaging is skipped.
- `mobile/ndk_compat.h`: NDK 27's libc++ 18 has no floating-point `std::from_chars` (libc++ 20 / NDK 29, upstream's toolchain, has it). The header adds `float`/`double` overloads over `strtof`/`strtod` and switches itself off on libc++ 20+. Upstream's other NDK-29 dependency was `posix_spawn` (API 28), used only by the crash-capture helper.
- `mobile/opentouch.cmake`: a static `opentouch_glue` library with Clibs' `android_jni_inc.cpp`, `touch_interface_base.cpp`, `LogWritter.c`, `fts.c`, `rand.c`, plus `mobile/`. It is whole-archive linked into `blood2_app` (the JNI entry points are referenced only from Java) and links `touchcontrols` and `saffal`.
- `mobile/game_interface.cpp`: `PortableInit` points `BLOOD2_USER_DIR` at `$USER_FILES/openblood2` (preferences, controls, saves, logs) and calls `SDL_main`. The `Portable*` functions only write atomics on the touch thread; see "Touch input" below. `window` (needed by Clibs' SDL3 text input) is taken from `SDL_GetKeyboardFocus()` on the first `PortableGetScreenMode()`, so the engine's window code is untouched.
- `mobile/opentouch.cmake` also links with `-Wl,--wrap=SDL_WaitAndAcquireGPUSwapchainTexture`. The wrapper in `game_interface.cpp` calls Clibs' `frameControlsSDLCallback()` once per frame. GL engines get that call from SDL's buffer swap (GZDoom's Vulkan path calls it from its swapchain), and without it the touch layer never picks a screen mode, so no controls draw and taps go nowhere. The GLES driver presents through that same buffer swap, so the wrapper clears SDL's swap callback on its first call to keep it to one call per frame.
- `mobile/touch_interface_openblood2.cpp`: Psi's OpenJKDF2 layout without the force panel. Menus are tap-to-position mouse; the engine's menus take mouse pointer events (`menu_input.h`).

Upstream builds four dependencies with FetchContent at configure time (spdlog, ENet, ImGui, miniz). The archives are cached in the engine's `.cache/downloads/` (git-ignored), so the first configure needs network.

SAF folders need SAFFAL's `lstat` and `realpath` (added 2026-11-15): `std::filesystem::canonical` checks the archives and `symlink_status` is used by the music folder scan. On an older SAFFAL a new game from a SAF folder fails with "Finite playlist section binding unavailable: sth.sec", and the data folder with "Cannot resolve base archive".

## Launcher

- `OpenBlood2Launcher.kt`, `SUB_DIR = "BLOOD2"`. Three entries: Blood II (`BLOOD2.REZ`), The Nightmare Levels (`BLOOD2.REZ` + `BLOOD2NM.REZ`, `--nightmares`), and the 1998 demo in `BLOOD2/demo` (`B2DEMO.REZ`, `--demo`).
- Arguments: `--data-dir <absolute path>`. The engine rejects unknown arguments, so `LauncherFragment` doesn't add the EDuke-family `-secondary_path` for this engine.
- Language files: the module's `openBlood2LangAssets` task copies the engine's `lang/` (7 translations and the 4.8 MB CJK font) into a generated assets folder, registered with AGP's variant API (`addGeneratedSourceDirectory`). The engine reads them from APK assets (`SDL_GetBasePath()` + `lang/`).

- `src/engine/runtime.cpp` (`__ANDROID__`): creates the GPU device with SDL's clip-distance, depth-clamp and indirect-first-instance features off; the renderer uses none of them, and SDL requires them by default. If that fails, it retries without sampler anisotropy and sets `gpu_sampler_anisotropy = false` (`gpu_registry.h`), so the world sampler doesn't ask for it.

## HUD size

The original HUD (status bar, objectives, weapon/item tabs, crosshair, communication strip) is pixel-sized art. SDL reports the Android window in pixels, so `hud.cpp`'s `hud_scale()` lays it out on `size / k` and draws it `k` times larger: `k` is the display scale (ImGui's `FontScaleDpi`), capped so the virtual screen keeps at least 480 lines (2.25 on 1080-line phones).

## Touch input

Gameplay input goes in at the engine's action level (`InputAction`, `src/app/input_actions.h`), so it keeps working whatever the player rebinds. All engine-side hooks are under `BLOOD2_OPENTOUCH` (defined, with the project root on the include path, by `mobile/opentouch_deps.cmake`); the API is `mobile/opentouch_input.h`.

- The movement stick is analog: `MovementControls::sample()` adds it to `MovementInput::mouse_forward`/`mouse_strafe`, the original's analog acceleration terms (summed with the keys and clamped to ±1 in `MoveMgr`, so partial deflection means proportionally less speed). Deadzone 0.05, rescaled to 0..1 past it.
- `MovementControls::held()` also returns true for actions the touch controls hold: digital movement buttons, run, jump, crouch, strafe, turn/look keys, fire, use and the item keys (medkit, flashlight, binoculars, night goggles). Press actions get the engine's normal fresh-press handling.
- `OpenTouch::apply()` runs in `frontend.cpp`'s play frame, before the play input is sampled. It queues Command actions (next/previous weapon, inventory, third person) and weapon slots, toggles the engine's own auto-run (`RunLock`) to follow the touch run toggle, and adds look to `MovementControls::touch_x`/`touch_y` (the engine's own touch-camera accumulators, 3 rad per screen width). Mouse-mode look uses the swipe delta; joystick mode integrates the rate.
- Interface actions (quick save/load, objectives) are read from key events, so `apply()` sends the key the player has bound to them.
- `OpenTouch::set_screen()` runs once per frame in `frontend.cpp`: Movie (a tap sends Escape), Blank for title, loading and credits screens (a tap sends Enter), Game in play, Menu otherwise. Leaving Game releases everything held.
- Custom buttons send keys with no default binding (J, K, M, O, Q, U, V, X, Y, F7-F12, ...), for the player to bind in the game's Controls menu.
- Weapon buttons and the wheel: 1-9, then 0 for the tenth slot.

## Status

GLES (2026-11-29, Note20 Ultra, Adreno 650, Renderer set to OpenGL ES 3): movies, menus, a new game on Homicide and play in `01_SubwayA` at 60 fps, with the hand, weapon and NPCs drawn; Home and back through Recents recreates the EGL surface and keeps rendering. Auto picks Vulkan there. The first build showed only black: Adreno drops a Y-flipped `glBlitFramebuffer` into the window, so the driver now presents with a fullscreen triangle. 
Device sweep (2026-11-29, demo's first level; Note20 with the full game), GLES / Vulkan fps:

| Phone (GPU) | GLES | Vulkan |
|---|---|---|
| Note20 Ultra (Adreno 650) | 60 | 60 |
| Pixel 2 (Adreno 540) | 15 | 16 |
| Xperia XZ (Adreno 530, Android 8) | 12.5 (after the broad phase) | fails: post-processing `vkCreateGraphicsPipelines`; Auto falls back to GLES |
| P20 (Mali-G72) | 16.3 (texture-buffer path) | 22 |
| POCO M5 (Mali-G57) | 36.2 (texture-buffer path) | 37 |

The Honor 8A and Moto E4 Plus are 32-bit; the launcher refuses with "needs a 64-bit (arm64) device".
These fps figures are from before the 2026-11-30 performance pass below. A bounding-box broad phase in `sweep_scene` (2026-11-29) took the Pixel 2 to 21.5 (Vulkan) / 22.1 (GLES) and the P20 to 29.4 / 22.6. Before it, the Pixel 2 was CPU-bound in the engine on both renderers (about 45% collision sweeps against moving world models, 5% audio mixing, all on the game thread). On Adreno 5xx GLES first ran at 4-6 fps with tile-shaped holes in the view model: the driver's per-draw `glBufferSubData` uniform ring. It now uses a persistently mapped ring. The Pixel 2 also lost whole 320 px bins of the world pass about one frame in 27 (lift walls and the gun flashing out); Adreno 5xx mishandles `glInvalidateFramebuffer`, so the driver skips it there.

## Performance (2026-11-30)

Demo's first level, standing at the start, shadows on, 1080p. Fps before / after this pass:

| Phone (GPU) | Vulkan | GLES |
|---|---|---|
| Pixel 2 (Adreno 540) | 21.5 / 53 | 22.1 / 49.5 |
| Xperia XZ (Adreno 530) | fails, Auto uses GLES | 14.4 / 31.5 |
| Note20 Ultra (Adreno 650, full game) | 60 / 60 (game thread 41% busy) | |

The P20 and POCO were not on the tester. Walking the first room on the Pixel 2 runs at about 42.

Both weak phones were bound by the game thread, and 78-81% of it was the simulation step, not rendering. Much of the engine's work scales with elapsed time rather than with frames (120 Hz physics substeps, rotation in half-unit arc steps, the audio mix), so a slow phone paid for it on every frame. What changed, all in the engine and all with identical results (a checksum of every object's state and of the audio mix over 630 bench frames is unchanged, and the 1144 engine tests pass):

- **Touch notifications:** every substep of a moving body swept it against all ~640 objects. The loop now uses the same bounding-box reject as `sweep_scene` (`SweptBounds` in `server_physics.cpp`).
- **Bodies at rest:** a body whose substep changes nothing and runs no callback skips the rest of that frame's substeps (24 gibs probed the floor six times a frame at 21 fps).
- **Rotating brushes** (`RotateWorldModel`): the level's saw blade turned in about 100 steps a frame, each one copying its shape, rebuilding its collision tree and testing all 245 solid bodies. Bodies out of the blade's reach are skipped; with nothing in reach only the final pose is built, and with only brushes in reach each step computes the blade's bounds alone (`ContainerShape::transformed_bounds`).
- **Audio:** 97% of the voices being mixed were out of earshot (gain 0); they now skip the per-sample loop and their streamed reads.
- **Vulkan pacing:** `Runtime::initialize` allows 3 frames in flight. With SDL's default of 2 the game thread waited for a swapchain image every frame, which held the Pixel 2 at 22 fps (30 at lower resolutions) while GLES reached 47.

What the Pixel 2's game thread does now, at 54 fps: simulation 51% (physics 22%, player movement 10%, object updates 6%, audio 4%), drawing 23%, scene update 18% (model poses 8%).

Not done, in rough order of value:

- Pickups never come to rest: each of the 13 in the level is swept against the world on every 120 Hz substep and sends itself a touch message (about 10% of the game thread). Skipping repeats would change how often game code is called, so it needs a decision.
- Build with ThinLTO or `-Wl,-Bsymbolic-functions`: the vector helpers (`vector_add`, `vector_dot`, ...) are out-of-line calls through the PLT, about 4% of the thread in stubs alone. Not measured.
- The world pixel shader loops over up to 16 shadow casters for every receiver pixel inside the union of their bounds. It did not limit either phone once the pacing was fixed, but it is the first thing to look at on a GPU-bound phone; Detail on Medium turns model shadows off.
- V-Sync off in the game's Display options shows "Present mode not supported" on the Pixel 2's Vulkan driver (it works on GLES).
- No render-scale option yet (see To do).

Measuring: `--bench --bench-audio --world Demo_01` on the Mac steps at 1/60 s, three substeps a frame; the phones ran six, so a bench with a 46 ms step shows their costs. On device, `simpleperf record --app <pkg> -t <SDLThread tid> --call-graph dwarf --trace-offcpu`.

Phase 2 (2026-11-15, Note20 Ultra, GOG retail from SAF): taps skip the movies and continue the title and loading screens; the menus work by tap; in play the game controls show and move, look (drag), fire, quick save (`quick.ob2sav` in `user_files/openblood2/saves/retail`) and Back to the pause menu and back all work; the language files load (French checked, then set back to English).

Phase 1, tested 2026-11-15:

- **Note20 Ultra (Adreno 650, Android 13), GOG retail data in the SAF folder `/OpenTouch/Zeta/BLOOD2`:** startup movies with subtitles, title screen, menus by touch, and a new game on Homicide loads `01_SubwayA` and renders the level. The touch overlay draws over the Vulkan surface. Back skips movies and leaves menus.
- **Pixel 2 (Adreno 540, Android 11), demo, SAF folder:** main menu. Its driver has no `drawIndirectFirstInstance`, fixed by the feature opt-out.
- **Huawei P20 (Mali-G72, Android 10), demo, primary storage:** GPU device creation failed: no `samplerAnisotropy` (and no depth clamp or clip distance). The anisotropy retry was added afterwards and has **not been run on the P20 yet**.
- A tap right after a menu change is sometimes ignored; a second tap works.
- The `SDL_main ... not found in libSDL3.so` line at start is expected (same as OpenJKDF2): the OpenTouch flow starts the game through `PortableInit`.
- `SDL=` is empty in the engine's version line because our SDL build has no revision string. This is cosmetic.
- GOG data: only the `.REZ` files, the `.smk` movies, `Music/`, `Players/`, `joystick/` and the `.cfg` files are needed. The `.exe`, `.dll`, `.ren`, `.m3d` files etc. are not used.

## To do (Phase 2)

- Tune look sensitivity (`LOOK_*_SCALE` in `game_interface.cpp`) on several phones.
- Not yet checked: weapon numbers and wheel, inventory grid, items, physical gamepads (they come through the launcher's gamepad mapping as `Portable*` actions), chat/message text entry, Korean and Chinese text.
- Options > Setup opens upstream's own data-folder screen, which doesn't apply under the launcher; consider hiding it.
- Render scale: the app's framebuffer scaler is GL-only, so scaling has to be done in the engine.
- If phones fail on the features SDL still hard-requires (`independentBlend`, `sampleRateShading`, `imageCubeArray`), relax them in our SDL fork.
