# Ncc — Native Game Engine Core

C++17 engine-core source with an Android Java touch-input component.

## Included
- Procedural height-field terrain: default 1000 x 1000 units, 256 x 256 segments.
- Procedural multipart Meshy character with named body parts, normals, UVs and per-part colors.
- Character gravity, ground contact and simple cylinder-vs-AABB obstacle collision.
- Camera-relative native mobile movement controller.
- Android custom touch joystick view: Android/app/src/main/java/com/ncc/engine/input/MobileMovePad.java.
- Walk-cycle pose values for leg/arm swing and body bob.

## Native build and tests
Run: cmake -S . -B build -DNCC_BUILD_TESTS=ON
Then: cmake --build build --config Release
Then: ctest --test-dir build --output-on-failure

## Integration status
This repository contains engine-core source, not a complete Android application. The joystick View still needs to be added to an Android Activity and connected to JNI/native input. A renderer must upload the generated meshes to OpenGL ES or Vulkan. The walk-cycle currently outputs pose values; it does not yet deform a skinned skeleton. This CMake project does not produce an installable APK.

The procedural character is multipart primitive geometry, not a finished photorealistic asset.
