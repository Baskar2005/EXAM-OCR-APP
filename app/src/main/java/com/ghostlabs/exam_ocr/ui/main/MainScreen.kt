package com.ghostlabs.exam_ocr.ui.main

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.ghostlabs.exam_ocr.ui.theme.ExamOcrTheme

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    uiState: MainUiState = MainUiState()
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = uiState.title,
            color = Color.Black
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    ExamOcrTheme {
        MainScreen()
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun MainScreenDarkPreview() {
    ExamOcrTheme {
        MainScreen()
    }
}
