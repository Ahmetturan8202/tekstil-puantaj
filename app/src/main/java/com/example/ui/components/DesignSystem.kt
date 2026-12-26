package com.example.ui.components

import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CardShape
import com.example.ui.theme.ChipShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape

// =============================================================================
// "Nova" bileşen kütüphanesi (2027)
// Çizgisiz tonal yüzeyler, büyük yuvarlaklar, hap butonlar, canlı vurgular.
// =============================================================================

/** Temel kart: çizgisiz tonal yüzey, 26dp köşe. Basınca hafifçe küçülür. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = CardShape,
    containerColor: Color = LocalAppColors.current.surfaceContainer,
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.97f else 1f,
        animationSpec = tween(140),
        label = "app_card_press"
    )
    val m = modifier.graphicsLayer { scaleX = scale; scaleY = scale }
    // Kadife: açık temada kağıt kart hissi için ince kenar çizgisi
    val c = LocalAppColors.current
    val border = border ?: if (!c.isDark && containerColor == c.surfaceContainer) BorderStroke(1.dp, c.outlineVariant) else null
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = m,
            shape = shape,
            color = containerColor,
            border = border,
            shadowElevation = shadowElevation,
            interactionSource = interactionSource
        ) { Column(Modifier.padding(contentPadding), content = content) }
    } else {
        Surface(
            modifier = m,
            shape = shape,
            color = containerColor,
            border = border,
            shadowElevation = shadowElevation
        ) { Column(Modifier.padding(contentPadding), content = content) }
    }
}

/** KPI kutusu (bento): yuvarlak ikon rozeti + iri değer + etiket. */
@Composable
fun KpiTile(
    value: String,
    label: String,
    icon: ImageVector,
    accentColor: Color,
    badgeContainerColor: Color,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalAppColors.current.surfaceContainer,
    trendText: String? = null,
    trendFgColor: Color = accentColor,
    trendBgColor: Color = badgeContainerColor,
    isHeroValue: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val c = LocalAppColors.current
    AppCard(modifier = modifier, onClick = onClick, containerColor = containerColor, contentPadding = PaddingValues(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(badgeContainerColor),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = accentColor, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.weight(1f))
            if (!trendText.isNullOrBlank()) {
                Text(
                    trendText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = trendFgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clip(PillShape).background(trendBgColor).padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            value,
            style = if (isHeroValue) MaterialTheme.typography.displayMedium else MaterialTheme.typography.displaySmall,
            color = c.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Durum etiketi: tam yuvarlak hap. Tıklanabilir sürümü 48dp dokunma alanına tamamlanır. */
@Composable
fun StatusPill(
    label: String,
    fgColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    icon: ImageVector? = null,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val bg = if (selected) fgColor else bgColor
    val fg = if (selected) LocalAppColors.current.background else fgColor
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 40.dp),
            shape = PillShape,
            color = bg
        ) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, content = content)
        }
    } else {
        Surface(modifier = modifier, shape = PillShape, color = bg) {
            Row(Modifier.padding(horizontal = 11.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, content = content)
        }
    }
}

/** Bölüm başlığı: kalın başlık + sağda hap şeklinde aksiyon. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val c = LocalAppColors.current
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (!actionText.isNullOrBlank() && onActionClick != null) {
            Text(
                actionText,
                style = MaterialTheme.typography.labelLarge,
                color = c.onPrimaryContainer,
                maxLines = 1,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(PillShape)
                    .background(c.primaryContainer)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }
    }
}

/** Ana aksiyon butonu: tam yuvarlak hap, 52dp. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = LocalAppColors.current.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ),
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 14.dp)
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 52.dp),
        enabled = enabled,
        shape = PillShape,
        colors = colors,
        contentPadding = contentPadding
    ) {
        if (icon != null) {
            Icon(icon, null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Boş durum: büyük gradyan daire + başlık + açıklama. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val c = LocalAppColors.current
    AppCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(68.dp).clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(c.heroSurface, c.heroSurfaceEnd))),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = c.onHeroSurface, modifier = Modifier.size(30.dp)) }
            Spacer(Modifier.height(16.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, textAlign = TextAlign.Center)
            if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                Spacer(Modifier.height(18.dp))
                PillButton(text = actionLabel, onClick = onActionClick)
            }
        }
    }
}

/** Yüklenme iskeleti. */
@Composable
fun ShimmerCardSkeleton(modifier: Modifier = Modifier, height: Dp = 96.dp) {
    val c = LocalAppColors.current
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(0f, 1000f, infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart), label = "shimmer_x")
    val brush = Brush.linearGradient(
        listOf(c.surfaceContainer, c.surfaceContainerHigh, c.surfaceContainer),
        start = Offset(x - 200f, x - 200f),
        end = Offset(x, x)
    )
    Box(modifier.fillMaxWidth().height(height).clip(CardShape).background(brush))
}

