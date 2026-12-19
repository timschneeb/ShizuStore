/*
 * SPDX-FileCopyrightText: 2026 Tim Schneeberger
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package me.timschneeberger.shizustore.data.model

import android.os.Build
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.VANILLA_ICE_CREAM])
class AppSourceTest {

    @Test
    fun installableSkipsIncompatibleInstalledSource() {
        val installedTooNew = AppSource(
            app = app(minSdk = 36, installedVersionCode = 1),
            installedPackageMatch = true
        )
        val compatible = AppSource(app = app(minSdk = 24))
        val sources = listOf(installedTooNew, compatible)

        assertEquals(installedTooNew, sources.preferredForThisDevice())
        assertEquals(compatible, sources.preferredInstallableForThisDevice())
    }

    @Test
    fun installableIsNullWhenNothingRunsOnThisDevice() {
        val sources = listOf(
            AppSource(app = app(minSdk = 36)),
            AppSource(app = app(minSdk = 37))
        )

        assertNull(sources.preferredInstallableForThisDevice())
    }

    @Test
    fun saveableFallsBackToIncompatibleSource() {
        val incompatible = AppSource(app = app(minSdk = 36).copy(candidateId = 1))
        val sources = listOf(incompatible)

        assertNull(sources.preferredInstallableForThisDevice())
        assertEquals(incompatible, sources.preferredSaveableForThisDevice())
        assertNull(emptyList<AppSource>().preferredSaveableForThisDevice())
    }

    @Test
    fun saveablePrefersCompatibleSourceOverIncompatibleInstalledSource() {
        val installedTooNew = AppSource(
            app = app(minSdk = 36, installedVersionCode = 1),
            installedPackageMatch = true
        )
        val compatible = AppSource(app = app(minSdk = 24))
        val sources = listOf(installedTooNew, compatible)

        assertEquals(compatible, sources.preferredInstallableForThisDevice())
        assertEquals(compatible, sources.preferredSaveableForThisDevice())
    }

    @Test
    fun sourceRequiresBothAbiAndMinSdk() {
        val source = AppSource(app = app(minSdk = 36), nativeCode = listOf("x86_64"))

        assertFalse(source.runsOnThisDevice)
        assertTrue(DeviceProfile.supports(emptyList(), emptyList()))
        assertTrue(DeviceProfile.supports(listOf("x86_64"), emptyList()))
        assertTrue(DeviceProfile.supports(listOf("x86_64"), listOf("x86_64")))
        assertFalse(DeviceProfile.supports(listOf("x86_64"), listOf("arm64-v8a")))
    }

    private fun app(minSdk: Int, installedVersionCode: Long? = null) = ResolvedApp(
        packageName = "com.example.app",
        repoName = "main",
        name = "Example",
        summary = "",
        iconUrl = null,
        versionCode = 1,
        versionName = "1.0",
        signer = null,
        size = 1,
        minSdk = minSdk,
        installedVersionCode = installedVersionCode,
        installedSigner = null
    )
}
