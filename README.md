# Alexa Ring Location & Dashboard Sync

A Hubitat Elevation parent app and child device driver for displaying alarm status (such as Ring Alarm via Alexa virtual switches, an existing Hubitat device, or Rule Machine) on a Hubitat Dashboard tile with automatic color coding.

## Architecture & Flow

```mermaid
%%{init: {'flowchart': {'htmlLabels': false, 'padding': 20, 'nodeSpacing': 30, 'rankSpacing': 40}}}%%
flowchart TD
    R["Ring Alarm<br/>Base Station"] -->|"Ring Skill<br/>Real-Time"| AL["Alexa App<br/>3 Alarm Modes"]
    AL -->|"Armed Stay / Away<br/>/ Disarmed"| AR["3 User Alexa<br/>Routines"]
    AR -->|"Amazon Echo<br/>Skill"| V["3 Virtual<br/>Switches (1s)"]
    V -->|"Switch ON"| B["Parent App<br/>Alexa Ring Sync"]
    A["Ring Location<br/>locationMode"] -->|"Attribute<br/>Change"| B
    B -->|"Optional Cmd<br/>armed_home / away"| T["Target Device<br/>Ring Alarm"]
    B -->|"Title-Case<br/>Text"| D["Child Device<br/>Display Driver"]
    C["Rule Machine<br/>Manual Cmd"] -->|"setVariable"| D

    D -->|"Plain Text"| E["variable Attr<br/>Armed / Disarm"]
    D -->|"Inline HTML"| F["displayStatus<br/>Custom RGB"]

    F -->|"Armed Home<br/>or Away"| G["Armed Color<br/>rgb(255,0,0)"]
    F -->|"Disarmed"| H["Disarmed Color<br/>rgb(0,150,0)"]
    F -->|"Other /<br/>Unknown"| I["Unknown Color<br/>rgb(255,255,0)"]

    G --> J["Hubitat<br/>Dashboard Tile"]
    H --> J
    I --> J

    style R fill:#1e3a8a,color:#ffffff,stroke:#1d4ed8
    style AL fill:#1e40af,color:#ffffff,stroke:#2563eb
    style AR fill:#1d4ed8,color:#ffffff,stroke:#3b82f6
    style V fill:#0f766e,color:#ffffff,stroke:#115e59
    style A fill:#0f766e,color:#ffffff,stroke:#115e59
    style B fill:#0d9488,color:#ffffff,stroke:#0f766e
    style C fill:#475569,color:#ffffff,stroke:#64748b
    style T fill:#334155,color:#ffffff,stroke:#475569
    style D fill:#0284c7,color:#ffffff,stroke:#0369a1
    style E fill:#334155,color:#ffffff,stroke:#475569
    style F fill:#0369a1,color:#ffffff,stroke:#0284c7
    style G fill:#ff0000,color:#ffffff,stroke:#b91c1c
    style H fill:#009600,color:#ffffff,stroke:#166534
    style I fill:#ffff00,color:#000000,stroke:#ca8a04
    style J fill:#1e293b,color:#ffffff,stroke:#334155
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
| Any other value | Title-cased text | `alarm-unknown` | Yellow (`rgb(255,255,0)`) | Black (`#000000`) |

## Setup Steps Overview

```mermaid
%%{init: {'flowchart': {'htmlLabels': false, 'padding': 20, 'nodeSpacing': 25, 'rankSpacing': 35}}}%%
flowchart TD
    S1["1. Install via HPM<br/>Paste Manifest URL<br/>App & Child Driver"] --> S2["2. Add User App<br/>Pick Ring Location<br/>Use locationMode"]
    S2 --> S3["3. Child & Colors<br/>Set Device Name<br/>Pick 3 RGB Colors"]
    S3 --> S4["4. Virtual Switches<br/>Auto-Create 3<br/>1s Momentary"]
    S4 --> S5["5. Target Device<br/>Pick Alarm State<br/>setLocationMode"]
    S5 --> S6["6. Echo Skill App<br/>Share 3 Switches<br/>with Alexa"]
    S6 --> S7["7. Alexa iOS App<br/>3 Routines: Stay,<br/>Away, Disarmed"]
    S7 --> S8["8. Dashboard Tile<br/>Add displayStatus<br/>+ Optional CSS"]

    style S1 fill:#334155,color:#ffffff,stroke:#475569
    style S2 fill:#0f766e,color:#ffffff,stroke:#115e59
    style S3 fill:#0f766e,color:#ffffff,stroke:#115e59
    style S4 fill:#0d9488,color:#ffffff,stroke:#0f766e
    style S5 fill:#0d9488,color:#ffffff,stroke:#0f766e
    style S6 fill:#0284c7,color:#ffffff,stroke:#0369a1
    style S7 fill:#1d4ed8,color:#ffffff,stroke:#2563eb
    style S8 fill:#1e293b,color:#ffffff,stroke:#334155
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
#tile-164:has(.alarm-unknown) { background-color: rgb(255,255,0) !important; }
```