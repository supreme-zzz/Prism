package com.prism.studio.pipeline.step01_permissions

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings

/**
 * Pipeline Step 1: Permission Gate.
 *
 * Verifies that Prism holds package-query visibility (QUERY_ALL_PACKAGES) and
 * unknown-app installation capability (REQUEST_INSTALL_PACKAGES), and builds
 * system intents when the user needs to grant install permission.
 */
data class PermissionStatus(
    val canQueryAllPackages: Boolean,
    val canRequestPackageInstalls: Boolean
)

class PermissionGate(private val context: Context) {

    fun checkStatus(): PermissionStatus {
        val canQuery = context.checkSelfPermission(android.Manifest.permission.QUERY_ALL_PACKAGES) ==
            PackageManager.PERMISSION_GRANTED
        val canInstall = context.packageManager.canRequestPackageInstalls()
        return PermissionStatus(
            canQueryAllPackages = canQuery,
            canRequestPackageInstalls = canInstall
        )
    }

    fun buildInstallPermissionIntent(): Intent {
        return Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
