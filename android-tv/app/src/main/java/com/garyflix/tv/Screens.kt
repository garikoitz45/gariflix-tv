package com.garyflix.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(repo: Repo, nav: Nav) {
    Column(Modifier.fillMaxSize()) {
        Text("Biblioteca", fontSize = 30.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(20.dp))
        if (repo.library.isEmpty()) {
            Text(
                "Tu biblioteca está vacía. Abre cualquier título y pulsa «Añadir a biblioteca».",
                color = C.mute, modifier = Modifier.padding(horizontal = 20.dp),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(140.dp),
                contentPadding = PaddingValues(20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(repo.library.toList()) { m -> PosterCard(m, Modifier.fillMaxWidth()) { nav.push(Route.Detail(m)) } }
            }
        }
    }
}

@Composable
fun AddonsScreen(repo: Repo) {
    var url by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        sec {
            Text("Complementos", fontSize = 30.sp, fontWeight = FontWeight.Black)
            Text(
                "Instala addons compatibles pegando la URL de su manifest.json. Garyflix no distribuye contenido ni fuentes no autorizadas." +
                    if (repo.user != null) " Tus complementos se sincronizan con tu cuenta." else " Inicia sesión para sincronizarlos entre dispositivos.",
                color = C.mute, modifier = Modifier.padding(top = 8.dp),
            )
        }
        sec {
            OutlinedTextField(
                value = url, onValueChange = { url = it }, singleLine = true,
                label = { Text("https://servidor.example/manifest.json") },
                colors = fieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Btn(if (busy) "Instalando…" else "Instalar", primary = true) {
                    if (busy) return@Btn
                    scope.launch {
                        busy = true
                        val err = repo.installAddon(url)
                        msg = err ?: "Complemento instalado"
                        if (err == null) url = ""
                        busy = false
                    }
                }
            }
            if (msg.isNotEmpty()) Text(msg, color = Color(0xFFFCA5A5), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        }
        val list = repo.addons.toList()
        if (list.isEmpty()) item { Text("Aún no hay complementos instalados.", color = C.mute) }
        items(list.size) { i ->
            val a = list[i]
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0x08FFFFFF)).border(1.dp, C.line, RoundedCornerShape(12.dp)).padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (a.logo != null) AsyncImage(a.logo, null, Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                    Column {
                        Text(a.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("v${a.version}", color = C.mute, fontSize = 12.sp)
                    }
                }
                if (a.description != null) Text(a.description, color = C.dim, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                Box(Modifier.padding(top = 12.dp)) { Btn("Desinstalar") { repo.removeAddon(a) } }
            }
        }
    }
}

@Composable
fun SettingsScreen(repo: Repo, nav: Nav) {
    var server by remember(repo.apiBase) { mutableStateOf(repo.apiBase) }
    var saved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        sec { Text("Ajustes", fontSize = 30.sp, fontWeight = FontWeight.Black) }
        sec {
            Text("Cuenta", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            val u = repo.user
            if (u != null) {
                Text("${u.displayName} · ${u.email}", color = C.dim, modifier = Modifier.padding(top = 6.dp))
                Text(
                    if (repo.syncing) "Sincronizando…" else repo.lastSync.ifBlank { "Biblioteca, progreso y complementos sincronizados" },
                    color = C.mute, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp),
                )
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Btn("Sincronizar ahora", primary = true) { scope.launch { repo.sync() } }
                    Btn("Cerrar sesión") { repo.logout() }
                }
            } else {
                Text(
                    "Inicia sesión para sincronizar biblioteca, progreso y complementos en todos tus dispositivos.",
                    color = C.mute, modifier = Modifier.padding(top = 6.dp),
                )
                Box(Modifier.padding(top = 12.dp)) { Btn("Iniciar sesión", primary = true) { nav.push(Route.Login) } }
            }
        }
        sec {
            Text("Servidor de sincronización", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = server, onValueChange = { server = it; saved = false }, singleLine = true,
                label = { Text("http://192.168.1.50:4000") }, colors = fieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Btn("Guardar") { repo.updateApiBase(server); saved = true }
            }
            if (saved) Text("Guardado", color = C.mute, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
        }
        sec { Text("Garyflix ${BuildConfig.VERSION_NAME}", color = C.mute, fontSize = 12.sp) }
    }
}

@Composable
fun LoginScreen(repo: Repo, onClose: () -> Unit) {
    var register by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var server by remember { mutableStateOf(repo.apiBase) }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(24.dp)) {
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF111111)).border(1.dp, C.line, RoundedCornerShape(16.dp)).padding(24.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (register) "Crear cuenta" else "Entrar", fontSize = 26.sp, fontWeight = FontWeight.Black)
                    Tv(onClose, shape = RoundedCornerShape(8.dp)) { Text("✕", fontSize = 20.sp, modifier = Modifier.padding(8.dp)) }
                }
                Text(
                    "Con tu cuenta se sincronizan biblioteca, progreso y complementos entre tus dispositivos.",
                    color = C.mute, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp, bottom = 14.dp),
                )
                OutlinedTextField(
                    value = server, onValueChange = { server = it }, singleLine = true, label = { Text("Servidor (URL de la API)") },
                    colors = fieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                )
                if (register) OutlinedTextField(
                    value = name, onValueChange = { name = it }, singleLine = true, label = { Text("Nombre") },
                    colors = fieldColors(), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it }, singleLine = true, label = { Text("Email") },
                    colors = fieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                )
                OutlinedTextField(
                    value = pass, onValueChange = { pass = it }, singleLine = true, label = { Text("Contraseña") },
                    colors = fieldColors(), visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                )
                if (error.isNotEmpty()) Text(error, color = Color(0xFFFCA5A5), fontSize = 13.sp, modifier = Modifier.padding(bottom = 10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Btn(if (busy) "Un momento…" else if (register) "Registrarme" else "Entrar", primary = true) {
                        if (busy) return@Btn
                        repo.updateApiBase(server)
                        scope.launch {
                            busy = true
                            error = ""
                            val err = repo.auth(register, email, pass, name)
                            busy = false
                            if (err == null) onClose() else error = err
                        }
                    }
                    Btn(if (register) "Ya tengo cuenta" else "Crear cuenta") { register = !register; error = "" }
                }
                Box(Modifier.padding(top = 12.dp)) { Btn("Continuar sin cuenta", onClick = onClose) }
            }
        }
    }
}
