package com.example.stepvibe.data.local

import android.content.Context
import com.example.stepvibe.data.model.StepLog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalFileHelper(private val context: Context) {
    private val reportsDir: File
        get() = File(context.filesDir, "stepvibe_reports").apply {
            if (!exists()) mkdirs()
        }
