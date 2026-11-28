package com.example.tunningapp.audio

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// Built-in mics are left out on purpose: the "Automatic" option already uses them,
// and phones list several of them (bottom/top/back), which would only confuse.
private val EXTERNAL_INPUTS = buildSet {
    add(AudioDeviceInfo.TYPE_WIRED_HEADSET) // 3.5 mm jack (4-pole headset / mic adapter)
    add(AudioDeviceInfo.TYPE_USB_DEVICE)    // USB audio interfaces (e.g. guitar interfaces)
    add(AudioDeviceInfo.TYPE_USB_HEADSET)   // USB-C headsets and USB-C to jack adapters
    add(AudioDeviceInfo.TYPE_LINE_ANALOG)
    // Bluetooth capture is routed with setCommunicationDevice(), which needs Android 12.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        add(AudioDeviceInfo.TYPE_BLUETOOTH_SCO)
        add(AudioDeviceInfo.TYPE_BLE_HEADSET)
    }
}

fun AudioDeviceInfo.isBluetooth(): Boolean =
    type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && type == AudioDeviceInfo.TYPE_BLE_HEADSET)

fun AudioDeviceInfo.label(): String {
    val kind = when {
        isBluetooth() -> "Bluetooth"
        type == AudioDeviceInfo.TYPE_USB_DEVICE || type == AudioDeviceInfo.TYPE_USB_HEADSET -> "USB"
        else -> "Wired"
    }
    val name = productName?.toString().orEmpty()
    return if (name.isBlank() || name == Build.MODEL) kind else "$kind · $name"
}

/** External microphones currently connected; re-emits whenever one is plugged in or removed. */
fun inputDevicesFlow(context: Context): Flow<List<AudioDeviceInfo>> = callbackFlow {
    val audioManager = context.getSystemService(AudioManager::class.java)
    fun publish() {
        trySend(audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS).filter { it.type in EXTERNAL_INPUTS })
    }
    val callback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) = publish()
        override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) = publish()
    }
    publish()
    audioManager.registerAudioDeviceCallback(callback, null)
    awaitClose { audioManager.unregisterAudioDeviceCallback(callback) }
}
