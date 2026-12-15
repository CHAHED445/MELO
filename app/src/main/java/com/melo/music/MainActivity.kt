package com.melo.music

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Track(val uri: Uri, val name: String, val favorite: Boolean = false)

class MainActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MeloScreen(
            onPlay = { uri ->
                player?.release()
                player = MediaPlayer().apply {
                    setDataSource(this@MainActivity, uri)
                    setOnPreparedListener { it.start() }
                    prepareAsync()
                }
            }
        ) }
    }
    override fun onDestroy() { player?.release(); player = null; super.onDestroy() }
}

@Composable
fun MeloScreen(onPlay: (Uri) -> Unit) {
    var tracks by remember { mutableStateOf(listOf<Track>()) }
    var nowPlaying by remember { mutableStateOf("اختر أغنية للاستماع") }
    var albumName by remember { mutableStateOf("") }
    var albums by remember { mutableStateOf(listOf<String>()) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        tracks = tracks + uris.map { uri -> Track(uri, uri.lastPathSegment?.substringAfterLast('/') ?: "أغنية") }
    }
    val bg = Brush.verticalGradient(listOf(Color(0xFF071A36), Color(0xFF030712)))
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF38BDF8), background = Color(0xFF030712))) {
        Column(Modifier.fillMaxSize().background(bg).padding(20.dp)) {
            Text("MELO", color = Color(0xFF67D5FF), fontSize = 34.sp)
            Text("موسيقاك، على ذوقك", color = Color.White.copy(alpha = .75f))
            Spacer(Modifier.height(18.dp))
            Button(onClick = { picker.launch(arrayOf("audio/*")) }, modifier = Modifier.fillMaxWidth()) {
                Text("＋ إضافة أغاني من الهاتف")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = albumName, onValueChange = { albumName = it }, label = { Text("اسم ألبوم جديد") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = { if (albumName.isNotBlank()) { albums = albums + albumName.trim(); albumName = "" } }, modifier = Modifier.fillMaxWidth()) { Text("إنشاء ألبوم") }
            if (albums.isNotEmpty()) Text("ألبومات: " + albums.joinToString(" • "), color = Color(0xFF9EDFFF))
            Spacer(Modifier.height(16.dp))
            Text("الأغاني (${tracks.size})", color = Color.White, fontSize = 20.sp)
            LazyColumn(Modifier.weight(1f)) {
                itemsIndexed(tracks) { index, track ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).background(Color(0xFF102544), RoundedCornerShape(12.dp)).clickable {
                        nowPlaying = track.name
                        onPlay(track.uri)
                    }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(track.name, color = Color.White, modifier = Modifier.weight(1f))
                        Text("▶", color = Color(0xFF67D5FF))
                    }
                }
            }
            Text(nowPlaying, color = Color(0xFF9EDFFF))
            Text("MELO • تشغيل محلي دون إنترنت", color = Color.White.copy(alpha = .55f), fontSize = 12.sp)
        }
    }
}
