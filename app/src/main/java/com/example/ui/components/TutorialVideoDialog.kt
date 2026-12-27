package com.example.ui.components

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import com.example.R
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import java.util.Locale

private data class VideoScene(
    val title: String,
    val narration: String,
    val minMs: Long,
    val accent: Color,
    val content: @Composable (progress: Float) -> Unit
)

private val VideoBgTop = Color(0xFF1C1C1E)
private val VideoBgBottom = Color(0xFF000000)
private val Neon = Color(0xFF2997FF)
private val Violet = Color(0xFF9FD0FF)
private val GreenOk = Color(0xFF3DDC84)
private val Orange = Color(0xFFFFB347)
private val RedAlert = Color(0xFFFF6B6B)
private val CardBg = Color(0x22FFFFFF)

private fun trNumber(n: Int): String = String.format(Locale("tr", "TR"), "%,d", n)

private fun easeOut(p: Float): Float {
    val x = p.coerceIn(0f, 1f)
    return 1f - (1f - x) * (1f - x) * (1f - x)
}

/** p değerinin [start, end] aralığındaki yerel ilerlemesi (0..1). */
private fun seg(p: Float, start: Float, end: Float): Float =
    ((p - start) / (end - start)).coerceIn(0f, 1f)

/**
 * Uygulama içi, sesli anlatımlı "nasıl kullanılır" videosu.
 * Kendiliğinden oynar; her sahne Türkçe seslendirilir ve hareketli bir canlandırma gösterir.
 */
