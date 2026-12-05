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
import androidx.compose.ui.graphics.Brush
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
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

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
                            SettingsScreen(
                                selected = selectedName,
                                onSelect = { selectedName = it; prefs.edit().putString("skin", it).apply() },
                                onSetDefaultHome = { openSystemSettings(Settings.ACTION_HOME_SETTINGS) },
                                onBack = { settingsOpen = false }
                            )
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
    var lockScreenOpen by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().pointerInput(appDrawerOpen, lockScreenOpen) {
            var dragTotal = 0f
            detectVerticalDragGestures(
                onDragEnd = {
                    if (dragTotal < -75f) {
                        if (lockScreenOpen) lockScreenOpen = false else appDrawerOpen = true
                    }
                    if (dragTotal > 75f && !lockScreenOpen) {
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
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                (slideInHorizontally { it / 5 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 5 } + fadeOut())
            },
            label = "desktop-and-app-drawer"
        ) { drawer ->
            if (!drawer) {
                SkinHomeScreen(
                    skin = skin,
                    apps = apps,
                    onOpenApps = { appDrawerOpen = true },
                    onSettings = onSettings,
                    onQuickPanel = onQuickPanel,
                    onLockScreen = { lockScreenOpen = true },
                    onExit = onExit,
                    onLaunch = onLaunch
                )
            } else {
                Column(Modifier.fillMaxSize().background(skin.background).padding(horizontal = 18.dp, vertical = 18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(skin.name.uppercase(), color = skin.foreground.copy(alpha = .55f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text("Приложения", color = skin.foreground, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("×", color = skin.foreground, fontSize = 30.sp, modifier = Modifier.clickable { appDrawerOpen = false })
                    }
                    Spacer(Modifier.height(15.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(if (skin.name == "Nothing OS") 12.dp else 24.dp))
                            .background(skin.panel).padding(horizontal = 14.dp, vertical = 13.dp),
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
                        if (query.isNotEmpty()) Text("×", color = skin.foreground, fontSize = 21.sp, modifier = Modifier.clickable { onQuery("") })
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("ВСЕ ПРИЛОЖЕНИЯ · ${apps.size}", color = skin.foreground.copy(alpha = .58f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(skin.columns),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(apps, key = { it.packageName }) { app ->
                            HomeAppIcon(app, skin, onLaunch)
                        }
                    }
                    Text("Свайп вниз — вернуться на рабочий стол", color = skin.foreground.copy(alpha = .5f), fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        if (lockScreenOpen) {
            LockScreenScreen(skin = skin)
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
    onLockScreen: () -> Unit,
    onExit: () -> Unit,
    onLaunch: (String) -> Unit
) {
    val ink = skin.foreground
    val muted = ink.copy(alpha = .66f)
    val now = LocalDateTime.now()
    val clock = now.format(DateTimeFormatter.ofPattern("HH:mm"))
    val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru"))).replaceFirstChar { it.uppercase() }
    val dockApps = apps.take(4)
    val homeApps = apps.drop(4).take(16)
    val wallpaper = when (skin.name) {
        "HyperOS 4" -> listOf(Color(0xFF132D49), Color(0xFF101722), Color(0xFF25334C))
        "Nothing OS" -> listOf(Color(0xFF101010), Color(0xFF050505), Color(0xFF1A1A1A))
        "ColorOS 17" -> listOf(Color(0xFF362C54), Color(0xFF171522), Color(0xFF30233D))
        "Pixel UI" -> listOf(Color(0xFFDCE9E1), Color(0xFFF0F2F5), Color(0xFFDDE4EF))
        "One UI" -> listOf(Color(0xFF28375C), Color(0xFF111522), Color(0xFF242C43))
        else -> listOf(Color(0xFF4A3828), Color(0xFF15191C), Color(0xFF26353A))
    }
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(wallpaper)).padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("SECOND SPACE", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
            Text("●  ●  ▰", color = muted, fontSize = 10.sp)
            Spacer(Modifier.width(10.dp))
            Text("▣", color = ink, fontSize = 17.sp, modifier = Modifier.clickable(onClick = onLockScreen))
            Spacer(Modifier.width(10.dp))
            Text("⋮", color = ink, fontSize = 22.sp, modifier = Modifier.clickable(onClick = onExit))
        }
        Spacer(Modifier.height(12.dp))
        when (skin.name) {
            "Nothing OS" -> {
                Text(clock, color = ink, fontSize = 58.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
                Text(date.uppercase(), color = muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(13.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(skin.accent))
                    Spacer(Modifier.width(8.dp))
                    Text("NOTHING SPACE  /  YOUR DEVICE", color = muted, fontSize = 9.sp, letterSpacing = 1.sp)
                }
            }
            "Pixel UI" -> {
                Text(clock, color = ink, fontSize = 55.sp, fontWeight = FontWeight.Normal, letterSpacing = (-2).sp)
                Text(date, color = ink.copy(alpha = .75f), fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White.copy(alpha = .72f)).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("At a glance", color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Здесь будут важные события и информация", color = ink.copy(alpha = .65f), fontSize = 10.sp)
                    }
                    Icon(Icons.Default.Tune, contentDescription = "Настройки", tint = skin.accent, modifier = Modifier.clickable(onClick = onSettings))
                }
            }
            "One UI" -> {
                Text(clock, color = ink, fontSize = 54.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
                Text(date, color = muted, fontSize = 14.sp)
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(skin.panel.copy(alpha = .88f)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Добро пожаловать", color = muted, fontSize = 11.sp)
                        Text("Твой Galaxy", color = ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("⚙", color = skin.accent, fontSize = 23.sp, modifier = Modifier.clickable(onClick = onSettings))
                }
            }
            "HyperOS 4" -> {
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Text(clock, color = ink, fontSize = 52.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
                        Text(date, color = muted, fontSize = 12.sp)
                    }
                    Text("☀", color = Color(0xFFFFD18B), fontSize = 35.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(skin.panel.copy(alpha = .9f)).padding(15.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("МОЁ ПРОСТРАНСТВО", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("Всё под рукой", color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("⌁", color = skin.accent, fontSize = 27.sp, modifier = Modifier.clickable(onClick = onQuickPanel))
                }
            }
            "ColorOS 17" -> {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(skin.panel.copy(alpha = .9f)).padding(17.dp)) {
                    Text(date.uppercase(), color = muted, fontSize = 9.sp, letterSpacing = 1.sp)
                    Text(clock, color = ink, fontSize = 48.sp, fontWeight = FontWeight.Light)
                    Text("Твоё пространство готово", color = muted, fontSize = 11.sp)
                }
            }
            else -> {
                Text("ORIGIN SPACE", color = muted, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(clock, color = ink, fontSize = 48.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Column(Modifier.clip(RoundedCornerShape(18.dp)).background(skin.accent).clickable(onClick = onQuickPanel).padding(12.dp)) {
                        Text("CONTROL", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("Центр", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(date, color = muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        when (skin.name) {
            "Nothing OS" -> Text("APPLICATIONS  /  01—16", color = muted, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            "One UI" -> Text("Избранное", color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            "Pixel UI" -> Text("Избранные приложения", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            "OriginOS" -> Text("MY APPLICATIONS", color = muted, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            else -> Text("ПРИЛОЖЕНИЯ", color = muted, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (skin.name == "Nothing OS") 3 else 4),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (skin.name == "Nothing OS") 17.dp else 13.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            items(homeApps, key = { it.packageName }) { app -> HomeAppIcon(app, skin, onLaunch) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { index ->
                Box(Modifier.padding(horizontal = 3.dp).size(if (index == 0) 6.dp else 4.dp).clip(CircleShape).background(if (index == 0) skin.accent else muted.copy(alpha = .4f)))
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(if (skin.name == "Nothing OS") 18.dp else 28.dp))
                .background(skin.panel.copy(alpha = .94f)).padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.forEach { app -> DockAppIcon(app, skin, onLaunch) }
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(if (skin.name == "Nothing OS") 14.dp else 18.dp))
                    .background(skin.accent).clickable(onClick = onOpenApps),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Apps, contentDescription = "Все приложения", tint = Color.White, modifier = Modifier.size(25.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Second Space · ${skin.name}", color = muted, fontSize = 9.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("▣", color = muted, fontSize = 15.sp, modifier = Modifier.clickable(onClick = onLockScreen).padding(horizontal = 9.dp))
                Text("⚙", color = muted, fontSize = 16.sp, modifier = Modifier.clickable(onClick = onSettings).padding(horizontal = 9.dp))
                Text("⌄", color = muted, fontSize = 18.sp, modifier = Modifier.clickable(onClick = onQuickPanel).padding(horizontal = 9.dp))
            }
        }
    }
}

@Composable
private fun LockScreenScreen(skin: Skin) {
    val now = LocalDateTime.now()
    val clock = now.format(DateTimeFormatter.ofPattern("HH:mm"))
    val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru")))
        .replaceFirstChar { it.uppercase() }
    val lockWallpaper = when (skin.name) {
        "Nothing OS" -> listOf(Color(0xFF090909), Color(0xFF252525), Color(0xFF080808))
        "Pixel UI" -> listOf(Color(0xFFB8D0C2), Color(0xFF657D8D), Color(0xFF263B4B))
        "One UI" -> listOf(Color(0xFF526B9D), Color(0xFF202D4C), Color(0xFF101522))
        "ColorOS 17" -> listOf(Color(0xFF7967A8), Color(0xFF302747), Color(0xFF171522))
        "HyperOS 4" -> listOf(Color(0xFF3977A8), Color(0xFF1C3555), Color(0xFF101722))
        else -> listOf(Color(0xFF92704C), Color(0xFF34464A), Color(0xFF15191C))
    }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(lockWallpaper)).padding(horizontal = 26.dp, vertical = 34.dp)
    ) {
        Column(
            Modifier.align(Alignment.TopCenter).padding(top = 76.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("SECOND SPACE", color = Color.White.copy(alpha = .68f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Spacer(Modifier.height(18.dp))
            Text(clock, color = Color.White, fontSize = 82.sp, fontWeight = FontWeight.Light, letterSpacing = (-4).sp)
            Text(date, color = Color.White.copy(alpha = .88f), fontSize = 15.sp)
        }
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(3) {
                    Box(Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = .16f)))
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("ПРОВЕДИ ВВЕРХ, ЧТОБЫ ОТКРЫТЬ", color = Color.White.copy(alpha = .82f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(9.dp))
            Box(Modifier.width(42.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = .82f)))
        }
    }
}

@Composable
private fun HomeAppIcon(app: LaunchableApp, skin: Skin, onLaunch: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { onLaunch(app.packageName) }.padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(54.dp).clip(RoundedCornerShape(skin.iconRadius.dp)).background(skin.panel.copy(alpha = .94f)),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { context -> ImageView(context).apply { scaleType = ImageView.ScaleType.FIT_CENTER } },
                update = { it.setImageDrawable(app.icon) },
                modifier = Modifier.size(42.dp)
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(app.label, color = skin.foreground, fontSize = 9.sp, lineHeight = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DockAppIcon(app: LaunchableApp, skin: Skin, onLaunch: (String) -> Unit) {
    Box(
        Modifier.size(48.dp).clip(RoundedCornerShape(skin.iconRadius.dp)).clickable { onLaunch(app.packageName) },
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { context -> ImageView(context).apply { scaleType = ImageView.ScaleType.FIT_CENTER } },
            update = { it.setImageDrawable(app.icon) },
            modifier = Modifier.size(43.dp)
        )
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
private fun SettingsScreen(
    selected: String,
    onSelect: (String) -> Unit,
    onSetDefaultHome: () -> Unit,
    onBack: () -> Unit
) {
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
            onClick = onSetDefaultHome,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = selectedSkin.panel, contentColor = selectedSkin.foreground)
        ) {
            Text("Сделать Second Space главным экраном", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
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
