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
            paragraph "Optionally select an existing device and attribute to automatically mirror into the child device whenever it changes. Leave blank if you update the child device directly via Rule Machine's setVariable() command."
            input name: "sourceDevice", type: "capability.*", title: "Source Device (Optional)", required: false, submitOnChange: true
            if (sourceDevice) {
                def attrOptions = sourceDevice.supportedAttributes.collect { it.name }.unique().sort()
                input name: "sourceAttribute", type: "enum", title: "Source Attribute to Mirror", options: attrOptions, required: true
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

def logsOff() {
    log.warn "Debug logging disabled automatically after 30 minutes."
    app.updateSetting("logEnable", [value: "false", type: "bool"])
}

private void logDebug(String msg) {
    if (logEnable) {
        log.debug "${app.label}: ${msg}"
    }
}