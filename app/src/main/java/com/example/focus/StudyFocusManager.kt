package com.example.focus

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.provider.Settings
import android.text.TextUtils
import android.view.inputmethod.InputMethodManager
import com.example.service.StudyFocusAccessibilityService
import com.example.util.AppNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class StudyFocusState(
    val isActive: Boolean = false,
    val endAtMs: Long = 0L,
    val durationMinutes: Int = 25,
    val goalTitle: String = "",
    val strictMode: Boolean = false,
    val allowedPackages: Set<String> = emptySet(),
    val totalCompletedSessions: Int = 0,
    val totalStudyMinutes: Int = 0
) {
    fun remainingMillis(nowMs: Long = System.currentTimeMillis()): Long {
        if (!isActive || endAtMs <= nowMs) return 0L
        return endAtMs - nowMs
    }

    fun isCurrentlyRunning(nowMs: Long = System.currentTimeMillis()): Boolean {
        return isActive && endAtMs > nowMs
    }
}

data class InstalledStudyAppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable? = null,
    val isSuggestedStudyApp: Boolean = false
)

object StudyFocusManager {
    private const val PREFS_NAME = "mimo_dz_study_focus_prefs"
    private const val KEY_ACTIVE = "focus_active"
    private const val KEY_END_AT_MS = "focus_end_at_ms"
    private const val KEY_DURATION_MIN = "focus_duration_min"
    private const val KEY_GOAL_TITLE = "focus_goal_title"
    private const val KEY_STRICT_MODE = "focus_strict_mode"
    private const val KEY_ALLOWED_PACKAGES = "focus_allowed_packages"
    private const val KEY_COMPLETED_SESSIONS = "focus_completed_sessions"
    private const val KEY_TOTAL_MINUTES = "focus_total_minutes"
    private const val KEY_HAS_INITIALIZED_ALLOWED = "focus_has_init_allowed"

    private val _state = MutableStateFlow(StudyFocusState())
    val state: StateFlow<StudyFocusState> = _state.asStateFlow()

    private val STUDY_SUGGESTION_KEYWORDS = listOf(
        "calc", "calculator", "notes", "keep", "memo", "pdf", "acrobat",
        "reader", "docs", "drive", "word", "excel", "powerpoint", "office",
        "wps", "translate", "dict", "anki", "quizlet", "camscanner", "scan",
        "calendar", "clock", "alarm", "files", "classroom", "duolingo",
        "photomath", "wolfram", "geogebra", "desmos", "forest", "notion"
    )

    private val ALWAYS_SAFE_EXACT_PACKAGES = setOf(
        "android",
        "com.android.systemui",
        "com.android.settings",
        "com.android.phone",
        "com.android.server.telecom",
        "com.android.dialer",
        "com.google.android.dialer",
        "com.samsung.android.dialer",
        "com.android.incallui",
        "com.samsung.android.incallui",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.google.android.inputmethod.latin"
    )

    fun refreshFromPrefs(context: Context): StudyFocusState {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawActive = prefs.getBoolean(KEY_ACTIVE, false)
        val endAtMs = prefs.getLong(KEY_END_AT_MS, 0L)
        val durationMin = prefs.getInt(KEY_DURATION_MIN, 25).coerceIn(5, 180)
        val goal = prefs.getString(KEY_GOAL_TITLE, "").orEmpty()
        val strict = prefs.getBoolean(KEY_STRICT_MODE, false)
        val allowed = prefs.getStringSet(KEY_ALLOWED_PACKAGES, emptySet()).orEmpty() + context.packageName
        var completed = prefs.getInt(KEY_COMPLETED_SESSIONS, 0)
        var totalMin = prefs.getInt(KEY_TOTAL_MINUTES, 0)

        val now = System.currentTimeMillis()
        var isActive = rawActive
        if (rawActive && endAtMs > 0L && now >= endAtMs) {
            isActive = false
            completed += 1
            totalMin += durationMin
            prefs.edit()
                .putBoolean(KEY_ACTIVE, false)
                .putLong(KEY_END_AT_MS, 0L)
                .putInt(KEY_COMPLETED_SESSIONS, completed)
                .putInt(KEY_TOTAL_MINUTES, totalMin)
                .apply()

            AppNotificationHelper.showNotificationOnce(
                context = context.applicationContext,
                uniqueKey = "study_focus_done_$endAtMs",
                title = "أحسنت! انتهت جلسة وقت الدراسة",
                body = "أكملت $durationMin دقيقة من التركيز${if (goal.isNotBlank()) " في $goal" else ""}. يمكنك استخدام جميع التطبيقات الآن.",
                isAnnouncement = false,
                notifType = "STUDY_FOCUS_DONE",
                referenceId = endAtMs.toString()
            )
        }

        val loaded = StudyFocusState(
            isActive = isActive,
            endAtMs = if (isActive) endAtMs else 0L,
            durationMinutes = durationMin,
            goalTitle = goal,
            strictMode = strict,
            allowedPackages = allowed,
            totalCompletedSessions = completed,
            totalStudyMinutes = totalMin
        )
        _state.value = loaded
        return loaded
    }

