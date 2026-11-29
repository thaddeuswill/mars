# Starter dome navigation

## Handoff received

The owner asked to add Jade, the map mod, and a brief room label after getting lost inside the starter dome.

## Done

- The optional navigation profile pins Jade, Xaero’s Minimap, and Xaero’s World Map for Minecraft 1.21.1 on NeoForge. The installer downloads the three jars and checks their SHA-512 hashes.
- Mars briefly names the room above the hotbar on entry. Door thresholds keep the current room until the player crosses into a new one. The room names use the saved starter-dome origin and work in existing worlds with a starter dome.
- The installation guide explains where to put the jars and suggests setting a Home Airlock waypoint.

## Verification

- Linux Gradle build passed 568 unit tests and a fresh-world boot run passed 240 checks.
- The installer downloaded all three pinned navigation jars and matched their SHA-512 hashes. All three loaded together in the Linux development client. Jade identified a Mars hull door and the Planetary Monitor. Xaero’s minimap displayed the planet and the room brief appeared on entry into Ops. [Ops screenshot](../../../tools/screenshots/out/20261129-codex-navigation/ops-room-brief.png)

## Handoff and risks

Xaero’s waypoint placement is manual. The room brief covers the starter dome. At the tested GUI scale, a burst of chat can briefly overlap the room label. Windows, macOS, and remote multiplayer are outside the Linux playtest.
