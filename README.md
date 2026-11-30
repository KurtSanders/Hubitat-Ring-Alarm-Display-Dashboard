# Alexa Ring Location & Dashboard Sync

A Hubitat Elevation parent app and child device driver for displaying alarm status (such as Ring Alarm via Alexa virtual switches, an existing Hubitat device, or Rule Machine) on a Hubitat Dashboard tile with automatic color coding.

## Architecture & Flow

```mermaid
flowchart TD
    R["&nbsp;&nbsp;Ring Alarm&nbsp;&nbsp;<br/>&nbsp;&nbsp;Base Station&nbsp;&nbsp;"] -->|"Ring Skill<br/>Real-Time"| AL["&nbsp;&nbsp;Alexa App&nbsp;&nbsp;<br/>&nbsp;&nbsp;3 Alarm Modes&nbsp;&nbsp;"]
    AL -->|"Armed Stay / Away<br/>/ Disarmed"| AR["&nbsp;&nbsp;3 User Alexa&nbsp;&nbsp;<br/>&nbsp;&nbsp;Routines&nbsp;&nbsp;"]
    AR -->|"Amazon Echo<br/>Skill"| V["&nbsp;&nbsp;3 Virtual&nbsp;&nbsp;<br/>&nbsp;&nbsp;Switches (1s)&nbsp;&nbsp;"]
    V -->|"Switch ON"| B["&nbsp;&nbsp;Parent App&nbsp;&nbsp;<br/>&nbsp;&nbsp;Alexa Ring Sync&nbsp;&nbsp;"]
    A["&nbsp;&nbsp;Ring Location&nbsp;&nbsp;<br/>&nbsp;&nbsp;locationMode&nbsp;&nbsp;"] -->|"Attribute<br/>Change"| B
    B -->|"Optional Cmd<br/>armed_home / away"| T["&nbsp;&nbsp;Target Device&nbsp;&nbsp;<br/>&nbsp;&nbsp;Ring Alarm&nbsp;&nbsp;"]
    B -->|"Title-Case<br/>Text"| D["&nbsp;&nbsp;Child Device&nbsp;&nbsp;<br/>&nbsp;&nbsp;Display Driver&nbsp;&nbsp;"]
    C["&nbsp;&nbsp;Rule Machine&nbsp;&nbsp;<br/>&nbsp;&nbsp;Manual Cmd&nbsp;&nbsp;"] -->|"setVariable"| D

    D -->|"Plain Text"| E["&nbsp;&nbsp;variable Attr&nbsp;&nbsp;<br/>&nbsp;&nbsp;Armed / Disarm&nbsp;&nbsp;"]
    D -->|"Inline HTML"| F["&nbsp;&nbsp;displayStatus&nbsp;&nbsp;<br/>&nbsp;&nbsp;Custom RGB&nbsp;&nbsp;"]

    F -->|"Armed Home<br/>or Away"| G["&nbsp;&nbsp;Armed Color&nbsp;&nbsp;<br/>&nbsp;&nbsp;rgb(255,0,0)&nbsp;&nbsp;"]
    F -->|"Disarmed"| H["&nbsp;&nbsp;Disarmed Color&nbsp;&nbsp;<br/>&nbsp;&nbsp;rgb(0,150,0)&nbsp;&nbsp;"]
    F -->|"Other /<br/>Unknown"| I["&nbsp;&nbsp;Unknown Color&nbsp;&nbsp;<br/>&nbsp;&nbsp;rgb(255,255,0)&nbsp;&nbsp;"]

    G --> J["&nbsp;&nbsp;Hubitat&nbsp;&nbsp;<br/>&nbsp;&nbsp;Dashboard Tile&nbsp;&nbsp;"]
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
flowchart TD
    S1["&nbsp;&nbsp;1. Install HPM&nbsp;&nbsp;<br/>&nbsp;&nbsp;Search Package&nbsp;&nbsp;<br/>&nbsp;&nbsp;App & Driver&nbsp;&nbsp;"] --> S2["&nbsp;&nbsp;2. Add User App&nbsp;&nbsp;<br/>&nbsp;&nbsp;Ring Location&nbsp;&nbsp;<br/>&nbsp;&nbsp;locationMode&nbsp;&nbsp;"]
    S2 --> S3["&nbsp;&nbsp;3. Child & RGB&nbsp;&nbsp;<br/>&nbsp;&nbsp;Device Name&nbsp;&nbsp;<br/>&nbsp;&nbsp;3 Tile Colors&nbsp;&nbsp;"]
    S3 --> S4["&nbsp;&nbsp;4. Switches&nbsp;&nbsp;<br/>&nbsp;&nbsp;Auto-Create 3&nbsp;&nbsp;<br/>&nbsp;&nbsp;1s Momentary&nbsp;&nbsp;"]
    S4 --> S5["&nbsp;&nbsp;5. Target Dev&nbsp;&nbsp;<br/>&nbsp;&nbsp;Alarm State&nbsp;&nbsp;<br/>&nbsp;&nbsp;Set Mode Cmd&nbsp;&nbsp;"]
    S5 --> S6["&nbsp;&nbsp;6. Echo Skill&nbsp;&nbsp;<br/>&nbsp;&nbsp;Share 3 Sw&nbsp;&nbsp;<br/>&nbsp;&nbsp;with Alexa&nbsp;&nbsp;"]
    S6 --> S7["&nbsp;&nbsp;7. Alexa iOS&nbsp;&nbsp;<br/>&nbsp;&nbsp;3 Routines:&nbsp;&nbsp;<br/>&nbsp;&nbsp;Stay/Away/Off&nbsp;&nbsp;"]
    S7 --> S8["&nbsp;&nbsp;8. Dashboard&nbsp;&nbsp;<br/>&nbsp;&nbsp;displayStatus&nbsp;&nbsp;<br/>&nbsp;&nbsp;+ Custom CSS&nbsp;&nbsp;"]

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

1. In Hubitat, open **Apps** → **Hubitat Package Manager** → **Install** → **Search by Keywords**.
2. Search for **`Alexa Ring Location & Dashboard Sync`**.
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

By default, `displayStatus` colors the inner content box while the outer tile uses your Dashboard's **Attribute** template (or custom tile) background. If you have a custom tile background color set—or want the **entire** outer tile (including behind the tile title and `⋮` menu) to match the alarm color—open Hubitat Dashboard **Options → Advanced → CSS** and add the following (replacing `164` with your tile's ID from the top of its `⋮` settings dialog, or using `.tile` instead of `#tile-164` to match any tile showing this device):

