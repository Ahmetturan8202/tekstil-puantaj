package com.example.ui.screens

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.ui.theme.CardShape
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.GoldBadgeBorder
import com.example.ui.theme.GoldBadgeFg
import com.example.ui.theme.HeroCardShape
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.OutlineSleek
import com.example.ui.theme.PillShape
import com.example.ui.theme.PrimaryContainerSleek
import com.example.ui.theme.PrimarySleek
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceSleek
import com.example.ui.theme.TextMutedSleek
import com.example.ui.theme.TextPrimarySleek
import com.example.ui.theme.TextSecondarySleek
import com.example.ui.viewmodel.AttendanceViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

private const val TAG = "GoogleAuthService"

@Composable
fun AuthScreen(
    viewModel: AttendanceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    var isAuthenticating by remember { mutableStateOf(false) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }

    // Web Client ID loaded dynamically from R.string.default_web_client_id
    val webClientId = remember(context) {
        try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
            if (resId != 0) context.getString(resId) else "675872151966-32svfa8kut4c2omn7i3eh8jhr31s31hn.apps.googleusercontent.com"
        }
    }

    // Modern Credential Manager instance
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Fallback Google Sign-In Client
    val googleSignInOptions = remember(webClientId) {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .requestIdToken(webClientId)
            .build()
    }

    val googleSignInClient = remember(context, googleSignInOptions) {
        GoogleSignIn.getClient(context, googleSignInOptions)
    }

    // Handle authenticated account -> Always redirect to Portal Selection screen
    fun handleGoogleAccountSuccess(email: String, displayName: String, photoUrl: String?, idToken: String?) {
        authErrorMessage = null
        if (idToken.isNullOrBlank()) {
            isAuthenticating = false
            authErrorMessage = "Google kimlik belirteci alınamadı. Lütfen tekrar deneyin."
            return
        }
        isAuthenticating = true
        // Firestore güvenlik kuralları için önce Firebase Authentication oturumu açılır
        FirebaseAuth.getInstance()
            .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
            .addOnSuccessListener { result ->
                isAuthenticating = false
                viewModel.onGoogleSignInSuccess(
                    email = result.user?.email?.trim()?.lowercase() ?: email,
                    displayName = result.user?.displayName ?: displayName,
                    photoUrl = result.user?.photoUrl?.toString() ?: photoUrl,
                    uid = result.user?.uid
                )
            }
            .addOnFailureListener { e ->
                isAuthenticating = false
                Log.e(TAG, "Firebase signInWithCredential hatası", e)
                authErrorMessage = "Bulut oturumu açılamadı: ${e.localizedMessage ?: e.message}"
            }
    }

    // Google Sign-In Activity Result Launcher (Fallback)
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK || result.data != null) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account: GoogleSignInAccount? = task.getResult(ApiException::class.java)
                val rawEmail = account?.email
                if (account != null && !rawEmail.isNullOrBlank()) {
                    val email = rawEmail.trim().lowercase()
                    val displayName = account.displayName ?: email.substringBefore("@")
                    val photoUrl = account.photoUrl?.toString()
                    handleGoogleAccountSuccess(email, displayName, photoUrl, account.idToken)
                } else {
                    isAuthenticating = false
                    val msg = "Google hesabı seçilemedi veya boş döndü."
                    Log.w(TAG, msg)
                    authErrorMessage = msg
                }
            } catch (e: ApiException) {
                isAuthenticating = false
                val errorDetails = when (e.statusCode) {
                    10 -> "Hata Kodu 10 (DEVELOPER_ERROR): Web Client ID veya SHA-1 parmak izi yapılandırması uyuşmazlığı."
                    12500 -> "Hata Kodu 12500 (SIGN_IN_FAILED): Google Play Hizmetleri bağlantısı başarısız oldu."
                    12501 -> null // User cancelled
                    7 -> "Hata Kodu 7 (NETWORK_ERROR): İnternet bağlantısı kurulamadı."
                    8 -> "Hata Kodu 8 (INTERNAL_ERROR): Google Play Hizmetleri dahili hatası."
                    else -> "Google Giriş Hatası (${e.statusCode}): ${e.localizedMessage ?: e.message ?: "Bilinmeyen durum"}"
                }
                Log.e(TAG, "Google Sign-In ApiException: statusCode=${e.statusCode}, msg=${e.message}", e)
                if (errorDetails != null) {
                    authErrorMessage = errorDetails
                }
            } catch (e: Exception) {
                isAuthenticating = false
                val msg = "Google Giriş Hatası: ${e.localizedMessage ?: e.message}"
                Log.e(TAG, msg, e)
                authErrorMessage = msg
            }
        } else {
            isAuthenticating = false
        }
    }

    fun launchGoogleAuth(forRegister: Boolean) {
        isRegisterMode = forRegister
        isAuthenticating = true
        authErrorMessage = null

        coroutineScope.launch {
            var credentialManagerSucceeded = false
            try {
                Log.d(TAG, "Credential Manager başlatılıyor... WebClientId: $webClientId")
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    request = request,
                    context = context
                )

                val credential = result.credential
                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val email = googleIdTokenCredential.id.trim().lowercase()
                    val displayName = googleIdTokenCredential.displayName ?: email.substringBefore("@")
                    val photoUrl = googleIdTokenCredential.profilePictureUri?.toString()

                    Log.d(TAG, "Credential Manager ile hesap seçildi: $email, $displayName")
                    credentialManagerSucceeded = true
                    handleGoogleAccountSuccess(email, displayName, photoUrl, googleIdTokenCredential.idToken)
                    return@launch
                }
            } catch (_: GetCredentialCancellationException) {
                Log.d(TAG, "Kullanıcı Credential Manager penceresini kapattı.")
                isAuthenticating = false
                return@launch
            } catch (e: Exception) {
                Log.w(TAG, "Credential Manager fallback deneniyor: ${e.message}")
            }

            // Fallback to Native GoogleSignIn Intent
            if (!credentialManagerSucceeded) {
                try {
                    googleSignInClient.signOut().addOnCompleteListener {
                        try {
                            val signInIntent = googleSignInClient.signInIntent
                            googleSignInLauncher.launch(signInIntent)
                        } catch (e: Exception) {
                            isAuthenticating = false
                            val err = "Google Hesap Seçici Intent açılamadı: ${e.message}"
                            Log.e(TAG, err, e)
                            authErrorMessage = err
                        }
                    }
                } catch (e: Exception) {
                    isAuthenticating = false
                    val err = "Oturum sıfırlama hatası: ${e.message}"
                    Log.e(TAG, err, e)
                    authErrorMessage = err
                }
            }
        }
    }

    val appColors = LocalAppColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(appColors.background)
            .verticalScroll(rememberScrollState())
            .testTag("auth_screen")
    ) {
        // ---------------- Üst marka bloğu ----------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(appColors.heroSurface, appColors.heroSurfaceEnd)), RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 28.dp, bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(20.dp), color = appColors.secondary, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Factory, contentDescription = "Tekstil Puantaj Logo", tint = appColors.heroSurface, modifier = Modifier.size(26.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Tekstil Puantaj", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = appColors.onHeroSurface)
                    Text("Atölye yönetimi", style = MaterialTheme.typography.bodySmall, color = appColors.onHeroMuted)
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                "Yoklama, maaş ve fason işleri tek yerde.",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = appColors.onHeroSurface
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Tekstil ve konfeksiyon atölyeleri için puantaj, bordro ve üretim takibi.",
                style = MaterialTheme.typography.bodyMedium,
                color = appColors.onHeroMuted
            )
            Spacer(Modifier.height(20.dp))
            AuthFeatureLine("Günlük yoklama: sadece istisnaları işaretleyin")
            AuthFeatureLine("Otomatik maaş, mesai ve kesinti hesabı")
            AuthFeatureLine("PDF puantaj ve ücret pusulası")
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Deneme sürümü notu
            Surface(shape = RoundedCornerShape(20.dp), color = appColors.goldBadgeBg, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = appColors.goldBadgeFg, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("40 gün ücretsiz tam sürüm", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = appColors.goldBadgeFg)
                        Text("Kart bilgisi istenmez. Tüm özellikler açık.", style = MaterialTheme.typography.bodySmall, color = appColors.goldBadgeFg.copy(alpha = 0.85f))
                    }
                }
            }

            // Hata kartı
            if (authErrorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = appColors.statusAbsentBg,
                    modifier = Modifier.fillMaxWidth().testTag("auth_error_card")
                ) {
                    Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ErrorOutline, null, tint = appColors.statusAbsentFg, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Giriş yapılamadı", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = appColors.statusAbsentFg, modifier = Modifier.weight(1f))
                            IconButton(onClick = { authErrorMessage = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Kapat", tint = appColors.statusAbsentFg)
                            }
                        }
                        Text(authErrorMessage ?: "", style = MaterialTheme.typography.bodySmall, color = appColors.statusAbsentFg, modifier = Modifier.padding(end = 8.dp))
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(end = 8.dp)) {
                            OutlinedButton(
                                onClick = { launchGoogleAuth(forRegister = false) },
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, appColors.statusAbsentBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, null, tint = appColors.statusAbsentFg, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tekrar dene", color = appColors.statusAbsentFg, maxLines = 1)
                            }
                            Button(
                                onClick = { launchGoogleAuth(forRegister = true) },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = appColors.primary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hesap oluştur", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Ana giriş kartı
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = appColors.surface,
                border = BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent),
                modifier = Modifier.fillMaxWidth().testTag("auth_action_card")
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Google hesabınızla devam edin", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = appColors.textPrimary)
                    Text(
                        "Şifre gerekmez. Rolünüzü (patron, usta, muhasebeci, firma) bir sonraki adımda seçersiniz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = appColors.textSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    if (isAuthenticating) {
                        Row(
                            Modifier.fillMaxWidth().height(56.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = appColors.primary, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                if (isRegisterMode) "Yeni hesap hazırlanıyor…" else "Hesap doğrulanıyor…",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = appColors.primary
                            )
                        }
                    } else {
                        Button(
                            onClick = { launchGoogleAuth(forRegister = false) },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = appColors.primary),
                            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("btn_login_google")
                        ) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(26.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("G", color = appColors.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Text("Giriş Yap", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(20.dp))
                        }
                        OutlinedButton(
                            onClick = { launchGoogleAuth(forRegister = true) },
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, appColors.outline),
                            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("btn_register_google")
                        ) {
                            Icon(Icons.Default.PersonAdd, null, tint = appColors.primary, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Yeni Hesap Oluştur", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = appColors.textPrimary)
                                Text("İlk kez kullanıyorsanız", style = MaterialTheme.typography.bodySmall, color = appColors.textSecondary)
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = appColors.textSecondary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Icon(Icons.Default.Shield, null, tint = appColors.textMuted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Google güvenli kimlik doğrulama · şifreli bağlantı", style = MaterialTheme.typography.bodySmall, color = appColors.textMuted)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AuthFeatureLine(text: String) {
    val c = LocalAppColors.current
    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.CheckCircle, null, tint = c.secondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = c.onHeroSurface)
    }
}

@Composable
fun GoogleLogoIcon(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = LocalAppColors.current.primary,
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "G",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}