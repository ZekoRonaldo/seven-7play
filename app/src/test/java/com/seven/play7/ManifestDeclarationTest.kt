package com.seven.play7

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import androidx.media3.session.SessionToken
import com.seven.play7.playback.PlaybackService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Guards the declarations in AndroidManifest.xml that the code silently depends on.
 *
 * These are cheap and they are the difference between "it compiles" and "it starts":
 * the debug-6 build passed unit tests, lint and assemble, then died on its first frame
 * because PlaybackService was never declared, so SessionToken could not resolve it.
 * Every check here fails on that build.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ManifestDeclarationTest {

    private val app get() = RuntimeEnvironment.getApplication()
    private val pm get() = app.packageManager
    private val service = ComponentName(app, PlaybackService::class.java)

    /** The exact call that crashed on device, in the same way PlayerConnection makes it. */
    @Test
    fun playbackServiceResolvesAsAMediaSession() {
        val token = SessionToken(app, service)
        assertNotNull("SessionToken could not be built for PlaybackService", token)
    }

    @Test
    fun playbackServiceIsDeclaredAsAForegroundMediaService() {
        val info = pm.getServiceInfo(service, PackageManager.ComponentInfoFlags.of(0))
        assertNotNull("PlaybackService is not declared in the manifest", info)
        assertFalse("PlaybackService must not be exported", info.exported)
        val type = runCatching {
            info.javaClass.getMethod("getForegroundServiceType").invoke(info) as Int
        }.getOrElse {
            info.javaClass.getField("foregroundServiceType").getInt(info)
        }
        assertTrue(
            "PlaybackService must declare foregroundServiceType=mediaPlayback, was $type",
            type and ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK != 0,
        )
    }

    /** Every permission the app asks for at runtime, and the ones the player service needs. */
    @Test
    fun runtimePermissionsAreDeclaredInTheManifest() {
        val declared = declaredPermissions()
        val required = listOf(
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.FOREGROUND_SERVICE,
            Manifest.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK,
        )
        val missing = required.filterNot { it in declared }
        assertTrue("Manifest does not declare $missing", missing.isEmpty())
    }

    /**
     * READ_EXTERNAL_STORAGE is capped at API 32 in the manifest, so the platform hides it
     * from the package on a newer device; check the source manifest for it instead.
     */
    @Test
    fun storagePermissionForOlderDevicesIsDeclared() {
        val manifest = java.io.File("src/main/AndroidManifest.xml").readText()
        assertTrue(
            "Manifest does not declare READ_EXTERNAL_STORAGE",
            manifest.contains("android.permission.READ_EXTERNAL_STORAGE"),
        )
        assertTrue(
            "READ_EXTERNAL_STORAGE must be capped at API 32",
            manifest.contains("maxSdkVersion=\"32\""),
        )
    }

    /** A declared component whose class is missing or renamed crashes the same way. */
    @Test
    fun everyDeclaredComponentHasAClass() {
        val flags = PackageManager.PackageInfoFlags.of(
            (PackageManager.GET_ACTIVITIES or PackageManager.GET_SERVICES or
                PackageManager.GET_RECEIVERS).toLong(),
        )
        val info = pm.getPackageInfo(app.packageName, flags)
        val names = buildList {
            info.activities?.forEach { add(it.name) }
            info.services?.forEach { add(it.name) }
            info.receivers?.forEach { add(it.name) }
        }
        assertTrue("No components found in the manifest at all", names.isNotEmpty())
        names.forEach { name ->
            assertNotNull("Declared component $name has no class", Class.forName(name))
        }
    }

    private fun declaredPermissions(): Set<String> {
        val flags = PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
        val requested = pm.getPackageInfo(app.packageName, flags).requestedPermissions
        return requested?.toSet() ?: emptySet()
    }
}
