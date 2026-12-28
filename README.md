# Chunker

**Convert Minecraft worlds between Java Edition and Bedrock Edition**

Chunker is a Java application which allows you to convert Java and Bedrock Minecraft worlds. It provides a simple
interface for converting worlds and allows you to upgrade and downgrade worlds between different versions of the
game.

Supported Formats:

- Bedrock
    - 1.12.0
    - 1.13.0
    - 1.14.0 - 1.14.60
    - 1.16.0 - 1.16.220
    - 1.17.0 - 1.17.40
    - 1.18.0 - 1.18.30
    - 1.19.0 - 1.19.80
    - 1.20.0 - 1.20.80
    - 1.21.0 - 1.21.130
    - 1.26.0 - 1.26.70
- Java
    - 1.8.8
    - 1.9.0 - 1.9.3
    - 1.10.0 - 1.10.2
    - 1.11.0 - 1.11.2
    - 1.12.0 - 1.12.2
    - 1.13.0 - 1.13.2
    - 1.14.0 - 1.14.4
    - 1.15.0 - 1.15.2
    - 1.16.0 - 1.16.5
    - 1.17.0 - 1.17.1
    - 1.18.0 - 1.18.2
    - 1.19.0 - 1.19.4
    - 1.20.0 - 1.20.6
    - 1.21.0 - 1.21.11
    - 26.1 - 26.4

**Microsoft Creator Docs:**
https://learn.microsoft.com/en-us/minecraft/creator/documents/chunkeroverview?view=minecraft-bedrock-stable

Improvements in this fork
--------

