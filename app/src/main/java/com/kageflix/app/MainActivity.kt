package com.kageflix.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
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

private val Bg = Color(0xFF090A0F)
private val Panel = Color(0xFF171923)
private val Accent = Color(0xFFE50935)
private val Subtle = Color(0xFF9A9BA8)
private val White = Color(0xFFF7F7FA)

private data class Title(
    val name: String,
    val type: String,
    val genre: String,
    val year: String,
    val description: String,
    val color: Color,
    val featured: Boolean = false
)

private val catalogue = listOf(
    Title("Beyond the Shadow", "Movie", "Action • Thriller", "2026", "A mysterious signal pulls a former agent into a conspiracy that reaches far beyond the city.", Color(0xFF76283E), true),
    Title("Crimson Moon", "Movie", "Mystery • Drama", "2025", "When the moon turns red, a quiet town must confront a secret buried for generations.", Color(0xFF793C35)),
    Title("Last Orbit", "Movie", "Sci-Fi • Adventure", "2024", "A stranded crew searches for a way home at the edge of known space.", Color(0xFF244C70)),
    Title("The Outlaw", "Movie", "Action • Crime", "2025", "An exiled rider returns to settle an unfinished score.", Color(0xFF76512D)),
    Title("Night Runner", "Movie", "Action • Thriller", "2024", "A courier races through a sleepless city carrying a package everyone wants.", Color(0xFF344B48)),
    Title("Red Horizon", "Movie", "Sci-Fi • Drama", "2023", "A new dawn brings humanity its greatest opportunity and its hardest choice.", Color(0xFF873C28)),
    Title("Shadow Protocol", "Series", "Action • Spy", "2026", "A covert team follows a trail of clues across borders in this fictional series.", Color(0xFF443B72)),
    Title("Silent City", "Series", "Mystery • Crime", "2025", "A detective investigates a city where nobody remembers the same night.", Color(0xFF31505B)),
    Title("Paper Kingdom", "Series", "Drama", "2024", "An ordinary family is caught in the middle of an extraordinary power struggle.", Color(0xFF78613B)),
    Title("The Divide", "Series", "Sci-Fi • Mystery", "2023", "Two communities discover that their worlds are connected in impossible ways.", Color(0xFF3D526F))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KageflixApp() }
    }
}

