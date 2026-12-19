package app.xtoray.hd.ui.tv.main

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import app.xtoray.hd.ui.mobile.main.MainAction
import app.xtoray.hd.ui.mobile.main.MainActivity
import app.xtoray.hd.ui.mobile.main.component.MainDestination
import app.xtoray.hd.ui.tv.about.TvAboutActivity
import app.xtoray.hd.ui.tv.assets.TvUserAssetActivity
import app.xtoray.hd.ui.tv.backup.TvBackupActivity
import app.xtoray.hd.ui.tv.logcat.TvLogcatActivity
import app.xtoray.hd.ui.tv.perappproxy.TvPerAppProxyActivity
import app.xtoray.hd.ui.tv.settings.TvSettingsActivity
import app.xtoray.hd.ui.tv.subscription.TvSubSettingActivity
import app.xtoray.hd.ui.tv.updates.TvCheckUpdateActivity
import app.xtoray.hd.vm.MainViewModel
import app.xtoray.hd.ui.tv.routing.TvRoutingSettingActivity
import app.xtoray.hd.ui.tv.scanner.TvQrScanContract
import kotlin.math.roundToInt

/** Owns the TV presentation and destinations; import behavior is shared with the phone. */
class TvMainActivity : MainActivity() {
    private val qrScanner = registerForActivityResult(TvQrScanContract()) { text ->
        if (text != null) mainViewModel.onAction(MainAction.ImportBatchConfig(text))
    }

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    override fun MainContent(mainViewModel: MainViewModel, onAction: (MainAction) -> Unit, onNavigate: (MainDestination) -> Unit) {
        val platform = LocalBringIntoViewSpec.current
        val scrollSpec = remember(platform) { PixelAlignedBringIntoViewSpec(platform) }
        CompositionLocalProvider(LocalBringIntoViewSpec provides scrollSpec) {
            TvMainScreen(mainViewModel, { action ->
                if (action == MainAction.ImportQRcode) qrScanner.launch(Unit) else onAction(action)
            }) { destination ->
                val activityClass = when (destination) {
                    MainDestination.BackupRestore -> TvBackupActivity::class.java
                    MainDestination.Logcat -> TvLogcatActivity::class.java
                    MainDestination.PerAppProxy -> TvPerAppProxyActivity::class.java
                    MainDestination.Routing -> TvRoutingSettingActivity::class.java
                    MainDestination.About -> TvAboutActivity::class.java
                    MainDestination.Settings -> TvSettingsActivity::class.java
                    MainDestination.Subscriptions -> TvSubSettingActivity::class.java
                    MainDestination.UserAssets -> TvUserAssetActivity::class.java
                    MainDestination.CheckUpdate -> TvCheckUpdateActivity::class.java
                    else -> return@TvMainScreen onNavigate(destination)
                }
                settingsActivityLauncher.launch(Intent(this, activityClass))
            }
        }
    }
}

internal fun pixelAlignedScrollDistance(distance: Float): Float = distance.roundToInt().toFloat()

/**
 * Isolates [ExperimentalFoundationApi] while retaining the platform focus policy and rounding its
 * movement to lazy-list pixels, preventing one-pixel oscillation on Android TV. Reevaluate when
 * BringIntoViewSpec becomes stable; remove this adapter when the stable platform policy returns
 * pixel-aligned distances on the supported Compose and TV versions.
 */
@OptIn(ExperimentalFoundationApi::class)
private class PixelAlignedBringIntoViewSpec(
    private val delegate: BringIntoViewSpec
) : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float
    ): Float = pixelAlignedScrollDistance(
        delegate.calculateScrollDistance(offset = offset, size = size, containerSize = containerSize)
    )
}
