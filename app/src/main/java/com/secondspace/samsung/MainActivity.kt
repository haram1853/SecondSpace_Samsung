package com.secondspace.samsung

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.Settings
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class Skin(
    val name: String,
    val maker: String,
    val description: String,
    val accent: Color,
    val background: Color,
    val panel: Color,
    val foreground: Color,
    val iconRadius: Int,
    val columns: Int
)

private data class LaunchableApp(val label: String, val packageName: String, val icon: Drawable)

private val skins = listOf(
    Skin("HyperOS 4", "Xiaomi", "Крупные карточки и мягкие градиенты", Color(0xFF5798F5), Color(0xFF101722), Color(0xFF1D2A3A), Color.White, 22, 4),
    Skin("Nothing OS", "Nothing", "Чёрно-белый минимализм и красные акценты", Color(0xFFE84D4D), Color(0xFF080808), Color(0xFF1A1A1A), Color.White, 50, 4),
    Skin("ColorOS 17", "OPPO", "Мягкие поверхности и округлые иконки", Color(0xFF9A83F7), Color(0xFF171522), Color(0xFF292538), Color.White, 26, 4),
    Skin("Pixel UI", "Google", "Светлый Material-стиль", Color(0xFF6D9C83), Color(0xFFF0F2F5), Color.White, Color(0xFF20242B), 24, 4),
    Skin("One UI", "Samsung", "Просторная сетка и спокойные формы", Color(0xFF8295E8), Color(0xFF111522), Color(0xFF20283A), Color.White, 20, 4),
    Skin("OriginOS", "vivo", "Выразительные панели и виджеты", Color(0xFFE5A65A), Color(0xFF15191C), Color(0xFF252D32), Color.White, 18, 4)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("second_space", MODE_PRIVATE)
        setContent {
            var selectedName by remember { mutableStateOf(prefs.getString("skin", "HyperOS 4") ?: "HyperOS 4") }
            var settingsOpen by remember { mutableStateOf(false) }
            var quickPanelOpen by remember { mutableStateOf(false) }
            var query by remember { mutableStateOf("") }
            val apps by produceState(initialValue = emptyList<LaunchableApp>()) {
                value = withContext(Dispatchers.IO) { loadApps(this@MainActivity) }
            }
            val skin = skins.firstOrNull { it.name == selectedName } ?: skins.first()
            val animatedBackground by animateColorAsState(skin.background, label = "wallpaper")
            val filteredApps = remember(apps, query) {
                if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
            }

            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = animatedBackground) {
                    AnimatedContent(
                        targetState = settingsOpen,
                        transitionSpec = {
                            if (targetState) {
                                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it / 4 } + fadeOut())
                            } else {
                                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { it / 3 } + fadeOut())
                            }
                        },
                        label = "workspace-screen"
                    ) { showSettings ->
                        if (showSettings) {
                            SettingsScreen(selectedName, { selectedName = it; prefs.edit().putString("skin", it).apply() }) {
                                settingsOpen = false
                            }
                        } else {
                            WorkspaceScreen(
                                skin = skin,
                                apps = filteredApps,
                                query = query,
                                onQuery = { query = it },
                                onSettings = { settingsOpen = true },
                                onQuickPanel = { quickPanelOpen = true },
                                onExit = { exitToSamsungHome() },
                                onLaunch = { launchApp(it) }
                            )
                        }
                    }
                    if (quickPanelOpen && !settingsOpen) {
                        QuickPanelDialog(
                            skin = skin,
                            onDismiss = { quickPanelOpen = false },
                            onOpenSettings = { action -> openSystemSettings(action) }
                        )
                    }
                }
            }
        }
    }

    private fun loadApps(context: Context): List<LaunchableApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return context.packageManager.queryIntentActivities(intent, 0)
            .asSequence()
            .map { info: ResolveInfo ->
                LaunchableApp(info.loadLabel(context.packageManager).toString(), info.activityInfo.packageName, info.loadIcon(context.packageManager))
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun launchApp(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
    }

    private fun openSystemSettings(action: String) {
        try {
            startActivity(Intent(action))
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun exitToSamsungHome() {
        val samsungHome = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_HOME)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(samsungHome)
        } catch (_: Exception) {
            finish()
        }
    }
}

