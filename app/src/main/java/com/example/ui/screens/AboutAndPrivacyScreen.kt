package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutAndPrivacyScreen(
    initialTab: Int = 0,
    isSignedIn: Boolean = false,
    isDeletingAccount: Boolean = false,
    onDeleteAccount: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    val privacyCenterUrl = "https://mimo-dz-privacy-center.lovable.app/"

    Scaffold(
        containerColor = SurfaceBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (selectedTab == 0) "حول التطبيق" else "سياسة الخصوصية",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("about_privacy_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CardWhite,
                    contentColor = RoyalBlue
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.testTag("about_tab_button"),
                        text = { Text("حول التطبيق") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.testTag("privacy_tab_button"),
                        text = { Text("سياسة الخصوصية") }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding),
            contentPadding = PaddingValues(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 0) {
                item {
                    Card(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MimoDzLogo(iconSize = 58.dp, showText = true)
                            Surface(
                                color = RoyalBlueContainer,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "الإصدار ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • منصة تعليمية آمنة",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalBlue,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = "MIMO DZ منصة تعليمية جزائرية تجمع التلاميذ والأساتذة عبر الـ 58 ولاية لتبادل الملخصات والأسئلة والتعلم المنظم داخل غرف دراسية خاصة ودردشات مصنّفة حسب الطور والشعبة.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        }
                    }
                }

                // Developer Attribution Card
                item {
                    Card(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = EmeraldGreenContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Code,
                                        contentDescription = null,
                                        tint = EmeraldGreen,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "تطوير وبرمجة التطبيق",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MutedSlate
                                    )
                                    Text(
                                        text = "عجو عبد الرحيم",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = SlateText,
                                        modifier = Modifier.testTag("developer_name_text")
                                    )
                                }
                            }

                            HorizontalDivider(color = DividerGray)

                            Text(
                                text = "مطور برمجيات وتطبيقات أندرويد تعليمية جزائرية — صُمم هذا التطبيق ليكون خفيف الحجم، سريع الأداء، ومتوافقاً مع معايير الأمان والخصوصية.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )

                            Surface(
                                color = RoyalBlueContainer.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(
                                            ClipData.newPlainText(
                                                "Developer Contact",
                                                AuthRepository.BOOTSTRAPPED_ADMIN_EMAIL
                                            )
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تم نسخ البريد الإلكتروني للمبرمج")
                                        }
                                    }
                                    .testTag("copy_developer_email_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = AuthRepository.BOOTSTRAPPED_ADMIN_EMAIL,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = RoyalBlue
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "نسخ البريد الإلكتروني",
                                        tint = RoyalBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Technical & Security Highlights
                item {
                    PolicySectionCard(
                        icon = Icons.Filled.Info,
                        iconTint = RoyalBlue,
                        title = "مميزات وخفة التطبيق",
                        body = "• تغطية كاملة لـ 58 ولاية جزائرية ولكل أطوار المتوسط والثانوي.\n• ميزة «وقت الدراسة» لحظر التطبيقات المشتتة والإبقاء على تطبيقات الدراسة فقط خلال الجلسة.\n• ساحة منافسات تفاعلية بأسئلة موقوتة ونقاط خبرة XP ومكالمات دراسية.\n• فصل ذكي للبيانات حسب الشعبة والولاية وتنبيهات فورية في الخلفية للرسائل والتفاعلات والمتابعين.\n• رقابة ذكية متكاملة لحماية التلاميذ والأساتذة ومنع المحتوى التحريضي والمسيء."
                    )
                }
            } else {
                // Official Online Privacy Center Card
                item {
                    Card(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalBlueContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Gavel,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = "مركز الخصوصية الرسمي — MIMO DZ",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = RoyalBlue
                                    )
                                    Text(
                                        text = "متوافقة مع القانون الجزائري 18-07 (حماية المعطيات الشخصية) والقانون 09-04",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SlateText
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    runCatching { uriHandler.openUri(privacyCenterUrl) }
                                        .onFailure {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("الرابط الرسمي: $privacyCenterUrl")
                                            }
                                        }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_privacy_center_web_button")
                            ) {
                                Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("فتح مركز الخصوصية عبر الويب")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                item {
                    PolicySectionCard(
                        icon = Icons.Filled.PrivacyTip,
                        iconTint = RoyalBlue,
                        title = "1. البيانات التي نجمعها ومبدأ التناسب (القانون 18-07)",
                        body = "يجمع تطبيق MIMO DZ الحد الأدنى الضروري لتشغيل حسابك التعليمي عبر تسجيل الدخول بـ Google: الاسم، اللقب، الولاية، الطور أو الشعبة، الصورة الاختيارية، ومعرّف #DZ-XXXX، بالإضافة إلى منشوراتك ونتائجك في ساحة المنافسات. لا يطلب التطبيق أبداً الموقع الجغرافي (GPS) أو جهات الاتصال أو الوصول المفتوح لملفات جهازك."
                    )
                }

                item {
                    PolicySectionCard(
                        icon = Icons.Filled.VerifiedUser,
                        iconTint = EmeraldGreen,
                        title = "2. الأذونات الاختيارية والشفافية",
                        body = "• خدمة إمكانية الوصول لـ «وقت الدراسة» (AccessibilityService — اختيارية): تُستخدم حصراً عند تفعيلك لوضع التركيز للتحقق محلياً من اسم حزمة التطبيق النشط فقط وحظر التطبيقات المشتتة مؤقتاً حتى انتهاء المؤقت. لا يقرأ التطبيق نصوص الشاشة أو كلمات المرور ولا يجمع أو يرسل أي سجل استخدام لأي خادم.\n• اختيار تطبيقات الدراسة (قائمة التطبيقات المثبّتة): تُعرض التطبيقات محلياً على جهازك فقط لاختيار تطبيقات الدراسة المسموحة ولا تُرسل قائمة تطبيقاتك خارج الجهاز.\n• الإشعارات السحابية (POST_NOTIFICATIONS وFCM): لتنبيهك بالرسائل الخاصة والعامة والتفاعلات ومنشورات من تتابعهم حتى عندما يكون التطبيق مغلقاً أو الشاشة مقفلة.\n• الميكروفون (RECORD_AUDIO): يُستخدم فقط عند ضغطك لتسجيل رسالة صوتية أو المشاركة في غرفة تحدي صوتية.\n• منتقي الصور (Photo Picker): لاختيار الصورة التي تحددها فقط دون منح صلاحية قراءة كامل المعرض."
                    )
                }

                item {
                    PolicySectionCard(
                        icon = Icons.Filled.Security,
                        iconTint = RoyalBlue,
                        title = "3. الأمان والرقابة الذكية والإعلانات",
                        body = "تُحمى الاتصالات بتشفير HTTPS/TLS وقواعد صارمة في Firebase تمنع أي شخص من تعديل بيانات غيره. كما يعتمد التطبيق فحصاً محلياً وذكياً للنصوص والصور والصوتيات والريلز لمنع التحريض والألفاظ المسيئة وحماية القُصّر وفق القانون 09-04. قد يعرض التطبيق إعلانات تعليمية أو Google AdMob لدعم استمرارية المنصة مجاناً دون بيع بياناتك الشخصية أبداً."
                    )
                }

                item {
                    PolicySectionCard(
                        icon = Icons.Filled.DeleteForever,
                        iconTint = DangerRed,
                        title = "4. حقوقك (الاطلاع، التصحيح، والمحو النهائي)",
                        body = "وفق القانون 18-07، يمكنك تعديل بياناتك في أي وقت أو حذف حسابك نهائياً من الزر أدناه، كما يمكنك زيارة مركز الخصوصية ($privacyCenterUrl) أو مراسلة مسؤول المعالجة (عجو عبد الرحيم) عبر: ${AuthRepository.BOOTSTRAPPED_ADMIN_EMAIL}"
                    )
                }

                if (isSignedIn && onDeleteAccount != null) {
                    item {
                        Card(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "ممارسة حق المحو (القانون 18-07)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DangerRed
                                )
                                Text(
                                    text = "سيؤدي هذا الإجراء إلى حذف ملفك الشخصي ومعرف #DZ-XXXX والإشعارات والمحفوظات وحساب المصادقة نهائياً من الخادم.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                                OutlinedButton(
                                    onClick = { showDeleteConfirmDialog = true },
                                    enabled = !isDeletingAccount,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("delete_account_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                                ) {
                                    if (isDeletingAccount) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = DangerRed,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteForever,
                                            contentDescription = null,
                                            tint = DangerRed
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("حذف حسابي وبياناتي نهائياً")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showDeleteConfirmDialog && onDeleteAccount != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            icon = {
                Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = DangerRed)
            },
            title = { Text("تأكيد حذف الحساب نهائياً") },
            text = {
                Text(
                    "هل أنت متأكد من رغبتك في حذف حسابك وجميع بياناتك الشخصية نهائياً وفق حق المحو؟ لا يمكن التراجع عن هذه العملية.",
                    color = MutedSlate
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("نعم، احذف نهائياً")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun PolicySectionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    body: String
) {
    Card(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSlate
            )
        }
    }
}
