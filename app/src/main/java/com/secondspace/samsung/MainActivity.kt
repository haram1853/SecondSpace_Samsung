package com.secondspace.samsung

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Skin(val name: String, val maker: String, val description: String, val accent: Color, val dark: Boolean)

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
            val skin = skins.first { it.name == selected }
            val bg by animateColorAsState(if (skin.dark) Color(0xFF101116) else Color(0xFFF2F3F7), label = "background")
            val fg = if (skin.dark) Color.White else Color(0xFF171923)
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = bg) {
                    Column(Modifier.fillMaxSize().padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, null, tint = skin.accent, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("SECOND SPACE", color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                Text("Твоё второе пространство", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Выбери интерфейс для своего Samsung", color = fg.copy(alpha = .68f), fontSize = 14.sp)
                        Spacer(Modifier.height(20.dp))
                        Text("ДОСТУПНЫЕ ОБОЛОЧКИ", color = fg.copy(alpha = .55f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(12.dp))
                        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(skins) { item ->
                                val active = selected == item.name
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable { selected = item.name; applied = false },
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (skin.dark) Color(0xFF20222B) else Color.White),
                                    border = if (active) androidx.compose.foundation.BorderStroke(2.dp, item.accent) else null
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        Box(Modifier.fillMaxWidth().height(78.dp).background(item.accent.copy(alpha = .16f), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                                            Text(item.name.take(1), color = item.accent, fontSize = 36.sp, fontWeight = FontWeight.Black)
                                            if (active) Icon(Icons.Default.Check, null, tint = item.accent, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp))
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(item.name, color = fg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(item.maker, color = fg.copy(alpha = .55f), fontSize = 12.sp)
                                        Spacer(Modifier.height(5.dp))
                                        Text(item.description, color = fg.copy(alpha = .72f), fontSize = 11.sp, lineHeight = 15.sp)
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = {
                                prefs.edit().putString("skin", selected).apply()
                                applied = true
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = skin.accent, contentColor = Color.White)
                        ) {
                            Text(if (applied) "Выбрано: $selected" else "Выбрать $selected", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Демо-версия • Не заменяет системную прошивку или шторку One UI", color = fg.copy(alpha = .48f), fontSize = 10.sp, lineHeight = 14.sp)
                    }
                }
            }
        }
    }
}
