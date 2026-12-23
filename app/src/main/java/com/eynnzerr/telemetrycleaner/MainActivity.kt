package com.eynnzerr.telemetrycleaner

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEvent
import com.eynnzerr.telemetrycleaner.data.PrivilegeStatus
import com.eynnzerr.telemetrycleaner.data.packagemanager.PackageBinder
import com.eynnzerr.telemetrycleaner.data.preferences.CleanerSettings
import com.eynnzerr.telemetrycleaner.feature.cleaner.CleanerIntent
import com.eynnzerr.telemetrycleaner.feature.cleaner.CleanerUiEvent
import com.eynnzerr.telemetrycleaner.feature.cleaner.CleanerViewModel
import com.eynnzerr.telemetrycleaner.feature.history.AutoCleanupHistoryViewModel
import com.eynnzerr.telemetrycleaner.feature.packages.PackageDirectoryEvent
import com.eynnzerr.telemetrycleaner.feature.packages.PackageDirectoryViewModel
import com.eynnzerr.telemetrycleaner.feature.settings.SettingsEvent
import com.eynnzerr.telemetrycleaner.feature.settings.SettingsViewModel
import com.eynnzerr.telemetrycleaner.service.AutoCleanupService
import com.eynnzerr.telemetrycleaner.ui.cleaner.CleanerScreen
import com.eynnzerr.telemetrycleaner.ui.history.AutoCleanupHistoryScreen
import com.eynnzerr.telemetrycleaner.ui.packages.PackageDirectoryScreen
import com.eynnzerr.telemetrycleaner.ui.settings.AccessGuideScreen
import com.eynnzerr.telemetrycleaner.ui.settings.ReleaseCheckDialog
import com.eynnzerr.telemetrycleaner.ui.settings.SettingsScreen
import com.eynnzerr.telemetrycleaner.ui.support.SupportScreen
import com.eynnzerr.telemetrycleaner.ui.theme.TelemetryCleanerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import rikka.shizuku.Shizuku

/** The repository used for project links and on-demand release checks. */
private const val GITHUB_REPOSITORY = "ahdsx/mi-preinstall-cleaner"

/** The project's homepage on GitHub. */
private const val GITHUB_PROJECT_URL = "https://github.com/$GITHUB_REPOSITORY"

/** Feedback and voluntary system-app reports go to the maintainer's mailbox. */
private const val FEEDBACK_EMAIL = "yafei1860@gmail.com"
private const val QQ_GROUP = "1032964697"

/** Below this many system apps, the direct PackageManager query was surely filtered by the ROM. */
private const val MIN_PLAUSIBLE_SYSTEM_APPS = 20

/** Serializable Navigation 3 route keys persisted safely across process and configuration changes. */
@Serializable
internal sealed interface Destination : NavKey {
    @Serializable
    data object Cleaner : Destination

    /** Opens the guide on the service that needs attention. */
    @Serializable
    data class Guide(val dhizuku: Boolean) : Destination

    @Serializable
    data object Settings : Destination

    @Serializable
    data object AutoCleanupHistory : Destination

    @Serializable
    data object PackageDirectory : Destination

    @Serializable
    data object Support : Destination
}

/** Slides both pages in the same direction using a shared timing curve. */
private fun AnimatedContentTransitionScope<*>.pageSlide(
    direction: SlideDirection,
    easing: Easing = FastOutSlowInEasing,
): ContentTransform {
    val animation = tween<IntOffset>(durationMillis = 280, easing = easing)
    return slideIntoContainer(direction, animation) togetherWith slideOutOfContainer(direction, animation)
}

/** Hosts the navigation display and bridges Android platform capabilities (permissions, service, intents). */
class MainActivity : ComponentActivity() {
    private val cleanerViewModel: CleanerViewModel by viewModel()
    private val directoryViewModel: PackageDirectoryViewModel by viewModel()
    private val settingsViewModel: SettingsViewModel by viewModel()
    private val historyViewModel: AutoCleanupHistoryViewModel by viewModel()

    /** Used only to coordinate foreground service startup from lifecycle and permission callbacks. */
    private val settings: CleanerSettings by inject()

