# Alarm Status Display Manager

A Hubitat Elevation parent app and child device driver for displaying alarm status (such as Ring Alarm via Alexa/Rule Machine or Hubitat Safety Monitor) on a Hubitat Dashboard tile with automatic color coding.

## Architecture & Flow

```mermaid
flowchart TD
    A[Ring Alarm / HSM / Source Device] -->|Attribute Change| B[Alarm Status Display Manager<br/>Parent App]
    C[Rule Machine / Manual Command] -->|setVariable value| D[Alarm Status Display Child<br/>Child Device]
    B -->|sourceEventHandler| D

    D -->|Plain Text| E[variable attribute<br/>e.g. Armed Home, Disarmed]
    D -->|Inline HTML/CSS| F[displayStatus attribute]

    F -->|Armed Home / Armed Away| G[Red Tile #c62828]
    F -->|Disarmed| H[Green Tile #2e7d32]
    F -->|Other / Unknown| I[Amber Tile #d97706]

    G --> J[Hubitat Dashboard<br/>Attribute Tile]
    H --> J
    I --> J
```

## Features

- **Dual Attributes on Child Device (`Alarm Status Display Child`):**
  - `variable`: Plain-text alarm state (`Disarmed`, `Armed Home`, `Armed Away`, or any custom string).
  - `displayStatus`: Self-contained HTML `<div>` with inline CSS colors and CSS class (`alarm-armed`, `alarm-disarmed`, `alarm-unknown`) so Hubitat Dashboard **Attribute** tiles color themselves without requiring Custom CSS.
- **Two Ways to Update:**
  - **Automatic Mirroring:** Select an existing Hubitat **Source Device** and **Source Attribute** in the parent app to mirror changes automatically.
  - **Rule Machine / Direct Command:** Call `setVariable("Armed Home")` (or any status string) directly on the child device.

## Default Tile Colors

| `variable` Value (case-insensitive) | CSS Class | Background Color | Text Color |
| --- | --- | --- | --- |
| `Armed Home` / `Armed Away` | `alarm-armed` | Red (`#c62828`) | White (`#ffffff`) |
| `Disarmed` | `alarm-disarmed` | Green (`#2e7d32`) | White (`#ffffff`) |
| Any other value | `alarm-unknown` | Amber (`#d97706`) | White (`#ffffff`) |

## Installation via Hubitat Package Manager (HPM)

1. In Hubitat, open **Apps** → **Hubitat Package Manager** → **Install** → **From a URL**.
2. Paste the `packageManifest.json` raw URL:
   ```text
   [https://raw.githubusercontent.com/kurtsanders/Hubitat-Alarm-Status-Display-Manager/main/packageManifest.json](https://raw.githubusercontent.com/kurtsanders/Hubitat-Alarm-Status-Display-Manager/main/packageManifest.json)
   ```
3. Complete the HPM installation to install both the **Alarm Status Display Manager** app and **Alarm Status Display Child** driver.

## Setup

1. Open **Apps** → **Add User App** → **Alarm Status Display Manager**.
2. Set your **Child Device Name** (default: `Ring Status Display`).
3. *(Optional)* Select a **Source Device** and **Source Attribute** if you want the child device to mirror an existing device automatically; otherwise, leave it blank and update it via Rule Machine's `setVariable()` command.
4. Click **Done** to create the child device.
5. On your Hubitat Dashboard, add a tile for the child device, choose the **Attribute** template, and select **`displayStatus`**.