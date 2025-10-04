package com.example.stopwatch.utils

import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SS")

fun formatTime(timeMillis: Long): String {
    val localTime = LocalTime.ofNanoOfDay(timeMillis * 1_000_000)
    return formatter.format(localTime)
}