
package com.discipline.planner.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.compose.ui.platform.LocalContext

@Composable
fun MusicPlayer() {
    val context = LocalContext.current

    var selectedSong by remember { mutableStateOf<Uri?>(null) }
    var songName by remember { mutableStateOf("No song selected") }
    var isPlaying by remember { mutableStateOf(false) }

    val player = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
    }

    val songPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            selectedSong = uri
            songName = uri.lastPathSegment ?: "Selected song"

            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.play()
            isPlaying = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            "Music Player 🎵",
            color = Color.White,
            fontSize = 27.sp
        )

        Text(
            songName,
            color = Color.LightGray,
            fontSize = 16.sp
        )

        Button(
            onClick = {
                songPicker.launch(arrayOf("audio/*"))
            }
        ) {
            Text("Choose Song")
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (selectedSong != null) {
                        player.seekToPreviousMediaItem()
                    }
                },
                enabled = selectedSong != null
            ) {
                Text("Previous")
            }

            Button(
                onClick = {
                    if (selectedSong != null) {
                        if (player.isPlaying) {
                            player.pause()
                            isPlaying = false
                        } else {
                            player.play()
                            isPlaying = true
                        }
                    }
                },
                enabled = selectedSong != null
            ) {
                Text(if (isPlaying) "Pause" else "Play")
            }

            Button(
                onClick = {
                    if (selectedSong != null) {
                        player.seekToNextMediaItem()
                    }
                },
                enabled = selectedSong != null
            ) {
                Text("Next")
            }
        }
    }
}
