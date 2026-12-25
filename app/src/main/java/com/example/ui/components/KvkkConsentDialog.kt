package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CardShape
import com.example.ui.theme.DialogShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PillShape

/**
 * 6698 sayılı KVKK uyarınca ilk açılışta gösterilen aydınlatma ve onay penceresi.
 */
@Composable
fun KvkkConsentDialog(
    onAccept: () -> Unit
) {
    val appColors = LocalAppColors.current

    AlertDialog(
        onDismissRequest = { /* Zorunlu aydınlatma onayı */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        shape = DialogShape,
        icon = {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = "KVKK Veri Güvenliği",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "KVKK Aydınlatma Metni",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "6698 sayılı Kişisel Verilerin Korunması Kanunu (KVKK) kapsamında personel puantaj, ücret, T.C. Kimlik Numarası ve IBAN bilgileri yalnızca atölye yönetimi, bordro/icmal raporlama ve resmi yükümlülüklerin yerine getirilmesi amacıyla cihazınızda ve yetkilendirdiğiniz bulut hesabında işlenmektedir.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = appColors.textPrimary
                )

                Surface(
                    color = appColors.surfaceContainerLow,
                    shape = CardShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Güvenlik ve Gizlilik Önlemleri",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "• T.C. Kimlik ve IBAN numaraları ekranlarda varsayılan olarak maskelenir.\n• Ayarlar > Güvenlik bölümünden parmak izi / cihaz PIN kilidi açılabilir.\n• Dışa aktarılan rapor ve yedeklerin güvenli paylaşımı sorumluluğunuzdadır.",
                            style = MaterialTheme.typography.bodySmall,
                            color = appColors.textSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onAccept,
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("kvkk_accept_button")
                ) {
                    Text(
                        text = "Okudum, Onaylıyorum",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
}
