package com.phairplay.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.appcompat.app.AlertDialog
import com.phairplay.R
import com.phairplay.util.Logger

/**
 * CastScreenAccess — reads and requests the "Display over other apps" special access.
 *
 * WHY: Android 10+ only lets Hearth open itself for an incoming cast when this access is granted,
 * and some TVs have no screen for granting it, so the ADB command is offered as a fallback.
 *
 * Example:
 *   if (!CastScreenAccess.isGranted(context)) CastScreenAccess.request(context)
 */
internal object CastScreenAccess {

    fun isGranted(context: Context): Boolean = Settings.canDrawOverlays(context)

    /** Opens Android's own permission screen, or explains the ADB route when there is none. */
    fun request(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        )
        try {
            context.startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            Logger.w("This TV has no overlay permission screen (${error.javaClass.simpleName})")
            showAdbHelp(context)
        } catch (error: SecurityException) {
            Logger.w("The overlay permission screen is blocked (${error.javaClass.simpleName})")
            showAdbHelp(context)
        }
    }

    private fun showAdbHelp(context: Context) {
        AlertDialog.Builder(context)
            .setTitle(R.string.setting_open_on_cast)
            .setMessage(context.getString(R.string.setting_open_on_cast_adb, context.packageName))
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
}