```css
#tile-164:has(.alarm-armed) { background-color: rgb(255,0,0) !important; }
#tile-164:has(.alarm-disarmed) { background-color: rgb(0,150,0) !important; }
#tile-164:has(.alarm-unknown) { background-color: rgb(255,255,0) !important; color: #000000 !important; }
```

> **Note:** If you customize the RGB colors in the app's **Child Device Configuration**, update the `background-color` values in your Dashboard CSS to match.

## Optional: Control `locationMode` from Hubitat Dashboard

The `displayStatus` **Attribute** tile is read-only, so tapping it will not send a command. However, you can add the 3 child virtual switches (`Ring Armed Stay/Home`, `Ring Armed Away`, and `Ring Disarmed`) directly to your Hubitat Dashboard as **Switch** tiles:

- Tapping any of the 3 switch tiles turns it `on` (it resets to `off` after 1 second), which updates both your **Ring Status Display** tile and your **Target Device** (`Ring - Alarm State`) via `setLocationMode(...)`.
- **Caveat:** Tapping these switches on the Dashboard will only arm or disarm your *physical* Ring Alarm Base Station if your **Target Device** is connected two-way to Ring (such as through the Unofficial Ring Integration). If it is only a local Hubitat status device, tapping the switches updates Hubitat's `locationMode` and display tile without changing the Ring Base Station itself.