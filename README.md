# Ring Alarm Display Dashboard

A Hubitat Elevation parent app and child device driver for displaying alarm status (such as Ring Alarm via Alexa virtual switches, an existing Hubitat device, or Rule Machine) on a Hubitat Dashboard tile with automatic color coding.

## Architecture & Flow

```mermaid
flowchart TD
    V[Alexa Virtual Switches<br/>Armed Home / Armed Away / Disarmed] -->|Switch ON| B[Ring Alarm Display Dashboard<br/>Parent App]
    A[Existing Device Attribute] -->|Attribute Change| B
    B -->|Friendly Title Case| D[Alarm Status Display Child<br/>Child Device]
    B -->|Optional Command<br/>alarm_home / alarm_away / disarmed| T[External Ring Alarm State Device]
    C[Rule Machine / Manual Command] -->|setVariable value| D

    D -->|Plain Text| E[variable attribute<br/>Armed Home / Armed Away / Disarmed]
    D -->|Inline HTML/CSS| F[displayStatus attribute]

    F -->|Armed Home / Armed Away| G[Red Tile rgb(255,0,0)]
    F -->|Disarmed| H[Green Tile rgb(0,150,0)]
    F -->|Other / Unknown| I[Amber Tile #d97706]

    G --> J[Hubitat Dashboard<br/>Attribute Tile]
    H --> J
    I --> J
```

## Features

- **Dual Attributes on Child Device (`Alarm Status Display Child`):**
  - `variable`: Friendly title-case alarm state (`Armed Home`, `Armed Away`, `Disarmed`, or title-cased custom text).
  - `displayStatus`: Self-contained HTML `<div>` with inline CSS colors and CSS classes (`alarm-armed`, `alarm-disarmed`, `alarm-unknown`) so Hubitat Dashboard **Attribute** tiles color themselves without requiring Custom CSS.
- **Automatic State Normalization:** Converts raw states such as `alarm_home`, `alarm_away`, and `disarmed` into `Armed Home`, `Armed Away`, and `Disarmed`.
- **Three Ways to Update:**
  - **Alexa Virtual Switches:** Monitor **Armed Home**, **Armed Away**, and optional **Disarmed** virtual switches. Keep **1s auto-off** enabled when using all 3 switches (the app only listens for `on` events), or disable auto-off and leave **Disarmed Switch** blank for 2-switch mode.
  - **External Device Sync:** Optionally send the updated state (`alarm_home` / `alarm_away` / `disarmed` or friendly text) to a separate Hubitat device (such as a Ring Alarm State device) using any supported command.
  - **Existing Device Attribute or Rule Machine:** Mirror a single **Source Device** attribute automatically, or call `setVariable()` directly on the child device.

## Default Tile Colors

| Input / `variable` Value (case-insensitive) | Displayed Text | CSS Class | Background Color | Text Color |
| --- | --- | --- | --- | --- |
| `alarm_home` / `Armed Home` | `Armed Home` | `alarm-armed` | Red (`rgb(255,0,0)`) | White (`#ffffff`) |
| `alarm_away` / `Armed Away` | `Armed Away` | `alarm-armed` | Red (`rgb(255,0,0)`) | White (`#ffffff`) |
| `disarmed` / `Disarmed` | `Disarmed` | `alarm-disarmed` | Green (`rgb(0,150,0)`) | White (`#ffffff`) |
| Any other value | Title-cased text | `alarm-unknown` | Amber (`#d97706`) | White (`#ffffff`) |

## Installation via Hubitat Package Manager (HPM)

1. In Hubitat, open **Apps** → **Hubitat Package Manager** → **Install** → **From a URL**.
2. Paste the `packageManifest.json` raw URL:
   ```text
   https://raw.githubusercontent.com/KurtSanders/Hubitat-Ring-Alarm-Display-Dashboard/refs/heads/main/packageManifest.json
   ```
3. Complete the HPM installation to install both the **Ring Alarm Display Dashboard** app and **Alarm Status Display Child** driver.

## Setup

1. Open **Apps** → **Add User App** → **Ring Alarm Display Dashboard**.
2. Set your **Child Device Name** (default: `Ring Status Display`).
3. *(Optional)* Under **Sync From Alexa Virtual Switches**, select your **Armed Home**, **Armed Away**, and **Disarmed** virtual switches (keep 1s auto-off enabled when using all 3 switches).
4. *(Optional)* Under **Update an External Ring Alarm State Device**, select your **Target Device**, the command to update it, and the value format (`alarm_home / alarm_away / disarmed` or friendly text).
5. *(Optional)* If you aren't using Alexa switches, select a **Source Device** and **Source Attribute** to mirror, or leave both blank and update via Rule Machine's `setVariable()` command.
6. Click **Done** to create the child device.
7. On your Hubitat Dashboard, add a tile for the child device, choose the **Attribute** template, and select **`displayStatus`**.