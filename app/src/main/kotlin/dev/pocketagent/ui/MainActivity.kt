package dev.pocketagent.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.provider.Settings
import android.view.View
import android.window.OnBackInvokedDispatcher
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.Toast
import dev.pocketagent.android.LocalAddress
import dev.pocketagent.android.PocketAccessibilityService
import dev.pocketagent.android.PocketNotificationListener
import dev.pocketagent.android.SetupStores
import dev.pocketagent.bridge.McpHttpServer
import dev.pocketagent.bridge.PairingToken
import dev.pocketagent.llm.CheckResult
import dev.pocketagent.setup.AccessibilityState
import dev.pocketagent.setup.MicState
import dev.pocketagent.setup.SetupFacts
import dev.pocketagent.setup.SetupModel
import dev.pocketagent.setup.SetupStep
import dev.pocketagent.setup.isListenerEnabled
import dev.pocketagent.setup.StepStatus
import dev.pocketagent.ui.kit.Attention
import dev.pocketagent.ui.kit.DefaultShortcuts
import dev.pocketagent.ui.kit.ThemeMode
import dev.pocketagent.ui.kit.HomeState
import dev.pocketagent.ui.kit.Nav
import dev.pocketagent.ui.kit.Screens
import dev.pocketagent.ui.kit.SettingsState
import dev.pocketagent.ui.kit.Shell

/**
 * The app: welcome on first run, then Home, Activity and Settings. Provider, key, model and the accessibility
 * steps still use the older [SetupActivity] until those cards are redrawn in the new style.
 */