@Composable
private fun WorkspaceScreen(
    skin: Skin,
    apps: List<LaunchableApp>,
    query: String,
    onQuery: (String) -> Unit,
    onSettings: () -> Unit,
    onQuickPanel: () -> Unit,
    onExit: () -> Unit,
    onLaunch: (String) -> Unit
) {
    var appDrawerOpen by remember(skin.name) { mutableStateOf(false) }
    val panelShape = RoundedCornerShape(if (skin.name == "Nothing OS") 12.dp else 26.dp)
    Column(Modifier.fillMaxSize().background(skin.background).padding(horizontal = 18.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SECOND SPACE", color = skin.foreground.copy(alpha = .62f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(if (appDrawerOpen) "Приложения" else skin.name, color = skin.foreground, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.size(44.dp).clip(CircleShape).background(skin.panel).clickable(onClick = onQuickPanel), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.GridView, contentDescription = "Центр управления", tint = skin.accent)
            }
            Spacer(Modifier.width(9.dp))
            Box(Modifier.size(44.dp).clip(CircleShape).background(skin.panel).clickable(onClick = onSettings), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Tune, contentDescription = "Настройки Second Space", tint = skin.accent)
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier.weight(1f).fillMaxWidth()
                .pointerInput(appDrawerOpen) {
                    var dragTotal = 0f
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragTotal < -75f) appDrawerOpen = true
                            if (dragTotal > 75f) {
                                if (appDrawerOpen) appDrawerOpen = false else onQuickPanel()
                            }
                            dragTotal = 0f
                        },
                        onVerticalDrag = { change, amount ->
                            dragTotal += amount
                            change.consume()
                        }
                    )
                }
        ) {
            AnimatedContent(
                targetState = appDrawerOpen,
                transitionSpec = {
                    (slideInHorizontally { it / 5 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 5 } + fadeOut())
                },
                label = "home-and-app-drawer"
            ) { drawer ->
                if (!drawer) {
                    SkinHomeScreen(
                        skin = skin,
                        apps = apps,
                        onOpenApps = { appDrawerOpen = true },
                        onSettings = onSettings,
                        onQuickPanel = onQuickPanel,
                        onLaunch = onLaunch
                    )
                } else {
                    Column(Modifier.fillMaxSize()) {
                        Row(
                            Modifier.fillMaxWidth().clip(panelShape).background(skin.panel).padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = skin.foreground.copy(alpha = .6f))
                            Spacer(Modifier.width(9.dp))
                            BasicTextField(
                                value = query,
                                onValueChange = onQuery,
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(color = skin.foreground, fontSize = 14.sp),
                                decorationBox = { inner ->
                                    if (query.isEmpty()) Text("Найти приложение", color = skin.foreground.copy(alpha = .45f), fontSize = 14.sp)
                                    inner()
                                }
                            )
                            if (query.isNotEmpty()) {
                                Text("×", color = skin.foreground, fontSize = 21.sp, modifier = Modifier.clickable { onQuery("") })
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("ВСЕ ПРИЛОЖЕНИЯ · ${apps.size}", color = skin.foreground.copy(alpha = .58f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(8.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(skin.columns),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(apps, key = { it.packageName }) { app ->
                                Column(
                                    Modifier.fillMaxWidth().animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                                        .clickable { onLaunch(app.packageName) }.padding(vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(Modifier.size(58.dp).clip(RoundedCornerShape(skin.iconRadius.dp)).background(skin.panel), contentAlignment = Alignment.Center) {
                                        AndroidView(
                                            factory = { context -> ImageView(context).apply { scaleType = ImageView.ScaleType.FIT_CENTER } },
                                            update = { it.setImageDrawable(app.icon) },
                                            modifier = Modifier.size(43.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(app.label, color = skin.foreground, fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(skin.panel).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(if (skin.name == "Nothing OS") 12.dp else 16.dp))
                    .background(skin.accent).clickable(onClick = onExit),
                contentAlignment = Alignment.Center
            ) {
                Text("S", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("Second Space", color = skin.foreground, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(if (appDrawerOpen) "Свайп вниз — домой" else "Свайп вверх — приложения", color = skin.foreground.copy(alpha = .55f), fontSize = 10.sp)
            }
            Icon(
                Icons.Default.Apps,
                contentDescription = "Открыть приложения",
                tint = skin.accent,
                modifier = Modifier.size(28.dp).clickable { appDrawerOpen = !appDrawerOpen }
            )
        }
    }
}

@Composable
private fun SkinHomeScreen(
    skin: Skin,
    apps: List<LaunchableApp>,
    onOpenApps: () -> Unit,
    onSettings: () -> Unit,
    onQuickPanel: () -> Unit,
    onLaunch: (String) -> Unit
) {
    val ink = skin.foreground
    val muted = ink.copy(alpha = .62f)
    val desktopApps = apps.take(if (skin.name == "Nothing OS") 6 else 8)
    Column(Modifier.fillMaxSize().padding(top = 4.dp)) {
        when (skin.name) {
            "HyperOS 4" -> {
                Text("ПЯТНИЦА · МОЁ ПРОСТРАНСТВО", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(skin.panel).clickable(onClick = onQuickPanel).padding(20.dp)) {
                    Text("Добро пожаловать", color = muted, fontSize = 13.sp)
                    Text("Твой день начинается здесь", color = ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniPill("УПРАВЛЕНИЕ", skin.accent, Color.White)
                        MiniPill("ВИДЖЕТЫ", skin.accent.copy(alpha = .55f), ink)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("ИЗБРАННОЕ", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                DesktopApps(desktopApps, skin, 4, onLaunch)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    HomeTile("Все приложения", "Открыть список", skin, Modifier.weight(1f), onOpenApps)
                    HomeTile("Настройки", "Изменить стиль", skin, Modifier.weight(1f), onSettings)
                }
            }
            "Nothing OS" -> {
                Text("NOTHING / SECOND SPACE", color = muted, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))
                Text("MAKE IT\nYOUR SPACE.", color = ink, fontSize = 35.sp, lineHeight = 38.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(skin.accent))
                    Spacer(Modifier.width(8.dp))
                    Text("ТВОИ ПРИЛОЖЕНИЯ", color = muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
                Spacer(Modifier.height(18.dp))
                DesktopApps(desktopApps, skin, 3, onLaunch)
                Spacer(Modifier.height(12.dp))
                HomeTile("ALL APPS  ↗", "Полный список приложений", skin, Modifier.fillMaxWidth(), onOpenApps)
                Spacer(Modifier.height(9.dp))
                HomeTile("CONTROL CENTER", "Настройки и подключения", skin, Modifier.fillMaxWidth(), onQuickPanel)
            }
            "ColorOS 17" -> {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(skin.panel).padding(20.dp)) {
                    Text("Добро пожаловать", color = muted, fontSize = 13.sp)
                    Text("Твоё пространство", color = ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(13.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniPill("SMART SPACE", skin.accent, Color.White)
                        MiniPill("17.0", skin.accent.copy(alpha = .45f), ink)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("ЧАСТО ИСПОЛЬЗУЕМЫЕ", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                DesktopApps(desktopApps, skin, 4, onLaunch)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    HomeTile("Все приложения", "Библиотека", skin, Modifier.weight(1f), onOpenApps)
                    HomeTile("Персонализация", "Оформление", skin, Modifier.weight(1f), onSettings)
                }
            }
            "Pixel UI" -> {
                Text("AT A GLANCE", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.height(10.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(skin.panel).padding(21.dp)) {
                    Text("С возвращением", color = muted, fontSize = 13.sp)
                    Text("Твой Android.\nТвои правила.", color = ink, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("Поиск · Приложения · Настройки", color = muted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(14.dp))
                DesktopApps(desktopApps, skin, 4, onLaunch)
                Spacer(Modifier.height(12.dp))
                HomeTile("Все приложения  →", "Открыть библиотеку", skin, Modifier.fillMaxWidth(), onOpenApps)
            }
            "One UI" -> {
                Spacer(Modifier.height(14.dp))
                Text("Главная", color = ink, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text("Всё важное — внизу и под рукой", color = muted, fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(skin.panel).padding(18.dp)) {
                    Text("Избранные приложения", color = ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    DesktopApps(desktopApps, skin, 4, onLaunch)
                }
                Spacer(Modifier.height(12.dp))
                HomeTile("Все приложения", "Проведи вверх или нажми сюда", skin, Modifier.fillMaxWidth(), onOpenApps)
                Spacer(Modifier.height(9.dp))
                HomeTile("Быстрая панель", "Подключения и устройство", skin, Modifier.fillMaxWidth(), onQuickPanel)
            }
            else -> {
                Text("ORIGIN SPACE", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(22.dp)).background(skin.panel).padding(14.dp)) {
                        Text("MY SPACE", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("Мой день", color = ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("Личная панель", color = muted, fontSize = 10.sp)
                    }
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(22.dp)).background(skin.accent).padding(14.dp).clickable(onClick = onQuickPanel)) {
                        Text("CONTROL", color = Color.White.copy(alpha = .8f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("Центр", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("Быстрые действия", color = Color.White.copy(alpha = .8f), fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("ПРИЛОЖЕНИЯ", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                DesktopApps(desktopApps, skin, 3, onLaunch)
                Spacer(Modifier.height(10.dp))
                HomeTile("Все приложения", "Открыть библиотеку", skin, Modifier.fillMaxWidth(), onOpenApps)
                Spacer(Modifier.height(9.dp))
                HomeTile("Параметры", "Персонализация", skin, Modifier.fillMaxWidth(), onSettings)
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Свайп вверх — открыть все приложения", color = muted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
    }
}

@Composable
private fun DesktopApps(
    apps: List<LaunchableApp>,
    skin: Skin,
    columns: Int,
    onLaunch: (String) -> Unit
) {
    val rows = apps.chunked(columns)
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        rows.forEach { rowApps ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowApps.forEach { app ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable { onLaunch(app.packageName) }.padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.size(52.dp).clip(RoundedCornerShape(skin.iconRadius.dp)).background(skin.panel),
                            contentAlignment = Alignment.Center
                        ) {
                            AndroidView(
                                factory = { context -> ImageView(context).apply { scaleType = ImageView.ScaleType.FIT_CENTER } },
                                update = { it.setImageDrawable(app.icon) },
                                modifier = Modifier.size(39.dp)
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(app.label, color = skin.foreground, fontSize = 9.sp, lineHeight = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                }
                repeat(columns - rowApps.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun HomeTile(
    title: String,
    subtitle: String,
    skin: Skin,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier.clip(RoundedCornerShape(if (skin.name == "Nothing OS") 14.dp else 24.dp))
            .background(skin.panel).clickable(onClick = onClick).padding(16.dp)
    ) {
        Text(title, color = skin.foreground, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = skin.foreground.copy(alpha = .58f), fontSize = 11.sp)
    }
}

@Composable
private fun MiniPill(label: String, color: Color, foreground: Color) {
    Box(Modifier.clip(CircleShape).background(color).padding(horizontal = 12.dp, vertical = 7.dp)) {
        Text(label, color = foreground, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}


@Composable
private fun QuickPanelDialog(
    skin: Skin,
    onDismiss: () -> Unit,
    onOpenSettings: (String) -> Unit
) {
    val actions = listOf(
        "Wi-Fi" to Settings.ACTION_WIFI_SETTINGS,
        "Bluetooth" to Settings.ACTION_BLUETOOTH_SETTINGS,
        "Экран" to Settings.ACTION_DISPLAY_SETTINGS,
        "Звук" to Settings.ACTION_SOUND_SETTINGS,
        "Батарея" to Settings.ACTION_BATTERY_SAVER_SETTINGS,
        "Все настройки" to Settings.ACTION_SETTINGS
    )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = skin.panel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ЦЕНТР УПРАВЛЕНИЯ", color = skin.foreground.copy(alpha = .58f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text("Быстрые действия", color = skin.foreground, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("×", color = skin.foreground, fontSize = 28.sp, modifier = Modifier.clickable(onClick = onDismiss))
                }
                Spacer(Modifier.height(18.dp))
                actions.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { (label, action) ->
                            Column(
                                Modifier.weight(1f).padding(bottom = 10.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(skin.background)
                                    .clickable { onDismiss(); onOpenSettings(action) }
                                    .padding(15.dp)
                            ) {
                                Text(label, color = skin.foreground, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("Открыть настройки", color = skin.foreground.copy(alpha = .55f), fontSize = 10.sp)
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Text(
                    "Переключатели открывают системные настройки Android. Это безопасный режим работы без Root.",
                    color = skin.foreground.copy(alpha = .55f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(selected: String, onSelect: (String) -> Unit, onBack: () -> Unit) {
    val selectedSkin = skins.firstOrNull { it.name == selected } ?: skins.first()
    Column(Modifier.fillMaxSize().background(selectedSkin.background).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = selectedSkin.foreground, modifier = Modifier.size(28.dp).clickable(onClick = onBack))
            Spacer(Modifier.width(12.dp))
            Text("Персонализация", color = selectedSkin.foreground, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text("Выбери оболочку — рабочий стол изменится сразу.", color = selectedSkin.foreground.copy(alpha = .65f), fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(skins, key = { it.name }) { item ->
                val active = item.name == selected
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(item.name) },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = item.panel),
                    border = if (active) BorderStroke(2.dp, item.accent) else null
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Box(Modifier.fillMaxWidth().height(78.dp).clip(RoundedCornerShape(17.dp)).background(item.background), contentAlignment = Alignment.Center) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                repeat(3) {
                                    Box(Modifier.size(20.dp).clip(RoundedCornerShape(item.iconRadius.dp)).background(item.accent.copy(alpha = .85f)))
                                }
                            }
                            if (active) Icon(Icons.Default.Check, contentDescription = "Выбрано", tint = item.accent, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp))
                        }
                        Spacer(Modifier.height(9.dp))
                        Text(item.name, color = item.foreground, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(item.maker, color = item.foreground.copy(alpha = .55f), fontSize = 11.sp)
                        Text(item.description, color = item.foreground.copy(alpha = .72f), fontSize = 10.sp, lineHeight = 13.sp)
                    }
                }
            }
        }
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = selectedSkin.accent, contentColor = Color.White)
        ) {
            Text("Готово · $selected", fontWeight = FontWeight.Bold)
        }
    }
}
