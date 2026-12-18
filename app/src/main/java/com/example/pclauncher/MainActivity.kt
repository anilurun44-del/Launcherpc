package com.example.pclauncher

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppItem(val label: String, val intent: Intent, val icon: ImageBitmap)

enum class Mode(val label: String) {
    FULL("Tam"), LEFT("Sol"), RIGHT("Sağ"), FLOAT("Yüzen")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Desktop() }
    }
}

fun loadApps(ctx: Context): List<AppItem> {
    val pm = ctx.packageManager
    val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(query, 0)
        .filter { it.activityInfo.packageName != ctx.packageName }
        .map { ri ->
            val i = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(ri.activityInfo.packageName, ri.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            AppItem(ri.loadLabel(pm).toString(), i, ri.loadIcon(pm).toBitmap(96, 96).asImageBitmap())
        }
        .sortedBy { it.label.lowercase() }
}

fun launchApp(ctx: Context, app: AppItem, mode: Mode) {
    val dm = ctx.resources.displayMetrics
    val w = dm.widthPixels
    val h = dm.heightPixels - (48 * dm.density).toInt()
    val opts = ActivityOptions.makeBasic()
    val bounds = when (mode) {
        Mode.FULL -> null
        Mode.LEFT -> Rect(0, 0, w / 2, h)
        Mode.RIGHT -> Rect(w / 2, 0, w, h)
        Mode.FLOAT -> Rect(w / 8, h / 8, w * 7 / 8, h * 7 / 8)
    }
    if (bounds != null) opts.setLaunchBounds(bounds)
    try {
        ctx.startActivity(app.intent, opts.toBundle())
    } catch (e: Exception) {
        Toast.makeText(ctx, "Açılamadı: ${app.label}", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun Desktop() {
    val ctx = LocalContext.current
    val apps = remember { loadApps(ctx) }
    var mode by remember { mutableStateOf(Mode.FULL) }
    val time by produceState("") {
        val f = SimpleDateFormat("HH:mm", Locale.getDefault())
        while (true) { value = f.format(Date()); delay(10_000) }
    }

    Column(Modifier.fillMaxSize().background(Color(0x33000000))) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(84.dp),
            modifier = Modifier.weight(1f).fillMaxWidth().padding(8.dp)
        ) {
            items(apps) { app ->
                Column(
                    Modifier.padding(6.dp).clip(RoundedCornerShape(10.dp))
                        .clickable { launchApp(ctx, app, mode) }.padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(app.icon, app.label, Modifier.size(48.dp))
                    Text(app.label, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().height(48.dp).background(Color(0xE61E1E2E)).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pencere:", color = Color.LightGray, fontSize = 12.sp)
            Spacer(Modifier.width(8.dp))
            Mode.values().forEach { m ->
                Text(
                    m.label,
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(end = 6.dp).clip(RoundedCornerShape(8.dp))
                        .background(if (m == mode) Color(0xFF3B82F6) else Color(0xFF3A3A4A))
                        .clickable { mode = m }.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Text(time, color = Color.White, fontSize = 14.sp)
        }
    }
}
