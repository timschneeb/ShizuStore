/*
 * SPDX-FileCopyrightText: 2026 Tim Schneeberger
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package me.timschneeberger.shizustore.compose.ui.details.composable

import android.os.Build
import me.timschneeberger.shizustore.R
import me.timschneeberger.shizustore.compose.composable.app.ProgressBar
import me.timschneeberger.shizustore.data.api.Availability
import me.timschneeberger.shizustore.data.model.DownloadStatus
import me.timschneeberger.shizustore.data.model.ResolvedApp
import me.timschneeberger.shizustore.data.room.entity.Download
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.VANILLA_ICE_CREAM])
class InstallButtonTest {

    private val context = RuntimeEnvironment.getApplication()

    @Test
    fun incompatibleAppDisablesInstall() {
        val state = installButtonState(
            context = context,
            app = app(),
            download = null,
            canOpen = true,
            runsOnThisDevice = false
        )

        assertEquals(
            context.getString(R.string.details_version_incompatible),
            state.primary.label
        )
        assertEquals(InstallAction.INSTALL, state.primary.action)
        assertFalse(state.primary.enabled)
        assertNull(state.secondary)
        assertEquals(ProgressBar.None, state.bar)
    }

    @Test
    fun installedIncompatibleAppStillOffersOpenAndUninstall() {
        val state = installButtonState(
            context = context,
            app = app(installedVersionCode = 1),
            download = null,
            canOpen = true,
            runsOnThisDevice = false
        )

        assertEquals(context.getString(R.string.action_open), state.primary.label)
        assertEquals(InstallAction.OPEN, state.primary.action)
        assertTrue(state.primary.enabled)
        assertEquals(InstallAction.UNINSTALL, state.secondary?.action)
    }

    @Test
    fun completedDownloadDoesNotBypassIncompatibility() {
        val state = installButtonState(
            context = context,
            app = app(),
            download = completedDownload(),
            canOpen = true,
            runsOnThisDevice = false
        )

        assertEquals(
            context.getString(R.string.details_version_incompatible),
            state.primary.label
        )
        assertEquals(InstallAction.INSTALL, state.primary.action)
        assertFalse(state.primary.enabled)
    }

    @Test
    fun compatibleAppKeepsInstallAction() {
        val state = installButtonState(
            context = context,
            app = app(),
            download = null,
            canOpen = true,
            runsOnThisDevice = true
        )

        assertEquals(context.getString(R.string.action_install), state.primary.label)
        assertEquals(InstallAction.INSTALL, state.primary.action)
        assertTrue(state.primary.enabled)
    }

    @Test
    fun linkOnlyAvailabilityStillOpensLinkWhenIncompatible() {
        val state = installButtonState(
            context = context,
            app = app(availability = Availability.LINK_ONLY),
            download = null,
            canOpen = true,
            runsOnThisDevice = false
        )

        assertEquals(context.getString(R.string.action_open_link), state.primary.label)
        assertEquals(InstallAction.OPEN_LINK, state.primary.action)
        assertTrue(state.primary.enabled)
    }

    private fun app(
        installedVersionCode: Long? = null,
        availability: Availability = Availability.DIRECT_APK
    ) = ResolvedApp(
        packageName = "com.example.app",
        repoName = "main",
        name = "Example",
        summary = "",
        iconUrl = null,
        versionCode = 1,
        versionName = "1.0",
        signer = null,
        size = 1,
        minSdk = 24,
        installedVersionCode = installedVersionCode,
        installedSigner = null,
        slug = "example",
        availability = availability,
        candidateId = 1
    )

    private fun completedDownload() = Download(
        packageName = "com.example.app",
        repoId = -1,
        versionCode = 1,
        displayName = "Example",
        iconUrl = null,
        size = 1,
        status = DownloadStatus.COMPLETED,
        apkUrl = "https://example/app.apk",
        apkName = "app.apk",
        hash = "hash",
        signer = null,
        appSlug = "example"
    )
}