class MainActivity : ThemedActivity() {
    private val repository by lazy { SetupStores.repository(this) }
    private val settings by lazy { SetupStores.settings(this) }
    private val history by lazy { SetupStores.history(this) }
    private lateinit var content: FrameLayout
    private lateinit var shell: Shell
    private var editingShortcuts = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setDecorFitsSystemWindows(false)
        val host = FrameLayout(this)
        content = FrameLayout(this)
        host.addView(content, FrameLayout.LayoutParams(-1, -1))
        host.setOnApplyWindowInsetsListener { _, insets ->
            val bars = insets.getInsets(WindowInsets.Type.systemBars())
            (content.layoutParams as FrameLayout.LayoutParams).apply { topMargin = bars.top; bottomMargin = bars.bottom }
            content.requestLayout()
            insets
        }
        setContentView(host)
        shell = Shell(this, content, ::parentOf, ::build)
        val restored = savedInstanceState?.getString("screen")
        // A restored screen (after a theme change or rotation) comes back without animating and at the same scroll position.
        shell.reset(restored ?: if (settings.noticeAccepted) "home" else "welcome", settle = restored == null)
        savedInstanceState?.getInt("scrollY")?.let { shell.scrollTo(it) }
        // Android 13 and later send the back gesture here and never call onBackPressed.
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { goBack() }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::shell.isInitialized && shell.current in setOf("home", "settings", "activity")) shell.refresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        shell.current?.let { outState.putString("screen", it) }
        outState.putInt("scrollY", shell.scrollY())
    }

    /** Back: one pushed screen at a time, then Settings and Activity go to Home, then the app closes. */
    private fun goBack() {
        if (!shell.pop()) finish()
    }

    /** Only reached below Android 13; later versions use the callback registered in onCreate. */
    @SuppressLint("GestureBackNavigation") // Android 13+ goes through the callback registered in onCreate; this serves older phones.
    @Deprecated("Android 13 and later use the registered back callback")
    override fun onBackPressed() = goBack()

    /** The screen a screen belongs under, for Back when nothing is stacked beneath it. */
    private fun parentOf(name: String): String? = when {
        name == "activity" || name == "settings" -> "home"
        name == "blocked" || name == "licences" -> "settings"
        name.startsWith("detail") -> "activity"
        name == "notice" -> "welcome"
        else -> null
    }

    // --- screens ---

    private fun build(name: String, nav: Nav): View = when {
        name == "welcome" -> Screens.welcome(this, nav)
        name == "notice" -> Screens.notice(this, nav, onAccept = {
            settings.noticeAccepted = true
            shell.reset("home", Shell.Transition.FADE)
        })
        name == "activity" -> Screens.activity(this, nav, rows = HistoryFormat.rows(history.all()))
        name == "settings" -> Screens.settings(this, settingsState(), nav)
        name == "blocked" -> Screens.blockedApps(this, nav)
        name == "licences" -> Screens.licences(this, nav)
        name.startsWith("detail:") -> detailScreen(name.removePrefix("detail:").toLongOrNull(), nav)
        else -> Screens.home(this, homeState(), nav)
    }

    private fun detailScreen(id: Long?, nav: Nav): View {
        val entry = id?.let { history.find(it) } ?: return Screens.activity(this, nav, rows = HistoryFormat.rows(history.all()))
        return Screens.activityDetail(
            this, nav,
            HistoryFormat.detail(entry, System.currentTimeMillis(),
                onRun = { runTask(entry.task) },
                onDelete = {
                    history.remove(entry.id)
                    shell.reset("activity", Shell.Transition.FADE)
                },
            ),
        )
    }

    private fun runTask(text: String) {
        val host = TaskScreenHost.current
        if (host == null) {
            Toast.makeText(this, "Switch on Pocket Agent in accessibility settings first.", Toast.LENGTH_LONG).show()
        } else {
            host.startSetupTask(text)
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No browser found to open $url", Toast.LENGTH_LONG).show()
        }
    }

    private fun accessibilityOn() = AccessibilityState.isEnabled(
        Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES),
        packageName,
        PocketAccessibilityService::class.java.name,
    )

    private fun notificationsOn(): Boolean = isListenerEnabled(
        Settings.Secure.getString(contentResolver, "enabled_notification_listeners"),
        ComponentName(this, PocketNotificationListener::class.java).flattenToString(),
    )

    private fun micOn() = checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    private fun facts(): SetupFacts {
        val config = repository.load()
        return SetupFacts(
            noticeAccepted = settings.noticeAccepted,
            acceptedCustomHost = settings.acceptedCustomHost,
            config = config,
            modelCheck = if (repository.modelCheckPassed && config != null) CheckResult.Works else null,
            accessibilityOn = accessibilityOn(),
            microphone = if (micOn()) MicState.GRANTED else if (settings.microphoneAsked) MicState.DENIED else MicState.NOT_ASKED,
            bubbleOn = settings.bubbleOn,
            testTaskDone = repository.testTaskDone,
            notificationsOn = notificationsOn(),
        )
    }

    /** Settings > Microphone and the Home mic button: ask for the permission, or open the app's permission page if it is already on. */
    private fun requestMic() {
        if (micOn()) {
            openSettingsPage(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        } else {
            startActivity(Intent(this, SetupActivity::class.java).putExtra(SetupActivity.EXTRA_REQUEST_MIC, true))
        }
    }

    private fun openSettingsPage(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            openSetup()
        }
    }

    private fun openSetup() = startActivity(Intent(this, SetupActivity::class.java))

    private fun openAccessibility() {
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } catch (e: ActivityNotFoundException) {
            openSetup()
        }
    }

    private fun homeState(): HomeState {
        val eval = SetupModel.evaluate(facts())
        val current = eval.steps.firstOrNull { it.status == StepStatus.CURRENT }?.step
        val attention = when {
            eval.isReady -> null
            current == SetupStep.ACCESSIBILITY && eval.of(SetupStep.MODEL_CHECK).status == StepStatus.DONE ->
                Attention("Accessibility is off", "Pocket Agent can't tap or read the screen until you turn it on.", "Turn it on") { openAccessibility() }
            else -> Attention("Finish setting up", "Add your AI provider, key and model, then switch on accessibility.", "Continue setup") { openSetup() }
        }
        return HomeState(
            statusDetail = "Model works · Accessibility on" + if (settings.bubbleOn) " · Bubble on" else "",
            attention = attention,
            recent = HistoryFormat.recent(history.all()),
            usage = HistoryFormat.todayLine(history.all()),
            shortcuts = settings.shortcuts ?: DefaultShortcuts,
            editingShortcuts = editingShortcuts,
            onEditShortcuts = { editingShortcuts = !editingShortcuts; shell.refresh() },
            onRemoveShortcut = { gone ->
                settings.shortcuts = (settings.shortcuts ?: DefaultShortcuts).filter { it != gone }
                shell.refresh()
            },
            onAddShortcut = {
                ShortcutDialog.show(this) { text ->
                    settings.shortcuts = ((settings.shortcuts ?: DefaultShortcuts) + text).distinct()
                    shell.refresh()
                }
            },
            onRun = { text -> runTask(text) },
            micGranted = { micOn() },
            onNeedMic = { requestMic() },
        )
    }

    /** The full address of the computer link, for pasting. It holds no secret: the pairing code is separate. */
    private fun copyLinkAddress() {
        val address = LocalAddress.find()
        if (address == null) {
            Toast.makeText(this, "Connect this phone to Wi-Fi first.", Toast.LENGTH_SHORT).show()
            return
        }
        val url = "http://$address:${McpHttpServer.DEFAULT_PORT}/mcp"
        getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Pocket Agent address", url))
        Toast.makeText(this, "Address copied: $url", Toast.LENGTH_SHORT).show()
    }

    /** The one-line command that connects Claude Code to this phone. It holds the pairing token, so it is marked sensitive. */
    private fun copyLinkCommand() {
        val address = LocalAddress.find()
        val token = settings.linkToken
        if (address == null || token == null) {
            Toast.makeText(this, "Connect this phone to Wi-Fi first.", Toast.LENGTH_SHORT).show()
            return
        }
        val command = "claude mcp add --transport http pocket-agent http://$address:${McpHttpServer.DEFAULT_PORT}/mcp " +
            "--header \"Authorization: Bearer $token\""
        val clip = ClipData.newPlainText("Pocket Agent connect command", command)
        clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
        getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
        Toast.makeText(this, "Copied. Paste it in a terminal on your computer.", Toast.LENGTH_LONG).show()
    }

    private fun settingsState(): SettingsState {
        val config = repository.load()
        val version = try {
            "Version " + packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: PackageManager.NameNotFoundException) {
            "Pocket Agent"
        }
        return SettingsState(
            version = version,
            provider = config?.host?.removePrefix("api.")?.removePrefix("www.") ?: "Not set",
            keySaved = !config?.apiKey.isNullOrEmpty(),
            accessibilityOn = accessibilityOn(),
            micOn = micOn(),
            bubbleOn = settings.bubbleOn,
            onBubble = { settings.bubbleOn = it },
            talkBackOn = settings.talkBack,
            onTalkBack = { settings.talkBack = it },
            linkOn = settings.computerLink,
            onLink = {
                settings.computerLink = it
                if (it && !PairingToken.looksValid(settings.linkToken)) settings.linkToken = PairingToken.generate()
                shell.refresh()
            },
            linkAddress = if (settings.computerLink) LocalAddress.find()?.let { "$it:${McpHttpServer.DEFAULT_PORT}" } else null,
            onCopyLink = { copyLinkCommand() },
            onCopyAddress = { copyLinkAddress() },
            onResetLink = {
                SheetDialogs.confirm(this, "Reset pairing code?", "Computers already connected will stop working until you copy the new connect command.", "Reset") {
                    settings.linkToken = PairingToken.generate()
                    Toast.makeText(this, "New pairing code made.", Toast.LENGTH_SHORT).show()
                }
            },
            shortScreensOn = settings.shortScreens,
            onShortScreens = { settings.shortScreens = it },
            reuseRoutesOn = settings.reuseRoutes,
            onReuseRoutes = {
                settings.reuseRoutes = it
                if (!it) SetupStores.routes(this).clear()
            },
            onProvider = { openSetup() },
            onAccessibility = { openAccessibility() },
            onMic = { requestMic() },
            showHistory = true,
            historyOn = history.enabled,
            onHistory = { history.enabled = it },
            onClearHistory = {
                SheetDialogs.confirm(this, "Clear history?", "This removes the list of tasks on this phone. It can't be undone.", "Clear") {
                    history.clear()
                    shell.refresh()
                }
            },
            onRiskyInfo = {
                SheetDialogs.info(
                    this, "Ask before risky actions",
                    "Pocket Agent always asks before anything that sends, pays, posts or deletes. This is a safety rule and cannot be turned off.",
                )
            },
            onStar = { openUrl(REPO) },
            onReport = { openUrl("$REPO/issues/new") },
            theme = ThemeMode.current(this),
            onTheme = { mode ->
                if (mode != ThemeMode.current(this)) {
                    ThemeMode.set(this, mode)
                    recreate()
                }
            },
        )
    }

    private companion object {
        const val REPO = "https://github.com/ManojDevarajulu/PocketAgent"
    }
}
