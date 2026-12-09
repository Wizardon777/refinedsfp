# Refined Semiconductor Fabrication Plant

A semiconductor fabrication and high-throughput autocrafting addon for **Refined Storage** (Minecraft 26.1.2 / NeoForge).

## Features

### 1. Semiconductor Fabrication Pipeline
Five FE-powered processing machines with configurable I/O sides, redstone control, upgrade slots, and full **JEI** recipe support:
* **Enrichment Chamber** — Purifies Quartz with Iron, Copper, or Glass into enriched alloys and **Quartz Enriched Glass**.
* **Water Ionizer** — Distills Water into **Deionized Water** for wafer slicing and polishing.
* **Chemical-Mechanical Polisher (CMP)** — Slices Monocrystalline Ingots into **Silicon Wafers** and dices Binned Wafers into **Processor Dies**.
* **Gate & Junction Former** — Etches copper logic gates and junctions onto Silicon Wafers to produce **Binned Wafers**.
* **Metallization & Packager** — Bonds dies into Refined Storage processors and upgrades Advanced Processors into **AI Processors**.

### 2. Advanced Autocrafter
* **Expandable Pattern Capacity (9–45 Slots)**: Starts with 9 pattern slots and expands by **+9 slots per AI Processor** (up to 4).
* **High-Speed Processing (2×–5×)**: Operates at **2× base speed** and accepts up to **3 Speed Upgrades**.
* **Per-Ingredient Input Side Routing (`X | D | U | N | S | W | E`)**: Configure target machine insertion faces per processing ingredient directly inside the Pattern Grid's amount dialog, complete with slot corner badges and pattern item tooltips.
* **Full Autocrafter Controls**: Includes **Locking Mode** (all 6 modes), **Priority**, **Autocrafter Manager Visibility**, and **Import Mode**.

### 3. AI Mainframe Multiblock (3×3×3 to 9×9×9)
* Construct a hollow cuboid shell out of **Mainframe Casing** and **Quartz Enriched Glass**, filled with **Photonic Cores**.
* **Scalable Capacity**: Each Photonic Core adds **81 autocrafting pattern slots** (from **81 slots** in a 3×3×3 up to **27,783 slots** in a 9×9×9) at **32 items/tick**.
* **In-Game JEI Guide**: Press `U` on any Mainframe component in JEI for an interactive 3D multiblock preview.

### 4. Stock Keeper & Quality of Life
* **Stock Keeper**: Automatically maintains target stock levels for up to **18 items or fluids**, with JEI drag-and-drop and live missing-ingredient diagnostics.
* **AE2-Style Math Expression Calculator**: Evaluate `+`, `-`, `*`, `/`, `( )`, `k`, `m`, and `s` (stacks) directly in Refined Storage amount dialogs and Stock Keeper fields.
* **Refined Storage Shift Tooltips**: Native `<Press SHIFT for help>` tooltips on all blocks and items.

## Dependencies
* **Required**: Refined Storage (3.2.1+)
* **Recommended**: Just Enough Items (JEI), Jade
