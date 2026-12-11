package com.example.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import com.example.model.AudioOutputDevice
import com.example.model.AudioSystemState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

class AudioRoutingManager(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(AudioSystemState())
    val state: StateFlow<AudioSystemState> = _state.asStateFlow()

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            refreshState()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            refreshState()
        }
    }

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            refreshState()
        }
    }

    private var registered = false

    fun startObserving() {
        if (registered) return
        registered = true
        audioManager.registerAudioDeviceCallback(deviceCallback, mainHandler)
        val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(volumeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(volumeReceiver, filter)
        }
        refreshState()
    }

    fun stopObserving() {
        if (!registered) return
        registered = false
        runCatching { audioManager.unregisterAudioDeviceCallback(deviceCallback) }
        runCatching { context.unregisterReceiver(volumeReceiver) }
    }

    fun refreshState() {
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val isMuted = audioManager.isStreamMute(AudioManager.STREAM_MUSIC) || curVol == 0
        val percent = ((curVol.toFloat() / maxVol.toFloat()) * 100f).roundToInt().coerceIn(0, 100)

        val rawDevices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val mapped = rawDevices
            .filter { it.isSink }
            .mapNotNull { info -> mapDevice(info) }
            .distinctBy { "${it.name}_${it.typeLabel}" }

        val external = mapped.firstOrNull { it.isExternalHomeTheatre }
        val primary = external ?: mapped.firstOrNull()

        _state.value = AudioSystemState(
            volumePercent = percent,
            isMuted = isMuted,
            devices = mapped,
            primaryDevice = primary,
            isExternalConnected = external != null
        )
    }

    fun setVolumePercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val targetIndex = ((clamped / 100f) * maxVol).roundToInt().coerceIn(0, maxVol)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetIndex, 0)
        }
        refreshState()
    }

    fun adjustVolumeUp(stepPercent: Int = 12): Int {
        val current = _state.value.volumePercent
        val target = (current + stepPercent).coerceAtMost(100)
        setVolumePercent(target)
        return _state.value.volumePercent
    }

    fun adjustVolumeDown(stepPercent: Int = 12): Int {
        val current = _state.value.volumePercent
        val target = (current - stepPercent).coerceAtLeast(0)
        setVolumePercent(target)
        return _state.value.volumePercent
    }

    fun setMuted(mute: Boolean) {
        runCatching {
            val direction = if (mute) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE
            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, 0)
        }
        refreshState()
    }

    fun toggleMute(): Boolean {
        val currentlyMuted = _state.value.isMuted
        setMuted(!currentlyMuted)
        return _state.value.isMuted
    }

    fun openBluetoothSettings(): Boolean {
        return launchSettingsIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openCastSettings(): Boolean {
        val castIntent = Intent(Settings.ACTION_CAST_SETTINGS)
        if (launchSettingsIntent(castIntent)) return true
        return launchSettingsIntent(Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    fun openSystemAudioOutputPanel(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (launchSettingsIntent(Intent(Settings.Panel.ACTION_VOLUME))) return true
        }
        return launchSettingsIntent(Intent(Settings.ACTION_SOUND_SETTINGS))
    }

    private fun launchSettingsIntent(intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun mapDevice(info: AudioDeviceInfo): AudioOutputDevice? {
        val productName = info.productName?.toString()?.trim().orEmpty()
        return when (info.type) {
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> AudioOutputDevice(
                id = info.id,
                name = productName.ifEmpty { "Bluetooth Audio" },
                typeLabel = "Bluetooth A2DP",
                isExternalHomeTheatre = true,
                isBluetooth = true,
                isHdmiOrCast = false
            )
            AudioDeviceInfo.TYPE_BLE_HEADSET,
            AudioDeviceInfo.TYPE_BLE_SPEAKER,
            AudioDeviceInfo.TYPE_BLE_BROADCAST -> AudioOutputDevice(
                id = info.id,
                name = productName.ifEmpty { "BLE Audio Speaker" },
                typeLabel = "Bluetooth LE Audio",
                isExternalHomeTheatre = true,
                isBluetooth = true,
                isHdmiOrCast = false
            )
            AudioDeviceInfo.TYPE_HDMI,
            AudioDeviceInfo.TYPE_HDMI_ARC,
            AudioDeviceInfo.TYPE_HDMI_EARC -> AudioOutputDevice(
                id = info.id,
                name = productName.ifEmpty { "HDMI Audio / AV Receiver" },
                typeLabel = if (info.type == AudioDeviceInfo.TYPE_HDMI_EARC) "HDMI eARC" else "HDMI Audio",
                isExternalHomeTheatre = true,
                isBluetooth = false,
                isHdmiOrCast = true
            )
            AudioDeviceInfo.TYPE_USB_DEVICE,
            AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_USB_ACCESSORY -> AudioOutputDevice(
                id = info.id,
                name = productName.ifEmpty { "USB DAC / Audio" },
                typeLabel = "USB Audio",
                isExternalHomeTheatre = true,
                isBluetooth = false,
                isHdmiOrCast = false
            )
            AudioDeviceInfo.TYPE_LINE_ANALOG,
            AudioDeviceInfo.TYPE_LINE_DIGITAL -> AudioOutputDevice(
                id = info.id,
                name = productName.ifEmpty { "Line-Out Receiver" },
                typeLabel = "Line Out",
                isExternalHomeTheatre = true,
                isBluetooth = false,
                isHdmiOrCast = false
            )
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_WIRED_HEADSET -> AudioOutputDevice(
                id = info.id,
                name = productName.ifEmpty { "Wired Audio / AUX" },
                typeLabel = "Wired AUX",
                isExternalHomeTheatre = true,
                isBluetooth = false,
                isHdmiOrCast = false
            )
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> AudioOutputDevice(
                id = info.id,
                name = "Phone Speaker",
                typeLabel = "Built-in Speaker",
                isExternalHomeTheatre = false,
                isBluetooth = false,
                isHdmiOrCast = false
            )
            else -> null
        }
    }
}
