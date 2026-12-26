package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.AuthRepository
import com.example.ui.components.MimoHighlightedTitle
import com.example.ui.components.MimoMascot
import com.example.ui.components.MimoMascotMood
import com.example.ui.components.MimoNotebookBackground
import com.example.ui.components.MimoNotebookButton
import com.example.ui.components.MimoNotebookCard
import com.example.ui.components.MimoNotebookCoverHero
import com.example.ui.components.MimoStickyNote
import com.example.ui.components.MimoUnderlinedText
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoHighlighterMint
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.TajawalFontFamily
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LoginScreen(
    onAuthSuccess: (isAdminFlow: Boolean) -> Unit,
    onOpenAboutPrivacy: (initialTab: Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManagerProvider = remember(context) {
        lazy { CredentialManager.create(context) }
    }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var acceptedPrivacyPolicy by remember { mutableStateOf(false) }
    var consentHighlightError by remember { mutableStateOf(false) }

    val todayLabel = remember {
        SimpleDateFormat("EEEE d MMMM", Locale.forLanguageTag("ar-DZ")).format(Date())
    }

    fun launchGoogleSignIn(isAdminFlow: Boolean) {
        if (!acceptedPrivacyPolicy) {
            consentHighlightError = true
            errorMessage = "يجب الموافقة على سياسة الخصوصية أولاً للمتابعة"
            return
        }
        if (isLoading) return
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = try {
                AuthRepository.signInWithGoogle(context, credentialManagerProvider.value)
            } finally {
                isLoading = false
            }
            result.onSuccess {
                showAdminDialog = false
                onAuthSuccess(isAdminFlow)
            }.onFailure { err ->
                errorMessage = if (err is GetCredentialCancellationException) {
                    val detail = err.errorMessage?.toString()?.trim().orEmpty()
                    when {
                        detail.contains("reauth", ignoreCase = true) || detail.contains("[16]") ->
                            "تعذر التحقق من حساب Google ($detail). امسح كاش خدمات Google Play أو تأكد من تسجيل بصمة التوقيع SHA-1 في Firebase."
                        detail.isNotBlank() &&
                            !detail.contains("cancelled by the user", ignoreCase = true) &&
                            !detail.contains("canceled by the user", ignoreCase = true) ->
                            "تم إلغاء نافذة تسجيل الدخول ($detail)"
                        else ->
                            "تم إلغاء نافذة تسجيل الدخول. يرجى اختيار حساب Google للمتابعة."
                    }
                } else {
                    err.localizedMessage ?: "تعذر تسجيل الدخول عبر Google"
                }
            }
        }
    }

    MimoNotebookBackground {
        // Subtle decorative stationery sparkles on graph-paper background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val starColor = MimoHighlighterGold.copy(alpha = 0.7f)
            val tealColor = AcademyTeal.copy(alpha = 0.35f)
            // Top-left doodle star
            val sx1 = size.width * 0.14f
            val sy1 = size.height * 0.16f
            drawLine(starColor, Offset(sx1 - 10f, sy1), Offset(sx1 + 10f, sy1), 3.dp.toPx(), StrokeCap.Round)
            drawLine(starColor, Offset(sx1, sy1 - 10f), Offset(sx1, sy1 + 10f), 3.dp.toPx(), StrokeCap.Round)
            // Mid-left ring
            drawCircle(tealColor, radius = 9.dp.toPx(), center = Offset(size.width * 0.10f, size.height * 0.36f))
            // Bottom-left tiny dot
            drawCircle(RoyalBlue.copy(alpha = 0.25f), radius = 5.dp.toPx(), center = Offset(size.width * 0.18f, size.height * 0.88f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top notebook date line (authentic tactile diary header!)
            Row(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MimoUnderlinedText(
                    text = todayLabel,
                    color = AcademyNavy.copy(alpha = 0.82f),
                    underlineColor = RoyalBlue.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    fontFamily = ReadexProFontFamily
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MimoHighlighterMint,
                    border = BorderStroke(1.3.dp, MimoInkBorder)
                ) {
                    Text(
                        text = "58 ولاية • مجتمع حر",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = AcademyNavy,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Centerpiece tilted Royal-Blue MIMO DZ notebook cover + peeking mascot
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .rotate(-1.5f),
                contentAlignment = Alignment.Center
            ) {
                MimoNotebookCoverHero(
                    subtitle = "منشورات • دردشة • تحديات"
                )
            }

            // Expressive Marhey greeting
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.widthIn(max = 460.dp)
            ) {
                Text(
                    text = "أول مرة؟ مرحباً بيك معانا",
                    fontFamily = TajawalFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MutedSlate,
                    textAlign = TextAlign.Center
                )
                MimoHighlightedTitle(
                    text = "افتح مساحتك في MIMO DZ",
                    highlightColor = MimoHighlighterGold,
                    textColor = AcademyNavy,
                    fontSize = 21.sp,
                    tiltDegrees = -1.2f
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.tagline),
                    fontFamily = TajawalFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp,
                    color = MutedSlate,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }

            // Tactile inked sign-in sheet card
            MimoNotebookCard(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                containerColor = CardWhite,
                cornerRadius = 22.dp,
                shadowOffset = 4.5.dp,
                showPinColor = AcademyTeal
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    if (errorMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.4.dp, DangerRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = TajawalFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = DangerRed,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Crisp inked privacy consent box
                    Surface(
                        color = when {
                            consentHighlightError && !acceptedPrivacyPolicy -> MaterialTheme.colorScheme.errorContainer
                            acceptedPrivacyPolicy -> RoyalBlueContainer.copy(alpha = 0.65f)
                            else -> Color(0xFFF8FAFF)
                        },
                        border = BorderStroke(
                            1.4.dp,
                            when {
                                consentHighlightError && !acceptedPrivacyPolicy -> DangerRed
                                acceptedPrivacyPolicy -> RoyalBlue
                                else -> MimoInkBorder.copy(alpha = 0.4f)
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                acceptedPrivacyPolicy = !acceptedPrivacyPolicy
                                if (acceptedPrivacyPolicy) {
                                    consentHighlightError = false
                                    if (errorMessage == "يجب الموافقة على سياسة الخصوصية أولاً للمتابعة") {
                                        errorMessage = null
                                    }
                                }
                            }
                            .testTag("privacy_consent_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = acceptedPrivacyPolicy,
                                onCheckedChange = { checked ->
                                    acceptedPrivacyPolicy = checked
                                    if (checked) {
                                        consentHighlightError = false
                                        if (errorMessage == "يجب الموافقة على سياسة الخصوصية أولاً للمتابعة") {
                                            errorMessage = null
                                        }
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = RoyalBlue),
                                modifier = Modifier.testTag("privacy_consent_checkbox")
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "أوافق على سياسة الخصوصية وشروط الاستخدام (إجباري)",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = SlateText
                                )
                                Text(
                                    text = "قراءة مركز الخصوصية (القانون 18-07)",
                                    fontFamily = TajawalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = RoyalBlue,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onOpenAboutPrivacy(1) }
                                        .padding(top = 2.dp)
                                        .testTag("consent_read_privacy_link")
                                )
                            }
                        }
                    }

                    // Chunky 3D Google Sign-In button
                    MimoNotebookButton(
                        text = if (isLoading) "جاري فتح حسابات Google..." else stringResource(R.string.continue_with_google),
                        onClick = { launchGoogleSignIn(isAdminFlow = false) },
                        enabled = !isLoading,
                        containerColor = RoyalBlue,
                        ledgeColor = AcademyNavy,
                        fontSize = 15.5.sp,
                        cornerRadius = 16.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "google_sign_in_button",
                        leadingContent = {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.4.dp
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(1.3.dp, MimoInkBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "G",
                                        fontFamily = ReadexProFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = RoyalBlue
                                    )
                                }
                            }
                        }
                    )

                    // Tactile admin portal button
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isLoading) {
                                if (!acceptedPrivacyPolicy) {
                                    consentHighlightError = true
                                    errorMessage = "يجب الموافقة على سياسة الخصوصية أولاً للمتابعة"
                                } else {
                                    showAdminDialog = true
                                }
                            }
                            .testTag("admin_portal_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(1.4.dp, MimoInkBorder.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = stringResource(R.string.admin_portal),
                                tint = EmeraldGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.admin_portal),
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = AcademyNavy
                            )
                        }
                    }
                }
            }

            // Warm taped sticky note with app spirit
            MimoStickyNote(
                title = "مجتمع تلاميذ وأساتذة الجزائر",
                text = "شارك منشوراتك، انضم لغرف الشعبة، ناقش التمارين بالصوت في التحديات المباشرة، ونظّم تركيزك في مساحة وحدة بعيداً عن تشتيت الشبكات العادية.",
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .padding(horizontal = 4.dp),
                tiltDegrees = -0.8f
            )

            // Footer links
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
            ) {
                TextButton(
                    onClick = { onOpenAboutPrivacy(0) },
                    modifier = Modifier.testTag("login_about_button")
                ) {
                    Text(
                        "حول التطبيق",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue,
                        fontSize = 12.5.sp
                    )
                }
                Text("•", color = MutedSlate)
                TextButton(
                    onClick = { onOpenAboutPrivacy(1) },
                    modifier = Modifier.testTag("login_privacy_button")
                ) {
                    Text(
                        "سياسة الخصوصية (18-07)",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }

    if (showAdminDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            containerColor = CardWhite,
            icon = {
                MimoMascot(mood = MimoMascotMood.THINKING, size = 54.dp)
            },
            title = {
                Text(
                    text = "بوابة دخول الإدارة",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = AcademyNavy
                )
            },
            text = {
                Text(
                    text = "للدخول إلى لوحة الإشراف ومعالجة البلاغات، يرجى تسجيل الدخول بحساب Google المعتمد للإدارة.",
                    fontFamily = TajawalFontFamily,
                    color = MutedSlate,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                MimoNotebookButton(
                    text = "الدخول كمسؤول عبر Google",
                    onClick = { launchGoogleSignIn(isAdminFlow = true) },
                    enabled = !isLoading,
                    testTag = "confirm_admin_google_signin",
                    leadingContent = {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAdminDialog = false }) {
                    MimoUnderlinedText(
                        text = "إلغاء",
                        color = DangerRed,
                        underlineColor = DangerRed,
                        fontSize = 13.5.sp,
                        fontFamily = CairoFontFamily,
                        wavy = true
                    )
                }
            }
        )
    }
}
