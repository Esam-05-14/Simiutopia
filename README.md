


# 🏙️ Simiutopia

**Simiutopia** is a complex, isometric city-building and logistics simulation game developed in Java using the LibGDX framework. Players act as the ultimate dispatcher and city planner, tasked with building infrastructure, managing a dynamic economy, and establishing efficient public transit and freight routes.

🔗 **Project Repository:** [Simiutopia - Group 01](https://szofttech.inf.elte.hu/software-technology-2026/group-01/simiutopia)

---

## ✨ Key Features

### 🛣️ Dynamic Infrastructure
* **Grid-Based Building:** Construct intricate road networks using an intuitive AAA-style click-and-drag tool with live shadow previews.
* **Bridge Engineering:** Span bodies of water with Wooden, Concrete, or Metal bridges, each with unique costs and spanning limits.
* **Smart Auto-Tiling:** Roads dynamically update their textures (curves, T-junctions, 4-way intersections) based on neighboring connections.

### 🚚 Advanced Transport & Logistics
* **Vehicle Dealership:** Purchase varying classes of vehicles including Trucks, Vans, and Buses, each tailored for specific cargo types (Wood, Steel, Passengers, etc.).
* **Custom Routing:** Create custom routes by placing Stops across the map. Assign vehicles to these routes and watch them autonomously navigate using a custom **A* Pathfinder**.
* **City & Facility Interactions:** Buses dynamically load/unload passengers to grow city populations, while trucks shuttle raw materials between production facilities.

### 💰 Deep Economy Management
* **Financial Dashboard:** Adjust tax rates, track profits, and view a detailed transaction ledger.
* **Upkeep & Maintenance:** Balance your budget against daily maintenance costs calculated per road, bridge, and active vehicle.
* **Bankruptcy Mechanics:** Spend wisely—falling too far into debt will trigger a Game Over!

### 💾 Robust Persistence (Save/Load System)
* Seamlessly save your progress and load it later. 
* The system utilizes custom Data Transfer Objects (DTOs) and JSON serialization to perfectly reconstruct the map seed, vehicle locations, active routes, and transaction history without duplicating memory.

### 🎮 AAA User Experience (UX)
* **Smart UI:** Features a sleek, non-vibrating HUD, a functional minimap, and context-aware dialog boxes.
* **Tool Cancellation:** The `Escape` key intelligently cancels active building tools before opening the pause menu.
* **Time Controls:** Pause, play, or speed up the simulation (1x, 2x, 4x) to watch your logistics network in action.

---

## 🛠️ Tech Stack & Architecture

* **Language:** Java 21+
* **Framework:** [LibGDX](https://libgdx.com/) (Scene2D for UI)
* **Build Tool:** Gradle
* **Testing:** JUnit 5 & JaCoCo (Code Coverage)
* **Architecture Highlights:**
  * Strict separation of Model, View, and Controller (Commands).
  * Custom Isometric Math matrix projection for flawless grid-to-screen coordinate mapping.
  * Encapsulated, read-only collections to protect game state integrity.

---

## 🚀 Getting Started

### Prerequisites
* Java Development Kit (JDK) 21 or higher installed.
* An IDE that supports Gradle (IntelliJ IDEA recommended).

### Running the Game Locally
1. Clone the repository:
   ```bash
   git clone [https://szofttech.inf.elte.hu/software-technology-2026/group-01/simiutopia.git](https://szofttech.inf.elte.hu/software-technology-2026/group-01/simiutopia.git)



2. Navigate to the project directory:
```bash
cd simiutopia

```


3. Run the desktop application using Gradle:
```bash
./gradlew lwjgl3:run

```



### Running Tests & Coverage

To run the test suite and generate a JaCoCo coverage report:

```bash
./gradlew test

```

*You can view the coverage report at `core/build/reports/jacoco/test/html/index.html`.*

---

## ⌨️ Controls

* **Left Click:** Interact with UI, place roads/stops, drag to pan camera.
* **Right Click / Middle Click:** Cancel current tool, demolish roads/forests, or pan camera.
* **Scroll Wheel:** Zoom in and out.
* **Escape:** Cancel active tool / Open Pause Menu.

---

## 🎓 About

This project was developed for the **Software Technology** course at **Eötvös Loránd University (ELTE)**, Spring 2026.

**Team:** Group 01


