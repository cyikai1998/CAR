package com.ivisystem.launcher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveCockpit()
        val audioManager = AudioControlManager(this)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color(0xFF0B0D10),
                    surface = Color(0xFF13161B),
                    primary = Color(0xFFF59E0B),
                    onBackground = Color(0xFFF4F5F7),
                    onSurface = Color(0xFFF4F5F7)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    IviLauncherScreen(audioManager = audioManager)
                }
            }
        }
    }

    private var isPausedForSystemUi = false

    override fun onPause() {
        super.onPause()
        // 當原車倒車影像 (R 檔) 或行車紀錄器切到前景時，自動標記暫停並禮讓系統畫面與音訊焦點
        isPausedForSystemUi = true
    }

    override fun onResume() {
        super.onResume()
        isPausedForSystemUi = false
        enableImmersiveCockpit()
    }

    private fun enableImmersiveCockpit() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Composable
fun IviLauncherScreen(audioManager: AudioControlManager) {
    val context = LocalContext.current
    val nowPlaying by MediaSyncService.nowPlaying.collectAsState()
    var mediaVol by remember { mutableIntStateOf(audioManager.getVolumePercent(AudioControlManager.STREAM_MEDIA)) }
    var showDrawer by remember { mutableStateOf(false) }

    val timeString = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D10))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Driver Dock Rail
        Column(
            modifier = Modifier
                .width(76.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF13161B))
                .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(18.dp))
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(timeString, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)

            Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = { showDrawer = false }) {
                    Icon(Icons.Default.Dashboard, contentDescription = "主桌面", tint = Color(0xFFF59E0B))
                }
                IconButton(onClick = { NavigationBridge.openGoogleMapsNavigation(context) }) {
                    Icon(Icons.Default.Navigation, contentDescription = "Google Maps", tint = Color.White)
                }
                IconButton(onClick = { NavigationBridge.openSpeedCamera(context) }) {
                    Icon(Icons.Default.Speed, contentDescription = "神盾測速照相", tint = Color.White)
                }
                IconButton(onClick = { showDrawer = !showDrawer }) {
                    Icon(Icons.Default.Apps, contentDescription = "同步 App", tint = Color.White)
                }
            }

            IconButton(onClick = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }) {
                Icon(Icons.Default.Settings, contentDescription = "權限設定", tint = Color(0xFF94A3B8))
            }
        }

        // Main Cockpit Area
        if (showDrawer) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF13161B))
                    .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Text("已同步手機 App 與車機應用", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(Modifier.height(16.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(DefaultApps.items) { app ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF1A1F27))
                                .clickable { NavigationBridge.launchApp(context, app.packageName, app.splitScreen) }
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = Color(0xFFF59E0B))
                            Spacer(Modifier.height(8.dp))
                            Text(app.label, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.White)
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Navigation Card with Floating Simplified Aegis Overlay
                    Box(
                        modifier = Modifier
                            .weight(1.9f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF13161B))
                            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { NavigationBridge.openGoogleMapsNavigation(context) }
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Google Maps 導航整合", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                Spacer(Modifier.height(6.dp))
                                Text("套件：${BuildConfig.MAPS_PKG} · 點擊啟動即時導航", fontSize = 13.sp, color = Color(0xFF94A3B8))
                            }
                            Button(onClick = { NavigationBridge.openGoogleMapsNavigation(context) }) {
                                Text("開啟 Google Maps 導航")
                            }
                        }

                        // Floating Simplified Aegis Speed Camera Overlay (top-right over map)
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
                                .clickable { NavigationBridge.openSpeedCamera(context) },
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xE612161C)
                        ) {
                            Row(
                                modifier = Modifier
                                    .border(1.dp, Color(0x66F59E0B), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(19.dp))
                                        .background(Color.White)
                                        .border(3.dp, Color(0xFFDC2626), RoundedCornerShape(19.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("60", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                                Column {
                                    Text("神盾測速", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFBBF24))
                                    Text("懸浮 / 點擊開啟", fontSize = 11.sp, color = Color(0xCCFFFFFF))
                                }
                            }
                        }
                    }

                    // Right Column: Audio & Media Sync Card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF13161B))
                            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(nowPlaying.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(nowPlaying.artist, fontSize = 12.sp, color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(onClick = { MediaSyncService.skipPrevious() }) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "上一首")
                            }
                            IconButton(onClick = { MediaSyncService.togglePlayPause() }) {
                                Icon(
                                    if (nowPlaying.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "播放/暫停",
                                    tint = Color(0xFFF59E0B)
                                )
                            }
                            IconButton(onClick = { MediaSyncService.skipNext() }) {
                                Icon(Icons.Default.SkipNext, contentDescription = "下一首")
                            }
                        }
                        Slider(
                            value = mediaVol.toFloat(),
                            onValueChange = {
                                mediaVol = it.toInt()
                                audioManager.setVolumePercent(AudioControlManager.STREAM_MEDIA, mediaVol)
                            },
                            valueRange = 0f..100f
                        )
                    }
                }

                // Bottom Pinned Phone Apps Dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF13161B))
                        .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DefaultApps.items.filter { it.pinned }.take(6).forEach { app ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clickable { NavigationBridge.launchApp(context, app.packageName, app.splitScreen) },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1E232B)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(app.label, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