/**
 * Hero yüzeyi (Kadife): koyu bordo gradyan + hafif "dimi" (twill) dokusu +
 * kenardan içeride kesikli "dikiş" çizgisi. Panelin ana kartı ve ekran üstleri için.
 */
@Composable
fun HeroSurface(
    modifier: Modifier = Modifier,
    shape: Shape = com.example.ui.theme.HeroCardShape,
    contentPadding: PaddingValues = PaddingValues(22.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val c = LocalAppColors.current
    Column(
        modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(c.heroSurface, c.heroSurfaceEnd), start = Offset(0f, 0f), end = Offset(900f, 700f)))
            .drawBehind {
                // Dimi dokusu: çok hafif çapraz iplik çizgileri
                val step = 18.dp.toPx()
                val stroke = 1.dp.toPx()
                var x = -size.height
                while (x < size.width) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.045f),
                        start = Offset(x, size.height),
                        end = Offset(x + size.height, 0f),
                        strokeWidth = stroke
                    )
                    x += step
                }
            }
            .drawWithContent {
                drawContent()
                // Dikiş: kenardan 7dp içeride kesikli çizgi
                val inset = 7.dp.toPx()
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.30f),
                    topLeft = Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 1.3.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 6.dp.toPx()))
                    )
                )
            }
            .padding(contentPadding),
        content = content
    )
}

/** Kartlar için kesikli dikiş çizgisi (Kadife). Kenardan [inset] kadar içeride. */
fun Modifier.stitchedBorder(color: Color, cornerRadius: Dp = 16.dp, inset: Dp = 6.dp): Modifier =
    this.drawWithContent {
        drawContent()
        val i = inset.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(i, i),
            size = androidx.compose.ui.geometry.Size(size.width - i * 2, size.height - i * 2),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 1.2.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx()))
            )
        )
    }

// -----------------------------------------------------------------------------
// Ortak parçalar
// -----------------------------------------------------------------------------

