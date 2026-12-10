# Refined Semiconductor Fabrication Plant

A semiconductor fabrication, high-capacity storage, quantum networking, and high-throughput autocrafting addon for **Refined Storage** (Minecraft 26.1.2 / NeoForge).

## Features

### 1. Semiconductor Fabrication Pipeline
Five FE-powered processing machines with configurable I/O sides, redstone control, upgrade slots, and full **JEI** recipe support:
* **Enrichment Chamber** — Purifies Quartz with Iron, Copper, or **Silica Sand** into enriched alloys and **Quartz Enriched Glass**.
* **Water Ionizer** — Distills Water into **Deionized Water** for wafer slicing and polishing.
* **Chemical-Mechanical Polisher (CMP)** — Slices Monocrystalline Ingots into **Silicon Wafers** and dices Binned Wafers into **Processor Dies**.
* **Gate & Junction Former** — Etches copper logic gates and junctions onto Silicon Wafers to produce **Binned Wafers**.
* **Metallization & Packager** — Bonds dies into Refined Storage processors and upgrades Advanced Processors into **AI Processors**.

### 2. High-Tier Item & Fluid Storage
* **High-Tier Item Storage**: Craft **128k**, **256k**, **512k**, and **1M Storage Parts**, **Storage Disks**, and **Storage Blocks** for massive digital item capacity.
* **High-Tier Fluid Storage**: Craft **8192B**, **16384B**, **32768B**, and **65536B Fluid Storage Parts**, **Fluid Storage Disks**, and **Fluid Storage Blocks** for late-game fluid logistics.

### 3. High-Speed Importer & High-Speed Exporter
* **45-Slot Filter Matrix**: Configure up to **45 item or fluid filters** per bus with full **JEI** ghost-ingredient drag-and-drop support.
* **AI Processor Scaling**: Install **AI Processors** alongside standard Refined Storage upgrades for ultra-fast stack transfers per operation.
* **Full Network Controls**: Includes **Fuzzy Mode**, **Redstone Mode**, and **Scheduling Mode** (Exporter).

### 4. Advanced Autocrafter
* **Expandable Pattern Capacity (9–45 Slots)**: Starts with 9 pattern slots and expands by **+9 slots per AI Processor** (up to 4).
* **High-Speed Processing (2×–5×)**: Operates at **2× base speed** and accepts up to **3 Speed Upgrades**.
* **Per-Ingredient Input Side Routing (`X | D | U | N | S | W | E`)**: Configure target machine insertion faces per processing ingredient directly inside the Pattern Grid's amount dialog, complete with slot corner badges and pattern item tooltips.
* **Full Autocrafter Controls**: Includes **Locking Mode** (all 6 modes), **Priority**, **Autocrafter Manager Visibility**, and **Import Mode**.

### 5. AI Mainframe Multiblock (3×3×3 to 9×9×9)
* Construct a hollow cuboid shell out of **Mainframe Casing** and **Quartz Enriched Glass**, filled with **Photonic Cores** and **Neural Co-Processors**.
* **Scalable Pattern Capacity**: Each Photonic Core adds **81 autocrafting pattern slots** (from **81 slots** in a 3×3×3 up to **27,783 slots** in a 9×9×9) at **32 items/tick**.
* **Parallel Co-Processing**: Add **Neural Co-Processors** inside the core chamber to scale parallel autocrafting execution threads across active jobs.
* **Direct Pattern Grid Export (`M`)**: Click the **`M`** button directly inside any Pattern Grid to encode and upload patterns straight into an active AI Mainframe, immediately updating open Grids with the new craftable item.
* **In-Game JEI Guide**: Press `U` on any Mainframe component in JEI for an interactive 3D multiblock preview.

### 6. Quantum Wireless Networking
* **Quantum Network Bridge**: Links Refined Storage networks wirelessly across infinite distances and dimensions using shared frequencies.
* **Quantum Entanglement Card**: Bind and insert entanglement cards to link bridges across your base or between dimensions (energy draw scales dynamically with linked peers and cross-dimensional links).
* **Quantum Range Upgrade**: Extends wireless transmitter range for long-distance wireless grid access.

### 7. Network Power Monitor & Stock Keeper
* **Network Power Monitor**: Real-time network power diagnostics block displaying online status, active node count, live energy storage bar, total `FE/t` drain, and a scrollable per-consumer power breakdown.
* **Stock Keeper**: Automatically maintains target stock levels for up to **18 items or fluids**, with JEI drag-and-drop and live missing-ingredient diagnostics.

### 8. Quality of Life & Compatibility
* **AE2-Style Math Expression Calculator**: Evaluate `+`, `-`, `*`, `/`, `( )`, `k`, `m`, and `s` (stacks) directly in Refined Storage amount dialogs and Stock Keeper fields.
* **Refined Storage Shift Tooltips**: Native `<Press SHIFT for help>` tooltips on all blocks and items.
* **Jade Integration**: Detailed in-world HUD tooltips for multiblock progress, machine status, quantum bridge links, and energy usage.

## Dependencies
* **Required**: Refined Storage (3.2.1+)
* **Recommended**: Just Enough Items (JEI), Jade

## Downloads
* **CurseForge**: [Refined Semiconductor Fabrication Plant on CurseForge](https://www.curseforge.com/minecraft/mc-mods/refined-semiconductor-fabrication-plant)
* **GitHub Releases**: [Latest Releases & JARs](https://github.com/Wizardon777/refinedsfp/releases)
