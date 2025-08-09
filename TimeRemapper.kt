package com.example.fpsremap.data

// Using numerical integration with cubic Hermite sampling (as in milestone)
private fun hermite(p0: Double, m0: Double, p1: Double, m1: Double, t: Double): Double {
    val t2 = t*t; val t3 = t2*t
    val h00 = 2*t3 - 3*t2 + 1
    val h10 = t3 - 2*t2 + t
    val h01 = -2*t3 + 3*t2
    val h11 = t3 - t2
    return h00*p0 + h10*m0 + h01*p1 + h11*m1
}

class TimeRemapper(private val keys: List<SpeedKey>, private val totalOutputDuration: Double) {
    private val sorted = keys.sortedBy { it.tSec }
    fun sampleSpeed(outputTime: Double): Double {
        if (sorted.isEmpty()) return 1.0
        if (sorted.size==1) return sorted[0].speed
        if (outputTime <= sorted.first().tSec) return sorted.first().speed
        if (outputTime >= sorted.last().tSec) return sorted.last().speed
        var idx=0
        for (i in 0 until sorted.size-1) {
            if (outputTime >= sorted[i].tSec && outputTime <= sorted[i+1].tSec) { idx=i; break }
        }
        val a=sorted[idx]; val b=sorted[idx+1]
        val localT = (outputTime - a.tSec)/(b.tSec - a.tSec)
        val m0 = a.outTangent * (b.speed - a.speed)
        val m1 = b.inTangent * (b.speed - a.speed)
        return hermite(a.speed, m0, b.speed, m1, localT)
    }

    fun remappedTime(outputTime: Double): Double {
        val steps = 300
        val t = outputTime.coerceIn(0.0, totalOutputDuration)
        var src = 0.0
        val dt = t/steps
        for (i in 0 until steps) {
            val mid = (i+0.5)*dt
            val s = sampleSpeed(mid)
            src += s*dt
        }
        return src
    }
}
