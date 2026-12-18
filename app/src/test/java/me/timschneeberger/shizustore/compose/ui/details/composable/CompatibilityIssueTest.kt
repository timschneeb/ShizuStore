/*
 * SPDX-FileCopyrightText: 2026 Tim Schneeberger
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package me.timschneeberger.shizustore.compose.ui.details.composable

import android.os.Build
import me.timschneeberger.shizustore.data.model.AppSource
import me.timschneeberger.shizustore.data.model.ResolvedApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.VANILLA_ICE_CREAM])
class CompatibilityIssueTest {

    @Test
    fun compatibleSourceHasNoIssue() {
        val issue = compatibilityIssue(
            minSdk = 24,
            sources = listOf(source(abi = listOf("arm64-v8a"), minSdk = 24)),
            deviceSdk = 35,
            deviceAbis = listOf("arm64-v8a")
        )

        assertNull(issue)
    }

    @Test
    fun universalSourceWithTooNewMinSdkReportsMinSdk() {
        val issue = compatibilityIssue(
            minSdk = 24,
            sources = listOf(source(minSdk = 36)),
            deviceSdk = 35,
            deviceAbis = listOf("arm64-v8a")
        )

        assertEquals(CompatibilityIssue.MinSdk(36), issue)
    }

    @Test
    fun unsupportedAbiReportsBothAbiLists() {
        val issue = compatibilityIssue(
            minSdk = 24,
            sources = listOf(
                source(abi = listOf("x86_64"), minSdk = 24),
                source(abi = listOf("x86_64", "x86"), minSdk = 24)
            ),
            deviceSdk = 35,
            deviceAbis = listOf("arm64-v8a", "armeabi-v7a")
        )

        assertEquals(
            CompatibilityIssue.Abi(
                appAbis = listOf("x86_64", "x86"),
                deviceAbis = listOf("arm64-v8a", "armeabi-v7a")
            ),
            issue
        )
    }

    @Test
    fun abiCompatibleButTooNewReportsLowestMinSdk() {
        val issue = compatibilityIssue(
            minSdk = 24,
            sources = listOf(
                source(abi = listOf("x86_64"), minSdk = 24),
                source(abi = listOf("arm64-v8a"), minSdk = 37),
                source(abi = listOf("armeabi-v7a"), minSdk = 36)
            ),
            deviceSdk = 35,
            deviceAbis = listOf("arm64-v8a", "armeabi-v7a")
        )

        assertEquals(CompatibilityIssue.MinSdk(36), issue)
    }

    @Test
    fun emptySourcesFallBackToAppMinSdk() {
        assertEquals(
            CompatibilityIssue.MinSdk(36),
            compatibilityIssue(
                minSdk = 36,
                sources = emptyList(),
                deviceSdk = 35,
                deviceAbis = listOf("arm64-v8a")
            )
        )
        assertNull(
            compatibilityIssue(
                minSdk = 24,
                sources = emptyList(),
                deviceSdk = 35,
                deviceAbis = listOf("arm64-v8a")
            )
        )
    }

    /** Unknown device ABIs must not hide every source. */
    @Test
    fun emptyDeviceAbisSkipsFiltering() {
        val issue = compatibilityIssue(
            minSdk = 24,
            sources = listOf(source(abi = listOf("x86_64"), minSdk = 24)),
            deviceSdk = 35,
            deviceAbis = emptyList()
        )

        assertNull(issue)
    }

    @Test
    fun oneCompatibleSourceIsEnough() {
        val issue = compatibilityIssue(
            minSdk = 24,
            sources = listOf(
                source(abi = listOf("x86_64"), minSdk = 24),
                source(minSdk = 24)
            ),
            deviceSdk = 35,
            deviceAbis = listOf("arm64-v8a")
        )

        assertNull(issue)
    }

    private fun source(abi: List<String> = emptyList(), minSdk: Int) = AppSource(
        app = ResolvedApp(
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
            installedVersionCode = null,
            installedSigner = null
        ),
        nativeCode = abi
    )
}