@Composable
fun TutorialVideoDialog(
    onFinished: () -> Unit,
    onOpenGuide: () -> Unit
) {
    val context = LocalContext.current
    val scenes = remember { buildScenes() }

    var soundOn by remember { mutableStateOf(true) }
    var sceneIndex by remember { mutableIntStateOf(0) }
    var sceneElapsed by remember { mutableLongStateOf(0L) }
    var sceneEstimate by remember { mutableLongStateOf(4000L) }
    var totalElapsed by remember { mutableLongStateOf(0L) }
    var ended by remember { mutableStateOf(false) }
    var playKey by remember { mutableIntStateOf(0) }
    var volumeZero by remember { mutableStateOf(false) }
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    // Yapay zeka ile üretilmiş doğal Türkçe anlatım (her sahne için bir ses dosyası)
    val sceneAudio = remember {
        listOf(
            R.raw.tutorial_voice_0, R.raw.tutorial_voice_1, R.raw.tutorial_voice_2,
            R.raw.tutorial_voice_3, R.raw.tutorial_voice_4, R.raw.tutorial_voice_5,
            R.raw.tutorial_voice_7, R.raw.tutorial_voice_6
        )
    }
    val currentPlayer = remember { arrayOfNulls<MediaPlayer>(1) }

    LaunchedEffect(soundOn) {
        val v = if (soundOn) 1f else 0f
        runCatching { currentPlayer[0]?.setVolume(v, v) }
    }

    LaunchedEffect(sceneIndex, playKey) {
        val scene = scenes[sceneIndex]
        sceneElapsed = 0L
        var audioDone = false
        val player: MediaPlayer? = runCatching {
            MediaPlayer.create(context, sceneAudio[sceneIndex])
        }.getOrNull()
        currentPlayer[0] = player
        try {
            val audioMs = player?.duration?.toLong()?.takeIf { it > 0 } ?: 0L
            val estimate = if (player != null) maxOf(scene.minMs, audioMs + 300L)
            else maxOf(scene.minMs, scene.narration.length * 62L + 900L)
            sceneEstimate = estimate
            if (player != null) {
                player.setOnCompletionListener { audioDone = true }
                val v = if (soundOn) 1f else 0f
                player.setVolume(v, v)
                player.start()
            }
            while (true) {
                delay(50)
                sceneElapsed += 50
                totalElapsed += 50
                if (sceneElapsed % 500L == 0L) {
                    volumeZero = (audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 1) == 0
                }
                val done = sceneElapsed >= scene.minMs &&
                    (if (player != null) audioDone else sceneElapsed >= estimate)
                if (done || sceneElapsed > estimate * 2 + 4000) break
            }
        } finally {
            runCatching { player?.release() }
            if (currentPlayer[0] === player) currentPlayer[0] = null
        }
        if (sceneIndex < scenes.lastIndex) {
            delay(350)
            sceneIndex += 1
        } else {
            ended = true
        }
    }

    val canSkip = ended || totalElapsed >= 10_000L
    val progress = (sceneElapsed.toFloat() / sceneEstimate.toFloat()).coerceIn(0f, 1f)
    val scene = scenes[sceneIndex]

    Dialog(
        onDismissRequest = { if (canSkip) onFinished() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = canSkip,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(VideoBgTop, VideoBgBottom)))
                .stitchedBorder(Color(0x33FFFFFF), cornerRadius = 22.dp, inset = 8.dp)
                .testTag("tutorial_video_dialog")
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                // Hikâye tarzı ilerleme çubukları
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    scenes.indices.forEach { i ->
                        val fill = when {
                            i < sceneIndex -> 1f
                            i == sceneIndex -> if (ended) 1f else progress
                            else -> 0f
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0x33FFFFFF))
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(fill)
                                    .height(4.dp)
                                    .background(scene.accent)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${sceneIndex + 1} / ${scenes.size}",
                        color = Color(0xAAFFFFFF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = { soundOn = !soundOn },
                        shape = CircleShape,
                        color = Color(0x22FFFFFF),
                        modifier = Modifier.size(40.dp).testTag("tutorial_video_sound")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (soundOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = if (soundOn) "Sesi kapat" else "Sesi aç",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (canSkip && !ended) {
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = onFinished, modifier = Modifier.testTag("tutorial_video_skip")) {
                            Text("Geç", color = Color(0xAAFFFFFF), fontSize = 14.sp)
                        }
                    }
                }

                if (soundOn && volumeZero) {
                    Spacer(Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(14.dp), color = Color(0x33E9B949), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VolumeUp, null, tint = Neon, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Telefonun sesi kısık. Sesli anlatımı duymak için sesi açın.", color = Neon, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                AnimatedContent(
                    targetState = sceneIndex,
                    transitionSpec = { (fadeIn(tween(350)) + scaleIn(tween(350), initialScale = 0.94f)) togetherWith fadeOut(tween(200)) },
                    label = "scene_title"
                ) { idx ->
                    Text(
                        scenes[idx].title,
                        color = Color.White,
                        fontSize = 29.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = sceneIndex,
                        transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) },
                        label = "scene_body"
                    ) { idx ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            scenes[idx].content(if (idx == sceneIndex) (if (ended) 1f else progress) else 1f)
                        }
                    }
                }

                // Altyazı
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0x66000000),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        scene.narration,
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }

                if (sceneIndex == scenes.lastIndex) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onFinished,
                        colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("tutorial_video_start")
                    ) {
                        Text("Başlayalım", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = {
                            ended = false
                            totalElapsed = 0L
                            playKey += 1
                            sceneIndex = 0
                        }) {
                            Icon(Icons.Default.Replay, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tekrar izle", color = Color.White)
                        }
                        TextButton(onClick = onOpenGuide) {
                            Text("Adım adım rehber", color = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(34.dp))
            }
        }
    }
}

// ----------------------------------------------------------------------------------- Sahneler

