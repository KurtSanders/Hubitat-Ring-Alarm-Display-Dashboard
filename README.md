# Alexa Ring Location & Dashboard Sync

A Hubitat Elevation parent app and child device driver for displaying alarm status (such as Ring Alarm via Alexa virtual switches, an existing Hubitat device, or Rule Machine) on a Hubitat Dashboard tile with automatic color coding.

## Architecture & Flow

```mermaid
flowchart TD
    V[Alexa Virtual Switches<br/>Armed Stay/Home, Armed Away, Disarmed] -->|Switch ON| B[Alexa Ring Location & Dashboard Sync<br/>Parent App]
    A[Ring Location Device<br/>locationMode] -->|Attribute Change| B
    B -->|Friendly Title Case| D[Alarm Status Display Child<br/>Child Device]
    B -->|Optional Command<br/>armed_home / armed_away / disarmed| T[External Ring Location / State Device]
    C[Rule Machine / Manual Command] -->|setVariable value| D

    D -->|Plain Text| E[variable attribute<br/>Armed Home / Armed Away / Disarmed]
    D -->|Inline HTML/CSS| F[displayStatus attribute]

    F -->|Armed Home / Armed Away| G[Red Tile rgb 255,0,0]
    F -->|Disarmed| H[Green Tile rgb 0,150,0]
    F -->|Other / Unknown| I[Amber Tile #d97706]

    G --> J[Hubitat Dashboard<br/>Attribute Tile]
    H --> J
    I --> J
```

## Features

- **Dual Attributes on Child Device (`Alarm Status Display Child`):**
  - `variable`: Friendly title-case alarm state (`Armed Home`, `Armed Away`, `Disarmed`, or title-cased custom text).
  - `displayStatus`: Self-contained HTML `<div>` with inline CSS colors and CSS classes (`alarm-armed`, `alarm-disarmed`, `alarm-unknown`) so Hubitat Dashboard **Attribute** tiles color themselves without requiring Custom CSS.
- **Automatic State Normalization:** Converts Ring Location `locationMode` states (`armed_home`, `armed_away`, `disarmed`) and Alexa's `Armed Stay` into `Armed Home`, `Armed Away`, and `Disarmed`.
- **Flexible Alexa & Ring Location Sync:**
  - **Ring Location Device:** Required source device that mirrors `locationMode` directly into the child display tile.
  - **Auto-Created or Existing Alexa Virtual Switches:** Automatically creates 3 momentary (1s auto-off) virtual switches (**Armed Stay/Home Switch**, **Armed Away Switch**, and **Disarmed Switch**), or lets you select 3 existing virtual switches.
  - **External Device Sync:** Optionally send the updated state (`armed_home` / `armed_away` / `disarmed` or friendly text) to a separate Hubitat device using any supported command.

## Default Tile Colors

| Input / `variable` Value (case-insensitive) | Displayed Text | CSS Class | Background Color | Text Color |
| --- | --- | --- | --- | --- |
| `armed_home` / `Armed Stay` / `Armed Home` | `Armed Home` | `alarm-armed` | Red (`rgb(255,0,0)`) | White (`#ffffff`) |
| `armed_away` / `Armed Away` | `Armed Away` | `alarm-armed` | Red (`rgb(255,0,0)`) | White (`#ffffff`) |
| `disarmed` / `Disarmed` | `Disarmed` | `alarm-disarmed` | Green (`rgb(0,150,0)`) | White (`#ffffff`) |
| Any other value | Title-cased text | `alarm-unknown` | Amber (`#d97706`) | White (`#ffffff`) |

## Installation via Hubitat Package Manager (HPM)

1. In Hubitat, open **Apps** → **Hubitat Package Manager** → **Install** → **From a URL**.
2. Paste the `packageManifest.json` raw URL:
   ```text
   https://raw.githubusercontent.com/KurtSanders/Hubitat-Ring-Alarm-Display-Dashboard/refs/heads/main/packageManifest.json
   ```
3. Complete the HPM installation to install both the **Alexa Ring Location & Dashboard Sync** app and **Alarm Status Display Child** driver.

## Setup

1. Open **Apps** → **Add User App** → **Alexa Ring Location & Dashboard Sync**.
2. Set your **Child Device Name** (default: `Ring Status Display`).
3. Select your **Ring Location Device** and confirm its **Ring Location Attribute** (defaults to `locationMode`).
4. Under **Alexa Virtual Switches**, keep **Automatically create the 3 Alexa Virtual Switches (1s auto-off)?** enabled to have the app create them for you, or toggle it off to select your 3 existing virtual switches (**Armed Stay/Home Switch**, **Armed Away Switch**, and **Disarmed Switch**).
5. *(Optional)* Under **Update an External Ring Alarm State Device**, select a target device, command, and value format (`armed_home / armed_away / disarmed` or friendly text).
6. Click **Done** to create the child devices.
7. On your Hubitat Dashboard, add a tile for the display child device, choose the **Attribute** template, and select **`displayStatus`**.