/** Ekran başlığı: iri başlık + alt satır + sağ aksiyonlar. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    help: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val c = LocalAppColors.current
    var showHelp by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Row(
        modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, top = 18.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = c.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
            }
            Text(title, style = MaterialTheme.typography.headlineLarge, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            // Kadife: başlığın altında altın "etiket şeridi"
            Box(Modifier.padding(top = 4.dp).size(width = 34.dp, height = 4.dp).clip(PillShape).background(c.energy))
        }
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!help.isNullOrBlank()) {
                HeaderIconButton(
                    icon = androidx.compose.material.icons.Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = "Bu ekran ne işe yarar?",
                    onClick = { showHelp = true },
                    tint = c.primary,
                    label = "Yardım"
                )
            }
            actions()
        }
    }
    if (showHelp && !help.isNullOrBlank()) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showHelp = false },
            containerColor = c.surface,
            icon = { Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.HelpOutline, null, tint = c.primary) },
            title = { Text("$title ne işe yarar?", style = MaterialTheme.typography.titleLarge) },
            text = { Text(help, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showHelp = false }) { Text("Anladım", style = MaterialTheme.typography.labelLarge) }
            }
        )
    }
}

/** Yuvarlak ikon butonu (başlık aksiyonları için). */
@Composable
fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalAppColors.current.textPrimary,
    badge: Boolean = false,
    label: String? = null
) {
    val c = LocalAppColors.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            Surface(
                onClick = onClick,
                shape = CircleShape,
                color = c.surfaceContainer,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(21.dp)) }
            }
            if (badge) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(5.dp).size(11.dp).clip(CircleShape)
                        .background(c.tertiary)
                        .border(2.dp, c.background, CircleShape)
                )
            }
        }
        if (!label.isNullOrBlank()) {
            // Simgenin ne yaptigi altinda yazar; buyuk yazi ayarinda tasmamasi icin sabit boyut
            val density = androidx.compose.ui.platform.LocalDensity.current
            Text(
                label,
                fontSize = with(density) { 11.dp.toSp() },
                lineHeight = with(density) { 13.dp.toSp() },
                fontWeight = FontWeight.SemiBold,
                color = c.textSecondary,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }
}
/** Ay / gün geçiş çubuğu: yuvarlak oklar + ortada iri etiket. */
@Composable
fun PeriodSwitcher(
    label: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    caption: String? = null,
    onLabelClick: (() -> Unit)? = null,
    previousDescription: String = "Önceki",
    nextDescription: String = "Sonraki",
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val c = LocalAppColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PillShape,
        color = c.surfaceContainer
    ) {
        Row(Modifier.padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(onClick = onPrevious, shape = CircleShape, color = c.surfaceContainerHigh, modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, previousDescription, tint = c.textPrimary) }
            }
            Column(
                Modifier.weight(1f)
                    .clip(PillShape)
                    .then(if (onLabelClick != null) Modifier.clickable(onClick = onLabelClick) else Modifier)
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!caption.isNullOrBlank()) {
                    Text(caption, style = MaterialTheme.typography.labelSmall, color = c.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Surface(onClick = onNext, shape = CircleShape, color = c.surfaceContainerHigh, modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, nextDescription, tint = c.textPrimary) }
            }
            trailing()
        }
    }
}

/** Arama alanı: dolgulu hap, çerçevesiz. */
@Composable
fun AppSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = c.textSecondary) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) { Icon(Icons.Default.Close, "Aramayı temizle", tint = c.textSecondary) }
            }
        },
        singleLine = true,
        shape = PillShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = c.surfaceContainer,
            unfocusedContainerColor = c.surfaceContainer,
            unfocusedBorderColor = Color.Transparent,
            focusedBorderColor = c.primary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Yatay kaydırılabilir seçim çipleri: seçili olan mor dolgulu hap. */
@Composable
fun ChoiceChipRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    testTagPrefix: String? = null
) {
    val c = LocalAppColors.current
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { opt ->
            val isSel = opt == selected
            Surface(
                onClick = { onSelect(opt) },
                shape = PillShape,
                color = if (isSel) c.primary else c.surfaceContainer,
                modifier = Modifier.height(40.dp).then(if (testTagPrefix != null) Modifier.testTag("$testTagPrefix$opt") else Modifier)
            ) {
                Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                    Text(
                        opt,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else c.textPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/** Bilgi şeridi: yuvarlak ikon rozeti + metin. */
@Composable
fun InfoStrip(
    text: String,
    icon: ImageVector,
    fg: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(bg).padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(fg.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(11.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = fg, modifier = Modifier.weight(1f))
        trailing()
    }
}

/** Etiket–değer satırı. */
@Composable
fun KeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = LocalAppColors.current.textPrimary,
    emphasize: Boolean = false
) {
    val c = LocalAppColors.current
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, modifier = Modifier.weight(1f))
        Text(
            value,
            style = if (emphasize) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge,
            color = valueColor,
            textAlign = TextAlign.End
        )
    }
}

/** Baş harf avatarı: isimden renk seçen gradyan daire. */
@Composable
fun InitialAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val c = LocalAppColors.current
    val initials = name.trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "?" }
    val palettes = listOf(
        listOf(c.heroSurface, c.heroSurfaceEnd),
        listOf(Color(0xFFA8461F), Color(0xFFE07A4F)),
        listOf(Color(0xFF34519B), Color(0xFF6F8BD6)),
        listOf(Color(0xFF9A6400), Color(0xFFE0A93A)),
        listOf(Color(0xFF1E6B66), Color(0xFF4FA79F))
    )
    val pal = palettes[(name.hashCode() and 0x7fffffff) % palettes.size]
    Box(
        modifier.size(size).clip(CircleShape).background(Brush.linearGradient(pal)),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
    }
}