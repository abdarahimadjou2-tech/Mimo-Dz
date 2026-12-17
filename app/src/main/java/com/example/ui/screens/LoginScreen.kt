package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.AuthRepository
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MimoDzLogo
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import kotlinx.coroutines.launch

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        RoyalBlueContainer.copy(alpha = 0.55f),
                        SurfaceBackground,
                        EmeraldGreenContainer.copy(alpha = 0.25f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            MimoDzLogo(iconSize = 68.dp, showText = true)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        color = RoyalBlueContainer,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "المجتمع الدراسي الجزائري • 58 ولاية",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalBlue
                            )
                        }
                    }

                    Text(
                        text = "مرحباً بك في MIMO DZ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SlateText,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedSlate,
                        textAlign = TextAlign.Center
                    )

                    if (errorMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DangerRed,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Surface(
                        color = when {
                            consentHighlightError && !acceptedPrivacyPolicy -> MaterialTheme.colorScheme.errorContainer
                            acceptedPrivacyPolicy -> RoyalBlueContainer.copy(alpha = 0.55f)
                            else -> SurfaceBackground
                        },
                        border = BorderStroke(
                            1.2.dp,
                            when {
                                consentHighlightError && !acceptedPrivacyPolicy -> DangerRed
                                acceptedPrivacyPolicy -> RoyalBlue
                                else -> DividerGray
                            }
                        ),
                        shape = RoundedCornerShape(12.dp),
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
                                .padding(horizontal = 8.dp, vertical = 6.dp),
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
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = "قراءة مركز الخصوصية (القانون 18-07)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = RoyalBlue,
                                    modifier = Modifier
                                        .clickable { onOpenAboutPrivacy(1) }
                                        .padding(top = 2.dp)
                                        .testTag("consent_read_privacy_link")
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { launchGoogleSignIn(isAdminFlow = false) },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_sign_in_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlue,
                            contentColor = Color.White
                        )
                    ) {
                        if (isLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.5.dp
                                )
                                Text(
                                    text = "جاري فتح حسابات Google...",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = Color.White,
                                    shape = CircleShape,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "G",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = RoyalBlue
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.continue_with_google),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (!acceptedPrivacyPolicy) {
                                consentHighlightError = true
                                errorMessage = "يجب الموافقة على سياسة الخصوصية أولاً للمتابعة"
                            } else {
                                showAdminDialog = true
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_portal_button"),
                        shape = RoundedCornerShape(12.dp)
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
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateText
                        )
                    }
                }
            }

            Text(
                text = "منصة آمنة وموثوقة للتلاميذ والأساتذة في جميع الأطوار",
                style = MaterialTheme.typography.labelMedium,
                color = MutedSlate,
                textAlign = TextAlign.Center
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { onOpenAboutPrivacy(0) },
                    modifier = Modifier.testTag("login_about_button")
                ) {
                    Text("حول التطبيق", color = RoyalBlue)
                }
                Text("•", color = MutedSlate)
                TextButton(
                    onClick = { onOpenAboutPrivacy(1) },
                    modifier = Modifier.testTag("login_privacy_button")
                ) {
                    Text("سياسة الخصوصية (القانون 18-07)", color = RoyalBlue)
                }
            }
        }
    }

    if (showAdminDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = RoyalBlue
                )
            },
            title = {
                Text(
                    text = "بوابة دخول الإدارة",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "للدخول إلى لوحة الإشراف ومعالجة البلاغات، يرجى تسجيل الدخول بحساب Google المعتمد للإدارة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            },
            confirmButton = {
                Button(
                    onClick = { launchGoogleSignIn(isAdminFlow = true) },
                    enabled = !isLoading,
                    modifier = Modifier.testTag("confirm_admin_google_signin")
                ) {
                    Text("الدخول كمسؤول عبر Google")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
