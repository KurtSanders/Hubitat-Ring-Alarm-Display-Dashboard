/**
 *  Alexa Ring Location & Dashboard Sync (Parent App)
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

definition(
    name: "Alexa Ring Location & Dashboard Sync",
    namespace: "kurtsanders",
    author: "Kurt Sanders",
    description: "Creates and manages a child status display device with both plain-text variable and HTML-formatted dashboard attributes.",
    category: "Safety & Security",
    iconUrl: "",
    iconX2Url: "",
    singleInstance: false
)

preferences {
    page(name: "mainPage")
}

def mainPage() {
    dynamicPage(name: "mainPage", title: "Alexa Ring Location & Dashboard Sync", install: true, uninstall: true) {
        section("Child Device Configuration") {
            input name: "childDeviceName", type: "text", title: "Child Device Name", defaultValue: "Ring Status Display", required: true
            input name: "armedColor", type: "color", title: "Armed Home / Away Color", defaultValue: "#ff0000", required: true
            input name: "disarmedColor", type: "color", title: "Disarmed Color", defaultValue: "#009600", required: true
            input name: "unknownColor", type: "color", title: "Other / Unknown Color", defaultValue: "#ffff00", required: true
        }
        section("Ring Location Device") {
            paragraph "Select your Hubitat Ring Location device and its locationMode attribute to mirror into the display tile."
            input name: "sourceDevice", type: "capability.*", title: "Ring Location Device", required: true, submitOnChange: true
            if (sourceDevice) {
                def attrOptions = sourceDevice.supportedAttributes.collect { it.name }.unique().sort()
                String defaultAttr = attrOptions.contains("locationMode") ? "locationMode" : (attrOptions ? attrOptions[0] : null)
                input name: "sourceAttribute", type: "enum", title: "Ring Location Attribute", options: attrOptions, defaultValue: defaultAttr, required: true
            }
        }
        section("Alexa Virtual Switches") {
            paragraph "The app can automatically create 3 momentary (1s auto-off) virtual switches for your Alexa Routines, or you can select 3 existing virtual switch devices."
            input name: "autoCreateAlexaSwitches", type: "bool", title: "Automatically create the 3 Alexa Virtual Switches (1s auto-off)?", defaultValue: true, submitOnChange: true
            if (autoCreateAlexaSwitches != false) {
                input name: "autoHomeSwitchName", type: "text", title: "Armed Stay/Home Switch Name", defaultValue: "Ring Armed Stay/Home", required: true
                input name: "autoAwaySwitchName", type: "text", title: "Armed Away Switch Name", defaultValue: "Ring Armed Away", required: true
                input name: "autoDisarmedSwitchName", type: "text", title: "Disarmed Switch Name", defaultValue: "Ring Disarmed", required: true
            } else {
                input name: "armedHomeSwitch", type: "capability.switch", title: "Armed Stay/Home Switch", required: false
                input name: "armedAwaySwitch", type: "capability.switch", title: "Armed Away Switch", required: false
                input name: "disarmedSwitch", type: "capability.switch", title: "Disarmed Switch (Optional, for 1s auto-off switches)", required: false
            }
        }
        section("Optional: Update an External Ring Alarm State Device") {
            paragraph "Optionally select a Hubitat device (such as Ring - Alarm State) to update whenever an Alexa virtual switch triggers a state change. This only controls what is sent to the target device; your Dashboard display tile always shows friendly title-case text."
            input name: "targetDevice", type: "capability.*", title: "Target Device (Optional)", required: false, submitOnChange: true
            if (targetDevice) {
                def cmdOptions = targetDevice.supportedCommands.collect { it.name }.unique().sort()
                String defaultCmd = cmdOptions.contains("setLocationMode") ? "setLocationMode" : (cmdOptions ? cmdOptions[0] : null)
                input name: "targetCommand", type: "enum", title: "Command to Update Target Device", options: cmdOptions, defaultValue: defaultCmd, required: true, submitOnChange: true
                paragraph "Select <b>armed_home / armed_away / disarmed</b> for Hubitat's Ring Location device (setLocationMode). Only choose <b>Armed Home / Armed Away / Disarmed</b> for other devices (such as a Hub Variable connector) that expect friendly text."
                input name: "targetValueFormat", type: "enum", title: "Value Format Sent to Target Device", options: ["raw": "armed_home / armed_away / disarmed", "friendly": "Armed Home / Armed Away / Disarmed"], defaultValue: "raw", required: true, submitOnChange: true

                String activeCmd = targetCommand ?: defaultCmd
                String activeFmt = targetValueFormat ?: "raw"
                def cmdObj = targetDevice.supportedCommands.find { it.name == activeCmd }
                def currentLocMode = targetDevice.hasAttribute("locationMode") ? targetDevice.currentValue("locationMode")?.toString() : null
                boolean expectsRawMode = (activeCmd == "setLocationMode") || (currentLocMode in ["armed_home", "armed_away", "disarmed"])

                if (cmdObj && cmdObj.arguments?.size() == 0) {
                    paragraph "<span style='color:#c62828;font-weight:600;'>Warning: '${activeCmd}' on ${targetDevice.displayName} takes no arguments and cannot receive a state value. Choose a command like setLocationMode.</span>"
                } else if (expectsRawMode && activeFmt == "friendly") {
                    paragraph "<span style='color:#d97706;font-weight:600;'>Warning: ${targetDevice.displayName} appears to use Ring Location modes (armed_home / armed_away / disarmed). Sending friendly text may be ignored or rejected.</span>"
                } else if (activeCmd) {
                    String sampleVal = (activeFmt == "friendly") ? '"Armed Home" / "Armed Away" / "Disarmed"' : '"armed_home" / "armed_away" / "disarmed"'
                    paragraph "<span style='color:#2e7d32;'>Validated: will call ${targetDevice.displayName}.${activeCmd}(${sampleVal}).</span>"
                }
            }
        }
        section("Logging") {
            input name: "logEnable", type: "bool", title: "Enable debug logging (auto-off after 30 minutes)", defaultValue: true
        }
    }
}

def installed() {
    logDebug("Installed with settings: ${settings}")
    initialize()
}

def updated() {
    logDebug("Updated with settings: ${settings}")
    unsubscribe()
    unschedule()
    initialize()
}

def uninstalled() {
    getChildDevices().each { deleteChildDevice(it.deviceNetworkId) }
}

def initialize() {
    if (logEnable) {
        runIn(1800, logsOff)
    }
    def child = createOrUpdateChildDevice()
    child?.setColors(
        resolveColorCss(armedColor, "rgb(255,0,0)"),
        resolveColorCss(disarmedColor, "rgb(0,150,0)"),
        resolveColorCss(unknownColor, "rgb(255,255,0)")
    )
    if (sourceDevice && sourceAttribute) {
        subscribe(sourceDevice, sourceAttribute, sourceEventHandler)
        def currentVal = sourceDevice.currentValue(sourceAttribute)
        if (currentVal != null) {
            child?.setVariable(currentVal.toString())
        }
    }

    if (autoCreateAlexaSwitches != false) {
        def homeSw = createOrUpdateVirtualSwitch("ring-alexa-home-${app.id}", autoHomeSwitchName ?: "Ring Armed Stay/Home")
        def awaySw = createOrUpdateVirtualSwitch("ring-alexa-away-${app.id}", autoAwaySwitchName ?: "Ring Armed Away")
        def disarmSw = createOrUpdateVirtualSwitch("ring-alexa-disarmed-${app.id}", autoDisarmedSwitchName ?: "Ring Disarmed")
        subscribe(homeSw, "switch.on", armedHomeOnHandler)
        subscribe(awaySw, "switch.on", armedAwayOnHandler)
        subscribe(disarmSw, "switch.on", disarmedOnHandler)
    } else {
        deleteAutoVirtualSwitches()
        if (armedHomeSwitch) {
            subscribe(armedHomeSwitch, "switch.on", armedHomeOnHandler)
            if (!disarmedSwitch) {
                subscribe(armedHomeSwitch, "switch.off", switchOffHandler)
            }
        }
        if (armedAwaySwitch) {
            subscribe(armedAwaySwitch, "switch.on", armedAwayOnHandler)
            if (!disarmedSwitch) {
                subscribe(armedAwaySwitch, "switch.off", switchOffHandler)
            }
        }
        if (disarmedSwitch) {
            subscribe(disarmedSwitch, "switch.on", disarmedOnHandler)
        } else if (armedHomeSwitch || armedAwaySwitch) {
            syncPersistentSwitches()
        }
    }
}

private def createOrUpdateChildDevice() {
    String dni = "alarm-status-display-${app.id}"
    def child = getChildDevice(dni)
    if (!child) {
        logDebug("Creating child device '${childDeviceName}' with DNI ${dni}")
        child = addChildDevice("kurtsanders", "Alarm Status Display Child", dni, [
            name: "Alarm Status Display Child",
            label: childDeviceName,
            isComponent: false
        ])
    } else if (child.label != childDeviceName) {
        logDebug("Updating child device label to '${childDeviceName}'")
        child.setLabel(childDeviceName)
    }
    return child
}

private def createOrUpdateVirtualSwitch(String dni, String label) {
    def sw = getChildDevice(dni)
    if (!sw) {
        logDebug("Creating virtual switch '${label}' with DNI ${dni}")
        sw = addChildDevice("hubitat", "Virtual Switch", dni, [
            name: "Virtual Switch",
            label: label,
            isComponent: false
        ])
        sw?.updateSetting("autoOff", [value: "1", type: "enum"])
    } else if (sw.label != label) {
        logDebug("Updating virtual switch label to '${label}'")
        sw.setLabel(label)
    }
    return sw
}

private void deleteAutoVirtualSwitches() {
    ["ring-alexa-home-${app.id}", "ring-alexa-away-${app.id}", "ring-alexa-disarmed-${app.id}"].each { dni ->
        if (getChildDevice(dni)) {
            logDebug("Removing auto-created virtual switch ${dni}")
            deleteChildDevice(dni)
        }
    }
}

def sourceEventHandler(evt) {
    logDebug("Source event received: ${evt.name} = ${evt.value}")
    def child = getChildDevice("alarm-status-display-${app.id}")
    child?.setVariable(evt.value?.toString())
}

def armedHomeOnHandler(evt) {
    logDebug("Armed Stay/Home switch turned ON")
    scheduleAutoSwitchReset(evt)
    updateAlarmState("armed_home", "Armed Home")
}

def armedAwayOnHandler(evt) {
    logDebug("Armed Away switch turned ON")
    scheduleAutoSwitchReset(evt)
    updateAlarmState("armed_away", "Armed Away")
}

def disarmedOnHandler(evt) {
    logDebug("Disarmed switch turned ON")
    scheduleAutoSwitchReset(evt)
    updateAlarmState("disarmed", "Disarmed")
}

private void scheduleAutoSwitchReset(evt) {
    if (autoCreateAlexaSwitches != false && evt?.device?.deviceNetworkId?.startsWith("ring-alexa-")) {
        runIn(1, "resetAutoSwitchOff", [data: [dni: evt.device.deviceNetworkId], overwrite: false])
    }
}

def resetAutoSwitchOff(data) {
    def sw = getChildDevice(data?.dni)
    if (sw && sw.currentValue("switch") == "on") {
        sw.off()
    }
}

def switchOffHandler(evt) {
    logDebug("Switch turned OFF: ${evt.displayName}")
    syncPersistentSwitches()
}

private void syncPersistentSwitches() {
    boolean homeOn = armedHomeSwitch?.currentValue("switch") == "on"
    boolean awayOn = armedAwaySwitch?.currentValue("switch") == "on"
    if (homeOn) {
        updateAlarmState("armed_home", "Armed Home")
    } else if (awayOn) {
        updateAlarmState("armed_away", "Armed Away")
    } else {
        updateAlarmState("disarmed", "Disarmed")
    }
}

private void updateAlarmState(String rawState, String friendlyState) {
    def child = getChildDevice("alarm-status-display-${app.id}")
    child?.setVariable(friendlyState)

    if (targetDevice && targetCommand) {
        String valueToSend = (targetValueFormat == "friendly") ? friendlyState : rawState
        logDebug("Calling ${targetDevice.displayName}.${targetCommand}('${valueToSend}')")
        targetDevice."${targetCommand}"(valueToSend)
    }
}

private String resolveColorCss(def colorVal, String fallback) {
    if (!colorVal) {
        return fallback
    }
    if (colorVal instanceof Map) {
        if (colorVal.containsKey("red") && colorVal.containsKey("green") && colorVal.containsKey("blue")) {
            return "rgb(${colorVal.red},${colorVal.green},${colorVal.blue})"
        }
        def rgb = hubitat.helper.ColorUtils.hsvToRGB([
            (colorVal.hue ?: 0) as Integer,
            (colorVal.saturation ?: 0) as Integer,
            (colorVal.level != null ? colorVal.level : 100) as Integer
        ])
        return "rgb(${rgb[0]},${rgb[1]},${rgb[2]})"
    }
    return colorVal.toString().trim() ?: fallback
}

def logsOff() {
    log.warn "Debug logging disabled automatically after 30 minutes."
    app.updateSetting("logEnable", [value: "false", type: "bool"])
}

private void logDebug(String msg) {
    if (logEnable) {
        log.debug "${app.label}: ${msg}"
    }
}