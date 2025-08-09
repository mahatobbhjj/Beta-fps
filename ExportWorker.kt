package com.example.fpsremap.export

import android.content.Context
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.arthenica.ffmpegkit.FFmpegKit
import android.util.Log

class ExportWorker(appContext: Context, params: WorkerParameters): CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val input = inputData.getString("inputUri") ?: return Result.failure()
        val music = inputData.getString("musicUri") // optional
        val output = inputData.getString("outputFile") ?: "${applicationContext.cacheDir.absolutePath}/fpsremap_out.mp4"
        // Build FFmpeg command. For simplicity we assume input is a file path; SAF URIs need copy to file first.
        val cmd = arrayOf(
            "-y", "-i", input,
            // If music provided, map and replace audio - for demo we'll ignore and just use video audio
            "-filter_complex", "[0:v]minterpolate=fps=120:mi_mode=mci:mc_mode=aobmc:vsbmc=1:search_param=200,scale=3840:2160",
            "-c:v", "libx265", "-preset", "medium", "-crf", "18", "-c:a", "copy", output
        ).joinToString(" ")
        Log.i("ExportWorker","Running ffmpeg: $cmd")
        val session = FFmpegKit.execute(cmd)
        val rc = session.returnCode
        return if (rc.isValueSuccess) Result.success() else Result.failure()
    }
}
