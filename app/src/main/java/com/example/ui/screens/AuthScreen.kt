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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(appColors.background)
            .testTag("auth_screen")
    ) {
        // Denim -> Coral Soft Aura Gradient Header Backdrop
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            appColors.primary.copy(alpha = if (appColors.isDark) 0.30f else 0.18f),
                            appColors.secondary.copy(alpha = if (appColors.isDark) 0.18f else 0.14f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // App Brand Logo & Title
            Surface(
                shape = HeroCardShape,
                color = appColors.primary,
                shadowElevation = 8.dp,
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Factory,
                        contentDescription = "Tekstil Puantaj Logo",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tekstil Puantaj",
                        style = MaterialTheme.typography.displayMedium,
                        color = appColors.textPrimary,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = PillShape,
                        color = appColors.statusPresentBg
                    ) {
                        Text(
                            text = "v1.0",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = appColors.statusPresentFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tekstil & Konfeksiyon Atölyeleri İçin Akıllı Puantaj, Maaş ve Üretim Takip Sistemi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = appColors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }

            // 40-Day Free Trial Highlight Card
            Surface(
                shape = HeroCardShape,
                color = appColors.goldBadgeBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = appColors.goldBadgeFg,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = appColors.goldBadgeBg,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "40 GÜN ÜCRETSİZ TAM SÜRÜM",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = appColors.goldBadgeFg,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Google hesabınızla giriş yapın veya yeni kayıt olun. 40 gün boyunca tüm özellikleri sınırsız kullanın.",
                            style = MaterialTheme.typography.bodySmall,
                            color = appColors.goldBadgeFg.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Error Message Card
            if (authErrorMessage != null) {
                Card(
                    shape = HeroCardShape,
                    colors = CardDefaults.cardColors(containerColor = appColors.statusAbsentBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_error_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = appColors.statusAbsentFg,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Sistem Bildirimi",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = appColors.statusAbsentFg
                                )
                            }
                            IconButton(onClick = { authErrorMessage = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Kapat", tint = appColors.statusAbsentFg)
                            }
                        }

                        Text(
                            text = authErrorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = appColors.statusAbsentFg
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { launchGoogleAuth(forRegister = false) },
                                shape = PillShape,
                                border = BorderStroke(1.dp, appColors.statusAbsentBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = appColors.statusAbsentFg, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Girişi Tekrar Dene", fontSize = 11.5.sp, color = appColors.statusAbsentFg, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { launchGoogleAuth(forRegister = true) },
                                shape = PillShape,
                                colors = ButtonDefaults.buttonColors(containerColor = appColors.primary),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hesap Oluştur", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // PRIMARY AUTHENTICATION CARD WITH ONLY TWO MAIN BUTTONS
            Card(
                shape = HeroCardShape,
                colors = CardDefaults.cardColors(containerColor = appColors.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_action_card")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Google Hesabınızla Devam Edin",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimarySleek
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Güvenli giriş ve kayıt işlemleri Android yerleşik Google Sign-In & Credential Manager altyapısıyla gerçekleştirilir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondarySleek,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }

                    if (isAuthenticating) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 20.dp)
                        ) {
                            CircularProgressIndicator(
                                color = PrimarySleek,
                                modifier = Modifier.size(40.dp),
                                strokeWidth = 3.dp
                            )
                            Text(
                                if (isRegisterMode) "Google Hesabı ile yeni kayıt hazırlanıyor..." else "Google Hesabı ve yetkiler doğrulanıyor...",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimarySleek
                            )
                        }
                    } else {
                        // =========================================================
                        // BUTON 1: 'Giriş Yap' (Login Existing User with Google)
                        // =========================================================
                        Surface(
                            onClick = { launchGoogleAuth(forRegister = false) },
                            shape = PillShape,
                            color = appColors.primary,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_login_google")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Login,
                                            contentDescription = null,
                                            tint = appColors.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Giriş Yap",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Text(
                                        text = "Kayıtlı Google hesabınızla sisteme bağlanın",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    )
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // =========================================================
                        // BUTON 2: 'Yeni Hesap Oluştur' (Register / Onboard with Google)
                        // =========================================================
                        Surface(
                            onClick = { launchGoogleAuth(forRegister = true) },
                            shape = PillShape,
                            color = appColors.tertiaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_register_google")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = appColors.tertiary,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.PersonAdd,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Yeni Hesap Oluştur",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = appColors.onTertiaryContainer,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1
                                        )
                                        Surface(
                                            shape = PillShape,
                                            color = appColors.tertiary.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = "İlk Kayıt",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = appColors.onTertiaryContainer,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Google ile bağlanıp rolünüzü ve atölyenizi tanımlayın",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = appColors.onTertiaryContainer.copy(alpha = 0.85f)
                                    )
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = appColors.onTertiaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Security & Privacy Guarantee Footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Icon(
                    Icons.Default.Shield,
                    contentDescription = null,
                    tint = appColors.tertiary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "256-Bit SSL Şifreleme • Google Güvenli Kimlik Doğrulama",
                    style = MaterialTheme.typography.bodySmall,
                    color = appColors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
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

