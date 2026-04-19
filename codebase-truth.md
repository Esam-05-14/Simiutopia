# Codebase truth

This file reflects the **actual current codebase**, not the idealized UML.

## Composition root
The runtime root is effectively:
- `GameLauncher` -> `MainMenuScreen` -> `NewGameScreen` -> `GameScreen`
- `GameScreen` wires together:
  - `GameModel`
  - `GameLoop`
  - `WorldRenderer`
  - `MinimapRenderer`
  - `InputHandler`
  - `GameHUD`
  - `GameplayActionService`

Treat `GameScreen` as the composition root.

## Actual authoritative gameplay path
For interactive game actions, the current path is:
- `GameHUD` / `InputHandler` -> `GameplayCommands` / `GameplayActionService` -> `GameModel` / `Map` / `Transport`

Prefer extending this path instead of bypassing it.

## Core systems already present
- `GameModel` owns map, time, economy, forest growth system, and vehicles.
- `MapGenerator` already performs meaningful procedural generation.
- road / bridge placement already goes through validation in `GameplayActionService`
- stop placement already exists via `GameModel.placeStopAt(...)` and `Map.tryPlaceStop(...)`
- route building currently uses a `pendingRoute` inside `GameplayActionService`
- vehicle spawning currently depends on `pendingRoute`
- movement is continuous via vehicle interpolation fields (`currentX/currentY`, `targetX/targetY`, `progress`)
- minimap exists, but renderer code is tightly coupled to LibGDX drawing

## Important reality checks
- The true road network currently lives mostly in **tile state** (`RoadTile`, `BridgeTile`), not in the older object-style `Road` abstraction.
- `GameplayActionService` is a very important seam. Prefer it for gameplay validation and orchestration.
- `VehicleShop` and `Persistence` are mostly stubs right now.
- `City` / passenger gameplay is still incomplete.
- `MinimapRenderer` is GL-heavy and should not be UI-tested directly in CI.
- Bridge type selection is not fully wired through current live build flow.

## Files most relevant to the current task
- `core/src/main/java/elte/games/view/GameHUD.java`
- `core/src/main/java/elte/games/view/InputHandler.java`
- `core/src/main/java/elte/games/model/core/commands/GameplayActionService.java`
- `core/src/main/java/elte/games/model/core/commands/GameplayCommands.java`
- `core/src/main/java/elte/games/model/core/GameModel.java`
- `core/src/main/java/elte/games/model/core/map/Map.java`
- `core/src/main/java/elte/games/model/core/Transport/Route.java`
- `core/src/main/java/elte/games/model/core/Transport/Stop.java`
- `core/build.gradle`
- `.gitlab-ci.yml`

## Stability rules for this repo
- Do not replace the whole input flow.
- Do not move existing HUD panels/buttons around unless the task explicitly requires it.
- Do not rewrite the renderer to make tests easier.
- If a logic area is hard to test because it lives inside UI/rendering code, extract a **small pure helper** instead of broad refactoring.
