package com.vocabapp.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vocabapp.data.local.TTSManager

@Composable
fun SpeakerButton(
    word: String,
    ttsManager: TTSManager,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(
        onClick = { ttsManager.speak(word) },
        modifier = modifier.size(36.dp),
        shape = CircleShape,
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
            ),
    ) {
        Icon(
            Icons.Default.VolumeUp,
            contentDescription = "发音",
            modifier = Modifier.size(20.dp),
        )
    }
}