private fun buildScenes(): List<VideoScene> = listOf(
    VideoScene(
        title = "Ay sonu maaş hesabı",
        narration = "Ay sonunda maaş hesabıyla saatlerce mi uğraşıyorsunuz? Bu uygulamayla o iş artık saniyeler sürüyor. Bir dakikada her şeyi göstereyim!",
        minMs = 4500,
        accent = Neon
    ) { p -> HookScene(p) },
    VideoScene(
        title = "Her sabah tek dokunuşla yoklama",
        narration = "Her sabah Yoklama sekmesine girin. Gelen işçiye dokunun ya da tek düğmeyle herkesi Geldi yapın. Dün izinli olan bugün de izinliyse, Dünkü gibi doldur düğmesi işinizi bitirir.",
        minMs = 6000,
        accent = GreenOk
    ) { p -> AttendanceScene(p) },
    VideoScene(
        title = "İşçileriniz cebinizde",
        narration = "Personel sekmesinden işçilerinizi ekleyin. Kartından tek dokunuşla arayın, WhatsApp'tan yazın ya da avans verin. Verdiğiniz avans maaştan kendiliğinden düşülür.",
        minMs = 6000,
        accent = Violet
    ) { p -> EmployeeScene(p) },
    VideoScene(
        title = "Maaş kendiliğinden hesaplanır",
        narration = "Maaşlar kendiliğinden hesaplanır. Devamsızlık, fazla mesai ve avans, hepsi içinde. Hesap makinesine gerek yok. Pusulayı işçinize WhatsApp'tan tek dokunuşla gönderin.",
        minMs = 6500,
        accent = Neon
    ) { p -> SalaryScene(p) },
    VideoScene(
        title = "Fason işler ve kârınız",
        narration = "Fason işlerinizi yazın, her gün kaç adet çıktığını girin. Teslim günü yaklaşınca ana sayfa sizi uyarır. Gelir, gider ve kârınızı her ay net görürsünüz.",
        minMs = 6500,
        accent = Orange
    ) { p -> BatchScene(p) },
    VideoScene(
        title = "Usta ve muhasebeci de bağlı",
        narration = "Ustanız kendi telefonundan yoklama alsın, muhasebeciniz hesapları görsün. Siz nerede olursanız olun, atölye cebinizde.",
        minMs = 5500,
        accent = Violet
    ) { p -> TeamScene(p) },
    VideoScene(
        title = "Atölyenizin yeni araçları",
        narration = "Yeni araçlar da hazır! Haftanın dokusu ile son yedi günün devamını tek bakışta görün. Makinenin bakım günü gelince uygulama sizi uyarır. Arızaları, siparişleri atölye defterine not edin. Ay sonunda ayın yıldızını görün, özeti tek dokunuşla paylaşın.",
        minMs = 7000,
        accent = Neon
    ) { p -> NewToolsScene(p) },
    VideoScene(
        title = "Hazırsınız!",
        narration = "Hepsi bu kadar! Şimdi ilk işçinizi ekleyin, yarın sabah ilk yoklamanızı alın. Kolay gelsin!",
        minMs = 4000,
        accent = Neon
    ) { p -> FinalScene(p) }
)

@Composable
private fun pulse(min: Float = 0.94f, max: Float = 1.06f, ms: Int = 650): Float {
    val t = rememberInfiniteTransition(label = "pulse")
    val v by t.animateFloat(
        initialValue = min,
        targetValue = max,
        animationSpec = infiniteRepeatable(tween(ms, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_value"
    )
    return v
}

@Composable
private fun HookScene(p: Float) {
    val s = pulse()
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier.size(110.dp).scale(s).clip(CircleShape).background(Color(0x33E9B949)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AccessTime, null, tint = Neon, modifier = Modifier.size(64.dp))
        }
        Spacer(Modifier.height(26.dp))
        val strike = seg(p, 0.08f, 0.28f)
        Box(contentAlignment = Alignment.Center) {
            Text(
                "3 SAAT",
                color = if (strike > 0.99f) Color(0x88FFFFFF) else Color.White,
                fontSize = 52.sp,
                fontWeight = FontWeight.Black,
                textDecoration = if (strike > 0.99f) TextDecoration.LineThrough else TextDecoration.None
            )
            if (strike in 0.01f..0.99f) {
                Canvas(Modifier.width(210.dp).height(60.dp)) {
                    drawLine(
                        RedAlert,
                        start = Offset(0f, size.height / 2),
                        end = Offset(size.width * strike, size.height / 2),
                        strokeWidth = 10f
                    )
                }
            }
        }
        val show = seg(p, 0.25f, 0.4f)
        if (show > 0f) {
            Spacer(Modifier.height(6.dp))
            Text(
                "3 SANİYE",
                color = Neon,
                fontSize = 60.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.scale(0.6f + 0.4f * easeOut(show) * s)
            )
        }
    }
}

