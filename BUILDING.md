# Building

1. Put the mods listed in [libs/README.md](libs/README.md) in the `libs` folder.
2. Run `build.bat`, or `gradlew build` with a Java 17 or 21 in `JAVA_HOME`. The first time takes a while: it downloads and decompiles Minecraft.
3. The mod is `build/libs/DivergentUnderground-1.12-<version>.jar`. The one ending in `-dev` only works in a development environment.

For a new release, change `VERSION` in `DivergentUnderground.java`. The jar's name and the version shown in the mod list come from there.

`gradlew runClient` starts the game with the mod, and nothing else.
