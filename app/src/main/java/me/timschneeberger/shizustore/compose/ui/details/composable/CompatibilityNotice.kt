/*
 * SPDX-FileCopyrightText: 2026 Tim Schneeberger
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package me.timschneeberger.shizustore.compose.ui.details.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import me.timschneeberger.shizustore.R
import me.timschneeberger.shizustore.data.model.AppSource
import me.timschneeberger.shizustore.data.model.DeviceProfile
import me.timschneeberger.shizustore.util.AndroidVersion

internal sealed interface CompatibilityIssue {
    data class MinSdk(val minSdk: Int) : CompatibilityIssue

    data class Abi(
        val appAbis: List<String>,
        val deviceAbis: List<String>
    ) : CompatibilityIssue
}

internal fun compatibilityIssue(
    minSdk: Int,
    sources: List<AppSource>,
    deviceSdk: Int = DeviceProfile.sdkInt,
    deviceAbis: List<String> = DeviceProfile.abis
): CompatibilityIssue? {
    if (sources.isEmpty()) {
        return minSdk.takeIf { DeviceProfile.isIncompatible(it, deviceSdk) }
            ?.let(CompatibilityIssue::MinSdk)
    }
    if (sources.any { source ->
            DeviceProfile.supports(source.nativeCode, deviceAbis) &&
                !DeviceProfile.isIncompatible(source.app.minSdk, deviceSdk)
        }
    ) {
        return null
    }
    val abiCompatible = sources.filter { DeviceProfile.supports(it.nativeCode, deviceAbis) }
    if (abiCompatible.isEmpty()) {
        return CompatibilityIssue.Abi(
            appAbis = sources.flatMap { it.nativeCode }.distinct(),
            deviceAbis = deviceAbis.distinct()
        )
    }
    return CompatibilityIssue.MinSdk(abiCompatible.minOf { it.app.minSdk })
}

@Composable
fun CompatibilityNotice(
    minSdk: Int,
    sources: List<AppSource> = emptyList(),
    modifier: Modifier = Modifier
) {
    val issue = compatibilityIssue(minSdk, sources) ?: return
    val message = when (issue) {
        is CompatibilityIssue.MinSdk -> stringResource(
            R.string.details_incompatible_notice,
            apiLevelLabel(issue.minSdk),
            apiLevelLabel(DeviceProfile.sdkInt)
        )

        is CompatibilityIssue.Abi -> stringResource(
            R.string.details_abi_incompatible_notice,
            issue.appAbis.joinToString(", "),
            issue.deviceAbis.joinToString(", ")
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = dimensionResource(R.dimen.spacing_large),
                top = dimensionResource(R.dimen.spacing_xsmall),
                end = dimensionResource(R.dimen.spacing_large),
                bottom = dimensionResource(R.dimen.spacing_small)
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.spacing_large),
                vertical = dimensionResource(R.dimen.spacing_medium)
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_warning),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun apiLevelLabel(apiLevel: Int): String =
    AndroidVersion.name(apiLevel) ?: stringResource(R.string.details_api_level, apiLevel)
