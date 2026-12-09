# Virtual Conveyor

A Create-style, virtual-item conveyor for Minecraft 1.21.1 / NeoForge.

IE-style conveyors move real dropped-item entities, which becomes laggy at scale.
This mod stores items in the belt block itself and only renders them client-side.

## Current MVP

- Horizontal conveyor block with four facings
- Items are stored as virtual stacks, no ItemEntity is spawned
- Items move along the belt and are inserted into the inventory in front
- Hopper / pipe input through the normal item-handler capability
- Items drop when the conveyor is broken
- JEI is not required

## Not implemented yet

- Slopes
- Curves
- Belt-to-belt chaining is possible, but there is no special curve model
- Funnels / extraction from the back
- Detailed Create-style belt animation

## Build

```bash
./gradlew build
```

The jar is in `build/libs/`.

The included GitHub Actions workflow builds it automatically on push.