@Composable
private fun KageflixApp() {
    var tab by remember { mutableStateOf("Home") }
    var search by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Title?>(null) }
    val saved = remember { mutableStateListOf<String>() }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, background = Bg, surface = Panel,
        onPrimary = White, onBackground = White, onSurface = White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF11121A), contentColor = White) {
                    listOf("Home", "Movies", "Series", "My List").forEach { item ->
                        val icon = when (item) {
                            "Movies" -> Icons.Default.Movie
                            "Series" -> Icons.Default.Tv
                            "My List" -> Icons.Default.Bookmark
                            else -> Icons.Default.Home
                        }
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item; selected = null },
                            icon = { Icon(icon, contentDescription = item) },
                            label = { Text(item, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Accent, selectedTextColor = White,
                                indicatorColor = Accent.copy(alpha = .15f),
                                unselectedIconColor = Subtle, unselectedTextColor = Subtle
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).background(Bg)) {
                if (selected != null) {
                    DetailScreen(selected!!, saved.contains(selected!!.name),
                        onBack = { selected = null },
                        onSave = {
                            val name = selected!!.name
                            if (saved.contains(name)) saved.remove(name) else saved.add(name)
                        })
                } else {
                    Header(searching, search, onSearchToggle = {
                        searching = !searching
                        if (!searching) search = ""
                    }, onSearchChange = { search = it })
                    val filtered = catalogue.filter {
                        (tab == "Home" || tab == "My List" || (tab == "Movies" && it.type == "Movie") || (tab == "Series" && it.type == "Series")) &&
                            (tab != "My List" || saved.contains(it.name)) &&
                            (it.name.contains(search, true) || it.genre.contains(search, true))
                    }
                    if (tab == "Home" && search.isBlank()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(22.dp)
                        ) {
                            item { HeroCard(onClick = { selected = catalogue.first() }) }
                            item { SectionTitle("Trending now", "A hand-picked preview") }
                            item { PosterRail(catalogue.take(6), saved, onClick = { selected = it }) }
                            item { SectionTitle("Series to explore", "Stories that keep going") }
                            item { PosterRail(catalogue.filter { it.type == "Series" }, saved, onClick = { selected = it }) }
                            item { DemoNote() }
                        }
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            SectionTitle(
                                when (tab) { "My List" -> "My List"; "Movies" -> "Movies"; "Series" -> "Series"; else -> "Search results" },
                                if (tab == "My List") "Your saved titles" else "Explore the KAGEFLIX preview catalogue"
                            )
                            if (filtered.isEmpty()) {
                                Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                                    Text(if (tab == "My List") "Your list is empty. Save a title to see it here." else "No titles found.", color = Subtle)
                                }
                            } else {
                                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(filtered) { title ->
                                        WideTitleCard(title, saved.contains(title.name), onClick = { selected = title }, onSave = {
                                            if (saved.contains(title.name)) saved.remove(title.name) else saved.add(title.name)
                                        })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(searching: Boolean, search: String, onSearchToggle: () -> Unit, onSearchChange: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text("KAGE", color = White, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Text("FLIX", color = Accent, fontSize = 26.sp, fontWeight = FontWeight.Black)
        }
        if (searching) {
            BasicTextField(value = search, onValueChange = onSearchChange,
                modifier = Modifier.weight(2f).clip(RoundedCornerShape(12.dp)).background(Panel).padding(12.dp),
                singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 14.sp),
                decorationBox = { inner -> Box { if (search.isEmpty()) Text("Search titles...", color = Subtle, fontSize = 14.sp); inner() } })
        }
        IconButton(onClick = onSearchToggle) { Icon(Icons.Default.Search, contentDescription = "Search", tint = White) }
    }
}

@Composable
private fun HeroCard(onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(205.dp)
        .clip(RoundedCornerShape(22.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF281923), Color(0xFF8B1836), Color(0xFF171923))))
        .clickable(onClick = onClick).padding(20.dp)) {
        Column(Modifier.align(Alignment.CenterStart)) {
            Text("KAGEFLIX PREVIEW", color = Color(0xFFFFC2CE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("BEYOND THE\nSHADOW", color = White, fontSize = 29.sp, lineHeight = 31.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(10.dp))
            Text("Action  •  Thriller  •  2026", color = White.copy(alpha = .8f), fontSize = 11.sp)
            Spacer(Modifier.height(13.dp))
            Text("VIEW DETAILS  →", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Text("K", Modifier.align(Alignment.CenterEnd).padding(end = 8.dp), color = White.copy(alpha = .12f), fontSize = 112.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 0.dp)) {
        Text(title, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Subtle, fontSize = 11.sp)
    }
}

@Composable
private fun PosterRail(titles: List<Title>, saved: List<String>, onClick: (Title) -> Unit) {
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(titles) { title ->
            Column(Modifier.width(124.dp).clickable { onClick(title) }) {
                Box(Modifier.fillMaxWidth().height(148.dp).clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(listOf(title.color, Color(0xFF171923), Color(0xFF090A0F)))),
                    contentAlignment = Alignment.Center) {
                    Text(title.name.take(1), color = White.copy(alpha = .85f), fontSize = 54.sp, fontWeight = FontWeight.Black)
                    if (saved.contains(title.name)) Icon(Icons.Default.Bookmark, null, Modifier.align(Alignment.TopEnd).padding(8.dp).size(18.dp), tint = White)
                }
                Spacer(Modifier.height(7.dp))
                Text(title.name, color = White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1)
                Text("${title.type}  •  ${title.year}", color = Subtle, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun WideTitleCard(title: Title, isSaved: Boolean, onClick: () -> Unit, onSave: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 78.dp, height = 94.dp).clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(title.color, Bg))), contentAlignment = Alignment.Center) {
            Text(title.name.take(1), color = White, fontSize = 34.sp, fontWeight = FontWeight.Black)
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title.name, color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("${title.type}  •  ${title.year}", color = Subtle, fontSize = 11.sp)
            Text(title.genre, color = Color(0xFFE5AAB6), fontSize = 11.sp)
        }
        IconButton(onClick = onSave) { Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = "Save", tint = if (isSaved) Accent else Subtle) }
    }
}

@Composable
private fun DetailScreen(title: Title, isSaved: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = White) }
            Text("TITLE DETAILS", color = Subtle, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(240.dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(title.color, Color(0xFF171923), Bg))), contentAlignment = Alignment.Center) {
            Text(title.name.take(1), color = White.copy(alpha = .85f), fontSize = 100.sp, fontWeight = FontWeight.Black)
        }
        Text(title.name, Modifier.padding(start = 20.dp, top = 20.dp), color = White, fontSize = 25.sp, fontWeight = FontWeight.Black)
        Text("${title.type}  •  ${title.year}  •  ${title.genre}", Modifier.padding(horizontal = 20.dp, vertical = 8.dp), color = Color(0xFFE5AAB6), fontSize = 12.sp)
        Text(title.description, Modifier.padding(horizontal = 20.dp, vertical = 8.dp), color = Subtle, fontSize = 14.sp, lineHeight = 21.sp)
        Button(onClick = onSave, Modifier.padding(start = 20.dp, top = 14.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
            Icon(if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null)
            Spacer(Modifier.width(8.dp))
            Text(if (isSaved) "Saved to My List" else "Add to My List")
        }
        Text("Preview catalogue only. Streaming and downloads are not connected yet.", Modifier.padding(20.dp), color = Subtle, fontSize = 11.sp)
    }
}

@Composable
private fun DemoNote() {
    Text("KAGEFLIX is currently a catalogue preview. Real movie/series streaming requires licensed video sources; no unofficial streams are included.",
        Modifier.padding(horizontal = 20.dp, vertical = 4.dp), color = Subtle, fontSize = 11.sp, lineHeight = 16.sp)
}
