package com.ghostlabs.exam_ocr.ui.main

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ghostlabs.exam_ocr.ui.theme.ExamOcrTheme

object MainActivityBridge {
    @JvmStatic
    fun setComposeContent(activity: ComponentActivity) {
        activity.setContent {
            ExamOcrTheme {
                MainScreen()
            }
        }
    }
}
