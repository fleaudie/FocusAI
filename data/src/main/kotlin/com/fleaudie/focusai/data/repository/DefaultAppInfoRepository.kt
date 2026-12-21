package com.fleaudie.focusai.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.fleaudie.focusai.core.model.AppInfo
import com.fleaudie.focusai.domain.repository.AppInfoRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import com.fleaudie.focusai.core.common.DispatcherProvider
import kotlinx.coroutines.withContext

class DefaultAppInfoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dispatchers: DispatcherProvider,
) : AppInfoRepository {

    override suspend fun getAppInfo(): AppInfo =
        withContext(dispatchers.io) {
            val packageInfo = getPackageInfo()

            AppInfo(
                applicationId = context.packageName,
                versionName = packageInfo.versionName.orEmpty(),
                versionCode = getVersionCode(packageInfo),
                isDebuggable = isApplicationDebuggable(),
            )
        }

    @Suppress("DEPRECATION")
    private fun getPackageInfo(): PackageInfo {
        val packageManager = context.packageManager

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0L),
            )
        } else {
            packageManager.getPackageInfo(
                context.packageName,
                0,
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun getVersionCode(
        packageInfo: PackageInfo,
    ): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            packageInfo.versionCode.toLong()
        }
    }

    private fun isApplicationDebuggable(): Boolean {
        return (
                context.applicationInfo.flags and
                        ApplicationInfo.FLAG_DEBUGGABLE
                ) != 0
    }
}
