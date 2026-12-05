package com.secondspace.samsung

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.ImageView

private data class Skin(val name: String, val maker: String, val description: String, val accent: Color, val dark: Boolean)
private data class LaunchableApp(val label: String, val packageName: String, val icon: Drawable)

private val skins = listOf(
    Skin("HyperOS 4", "Xiaomi", "Градиенты и крупные панели", Color(0xFF5B9BFF), true),
    Skin("Nothing OS", "Nothing", "Монохром и точечные акценты", Color(0xFFE84D4D), true),
    Skin("ColorOS 17", "OPPO", "Мягкие формы и стеклянные карточки", Color(0xFF9A83F7), true),
    Skin("Pixel UI", "Google", "Material You и динамические цвета", Color(0xFF82B69A), false),
    Skin("One UI", "Samsung", "Крупные элементы и удобные зоны", Color(0xFF8C9EFF), true),
    Skin("OriginOS", "vivo", "Виджеты и выразительная сетка", Color(0xFFE5A65A), true)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("second_space", MODE_PRIVATE)
        setContent {
            var selected by remember { mutableStateOf(prefs.getString("skin", "HyperOS 4") ?: "HyperOS 4") }
            var applied by remember { mutableStateOf(false) }
            var showSkins by remember { mutableStateOf(true) }
            var search by remember { mutableStateOf("") }
            var apps by remember { mutableStateOf(loadApps(this@MainActivity)) }
            val skin = skins.firstOrNull { it.name == selected } ?: skins.first()
            val bg by animateColorAsState(if (skin.dark) Color(0xFF101116) else Color(0xFFF2F3F7), label = "background")
            val fg = if (skin.dark) Color.White else Color(0xFF171923)
            val card = if (skin.dark) Color(0xFF20222B) else Color.White
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = bg) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, null, tint = skin.accent, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("SECOND SPACE", color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                Text("Твоё второе пространство", color = fg, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = showSkins, onClick = { showSkins = true }, label = { Text("Темы") })
                            FilterChip(selected = !showSkins, onClick = { showSkins = false; apps = loadApps(this@MainActivity) }, label = { Text("Приложения") })
                        }
                        if (showSkins) {
                            Text("ВЫБЕРИ ВИЗУАЛЬНЫЙ СТИЛЬ", color = fg.copy(alpha = .55f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            Spacer(Modifier.height(10.dp))
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(skins) { item ->
                                    val active = selected == item.name
                                    Card(
                                        modifier = Modifier.fillMaxWidth().clickable { selected = item.name; applied = false },
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = card),
                                        border = if (active) BorderStroke(2.dp, item.accent) else null
                                    ) {
                                        Column(Modifier.padding(12.dp)) {
                                            Box(Modifier.fillMaxWidth().height(64.dp).background(item.accent.copy(alpha = .16f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                                Text(item.name.take(1), color = item.accent, fontSize = 32.sp, fontWeight = FontWeight.Black)
                                                if (active) Icon(Icons.Default.Check, null, tint = item.accent, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp))
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(item.name, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text(item.maker, color = fg.copy(alpha = .55f), fontSize = 11.sp)
                                            Text(item.description, color = fg.copy(alpha = .72f), fontSize = 10.sp, lineHeight = 13.sp)
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = { prefs.edit().putString("skin", selected).apply(); applied = true },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = skin.accent, contentColor = Color.White)
                            ) { Text(if (applied) "Стиль сохранён: $selected" else "Применить $selected", fontWeight = FontWeight.Bold) }
                        } else {
                            Row(
                                Modifier.fillMaxWidth().background(card, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Search, null, tint = fg.copy(alpha = .55f))
                                Spacer(Modifier.width(8.dp))
                                BasicTextField(
                                    value = search, onValueChange = { search = it },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = fg, fontSize = 14.sp),
                                    decorationBox = { inner -> if (search.isEmpty()) Text("Поиск приложений", color = fg.copy(alpha = .45f)); inner() }
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("${apps.size} приложений на устройстве", color = fg.copy(alpha = .6f), fontSize = 12.sp)
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(apps.filter { it.label.contains(search, ignoreCase = true) }) { app ->
                                    Column(
                                        Modifier.fillMaxWidth().clickable { launchApp(app.packageName) }.padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        AndroidView(
                                            factory = { context -> ImageView(context).apply { setImageDrawable(app.icon); scaleType = ImageView.ScaleType.FIT_CENTER } },
                                            update = { it.setImageDrawable(app.icon) },
                                            modifier = Modifier.size(46.dp)
                                        )
                                        Spacer(Modifier.height(5.dp))
                                        Text(app.label, color = fg, fontSize = 10.sp, maxLines = 2, lineHeight = 12.sp)
                                    }
                                }
                            }
                            Text("Нажми на значок, чтобы открыть приложение.", color = fg.copy(alpha = .5f), fontSize = 10.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { requestHomeRole() }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                                Icon(Icons.Default.Home, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(5.dp)); Text("Домашний экран", fontSize = 11.sp)
                            }
                            OutlinedButton(onClick = { openWallpaperPicker() }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                                Icon(Icons.Default.Wallpaper, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(5.dp)); Text("Обои", fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text("Second Space — отдельный лаунчер. Системные панели Samsung остаются без изменений.", color = fg.copy(alpha = .45f), fontSize = 9.sp, lineHeight = 12.sp)
                    }
                }
            }
        }
    }

    private fun loadApps(context: Context): List<LaunchableApp> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return context.packageManager.queryIntentActivities(intent, 0)
            .map { info: ResolveInfo ->
                LaunchableApp(
                    info.loadLabel(context.packageManager).toString(),
                    info.activityInfo.packageName,
                    info.loadIcon(context.packageManager)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    private fun launchApp(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
    }

    private fun requestHomeRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                startActivity(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
            } else {
                startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
            }
        } else {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }
    }

    private fun openWallpaperPicker() {
        try {
            startActivity(Intent(Intent.ACTION_SET_WALLPAPER))
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        }
    }
}
