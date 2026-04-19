# Current focus: route selection popup + logic tests

## Immediate product goal
When the player clicks **Assign Route**, show a popup/dialog that lists the **currently available stops**.
The player should be able to select **multiple stops** for the upcoming vehicle.
This is for building the route that will later be used when the player buys/spawns a vehicle.

## What the user wants
1. clicking **Assign Route** should open a popup/dialog
2. the popup should show the current stops from the game state
3. the player should be able to select multiple stops
4. confirming the popup should create / replace the pending route for the next vehicle
5. no UI tests are needed
6. add **logic tests** for already implemented systems:
   - multiple vehicle movement logic
   - road placement logic
   - minimap-related logic only (not rendering)
   - stop placement logic

## Important interpretation
The requested route flow is now **popup-driven**, not purely map-click-driven.
Do not keep the old route-creation interaction as the primary UX unless explicitly asked.
A compatible fallback is acceptable, but the button click must open the selection popup.

## Existing current behavior to respect
- `Assign Route` currently toggles `InputHandler` into `ASSIGN_ROUTE` mode.
- `GameplayActionService` currently owns `pendingRoute` and route stop accumulation.
- stop placement already uses map state and nearby-zone validation.
- vehicle spawning currently fails if `pendingRoute` has fewer than 2 stops.

## Recommended thin-slice implementation
### Route popup slice
Aim for the smallest safe vertical slice:
1. add a dialog in `GameHUD` for route selection
2. read the current stop list from the model / service boundary
3. allow multi-selection of stops
4. on confirm:
   - create a fresh route
   - add selected stops in chosen order
   - set/update pending route in the gameplay layer
5. keep the change isolated; do not redesign the rest of the HUD

### Good design direction
Prefer a small explicit API in the gameplay layer such as:
- `beginPendingRoute(name)`
- `replacePendingRoute(name, orderedStops)`
- `getAvailableStops()`
- `getPendingRoute()`

Avoid making `GameHUD` directly construct domain objects if a narrow service method can do it cleanly.

## Acceptance criteria for the route feature
- clicking **Assign Route** opens a popup/dialog
- dialog lists all currently available stops
- selecting fewer than 2 stops fails safely with a clear message
- confirming 2+ stops builds a pending route in the requested order
- spawning / buying a vehicle after that uses the selected route
- no unrelated HUD layout is broken
- existing stop placement still works

## Edge cases to handle
- no stops exist yet -> dialog explains there are no available stops
- only 1 stop exists -> cannot create a valid route
- duplicate selection should be prevented or intentionally handled
- reopening the dialog should not silently append to an old route
- canceling the dialog should not mutate the pending route
- vehicle spawn should continue to fail safely when no valid pending route exists

## Explicit non-goals for this task
- do not redesign the whole routing system
- do not add persistence for routes unless asked
- do not add UI snapshot / rendering tests
- do not rewrite minimap rendering
