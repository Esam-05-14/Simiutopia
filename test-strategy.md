# Test strategy for current work

## Goal
Add **CI-friendly logic tests** only.
Do not add UI tests, screenshot tests, Stage tests, or OpenGL rendering tests.

## Testing framework
- use JUnit 5 already present in `core/build.gradle`
- keep tests under `core/src/test/java/...`
- prefer pure logic tests and tiny focused fixtures

## What to test now

### 1. Road placement logic
Primary target:
- `GameplayActionService.buildRoadPath(...)`

Minimum useful cases:
- valid land path succeeds
- empty path fails
- path containing water fails
- insufficient funds fails without mutating world state
- successful build deducts expected money

Good supporting tests if needed:
- `Map.addRoadByCoordinates(...)` updates tile type / connectivity correctly

### 2. Stop placement logic
Primary target:
- `Map.tryPlaceStop(...)`
- optionally `GameModel.placeStopAt(...)` / `GameplayActionService.placeStop(...)`

Minimum useful cases:
- placing a stop on a road adjacent to a city/facility succeeds
- placing on non-road fails
- placing duplicate stop on same tile fails
- placing on road not adjacent to a city/facility fails
- successful placement deducts stop cost if testing via action service

### 3. Multiple vehicle movement logic
Primary target:
- vehicle update / route following behavior without UI

Recommended approach:
- create a small deterministic map fixture with connected roads and stops
- create two vehicles with valid routes
- step updates with fixed delta values
- assert both vehicles progress independently and remain on valid route tiles

Useful cases:
- a vehicle with a valid route starts moving after updates
- two vehicles on separate or compatible paths both advance
- vehicle without a route stays idle
- vehicle reaching a stop continues route flow correctly after wait/load phase when applicable

Avoid brittle tests that depend on rendering coordinates.
Test logical tile positions / target positions / state transitions.

### 4. Minimap logic (not rendering)
`MinimapRenderer` is rendering-heavy and not a good direct CI target.
If minimap behavior needs tests, extract only a **small pure helper** for logic such as:
- map tile -> minimap coordinate conversion
- viewport box math
- camera indicator bounds math

Then test that pure helper.
Do **not** test OpenGL calls, `ShapeRenderer`, or real drawing.

## Test design rules
- keep fixtures small and explicit
- avoid randomness in tests
- avoid depending on generated 80x60 worlds unless absolutely necessary
- if `GameModel` constructor randomness makes tests awkward, create local map fixtures and inject/set state in the narrowest way possible
- no large architectural refactor only for tests

## CI notes
Current repo already has:
- JUnit 5 configured in `core/build.gradle`
- GitLab test job running `./gradlew test`

Before touching CI config, verify whether tests can run under the repo's actual Java target.
If CI JDK version must be changed, do it as a **small explicit infrastructure change**, not mixed into broad feature refactoring.

## Deliverables expected from Claude
For the testing task, provide:
1. exact test files added
2. what each test covers
3. any tiny helper extracted for minimap math
4. gradle command to run tests locally
5. known gaps intentionally left untested
