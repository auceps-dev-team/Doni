package com.pennywiseai.tracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.pennywiseai.tracker.R
import com.pennywiseai.tracker.data.database.entity.ProfileEntity
import com.pennywiseai.tracker.ui.theme.Dimensions
import com.pennywiseai.tracker.ui.theme.Spacing
import java.time.LocalTime

@Composable
fun GreetingCard(
    modifier: Modifier = Modifier,
    userName: String = "User",
    profileImageUri: String? = null,
    profileBackgroundColor: Int = 0,
    onAvatarClick: () -> Unit = {},
    onMenuClick: () -> Unit = {},
    profiles: List<ProfileEntity> = emptyList(),
    selectedProfileId: Long? = null,
    onProfileSelected: (Long?) -> Unit = {},
    /** A line under the name, e.g. when SMS were last read. */
    status: (@Composable () -> Unit)? = null,
) {
    // Time of day only: the hero card carries "11 days left".
    val hour = remember { LocalTime.now().hour }
    val greeting = stringResource(
        when (hour) {
            in 5..11 -> R.string.greeting_good_morning
            in 12..16 -> R.string.greeting_good_afternoon
            in 17..21 -> R.string.greeting_good_evening
            else -> R.string.greeting_good_night
        }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimensions.Padding.content),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Greeting over a big name: the Expressive header every tab shares.
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = userName.ifBlank { stringResource(R.string.greeting_default_user_name) },
                    style = MaterialTheme.typography.headlineLargeEmphasized,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Header actions: More and the avatar; the profile filter only when there's a choice.
            if (profiles.size > 1) {
                var showProfileMenu by remember { mutableStateOf(false) }
                Box {
                    HeaderIcon(
                        icon = profileFilterIcon(profiles, selectedProfileId),
                        label = stringResource(R.string.greeting_profile_filter),
                        onClick = { showProfileMenu = true }
                    )
                    ProfileFilterDropdown(
                        expanded = showProfileMenu,
                        profiles = profiles,
                        selectedProfileId = selectedProfileId,
                        onProfileSelected = onProfileSelected,
                        onDismiss = { showProfileMenu = false }
                    )
                }
            }
            HeaderIcon(Icons.Default.MoreHoriz, stringResource(R.string.greeting_more_options), onMenuClick)

            Spacer(modifier = Modifier.width(Spacing.xs))

            // The avatar in a cookie shape. Tapping opens Settings, like the avatar on
            // every other tab.
            ProfileAvatar(
                name = userName,
                imageUri = profileImageUri,
                backgroundColor = profileBackgroundColor,
                size = Dimensions.Icon.avatar,
                shape = MaterialShapes.Cookie9Sided.toShape(),
                onClick = onAvatarClick,
            )
        }
        status?.invoke()
    }
}

@Composable
private fun HeaderIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(Dimensions.Component.minTouchTarget),
        shapes = IconButtonDefaults.shapes()
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
