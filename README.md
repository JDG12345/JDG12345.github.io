# Minemen Wind Charge Cancel

A lightweight Paper plugin that recreates the repeatable Minemen-style wind charge velocity cancel mechanic for Minecraft 1.21+.

When a player throws a wind charge at their feet while they are airborne, the plugin removes their falling velocity, applies a small upward stall boost, and resets fall distance. With the default config there is no cooldown, so skilled players can chain repeated cancels in mid-air.

## Features

- Detects player-thrown wind charges that hit close to the shooter's feet.
- Cancels downward velocity and preserves a configurable amount of horizontal movement.
- Resets fall distance after a successful cancel.
- Supports repeated chaining by default for a pro movement mechanic feel.
- Fully configurable distances, boost, horizontal speed, permission, cooldown, and feedback effects.

## Build

```bash
mvn package
```

The compiled plugin jar will be created under `target/`.

## Install

1. Build the jar with Maven.
2. Copy `target/minemen-windcharge-cancel-1.0.0.jar` into your Paper server's `plugins/` folder.
3. Restart the server.
4. Tune `plugins/MinemenWindChargeCancel/config.yml` if you want a stronger/weaker stall or a cooldown.

## Permission

Players need `minemenwindcharge.use`, which defaults to everyone.
