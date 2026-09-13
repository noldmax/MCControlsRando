# Controls Rando

A Fabric mod for Minecraft 26.2 that randomizes your control keybinds every 60 seconds.

## Usage

- `/controlsrando start` — captures your current control bindings and starts shuffling them every 60 seconds.
- `/controlsrando stop` — stops the chaos and restores your original bindings.

Each shuffle assigns every control a random key from a standard 60% keyboard, excluding Ctrl, Win/Super, Alt, Fn, Caps Lock, and Escape. No key is ever assigned to two different actions at once. Fullscreen is left untouched so you don't get bounced out of the game mid-shuffle.

## Building

This project uses [Fabric Loom](https://fabricmc.net/develop/). Requires JDK 25+.

```
./gradlew build
```

The built jar will be in `build/libs/`. Drop it into your `mods/` folder alongside [Fabric API](https://modrinth.com/mod/fabric-api) and [Fabric Loader](https://fabricmc.net/use/) 0.19.3+ for Minecraft 26.2.

## Setup

Import the project into your IDE of choice; see the [Fabric documentation](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) for IDE-specific setup instructions.
