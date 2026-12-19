package com.youssef.procallrecorder

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class QuickRecordTileService : TileService() {

    private var isRecording = false

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        isRecording = !isRecording

        val action = if (isRecording) {
            RecorderService.ACTION_START
        } else {
            RecorderService.ACTION_STOP
        }

        val intent = Intent(this, RecorderService::class.java).apply {
            this.action = action
        }

        if (isRecording && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        updateTileState()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        tile.state = if (isRecording) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (isRecording) "جاري التسجيل" else "تسجيل مكالمة"
        tile.updateTile()
    }
}
