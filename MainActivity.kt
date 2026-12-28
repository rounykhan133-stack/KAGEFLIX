package com.kageflix.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF171719)
private val Red = Color(0xFFC8102E)
private val Paper = Color(0xFFF7F6F4)
private val Muted = Color(0xFF77777D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KageflixApp() }
    }
}

@Composable
fun KageflixApp() {
    var selectedTab by remember { mutableStateOf("Home") }
    var showQuality by remember { mutableStateOf(false) }
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Red,
            background = Paper,
            surface = Color.White,
            onPrimary = Color.White,
            onBackground = Ink,
            onSurface = Ink
        )
    ) {
        Scaffold(
            containerColor = Paper,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val tabs = listOf(
                        Triple("Home", Icons.Default.Home, "Home"),
                        Triple("Movies", Icons.Default.Movie, "Movies"),
                        Triple("Series", Icons.Default.Tv, "Series"),
                        Triple("Downloads", Icons.Default.Download, "Downloads")
                    )
                    tabs.forEach { (label, icon, key) ->
                        NavigationBarItem(
                            selected = selectedTab == key,
                            onClick = { selectedTab = key },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
                    .background(Paper)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("KAGE", fontSize = 27.sp, fontWeight = FontWeight.Black, color = Ink)
                    Text("FLIX", fontSize = 27.sp, fontWeight = FontWeight.Black, color = Red,
                        modifier = Modifier.offset(x = (-92).dp))
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Ink,
                        modifier = Modifier.size(26.dp))
                }
                Column(Modifier.fillMaxSize()) {
                    HeroBanner(onClick = { showQuality = true })
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Trending now", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("SEE ALL", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    MovieRail(listOf("Shadow Protocol", "Crimson Moon", "Last Orbit", "The Outlaw"))
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Popular movies", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("SEE ALL", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    MovieRail(listOf("Night Runner", "Red Horizon", "The Divide", "Silent City"))
                    Spacer(Modifier.height(18.dp))
                    if (showQuality) QualitySheet(onDismiss = { showQuality = false })
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(190.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF2B2022), Color(0xFF8F1027), Color(0xFF171719))))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Column(Modifier.align(Alignment.CenterStart)) {
            Text("KAGEFLIX ORIGINAL", color = Color(0xFFFFC5CE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("BEYOND THE
SHADOW", color = Color.White, fontSize = 27.sp, lineHeight = 29.sp,
                fontWeight = FontWeight.Black)
            Spacer(Modifier.height(12.dp))
            Text("Explore titles  •  Watch your way", color = Color.White.copy(alpha = .85f), fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            Text("EXPLORE  →", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Text("◉", modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp),
            color = Color(0xFFFFD6DC), fontSize = 76.sp)
    }
}

@Composable
private fun MovieRail(titles: List<String>) {
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(titles) { title ->
            Column(Modifier.width(116.dp)) {
                Box(
                    Modifier.fillMaxWidth().height(142.dp).clip(RoundedCornerShape(13.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF3B3336), Color(0xFFB51C36), Color(0xFF1B1B1D)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("K", color = Color.White.copy(alpha = .8f), fontSize = 48.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.height(7.dp))
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1)
                Text("Movie  •  HD", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun QualitySheet(onDismiss: () -> Unit) {
    var quality by remember { mutableStateOf("720p") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose quality", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("360p", "480p", "720p", "1080p").forEach { q ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(if (quality == q) Color(0xFFFFE8EC) else Paper)
                            .clickable { quality = q }.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(q, fontWeight = FontWeight.Bold)
                            Text(if (q == "1080p") "Full HD" else if (q == "720p") "HD" else "Standard", color = Muted, fontSize = 11.sp)
                        }
                        Text("Select", color = Red, fontWeight = FontWeight.Bold)
                    }
                }
                Text("Downloads are available only for content you own or are authorized to download.",
                    color = Muted, fontSize = 11.sp)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done", color = Red) } }
    )
}
