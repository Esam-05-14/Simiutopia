# SimiUtopia

SimiUtopia is a Java 21 + LibGDX 2.5D/isometric transport-management game.

The player can generate a map, build roads and bridges, place stops, create transport routes, buy vehicles, move passengers and cargo, manage money, and save/load basic game state.

## Project Structure

- `core/` - shared game logic, simulation, rendering, UI, persistence, and tests.
- `lwjgl3/` - desktop launcher using LWJGL3.
- `assets/` - landscapes, buildings, vehicles, UI skin files, and sample saves.

## Requirements

- Java 21
- Gradle wrapper included in the repository

## Useful Commands

On Windows:

```powershell
.\gradlew.bat test
.\gradlew.bat lwjgl3:run
.\gradlew.bat lwjgl3:jar
```

On Unix-like systems:

```bash
./gradlew test
./gradlew lwjgl3:run
./gradlew lwjgl3:jar
```

## Current Gameplay Systems

- procedural isometric map generation
- roads, bridges, stops, and routes
- truck, van, and bus vehicle types
- continuous path-following vehicle movement
- cargo/passenger loading and unloading
- economy, tax, maintenance, and bankruptcy logic
- forest growth and clearing
- minimap
- JSON save/load for core state

## Testing

Logic tests live under `core/src/test/java`.

The test suite intentionally focuses on non-UI game logic. It does not test LibGDX Stage widgets, screen rendering, camera visuals, or texture appearance.

Run the full suite with:

```powershell
.\gradlew.bat test
```

## Notes

The main runtime composition root is `GameScreen`, which wires `GameModel`, `GameLoop`, `WorldRenderer`, `MinimapRenderer`, `InputHandler`, `GameHUD`, and `GameplayActionService`.

Interactive gameplay mutations should continue to flow through `GameplayActionService` where practical.
