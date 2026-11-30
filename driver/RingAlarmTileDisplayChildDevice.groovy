/**
 *  Alarm Status Display Child
 *
 *  Copyright 2026 Kurt Sanders / SanderSoft
 *
 *  Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 *  in compliance with the License. You may obtain a copy of the License at:
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software distributed under the License is distributed
 *  on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License
 *  for the specific language governing permissions and limitations under the License.
 */

metadata {
    definition(
        name: "Alarm Status Display Child",
        namespace: "kurtsanders",
        author: "Kurt Sanders"
    ) {
        capability "Actuator"
        capability "Sensor"

        attribute "variable", "string"
        attribute "displayStatus", "string"

        command "setVariable", [[name: "Value*", type: "STRING", description: "Alarm state (e.g., Armed Home, Armed Away, Disarmed)"]]
        command "setColors", [
            [name: "Armed Color", type: "STRING", description: "CSS/RGB color for Armed Home / Away (default: rgb(255,0,0))"],
            [name: "Disarmed Color", type: "STRING", description: "CSS/RGB color for Disarmed (default: rgb(0,150,0))"],
            [name: "Unknown Color", type: "STRING", description: "CSS/RGB color for Other/Unknown (default: rgb(255,255,0))"]
        ]
    }

    preferences {
        input name: "armedColor", type: "string", title: "Armed Home / Away Color (RGB or Hex)", defaultValue: "rgb(255,0,0)"
        input name: "disarmedColor", type: "string", title: "Disarmed Color (RGB or Hex)", defaultValue: "rgb(0,150,0)"
        input name: "unknownColor", type: "string", title: "Other / Unknown Color (RGB or Hex)", defaultValue: "rgb(255,255,0)"
        input name: "logEnable", type: "bool", title: "Enable debug logging (auto-off after 30 minutes)", defaultValue: true
    }
}

def installed() {
    logDebug("Installed")
    initialize()
}

def updated() {
    logDebug("Updated")
    initialize()
    String currentVar = device.currentValue("variable")
    if (currentVar) {
        setVariable(currentVar)
    }
}

def initialize() {
    if (logEnable) {
        runIn(1800, logsOff)
    }
    if (device.currentValue("variable") == null) {
        setVariable("Disarmed")
    }
}

def setColors(String armed, String disarmed, String unknown) {
    if (armed?.trim()) {
        device.updateSetting("armedColor", [value: armed.trim(), type: "string"])
    }
    if (disarmed?.trim()) {
        device.updateSetting("disarmedColor", [value: disarmed.trim(), type: "string"])
    }
    if (unknown?.trim()) {
        device.updateSetting("unknownColor", [value: unknown.trim(), type: "string"])
    }
    String currentVar = device.currentValue("variable")
    if (currentVar) {
        setVariable(currentVar)
    }
}

def setVariable(String value) {
    String cleanVal = value?.trim() ?: ""
    logDebug("setVariable('${cleanVal}')")

    String displayText
    String cssClass
    String bgColor
    String textColor = "#ffffff"

    String activeArmedColor = armedColor?.trim() ?: "rgb(255,0,0)"
    String activeDisarmedColor = disarmedColor?.trim() ?: "rgb(0,150,0)"
    String activeUnknownColor = unknownColor?.trim() ?: "rgb(255,255,0)"

    switch (cleanVal.toLowerCase()) {
        case "armed_home":
        case "alarm_home":
        case "armed home":
        case "armed stay":
            displayText = "Armed Home"
            cssClass = "alarm-armed"
            bgColor = activeArmedColor
            break
        case "armed_away":
        case "alarm_away":
        case "armed away":
            displayText = "Armed Away"
            cssClass = "alarm-armed"
            bgColor = activeArmedColor
            break
        case "disarmed":
            displayText = "Disarmed"
            cssClass = "alarm-disarmed"
            bgColor = activeDisarmedColor
            break
        default:
            displayText = cleanVal ? cleanVal.replace('_', ' ').split(/\s+/).collect { it.toLowerCase().capitalize() }.join(' ') : ""
            cssClass = "alarm-unknown"
            bgColor = activeUnknownColor
            if (bgColor.toLowerCase().replaceAll(/\s+/, "") in ["rgb(255,255,0)", "#ffff00", "yellow"]) {
                textColor = "#000000"
            }
            break
    }

    sendEvent(name: "variable", value: displayText, descriptionText: "${device.displayName} variable is ${displayText}")

    String htmlVal = "<div class=\"${cssClass}\" style=\"background-color:${bgColor};color:${textColor};width:100%;height:100%;display:flex;align-items:center;justify-content:center;border-radius:8px;padding:8px;box-sizing:border-box;font-weight:600;text-align:center;\">${displayText}</div>"

    sendEvent(name: "displayStatus", value: htmlVal, descriptionText: "${device.displayName} displayStatus updated")
}

def logsOff() {
    log.warn "${device.displayName}: Debug logging disabled automatically after 30 minutes."
    device.updateSetting("logEnable", [value: "false", type: "bool"])
}

private void logDebug(String msg) {
    if (logEnable) {
        log.debug "${device.displayName}: ${msg}"
    }
}