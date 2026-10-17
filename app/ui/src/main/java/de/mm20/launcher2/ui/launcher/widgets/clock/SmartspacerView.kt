package de.mm20.launcher2.ui.launcher.widgets.clock

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import com.kieronquinn.app.smartspacer.sdk.client.SmartspacerClient
import com.kieronquinn.app.smartspacer.sdk.client.views.BcSmartspaceView
import com.kieronquinn.app.smartspacer.sdk.client.views.popup.Popup
import com.kieronquinn.app.smartspacer.sdk.client.views.popup.PopupFactory
import com.kieronquinn.app.smartspacer.sdk.model.SmartspaceTarget
import de.mm20.launcher2.ui.R

/**
 * Number of live [BcSmartspaceView]s. They all share the [SmartspacerClient] singleton, and
 * [SmartspacerClient.close] tears it down for all of them, so only close it when the last one is released.
 * Views are only created and released on the main thread.
 */
private var activeViews = 0

@RequiresApi(29)
@Composable
fun SmartspacerView(
    modifier: Modifier = Modifier,
) {

    val contentColor = LocalContentColor.current

    val popupFactory = remember {
        ComposePopupFactory()
    }

    Box(
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.align(Alignment.TopCenter)) {
            popupFactory.Popup()
        }
        AndroidView(
            modifier = modifier,
            factory = {
                val view = LayoutInflater
                    .from(it)
                    .inflate(R.layout.smartspacer, null, false) as BcSmartspaceView

                view.setApplyShadowIfRequired(false)
                view.setTintColour(contentColor.toArgb())
                view.popupFactory = popupFactory

                activeViews++
                view
            },
            update = { view ->
                view.setTintColour(contentColor.toArgb())
            },
            onRelease = {
                activeViews--
                if (activeViews == 0) SmartspacerClient.close()
            }
        )
    }
}

private data class PopupState(
    val target: SmartspaceTarget,
    val launchIntent: (Intent?) -> Unit,
    val dismissAction: ((SmartspaceTarget) -> Unit)?,
    val aboutIntent: Intent?,
    val feedbackIntent: Intent?,
    val settingsIntent: Intent?
)

private class ComposePopupFactory : PopupFactory {
    var state by mutableStateOf<PopupState?>(null)

    override fun createPopup(
        context: Context,
        anchorView: View,
        target: SmartspaceTarget,
        backgroundColor: Int,
        textColour: Int,
        launchIntent: (Intent?) -> Unit,
        dismissAction: ((SmartspaceTarget) -> Unit)?,
        aboutIntent: Intent?,
        feedbackIntent: Intent?,
        settingsIntent: Intent?
    ): Popup {
        state = PopupState(
            target = target,
            launchIntent = launchIntent,
            dismissAction = dismissAction,
            aboutIntent = aboutIntent,
            feedbackIntent = feedbackIntent,
            settingsIntent = settingsIntent
        )
        return object : Popup {
            override fun dismiss() {
                state = null
            }

        }
    }

    @Composable
    fun Popup() {
        val state = state
        if (state != null) {
            DropdownMenuPopup(
                expanded = true,
                onDismissRequest = {
                    this.state = null
                }
            ) {

                val itemCount = (if (state.settingsIntent != null) 1 else 0) +
                        (if (state.feedbackIntent != null) 1 else 0) +
                        (if (state.aboutIntent != null) 1 else 0) +
                        (if (state.dismissAction != null) 1 else 0)

                var item = 0


                DropdownMenuGroup(
                    shapes = MenuDefaults.groupShapes(),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    if (state.settingsIntent != null) {
                        DropdownMenuItem(
                            shape = when {
                                item == 0 && itemCount - 1 == item -> MenuDefaults.standaloneItemShape
                                item == 0 -> MenuDefaults.leadingItemShape
                                item == itemCount - 1 -> MenuDefaults.trailingItemShape
                                else -> MenuDefaults.middleItemShape
                            },
                            text = {
                                Text(stringResource(R.string.smartspace_long_press_popup_settings))
                            },
                            leadingIcon = {
                                Icon(
                                    painterResource(R.drawable.settings_24px),
                                    null,
                                )
                            },
                            onClick = {
                                state.launchIntent(state.settingsIntent)
                            }
                        )

                        item++
                    }

                    if (state.feedbackIntent != null) {
                        DropdownMenuItem(
                            shape = when {
                                item == 0 && itemCount - 1 == item -> MenuDefaults.standaloneItemShape
                                item == 0 -> MenuDefaults.leadingItemShape
                                item == itemCount - 1 -> MenuDefaults.trailingItemShape
                                else -> MenuDefaults.middleItemShape
                            },
                            text = {
                                Text(stringResource(R.string.smartspace_long_press_popup_feedback))
                            },
                            leadingIcon = {
                                Icon(
                                    painterResource(R.drawable.feedback_24px),
                                    null,
                                )
                            },
                            onClick = {
                                state.launchIntent(state.feedbackIntent)
                            }
                        )

                        item++
                    }

                    if (state.aboutIntent != null) {
                        DropdownMenuItem(
                            shape = when {
                                item == 0 && itemCount - 1 == item -> MenuDefaults.standaloneItemShape
                                item == 0 -> MenuDefaults.leadingItemShape
                                item == itemCount - 1 -> MenuDefaults.trailingItemShape
                                else -> MenuDefaults.middleItemShape
                            },
                            text = {
                                Text(stringResource(R.string.smartspace_long_press_popup_about))
                            },
                            leadingIcon = {
                                Icon(
                                    painterResource(R.drawable.info_24px),
                                    null,
                                )
                            },
                            onClick = {
                                state.launchIntent(state.aboutIntent)
                            }
                        )

                        item++
                    }

                    if (state.dismissAction != null) {
                        DropdownMenuItem(
                            shape = when {
                                item == 0 && itemCount - 1 == item -> MenuDefaults.standaloneItemShape
                                item == 0 -> MenuDefaults.leadingItemShape
                                item == itemCount - 1 -> MenuDefaults.trailingItemShape
                                else -> MenuDefaults.middleItemShape
                            },
                            text = {
                                Text(stringResource(R.string.smartspace_long_press_popup_dismiss))
                            },
                            leadingIcon = {
                                Icon(
                                    painterResource(R.drawable.close_24px),
                                    null,
                                )
                            },
                            onClick = {
                                state.dismissAction(state.target)
                            }
                        )

                        item++
                    }
                }
            }
        }
    }
}