@Composable
private fun AttendanceScene(p: Float) {
    val names = listOf("Ayşe Yılmaz", "Mehmet Kaya", "Fatma Demir", "Ali Çelik")
    val btnPulse = pulse(0.97f, 1.05f, 500)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        names.forEachIndexed { i, name ->
            val on = p > 0.12f + i * 0.14f
            val isLeave = i == 3
            val tint = if (!on) Color(0x55FFFFFF) else if (isLeave) Orange else GreenOk
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBg)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(Color(0x33FFFFFF)),
                    contentAlignment = Alignment.Center
                ) { Text(name.take(1), color = Color.White, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp))
                Text(name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                if (on) {
                    Text(if (isLeave) "İzinli" else "Geldi", color = tint, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.width(6.dp))
                }
                Icon(Icons.Default.CheckCircle, null, tint = tint, modifier = Modifier.size(26.dp).scale(if (on) 1f else 0.8f))
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .scale(if (p < 0.12f) btnPulse else 1f)
                .clip(RoundedCornerShape(18.dp))
                .background(if (p < 0.12f) GreenOk else Color(0x553DDC84))
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("✓  Tümünü Geldi yap", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .scale(if (p > 0.7f) btnPulse else 1f)
                .clip(RoundedCornerShape(18.dp))
                .border(2.dp, if (p > 0.7f) Neon else Color(0x44FFFFFF), RoundedCornerShape(18.dp))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("↺  Dünkü gibi doldur", color = if (p > 0.7f) Neon else Color(0xAAFFFFFF), fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun EmployeeScene(p: Float) {
    val active = (p * 3.2f).toInt().coerceIn(0, 2)
    val s = pulse(0.95f, 1.08f, 450)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardBg)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(54.dp).clip(CircleShape).background(Violet),
                contentAlignment = Alignment.Center
            ) { Text("A", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Ayşe Yılmaz", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Dikiş Hattı · Makineci", color = Color(0xAAFFFFFF), fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth()) {
            StatBlock("22", "gün geldi", GreenOk, Modifier.weight(1f))
            StatBlock("1", "gün gelmedi", RedAlert, Modifier.weight(1f))
            StatBlock("2", "kez geç", Orange, Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val items = listOf(
                Triple(Icons.Default.Call, "Ara", 0),
                Triple(Icons.Default.Sms, "WhatsApp", 1),
                Triple(Icons.Default.Payments, "Avans", 2)
            )
            items.forEach { (icon, label, idx) ->
                val on = idx == active
                Column(
                    Modifier
                        .weight(1f)
                        .scale(if (on) s else 1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (on) Neon else Color(0x22FFFFFF))
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(icon, null, tint = if (on) VideoBgTop else Color.White, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(label, color = if (on) VideoBgTop else Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatBlock(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, color = color, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text(label, color = Color(0xAAFFFFFF), fontSize = 12.sp)
    }
}

@Composable
private fun SalaryScene(p: Float) {
    val lines = listOf(
        Triple("Taban maaş", "28.000 ₺", Color.White),
        Triple("Devamsızlık (1 gün)", "−1.273 ₺", RedAlert),
        Triple("Fazla mesai", "+850 ₺", GreenOk),
        Triple("Avans", "−2.000 ₺", RedAlert)
    )
    val net = (25_577 * easeOut(seg(p, 0.55f, 0.85f))).toInt()
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardBg)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        lines.forEachIndexed { i, (label, value, color) ->
            if (p > 0.05f + i * 0.12f) {
                Row(Modifier.fillMaxWidth()) {
                    Text(label, color = Color(0xCCFFFFFF), fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Text(value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x33FFFFFF)))
        Text("NET MAAŞ", color = Color(0xAAFFFFFF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(
            "${trNumber(net)} ₺",
            color = Neon,
            fontSize = 46.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.scale(if (net >= 25_577) pulse(0.98f, 1.04f, 600) else 1f)
        )
        if (p > 0.85f) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1FA855))
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Sms, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ayşe'ye WhatsApp'tan gönder", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BatchScene(p: Float) {
    val fill = 0.72f * easeOut(seg(p, 0.05f, 0.45f))
    val produced = (5000 * fill).toInt()
    val blink = pulse(0.92f, 1.08f, 400)
    val profit = (48_500 * easeOut(seg(p, 0.6f, 0.9f))).toInt()
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CardBg)
                .padding(18.dp)
        ) {
            Text("LCW · Polo tişört", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)).background(Color(0x33FFFFFF))
            ) {
                Box(Modifier.fillMaxWidth(fill).height(14.dp).background(Brush.horizontalGradient(listOf(Orange, Neon))))
            }
            Spacer(Modifier.height(8.dp))
            Text("${trNumber(produced)} / 5.000 adet", color = Color(0xCCFFFFFF), fontSize = 15.sp)
            if (p > 0.4f) {
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier
                        .scale(blink)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x33FF6B6B))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, null, tint = RedAlert, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Teslime 2 gün kaldı!", color = RedAlert, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (p > 0.55f) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardBg)
                    .padding(18.dp)
            ) {
                Text("Bu ay kalan kâr", color = Color(0xAAFFFFFF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("${trNumber(profit)} ₺", color = GreenOk, fontSize = 40.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun NewToolsScene(p: Float) {
    // Haftanın dokusu: 4 işçi × 7 gün renkli hücre ızgarası, hücreler sırayla dolar
    val pattern = listOf(
        "GGGGGGG", "GGGLGGG", "GGDGGGI", "GGGGLGG"
    )
    val fillCells = (28 * easeOut(seg(p, 0.02f, 0.3f))).toInt()
    val days = listOf("Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pz")
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CardBg)
                .stitchedBorder(Color(0x44FFFFFF), cornerRadius = 18.dp, inset = 5.dp)
                .padding(16.dp)
        ) {
            Text("Haftanın dokusu", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                days.forEach { d ->
                    Text(d, color = Color(0xAAFFFFFF), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(4.dp))
            pattern.forEachIndexed { r, row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    row.forEachIndexed { c, ch ->
                        val shown = r * 7 + c < fillCells
                        val col = when (ch) {
                            'G' -> GreenOk
                            'L' -> Neon
                            'D' -> RedAlert
                            else -> Violet
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (shown) col else Color(0x22FFFFFF))
                        )
                    }
                }
            }
        }
        val items = listOf(
            Triple(Icons.Default.Engineering, "Overlok makinesi", "Bakıma 2 gün kaldı"),
            Triple(Icons.Default.Sms, "Atölye defteri", "Bugün 3 not: arıza, sipariş"),
            Triple(Icons.Default.CheckCircle, "Ayın yıldızı", "Hiç devamsızlık yok"),
        )
        items.forEachIndexed { i, (icon, title, sub) ->
            val a = easeOut(seg(p, 0.3f + i * 0.15f, 0.42f + i * 0.15f))
            if (a > 0f) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .scale(0.9f + 0.1f * a)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x33E9B949)),
                        contentAlignment = Alignment.Center
                    ) { Icon(icon, null, tint = Neon, modifier = Modifier.size(20.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(sub, color = Color(0xCCFFFFFF), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamScene(p: Float) {
    val draw = easeOut(seg(p, 0.1f, 0.6f))
    val s = pulse()
    Box(Modifier.fillMaxWidth().height(320.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height * 0.32f)
            val left = Offset(size.width * 0.2f, size.height * 0.78f)
            val right = Offset(size.width * 0.8f, size.height * 0.78f)
            listOf(left, right).forEach { target ->
                drawLine(
                    Neon,
                    start = center,
                    end = Offset(center.x + (target.x - center.x) * draw, center.y + (target.y - center.y) * draw),
                    strokeWidth = 8f
                )
            }
        }
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(30.dp))
            TeamBubble(Icons.Default.Person, "Siz", Neon, Modifier.scale(s))
            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                TeamBubble(Icons.Default.Engineering, "Usta", Orange, Modifier.scale(if (draw > 0.95f) 1f else 0.85f))
                TeamBubble(Icons.Default.Calculate, "Muhasebeci", Violet, Modifier.scale(if (draw > 0.95f) 1f else 0.85f))
            }
        }
    }
}

@Composable
private fun TeamBubble(icon: ImageVector, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            Modifier.size(84.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = VideoBgTop, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FinalScene(p: Float) {
    val s = pulse(0.92f, 1.1f, 700)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier.size(140.dp).scale(s).clip(CircleShape).background(Color(0x33E9B949)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = Neon, modifier = Modifier.size(96.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text(
            "1. İşçinizi ekleyin\n2. Sabah yoklama alın\n3. Ay sonu maaş hazır",
            color = Color.White,
            fontSize = 20.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.scale(0.9f + 0.1f * easeOut(seg(p, 0f, 0.3f)))
        )
    }
}