# Alexa Ring Location & Dashboard Sync

A Hubitat Elevation parent app and child device driver for displaying alarm status (such as Ring Alarm via Alexa virtual switches, an existing Hubitat device, or Rule Machine) on a Hubitat Dashboard tile with automatic color coding.

## Architecture & Flow

```mermaid
flowchart TD
    R["Ring Alarm<br/>Base Station"] -->|"Real-Time<br/>Ring Skill"| AL["Alexa App<br/>3 Alarm Modes"]
    AL -->|"Armed Stay / Away / Disarmed"| AR["3 User Alexa<br/>Routines"]
    AR -->|"Amazon Echo Skill"| V["3 Hubitat Virtual Switches<br/>1s Auto-Off"]
    V -->|"Switch ON"| B["Parent App<br/>Alexa Ring Location & Dashboard Sync"]
    A["Ring Location Device<br/>locationMode"] -->|"Attribute Change"| B
    B -->|"Optional Command<br/>armed_home / armed_away / disarmed"| T["Target Device<br/>Ring - Alarm State"]
    B -->|"Title-Case Text"| D["Child Device<br/>Alarm Status Display Child"]
    C["Rule Machine<br/>Manual Command"] -->|"setVariable"| D

    D -->|"Plain Text"| E["variable<br/>Armed Home / Away / Disarmed"]
    D -->|"Inline HTML/CSS"| F["displayStatus<br/>Configurable RGB"]

    F -->|"Armed Home / Away"| G["Armed Color<br/>rgb(255,0,0)"]
    F -->|"Disarmed"| H["Disarmed Color<br/>rgb(0,150,0)"]
    F -->|"Other / Unknown"| I["Unknown Color<br/>rgb(217,119,6)"]

    G --> J["Hubitat Dashboard<br/>Attribute Tile"]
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

## Setup Steps Overview

```mermaid
flowchart LR
    S1[1. Install via HPM<br/>App & Child Driver] --> S2[2. Add User App<br/>Pick Ring Location &<br/>Create 3 Virtual Switches]
    S2 --> S3[3. Amazon Echo Skill<br/>Share 3 Virtual Switches<br/>to Alexa]
    S3 --> S4[4. Alexa iOS App<br/>Create 3 Routines:<br/>Armed Stay, Away, Disarmed]
    S4 --> S5[5. Hubitat Dashboard<br/>Add Attribute Tile displayStatus<br/>+ Optional Full-Tile CSS]
```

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

## Alexa Routines Setup (3 Modes)

1. Confirm both the **Ring** and **Hubitat** skills are enabled in the Alexa app, and share the 3 virtual switches (`Ring Armed Stay/Home`, `Ring Armed Away`, `Ring Disarmed`) to Alexa via Hubitat's **Amazon Echo Skill** app.
2. In the **Alexa** app, tap **More** → **Routines** → **+** (top right).
3. Name the routine (for example, `Ring Armed Stay`).
4. Tap **When this happens** → **Smart Home** → select your **Ring** security panel (not **Alarms**) → choose **Armed Stay** (Alexa's label for `armed_home`).
5. Tap **Add action** → **Smart Home** → select **`Ring Armed Stay/Home`** → set it to **On**, then **Save**.
6. Repeat steps 2–5 for **Armed Away** (turning on `Ring Armed Away`) and **Disarmed** (turning on `Ring Disarmed`).

## Optional: Full-Tile Hubitat Dashboard Custom CSS

By default, `displayStatus` colors the inner content box while the outer tile uses your Dashboard's **Attribute** template background. To color the **entire** outer tile (including behind the tile title and `⋮` menu), open Hubitat Dashboard **Options → Advanced → CSS** and add the following, replacing `164` with your tile ID:

```css
#tile-164:has(.alarm-armed) { background-color: rgb(255,0,0) !important; }
#tile-164:has(.alarm-disarmed) { background-color: rgb(0,150,0) !important; }
#tile-164:has(.alarm-unknown) { background-color: #d97706 !important; }
```