# SunLight-home-fix

A small Paper plugin that fixes a bug in [SunLight](https://github.com/nulli0n/SunLight-spigot): after a home is
moved to another world, teleporting to it sends the player to the new coordinates in the **old** world.

It works from the outside, through SunLight's public API. SunLight itself is not modified.

## The bug

SunLight keeps both the name of a home's world and a cached reference to that world. Setting an existing home again
in a different world updates the name and the coordinates, but not the cached reference, which is what teleports use.
The database is correct, so the problem disappears after a restart or a SunLight reload.

This plugin listens for SunLight's home teleport event and refreshes the cached world before the destination is read.
If the home's world is not loaded, the teleport is cancelled and the player gets a message.

## Requirements

- Paper or Purpur 26.3
- Java 25
- SunLight 3.17.x with its Homes module enabled

## Installation

Put the jar in `plugins/` and restart the server.

## Command

| Command | Permission | Default |
| --- | --- | --- |
| `/sunlight-home-fix reload` | `sunlighthomefix.reload` | op |

## Configuration

| Key | Description |
| --- | --- |
| `debug` | Logs every detected world mismatch: player, home, cached world and stored world. |
| `messages.world-not-loaded` | Sent when the home's world is not loaded. Placeholders: `<home>`, `<world>`. |
| `messages.reloaded` | Sent after a configuration reload. |

Messages use [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/). An empty message is not sent.

Mismatches are logged at INFO level with a `[DEBUG]` prefix, so no logging configuration changes are needed.

## Known limitations

- Respawning at a favorite home is not covered, because SunLight fires no home event for it.
- The homes menu can show the old world until the first teleport to the moved home.

Both correct themselves once the player teleports to the home, or when SunLight is reloaded.

## Building

Requires JDK 25 and Maven:

```
mvn package
```

The jar is written to `target/`.

## Author

Ozelot - [ozelot.fyi](https://ozelot.fyi) - contact@ozelot.fyi

## License

[MIT](LICENSE)