    fun getSavedAllowedPackages(context: Context): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_ALLOWED_PACKAGES, emptySet()).orEmpty() + context.packageName
    }

    fun hasInitializedAllowedApps(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_HAS_INITIALIZED_ALLOWED, false)
    }

    fun saveAllowedPackages(context: Context, packages: Set<String>) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val normalized = (packages + context.packageName).toSet()
        prefs.edit()
            .putStringSet(KEY_ALLOWED_PACKAGES, normalized)
            .putBoolean(KEY_HAS_INITIALIZED_ALLOWED, true)
            .apply()
        refreshFromPrefs(context)
    }

    fun startSession(
        context: Context,
        durationMinutes: Int,
        goalTitle: String,
        strictMode: Boolean,
        allowedPackages: Set<String>
    ): StudyFocusState {
        val safeMinutes = durationMinutes.coerceIn(5, 180)
        val now = System.currentTimeMillis()
        val endAtMs = now + safeMinutes * 60_000L
        val normalizedAllowed = (allowedPackages + context.packageName).toSet()
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_ACTIVE, true)
            .putLong(KEY_END_AT_MS, endAtMs)
            .putInt(KEY_DURATION_MIN, safeMinutes)
            .putString(KEY_GOAL_TITLE, goalTitle.trim().take(80))
            .putBoolean(KEY_STRICT_MODE, strictMode)
            .putStringSet(KEY_ALLOWED_PACKAGES, normalizedAllowed)
            .putBoolean(KEY_HAS_INITIALIZED_ALLOWED, true)
            .apply()
        return refreshFromPrefs(context)
    }

    fun stopSessionEarly(context: Context): Boolean {
        val current = refreshFromPrefs(context)
        if (!current.isCurrentlyRunning()) return true
        if (current.strictMode) return false
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_ACTIVE, false)
            .putLong(KEY_END_AT_MS, 0L)
            .apply()
        refreshFromPrefs(context)
        return true
    }

    fun isSuggestedStudyPackage(packageName: String, label: String): Boolean {
        val combined = "${packageName.lowercase()} ${label.lowercase()}"
        return STUDY_SUGGESTION_KEYWORDS.any { combined.contains(it) } ||
            label.contains("حاسبة") ||
            label.contains("ملاحظ") ||
            label.contains("قاموس") ||
            label.contains("مستند") ||
            label.contains("ملف") ||
            label.contains("دراسة")
    }

    fun loadLaunchableApps(context: Context): List<InstalledStudyAppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val ownPkg = context.packageName
        val seen = HashSet<String>()
        val result = mutableListOf<InstalledStudyAppInfo>()
        for (ri in resolveInfos) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == ownPkg || pkg in ALWAYS_SAFE_EXACT_PACKAGES) continue
            if (!seen.add(pkg)) continue
            val label = runCatching { ri.loadLabel(pm).toString() }.getOrDefault(pkg).ifBlank { pkg }
            val icon = runCatching { ri.loadIcon(pm) }.getOrNull()
            result += InstalledStudyAppInfo(
                packageName = pkg,
                label = label,
                icon = icon,
                isSuggestedStudyApp = isSuggestedStudyPackage(pkg, label)
            )
        }
        return result.sortedWith(
            compareByDescending<InstalledStudyAppInfo> { it.isSuggestedStudyApp }
                .thenBy { it.label.lowercase() }
        )
    }

    fun getAppLabel(context: Context, packageName: String): String {
        val pm = context.packageManager
        return runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
            pm.getApplicationLabel(info).toString()
        }.getOrDefault(packageName)
    }

    fun launchAllowedApp(context: Context, packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun isAccessibilityEnabled(context: Context): Boolean {
        val expectedComponent = ComponentName(context, StudyFocusAccessibilityService::class.java)
        val enabledServices = runCatching {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
        }.getOrNull().orEmpty()
        if (enabledServices.isBlank()) return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val componentStr = splitter.next()
            val parsed = ComponentName.unflattenFromString(componentStr)
            if (parsed == expectedComponent) return true
        }
        return false
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun getHomeLauncherPackages(context: Context): Set<String> {
        val pm = context.packageManager
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val infos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(homeIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(homeIntent, 0)
        }
        return infos.mapNotNull { it.activityInfo?.packageName }.toSet()
    }

    private fun getInputMethodPackages(context: Context): Set<String> {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager ?: return emptySet()
        return runCatching { imm.enabledInputMethodList.mapNotNull { it.packageName }.toSet() }
            .getOrDefault(emptySet())
    }

    fun shouldBlockPackage(context: Context, packageName: String): Boolean {
        val cleanPkg = packageName.trim()
        if (cleanPkg.isBlank()) return false
        val current = refreshFromPrefs(context)
        if (!current.isCurrentlyRunning()) return false

        val systemSafe = getHomeLauncherPackages(context) + getInputMethodPackages(context)
        return evaluateBlockDecision(
            candidatePackage = cleanPkg,
            ownPackage = context.packageName,
            allowedPackages = current.allowedPackages,
            systemSafePackages = systemSafe
        )
    }

    internal fun evaluateBlockDecision(
        candidatePackage: String,
        ownPackage: String,
        allowedPackages: Set<String>,
        systemSafePackages: Set<String>
    ): Boolean {
        val pkg = candidatePackage.trim()
        if (pkg.isBlank()) return false
        if (pkg == ownPackage) return false
        if (pkg in ALWAYS_SAFE_EXACT_PACKAGES) return false
        if (pkg in systemSafePackages) return false
        val lower = pkg.lowercase()
        if (lower.contains("dialer") || lower.contains("telecom") || lower.contains("incallui")) {
            return false
        }
        if (pkg in allowedPackages) return false
        return true
    }
}
