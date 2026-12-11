package com.prism.studio.pipeline.step02_discovery

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pipeline Step 2: App Discovery.
 *
 * Queries PackageManager on a background dispatcher for all launchable
 * activities (ACTION_MAIN + CATEGORY_LAUNCHER) and caches the sorted list.
 */
data class DiscoveredApp(
    val label: String,
    val packageName: String,
    val activityName: String,
    val componentName: ComponentName,
    val resolveInfo: ResolveInfo
)

class AppDiscovery(private val context: Context) {

    @Volatile
    private var cachedApps: List<DiscoveredApp>? = null

    suspend fun discoverLaunchableApps(forceRefresh: Boolean = false): List<DiscoveredApp> =
        withContext(Dispatchers.IO) {
            if (!forceRefresh) {
                cachedApps?.let { return@withContext it }
            }

            val pm = context.packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val resolved: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            }

            val apps = resolved
                .asSequence()
                .mapNotNull { info ->
                    val activityInfo = info.activityInfo ?: return@mapNotNull null
                    val packageName = activityInfo.packageName ?: return@mapNotNull null
                    val activityName = activityInfo.name ?: return@mapNotNull null
                    val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                        .ifEmpty { packageName }

                    DiscoveredApp(
                        label = label,
                        packageName = packageName,
                        activityName = activityName,
                        componentName = ComponentName(packageName, activityName),
                        resolveInfo = info
                    )
                }
                .distinctBy { it.componentName }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
                .toList()

            cachedApps = apps
            apps
        }

    fun clearCache() {
        cachedApps = null
    }
}
