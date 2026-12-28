# Account Switcher — Standalone Fabric

A standalone client-side Fabric mod for Minecraft **1.21.11** and **Java 21**. It does not depend on Meteor Client.

## Features

- Adds an **Account Switcher** button to the title screen and multiplayer screen.
- Create, select, and delete local/offline username profiles.
- Saves profile names in `.minecraft/config/account-switcher.properties`.
- Switches the in-memory Minecraft client session to a local offline profile without restarting.
- Can restore the session initially supplied by the launcher while the game remains open.
- Stores profile names only. It does not store Microsoft passwords, access tokens, or other credentials.

## Important authentication limits

A local profile is not a Microsoft or Minecraft account and does not authenticate with Mojang/Microsoft services. It can only be used in environments that explicitly allow offline-mode connections. Online-mode servers verify authenticated accounts independently and will reject these local profiles.

To use a paid/official account, launch Minecraft through the official launcher and use **Restore launcher session** to return to the session provided at startup. This mod does not implement Microsoft login, token handling, session impersonation, or authentication bypasses.

Switch profiles from the title or multiplayer screen, before connecting to a server. The mod refuses to switch while a multiplayer connection is active.

## Requirements

- Minecraft 1.21.11
- Java 21
- Fabric Loader 0.18.2 or newer
- Fabric API for Minecraft 1.21.11

## Build

From the project root with Java 21 installed:

```sh
gradle build
```

The remapped mod JAR is written to `build/libs/account-switcher-2.0.0.jar`.

## Install

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API.
3. Put the built JAR in the Minecraft `mods` directory.
4. Start Minecraft with the Fabric profile.

## Development notes

The mod uses Yarn `1.21.11+build.1`, a Fabric client entrypoint, and a narrow Mixin accessor for MinecraftClient's final session field. The accessor is used only to select a local offline session or restore the original launcher-provided session.