    /** Requests the notification drawer entry when the user turns on auto cleanup. */
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) lifecycleScope.launch {
            AutoCleanupService.startIfEnabled(this@MainActivity, settings, refreshNotification = true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeViewModelEvents()
        enableEdgeToEdge()
        setContent {
            val cleanerState = cleanerViewModel.state.collectAsStateWithLifecycle()
            val settingsState = settingsViewModel.state.collectAsStateWithLifecycle()
            val directoryState = directoryViewModel.state.collectAsStateWithLifecycle()
            val historyState = historyViewModel.history.collectAsStateWithLifecycle()

            TelemetryCleanerTheme(palette = settingsState.value.themePalette) {
                val backStack = rememberNavBackStack(Destination.Cleaner)
                val goBack: () -> Unit = {
                    if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                }
                val navigateIfAt: (expected: Destination, target: Destination) -> Unit = { expected, target ->
                    if (backStack.lastOrNull() == expected) backStack.add(target)
                }

                NavDisplay(
                    backStack = backStack,
                    onBack = goBack,
                    transitionSpec = { pageSlide(SlideDirection.Left) },
                    popTransitionSpec = { pageSlide(SlideDirection.Right) },
                    predictivePopTransitionSpec = { swipeEdge ->
                        val direction = if (swipeEdge == NavigationEvent.EDGE_RIGHT) {
                            SlideDirection.Left
                        } else {
                            SlideDirection.Right
                        }
                        pageSlide(direction, easing = LinearEasing)
                    },
                    entryProvider = entryProvider {
                        entry<Destination.Cleaner> {
                            val currentSettings = settingsState.value
                            CleanerScreen(
                                state = cleanerState.value,
                                onIntent = cleanerViewModel::dispatch,
                                onOpenGuide = { dhizuku ->
                                    cleanerViewModel.dispatch(CleanerIntent.DismissPanel)
                                    navigateIfAt(Destination.Cleaner, Destination.Guide(dhizuku))
                                },
                                onOpenSettings = { navigateIfAt(Destination.Cleaner, Destination.Settings) },
                                onOpenSupport = { navigateIfAt(Destination.Cleaner, Destination.Support) },
                                customPackageNames = currentSettings.customPackageNames,
                                onRemoveCustomPackage = cleanerViewModel::removeCustomPackage,
                                dhizukuFallbackEnabled = currentSettings.dhizukuFallbackEnabled == true,
                                dhizukuStatus = currentSettings.dhizukuStatus,
                                onRequestDhizukuPermission = settingsViewModel::requestDhizukuPermission,
                                onRefreshDhizukuStatus = settingsViewModel::refreshDhizukuStatus,
                            )
                        }
                        entry<Destination.Guide> { guide ->
                            val current = settingsState.value
                            val snapshot = cleanerState.value.snapshot
                            val extraSpaceCount = snapshot?.users?.count { it.id != snapshot.currentUserId } ?: 0
                            AccessGuideScreen(
                                startWithDhizuku = guide.dhizuku,
                                connection = cleanerState.value.connection,
                                dhizuku = current.dhizukuStatus,
                                enhanced = current.dhizukuFallbackEnabled == true,
                                extraSpaceCount = extraSpaceCount,
                                onAuthorize = { cleanerViewModel.dispatch(CleanerIntent.RequestPermission) },
                                onAuthorizeDhizuku = settingsViewModel::requestDhizukuPermission,
                                onEnable = { settingsViewModel.setDhizukuFallbackEnabled(true) },
                                onRefresh = {
                                    if (cleanerState.value.connection.status != PrivilegeStatus.READY) {
                                        cleanerViewModel.dispatch(CleanerIntent.Refresh)
                                    }
                                    settingsViewModel.refreshDhizukuStatus()
                                },
                                onOpenLink = ::openLink,
                                onBack = goBack,
                            )
                        }
                        entry<Destination.Settings> {
                            val currentSettings = settingsState.value
                            SettingsScreen(
                                state = cleanerState.value,
                                onOpenGuide = {
                                    val openDhizuku = cleanerState.value.connection.status == PrivilegeStatus.READY
                                    navigateIfAt(Destination.Settings, Destination.Guide(openDhizuku))
                                },
                                onSelectBackend = { cleanerViewModel.dispatch(CleanerIntent.SelectBackend(it)) },
                                dhizukuFallbackEnabled = currentSettings.dhizukuFallbackEnabled,
                                dhizukuStatus = currentSettings.dhizukuStatus,
                                onDhizukuFallbackChange = settingsViewModel::setDhizukuFallbackEnabled,
                                onRequestDhizukuPermission = settingsViewModel::requestDhizukuPermission,
                                onRefreshDhizukuStatus = settingsViewModel::refreshDhizukuStatus,
                                autoCleanupEnabled = currentSettings.autoCleanupEnabled,
                                autoCleanupStatus = currentSettings.autoCleanupStatus,
                                autoCleanupIntervalMinutes = currentSettings.autoCleanupIntervalMinutes,
                                onAutoCleanupChange = { enabled ->
                                    if (enabled) enableAutoCleanup() else settingsViewModel.disableAutoCleanup()
                                },
                                onAutoCleanupIntervalChange = settingsViewModel::setAutoCleanupInterval,
                                onToggleSpace = { cleanerViewModel.dispatch(CleanerIntent.ToggleSpace(it)) },
                                onOpenAutoCleanupHistory = {
                                    navigateIfAt(Destination.Settings, Destination.AutoCleanupHistory)
                                },
                                onOpenPackageDirectory = {
                                    navigateIfAt(Destination.Settings, Destination.PackageDirectory)
                                },
                                appVersion = BuildConfig.VERSION_NAME,
                                themePalette = currentSettings.themePalette,
                                onThemePaletteChange = settingsViewModel::setThemePalette,
                                checkingForUpdate = currentSettings.checkingForUpdate,
                                onCheckForUpdate = {
                                    settingsViewModel.checkForUpdate(GITHUB_REPOSITORY, BuildConfig.VERSION_NAME)
                                },
                                onOpenProject = { openLink(GITHUB_PROJECT_URL) },
                                onBack = goBack,
                            )
                            currentSettings.releaseResult?.let { result ->
                                ReleaseCheckDialog(
                                    result = result,
                                    currentVersion = BuildConfig.VERSION_NAME,
                                    onOpenRelease = { url ->
                                        settingsViewModel.dismissReleaseDialog()
                                        openLink(url)
                                    },
                                    onOpenReleases = {
                                        settingsViewModel.dismissReleaseDialog()
                                        openLink("$GITHUB_PROJECT_URL/releases")
                                    },
                                    onDismiss = settingsViewModel::dismissReleaseDialog,
                                )
                            }
                        }
                        entry<Destination.Support> {
                            SupportScreen(onBack = goBack, onOpenQqGroup = { openQqGroup() }, onCopyQqGroup = { copyQqGroup() })
                        }
                        entry<Destination.AutoCleanupHistory> {
                            AutoCleanupHistoryScreen(historyState.value, onBack = goBack)
                        }
                        entry<Destination.PackageDirectory> {
                            PackageDirectoryScreen(
                                state = directoryState.value,
                                onOpenAddDialog = directoryViewModel::openAddDialog,
                                onDismissAddDialog = directoryViewModel::dismissAddDialog,
                                onInputChange = directoryViewModel::onInputChange,
                                onCheckPackage = directoryViewModel::checkPackage,
                                onSubmitAdd = directoryViewModel::submitAdd,
                                onRemoveCustomPackage = directoryViewModel::removeCustomPackage,
                                onOpenFeedback = { sendFeedbackEmail() },
                                onReportSystemApps = { reportSystemApps() },
                                onSendErrorLog = { log ->
                                    openMailComposer(
                                        "国产遥测卸载器错误日志上报",
                                        "以下为我自愿上报的错误日志（已审阅）：\n\n" + log.ifBlank { "（暂无错误日志）" },
                                    )
                                },
                                onOpenQqGroup = { openQqGroup() },
                                onCopyQqGroup = { copyQqGroup() },
                                onBack = goBack,
                            )
                        }
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { AutoCleanupService.startIfEnabled(this@MainActivity, settings) }
        cleanerViewModel.dispatch(CleanerIntent.Refresh)
        settingsViewModel.refreshDhizukuStatus()
    }

    /** Routes one-shot ViewModel side effects (toasts, foreground service control) to Android APIs. */
    private fun observeViewModelEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    cleanerViewModel.events.collect { event ->
                        when (event) {
                            CleanerUiEvent.SaveFailed -> showSaveFailedToast()
                        }
                    }
                }
                launch {
                    directoryViewModel.events.collect { event ->
                        when (event) {
                            PackageDirectoryEvent.SaveFailed -> showSaveFailedToast()
                        }
                    }
                }
                launch {
                    settingsViewModel.events.collect { event ->
                        when (event) {
                            SettingsEvent.SaveFailed -> showSaveFailedToast()
                            SettingsEvent.StopAutoCleanupService -> {
                                stopService(Intent(this@MainActivity, AutoCleanupService::class.java))
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showSaveFailedToast() {
        Toast.makeText(this, R.string.settings_save_failed, Toast.LENGTH_SHORT).show()
    }

    /** Starts the foreground service synchronously on foreground opt-in so backgrounding cannot drop it. */
    private fun enableAutoCleanup() {
        if (!AutoCleanupService.enableAndStart(this, settings)) {
            showSaveFailedToast()
            return
        }
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    /** Opens the user's mail app addressed to the feedback mailbox. */
    private fun sendFeedbackEmail() {
        openMailComposer(
            subject = "国产遥测卸载器反馈",
            body = "手机厂商/型号：${Build.MANUFACTURER} ${Build.MODEL}\n安卓版本：${Build.VERSION.RELEASE}\nApp 版本：${BuildConfig.VERSION_NAME}\n\n反馈内容：\n",
        )
    }

    /**
     * Collects installed system apps (package name + label) and opens a pre-filled email.
     * Only runs after the user agrees in the consent dialog; sending stays in their mail app.
     */
    private fun reportSystemApps() {
        lifecycleScope.launch {
            val systemApps = withContext(Dispatchers.IO) { collectSystemApps() }
            if (systemApps.isEmpty()) {
                val shizukuState = runCatching {
                    when {
                        !rikka.shizuku.Shizuku.pingBinder() -> "Shizuku未运行"
                        rikka.shizuku.Shizuku.checkSelfPermission() !=
                            android.content.pm.PackageManager.PERMISSION_GRANTED -> "Shizuku未授权"
                        else -> "Shizuku已授权但枚举为空"
                    }
                }.getOrDefault("Shizuku状态未知")
                com.eynnzerr.telemetrycleaner.data.preferences.ErrorLogStore.append(
                    this@MainActivity, "上报清单读取", "-", "系统应用数量为0，$shizukuState",
                )
                Toast.makeText(this@MainActivity, R.string.report_system_apps_empty, Toast.LENGTH_LONG).show()
                return@launch
            }
            val body = buildString {
                appendLine("国产遥测卸载器 系统应用清单上报")
                appendLine("手机厂商/型号：${Build.MANUFACTURER} ${Build.MODEL} (${Build.BRAND})")
                appendLine("安卓版本：${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                appendLine("系统版本：${Build.DISPLAY}")
                appendLine("App 版本：${BuildConfig.VERSION_NAME}")
                appendLine("系统应用数量：${systemApps.size}")
                appendLine("---")
                systemApps.forEach { (packageName, label) ->
                    appendLine("$packageName\t$label")
                }
            }
            openMailComposer(
                subject = "系统应用清单上报 ${Build.MANUFACTURER} ${Build.MODEL}",
                body = body,
            )
        }
    }

    /**
     * Lists system apps as (package name, label) pairs, sorted by package name.
     *
     * Some vendor ROMs gate the bulk PackageManager query behind their own
     * "read app list" permission and return nothing despite QUERY_ALL_PACKAGES
     * (seen in the wild: a report with 0 system apps). When the direct query
     * comes back empty or implausibly small, fall back to enumerating system
     * packages through the already-authorized Shizuku channel instead.
     */
    private fun collectSystemApps(): List<Pair<String, String>> {
        val pm = packageManager
        val direct = runCatching {
            pm.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { it.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0 }
                .map { it.packageName to pm.getApplicationLabel(it).toString() }
        }.getOrDefault(emptyList())
        // A real device always has well over a hundred system apps; a handful
        // means the ROM filtered the query, so try the Shizuku channel too.
        if (direct.size >= MIN_PLAUSIBLE_SYSTEM_APPS) return direct.sortedBy { it.first }
        val viaShizuku = systemAppsViaShizuku(pm)
        return (if (viaShizuku.size > direct.size) viaShizuku else direct).sortedBy { it.first }
    }

    /** Enumerates system packages via `cmd package list packages -s` under Shizuku's identity. */
    private fun systemAppsViaShizuku(pm: PackageManager): List<Pair<String, String>> {
        val authorized = runCatching {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
        if (!authorized) return emptyList()
        val output = runCatching {
            PackageBinder.execute(listOf("list", "packages", "-s")).output
        }.getOrNull() ?: return emptyList()
        return output.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("package:") }
            .map { it.removePrefix("package:").trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .map { packageName ->
                val label = runCatching {
                    pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
                }.getOrNull()?.takeIf { it.isNotBlank() } ?: packageName
                packageName to label
            }
            .toList()
    }

    /** Opens a mail composer to the feedback mailbox; the user reviews and sends it themselves. */
    private fun openMailComposer(subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$FEEDBACK_EMAIL")).apply {
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.feedback_no_mail_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyQqGroup(showToast: Boolean = true) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("QQ group", QQ_GROUP))
        if (showToast) Toast.makeText(this, R.string.qq_group_copied, Toast.LENGTH_SHORT).show()
    }

    private fun openQqGroup() {
        val uri = Uri.parse("mqqapi://card/show_pslcard?src_type=internal&version=1&uin=$QQ_GROUP&card_type=group&source=qrcode")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            copyQqGroup(showToast = false)
            Toast.makeText(this, R.string.qq_group_open_failed, Toast.LENGTH_SHORT).show()
        }
    }

    /** Opens a project or setup link in the user's browser. */
    private fun openLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.settings_open_link_failed, Toast.LENGTH_SHORT).show()
        }
    }
}
