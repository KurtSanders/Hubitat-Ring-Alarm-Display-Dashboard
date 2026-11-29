/**
 *  Ring Alarm Display Dashboard (Parent App)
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
    name: "Ring Alarm Display Dashboard",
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
    dynamicPage(name: "mainPage", title: "Ring Alarm Display Dashboard", install: true, uninstall: true) {
        section("Child Device Configuration") {
            input name: "childDeviceName", type: "text", title: "Child Device Name", defaultValue: "Ring Status Display", required: true
        }
        section("Optional: Sync From an Existing Device Attribute") {
            paragraph "Optionally select an existing device and attribute to automatically mirror into the child device whenever it changes. Leave blank if you use Alexa virtual switches below or Rule Machine's setVariable() command."
            input name: "sourceDevice", type: "capability.*", title: "Source Device (Optional)", required: false, submitOnChange: true
            if (sourceDevice) {
                def attrOptions = sourceDevice.supportedAttributes.collect { it.name }.unique().sort()
                input name: "sourceAttribute", type: "enum", title: "Source Attribute to Mirror", options: attrOptions, required: true
            }
        }
        section("Optional: Sync From Alexa Virtual Switches") {
            paragraph "Select the virtual switches controlled by Alexa Routines. If your switches auto-off after 1s, also select a Disarmed Switch (only ON events are used). If you disable auto-off on the switches, leave Disarmed Switch blank and the app sets Disarmed when both Home and Away switches are OFF."
            input name: "armedHomeSwitch", type: "capability.switch", title: "Armed Home Switch", required: false
            input name: "armedAwaySwitch", type: "capability.switch", title: "Armed Away Switch", required: false
            input name: "disarmedSwitch", type: "capability.switch", title: "Disarmed Switch (Optional, for 1s auto-off switches)", required: false
        }
        section("Optional: Update an External Ring Alarm State Device") {
            paragraph "Optionally select a separate Hubitat device (such as Ring Alarm State) to update whenever an Alexa virtual switch triggers a state change."
            input name: "targetDevice", type: "capability.*", title: "Target Device (Optional)", required: false, submitOnChange: true
            if (targetDevice) {
                def cmdOptions = targetDevice.supportedCommands.collect { it.name }.unique().sort()
                input name: "targetCommand", type: "enum", title: "Command to Update Target Device", options: cmdOptions, required: true
                input name: "targetValueFormat", type: "enum", title: "Value Format for Target Device", options: ["raw": "alarm_home / alarm_away / disarmed", "friendly": "Armed Home / Armed Away / Disarmed"], defaultValue: "raw", required: true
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
    if (sourceDevice && sourceAttribute) {
        subscribe(sourceDevice, sourceAttribute, sourceEventHandler)
        def currentVal = sourceDevice.currentValue(sourceAttribute)
        if (currentVal != null) {
            child?.setVariable(currentVal.toString())
        }
    }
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

def sourceEventHandler(evt) {
    logDebug("Source event received: ${evt.name} = ${evt.value}")
    def child = getChildDevice("alarm-status-display-${app.id}")
    child?.setVariable(evt.value?.toString())
}

def armedHomeOnHandler(evt) {
    logDebug("Armed Home switch turned ON")
    updateAlarmState("alarm_home", "Armed Home")
}

def armedAwayOnHandler(evt) {
    logDebug("Armed Away switch turned ON")
    updateAlarmState("alarm_away", "Armed Away")
}

def disarmedOnHandler(evt) {
    logDebug("Disarmed switch turned ON")
    updateAlarmState("disarmed", "Disarmed")
}

def switchOffHandler(evt) {
    logDebug("Switch turned OFF: ${evt.displayName}")
    syncPersistentSwitches()
}

private void syncPersistentSwitches() {
    boolean homeOn = armedHomeSwitch?.currentValue("switch") == "on"
    boolean awayOn = armedAwaySwitch?.currentValue("switch") == "on"
    if (homeOn) {
        updateAlarmState("alarm_home", "Armed Home")
    } else if (awayOn) {
        updateAlarmState("alarm_away", "Armed Away")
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

def logsOff() {
    log.warn "Debug logging disabled automatically after 30 minutes."
    app.updateSetting("logEnable", [value: "false", type: "bool"])
}

private void logDebug(String msg) {
    if (logEnable) {
        log.debug "${app.label}: ${msg}"
    }
}