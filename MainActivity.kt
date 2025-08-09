package com.example.fpsremap

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fpsremap.data.SpeedKey
import com.example.fpsremap.data.TimeRemapper
import com.example.fpsremap.ui.BezierGraphEditor
import com.example.fpsremap.ui.VideoPlayer
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.fpsremap.export.ExportWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Data

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppContent()
                }
            }
        }
    }
}

@Composable
fun AppContent() {
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var musicUri by remember { mutableStateOf<Uri?>(null) }
    var durationSec by remember { mutableStateOf(8.0) }
    var keys by remember { mutableStateOf(listOf(
        SpeedKey(0.0,1.0,-0.3,0.3),
        SpeedKey(2.5,0.5,-0.3,0.3),
        SpeedKey(5.0,1.0,-0.3,0.3)
    )) }

    val pickVideo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { videoUri = it }
    }
    val pickMusic = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { musicUri = it }
    }

    Column(Modifier.fillMaxSize().padding(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { pickVideo.launch(arrayOf("video/*")) }) { Text("Pick Video") }
            Button(onClick = { pickMusic.launch(arrayOf("audio/*")) }) { Text("Pick Music") }
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = {
                // Start export worker with parameters
                val input = videoUri?.toString() ?: return@Button
                val music = musicUri?.toString()
                val data = Data.Builder()
                    .putString("inputUri", input)
                    .putString("musicUri", music)
                    .putString("outputFile", "${'$'}{android.os.Environment.getExternalStorageDirectory().absolutePath}/FPSRemap_output.mp4")
                    .build()
                val req = OneTimeWorkRequestBuilder<ExportWorker>().setInputData(data).build()
                WorkManager.getInstance(LocalContext.current).enqueue(req)
            }) { Text("Export 4K@120") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (videoUri != null) {
            val remapper = remember(keys, durationSec) { TimeRemapper(keys, durationSec) }
            VideoPlayer(LocalContext.current, videoUri!!, remapper, durationSec, modifier = Modifier.height(300.dp).fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            BezierGraphEditor(keys = keys, totalDuration = durationSec) { newKeys -> keys = newKeys }
        } else {
            Text("No video selected", modifier = Modifier.padding(8.dp))
        }
    }
}
