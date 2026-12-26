package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalAppColors
import java.util.Locale
import kotlin.math.ceil

private val trLocale = Locale("tr", "TR")

private fun parseTr(s: String): Double? =
    s.trim().replace(".", "").replace(',', '.').toDoubleOrNull()

private fun money(v: Double): String = String.format(trLocale, "%,.2f ₺", v)
private fun count(v: Double): String = String.format(trLocale, "%,d", v.toLong())

/**
 * Fason teklif için parça başı maliyet hesaplayıcı.
 * Aylık işçilik + ek giderler ÷ aylık üretilen adet = parça maliyeti;
 * teklif fiyatıyla karşılaştırıp kâr / zarar ve başa baş adedi gösterir.
 */
@Composable
fun PieceCostDialog(
    defaultWorkers: Int,
    defaultAvgSalary: Double,
    onDismiss: () -> Unit
) {
    val c = LocalAppColors.current
    var workers by remember { mutableStateOf(if (defaultWorkers > 0) defaultWorkers.toString() else "") }
    var salary by remember {
        mutableStateOf(if (defaultAvgSalary > 0) String.format(trLocale, "%.0f", defaultAvgSalary) else "")
    }
    var extra by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("26") }
    var perDay by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    val n = parseTr(workers)
    val s = parseTr(salary)
    val e = parseTr(extra) ?: 0.0
    val d = parseTr(days)
    val p = parseTr(perDay)
    val f = parseTr(price)

    val monthlyCost = if (n != null && s != null) n * s + e else null
    val monthlyPieces = if (d != null && p != null && d > 0 && p > 0) d * p else null
    val unitCost = if (monthlyCost != null && monthlyPieces != null) monthlyCost / monthlyPieces else null

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = c.background, modifier = Modifier.fillMaxSize().testTag("piece_cost_dialog")) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Parça maliyeti", style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
                        Text("Fason teklif vermeden önce hesaplayın", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("piece_cost_close")) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = c.textPrimary)
                    }
                }
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("İŞÇİLİK", style = MaterialTheme.typography.labelMedium, color = c.textSecondary, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumField("İşçi sayısı", workers, Modifier.weight(1f), KeyboardType.Number) { workers = it }
                        NumField("Ortalama maaş (₺)", salary, Modifier.weight(1.4f)) { salary = it }
                    }
                    NumField("Aylık ek gider: kira, elektrik vb. (₺)", extra, Modifier.fillMaxWidth()) { extra = it }
                    Spacer(Modifier.height(4.dp))
                    Text("ÜRETİM", style = MaterialTheme.typography.labelMedium, color = c.textSecondary, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumField("Günlük adet", perDay, Modifier.weight(1.3f), KeyboardType.Number) { perDay = it }
                        NumField("Ayda iş günü", days, Modifier.weight(1f), KeyboardType.Number) { days = it }
                    }
                    NumField("Teklif edilen parça fiyatı (₺)", price, Modifier.fillMaxWidth()) { price = it }

                    Spacer(Modifier.height(6.dp))
                    // Sonuç kartı — koyu bordo "etiket"
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(c.heroSurface)
                            .stitchedBorder(Color.White.copy(alpha = 0.25f), cornerRadius = 18.dp, inset = 5.dp)
                            .padding(20.dp)
                    ) {
                        Text("Parça başı maliyet", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                        Text(
                            unitCost?.let { money(it) } ?: "—",
                            color = Color.White,
                            style = MaterialTheme.typography.displayMedium,
                            modifier = Modifier.testTag("piece_cost_unit")
                        )
                        if (unitCost == null) {
                            Text(
                                "İşçi sayısı, maaş ve günlük adedi girin.",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            Spacer(Modifier.height(6.dp))
                            ResultLine("Aylık toplam gider", money(monthlyCost!!))
                            ResultLine("Aylık üretim", "${count(monthlyPieces!!)} adet")
                        }
                    }
                    if (unitCost != null && f != null && f > 0) {
                        val perPiece = f - unitCost
                        val monthly = perPiece * monthlyPieces!!
                        val good = perPiece >= 0
                        val breakEvenPerDay = ceil(monthlyCost!! / (f * d!!))
                        val tint = if (good) c.statusPresentFg else c.statusAbsentFg
                        val bg = if (good) c.statusPresentBg else c.statusAbsentBg
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(bg)
                                .padding(16.dp)
                                .testTag("piece_cost_verdict")
                        ) {
                            Text(
                                if (good) "Bu fiyat kâr bırakır" else "Bu fiyat zarar ettirir",
                                color = tint,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(Modifier.height(4.dp))
                            Text("Parça başı ${if (good) "kâr" else "zarar"}: ${money(kotlin.math.abs(perPiece))}", color = c.textPrimary, style = MaterialTheme.typography.bodyMedium)
                            Text("Aylık ${if (good) "kâr" else "zarar"}: ${money(kotlin.math.abs(monthly))}", color = c.textPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Başa baş için günde en az ${count(breakEvenPerDay)} adet çıkmalı", color = c.textSecondary, style = MaterialTheme.typography.bodySmall)
                            val minPrice = unitCost * 1.15
                            Text("%15 kâr için en az ${money(minPrice)} isteyin", color = c.textSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(
                        "Not: Maaşlar personel kayıtlarınızdan otomatik dolduruldu. Değiştirebilirsiniz; hiçbir şey kaydedilmez.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun NumField(
    label: String,
    value: String,
    modifier: Modifier,
    type: KeyboardType = KeyboardType.Decimal,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter { it.isDigit() || it == ',' || it == '.' }.take(12)) },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    )
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(value, color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