ChunkerBetter is a fork of [Chunker](https://github.com/HiveGamesOSS/Chunker) which carries more of a Bedrock world over
to Java. These improvements aren't in the official Chunker releases, so you will need to use this fork.

**Entities (Bedrock to Java 1.13 and above)**

- Mobs, villagers, armor stands, boats, minecarts, dropped items, experience orbs, end crystals and falling blocks are
  converted, along with details such as variants, names, health, equipment, inventories and villager trades.
- Tamed entities keep their owner, use `--playerUUID` to link Bedrock players to their Java accounts.
- Leashes are kept, including those tied to fences and those on boats.
- Entities saved by early versions of Bedrock, which used numbers rather than names, are converted.
- Tamed ocelots from before cats were added become tamed cats, as Java doesn't have tamed ocelots.
- Entities listed more than once are only converted once, and different entities sharing an ID are all kept.
- Wither skulls hanging in the air stay there. Java destroys any which are over 30 blocks above the build limit, so
  those are moved down to the highest point which is safe.

**Early versions of Bedrock**

- Terrain and biomes saved before Bedrock 1.2.13 are converted, these areas used to be empty in the output. They can still
  be present in worlds which are used with newer versions, as chunks are only updated when they are visited.
- Items saved with a number rather than a name are converted, including their variant, damage and enchantments.

**Players (Bedrock to Java)**

- Every player is converted rather than only the owner of the world.
- Ender chests, experience, health and hunger are converted as well as the inventory, armor and off-hand.

**Fixes**

- The top and bottom halves of double chests are no longer swapped when converting from Bedrock.
- Torches stored as wall torches are no longer lost from inventories when converting to Java.

App Usage
--------

Any pre-built copies of this fork will be in the [releases section](https://github.com/Bowswa/ChunkerBetter/releases).
Otherwise, see the building section on how to build Chunker yourself.

Download the appropriate version of the application depending on your operating system and then you will be able to run
the electron based frontend for Chunker.

Chunker defaults to a maximum of 75% of available memory, you can customise this by specifying the amount when launching
Chunker e.g. `Chunker.exe -Xmx8G` for 8 gigabytes.

Chunker forwards `-Xmx` and `-Xms` to the backing JVM, if you wish to supply other options use `--java-options="..."`.

CLI Usage
--------

**Requirements**

- Java 17 or higher

Any pre-built copies of this fork will be in the [releases section](https://github.com/Bowswa/ChunkerBetter/releases).
Otherwise, see the building section on how to build Chunker yourself.

Chunker can be run as a command-line application or as a UI, to use Chunker as a command line application run it as so:

`java -jar chunker-cli-VERSION.jar -i "my_world" -f BEDROCK_1_20_80 -o output`

The following parameters are required:

- `-i` / `--inputDirectory` - the path relative to the application which should be used as the input directory.
- `-o` / `--outputDirectory` - the path relative to the application which should be used as the output directory.
- `-f` / `--outputFormat` - the output format to convert the world to in the form `EDITION_X_Y_Z`,
  e.g. `JAVA_1_20_5`, `JAVA_1_20`, `BEDROCK_1_19_30`, `INPUT` to match the input version.

Additionally, the following parameters are supported:

- `-m` / `--blockMappings` - a path to a json file or a json object containing block mappings.
- `-s` / `--worldSettings` - a path to a json file or a json object containing world settings.
- `-p` / `--pruning` - a path to a json file or a json object containing pruning settings.
- `-c` / `--converterSettings` - a path to a json file or a json object containing converter settings.
- `-r` / `--dimensionRegistry` - a path to a json file or a json object containing custom dimension definitions.
- `-d` / `--dimensionMappings` - a path to a json file or a json object containing dimension mappings.
- `-b` / `--biomeMappings` - a path to a json file or a json object containing biome mappings.
- `-k` / `--keepOriginalNBT` - indicates that NBT should be copied from the input to output where processed by Chunker,
  this is only supported where the output format is the same as the input and for optimal results you will want to copy
  the input world to the output folder prior to conversion.
- `-u` / `--playerUUID` - the Java Edition UUID to use for a Bedrock player, in the format `<Bedrock UniqueID>=<UUID>`.
  This allows tamed entities to keep their owner and players to keep their inventory, it can be used multiple times. The
  player who created the Bedrock world is usually `-4294967295`. When converting to Java, players without a UUID are saved
  in the player data folder with a placeholder name, which can be renamed to their UUID later.
  This is currently only available from the command line.

You can export settings for your world by using the web interface on `https://chunker.app` through the Advanced
Settings -> Converter Settings tab, the CLI also supports preloading settings from the input directory.

You can also get Chunker to list available formats by providing an incorrect input,
e.g. `java -jar chunker-VERSION.jar -f ?`.

Building
--------

**Requirements**

- Git
- Java 17 or higher
- Gradle (Optional)

**Note:** Chunker is split into `app` and `cli`, the app provides an electron frontend for the application and the cli
is a pure java application which can be used for conversion / integrating conversion.

**Steps**

1. Clone this repository via `git clone https://github.com/Bowswa/ChunkerBetter.git`.
2. Build the project via `./gradlew build`.
3. Obtain the binary from `build/libs/` (either as a CLI jar, native CLI executable or with the electron frontend).

Chunker also uses its own fork of a Java LevelDB implementation, https://github.com/HiveGamesOSS/leveldb-mcpe-java/.

Testing
--------

Chunker attempts to do automated testing where possible to validate data, an example of this is block identifiers are
validated against the palette of the Bedrock and Java, this allows issues with faulty mappings to be identified in the
build process. You can skip tests in the build process by appending `-x test` to the `./gradlew build` command.

Some tests have been excluded from the default test suite marked with the "LongRunning" tag, this is because they can
take several minutes to fully complete.


Currently unsupported features
--------
The following features do not convert (or have limited conversion) when using Chunker:

- Entities are only converted from Bedrock to Java 1.13 and above (excluding paintings / item frames, which convert both
  ways). Arrows, tridents and other projectiles (excluding wither skulls), armor stand poses and mobs riding each other are
  not converted.
- Player respawn points.
- Structure data (e.g. Villages / Strongholds).

License and Legal
--------

The project is MIT licensed you can find details in the [LICENSE](LICENSE).

This project is maintained by Hive Games. This project receives funding from Mojang Studios. Mojang Studios and it's
parent company Microsoft assume no responsibility for the contents of this project.

We're hiring!
--------

Join Hive Games, the company that maintains Chunker, 'The Hive' Minecraft featured server, and more!
[Check out our hiring page.](https://jobs.playhive.com/software-engineer-java-186860/)
