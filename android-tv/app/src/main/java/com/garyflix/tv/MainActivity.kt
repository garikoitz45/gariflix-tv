package com.garyflix.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

sealed interface Route {
    data class Detail(val media: Media) : Route
    data class Play(val media: Media, val key: String, val title: String, val url: String) : Route
    data object Login : Route
}

class Nav {
    val stack = mutableStateListOf<Route>()
    var tab by mutableStateOf(0)
    fun push(r: Route) { stack.add(r) }
    fun pop() { if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = Repo(applicationContext)
        setContent { App(repo) }
    }
}

@Composable
fun App(repo: Repo) {
    val nav = remember { Nav() }
    LaunchedEffect(Unit) { repo.sync() }
    BackHandler(enabled = nav.stack.isNotEmpty()) { nav.pop() }
    BackHandler(enabled = nav.stack.isEmpty() && nav.tab != 0) { nav.tab = 0 }

    MaterialTheme(colorScheme = darkColorScheme(primary = C.red, background = C.bg, surface = C.bg, onSurface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = C.bg, contentColor = Color.White) {
            Box(
                Modifier.fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)),
            ) {
                when (val top = nav.stack.lastOrNull()) {
                    is Route.Play -> PlayerScreen(repo, top) { nav.pop() }
                    is Route.Detail -> DetailScreen(repo, top.media, nav)
                    Route.Login -> LoginScreen(repo) { nav.pop() }
                    null -> Column(Modifier.fillMaxSize()) {
                        Header(repo, nav)
                        when (nav.tab) {
                            0 -> HomeScreen(repo, nav)
                            1 -> LibraryScreen(repo, nav)
                            2 -> AddonsScreen(repo)
                            else -> SettingsScreen(repo, nav)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Header(repo: Repo, nav: Nav) {
    val tabs = listOf("Inicio", "Biblioteca", "Complementos", "Ajustes")
    Row(
        Modifier.fillMaxWidth().background(Color(0xE6000000)).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = C.red)) { append("G") }
                append("aryflix")
            },
            fontSize = 24.sp, fontWeight = FontWeight.Black,
        )
        Row(
            Modifier.weight(1f).padding(horizontal = 12.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            tabs.forEachIndexed { i, name ->
                Tv({ nav.tab = i }, shape = RoundedCornerShape(8.dp)) {
                    Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            name, fontSize = 15.sp,
                            fontWeight = if (nav.tab == i) FontWeight.Bold else FontWeight.Normal,
                            color = if (nav.tab == i) Color.White else C.dim,
                        )
                        Box(Modifier.padding(top = 3.dp).width(24.dp).height(2.dp).background(if (nav.tab == i) C.red else Color.Transparent))
                    }
                }
            }
        }
        val u = repo.user
        if (u != null) {
            Tv({ nav.tab = 3 }, shape = RoundedCornerShape(8.dp)) {
                Text(u.displayName, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), maxLines = 1)
            }
        } else {
            Btn("Iniciar sesión", primary = true) { nav.push(Route.Login) }
        }
    }
}
