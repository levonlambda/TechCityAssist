package com.techcity.techcityassist

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.ripple
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration

/**
 * How much longer than the platform long-press timeout a finger must stay
 * down before the extended action fires. Spec: three times the standard
 * long press.
 */
const val EXTENDED_LONG_PRESS_MULTIPLIER = 3L

/**
 * Three-stage press for phone cards (spec: compare-with-phased-out-phones).
 *
 * - release before the long-press timeout       -> [onClick]
 * - release between the two thresholds          -> [onLongClick]
 * - still held at 3x the long-press timeout     -> [onExtendedLongClick]
 *
 * Exactly one callback fires per gesture: the ordinary long press is only
 * delivered on release, so holding straight through to the extended
 * threshold never marks a card as a side effect. A drag that the parent
 * list consumes cancels the gesture before either threshold, matching
 * `combinedClickable`. The card keeps its ripple: the press interaction is
 * driven by hand on a local [MutableInteractionSource].
 *
 * Haptics: one pulse at the first threshold, a double pulse at the second,
 * through the host view (no VIBRATE permission needed).
 */
fun Modifier.extendedCombinedClickable(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onExtendedLongClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val view = LocalView.current
    val longPressTimeout = LocalViewConfiguration.current.longPressTimeoutMillis
    val extendedTimeout = longPressTimeout * EXTENDED_LONG_PRESS_MULTIPLIER

    // Always call the latest lambdas without restarting the pointer handler.
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongClick by rememberUpdatedState(onLongClick)
    val currentOnExtendedLongClick by rememberUpdatedState(onExtendedLongClick)

    this
        .indication(interactionSource, ripple())
        .pointerInput(longPressTimeout) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val press = PressInteraction.Press(down.position)
                interactionSource.tryEmit(press)

                // Stage 1: tap vs. first threshold.
                // The AwaitPointerEventScope timeout returns null when the
                // timer wins; the inner pair distinguishes "released" from
                // "cancelled by a scroll".
                val stageOne: Pair<PointerInputChange?, Unit>? =
                    withTimeoutOrNull(longPressTimeout) { waitForUpOrCancellation() to Unit }
                if (stageOne != null) {
                    finish(stageOne.first, interactionSource, press) { currentOnClick() }
                    return@awaitEachGesture
                }

                // First threshold reached: ordinary long press is now armed.
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)

                // Stage 2: ordinary long press (on release) vs. extended threshold.
                val stageTwo: Pair<PointerInputChange?, Unit>? =
                    withTimeoutOrNull(extendedTimeout - longPressTimeout) { waitForUpOrCancellation() to Unit }
                if (stageTwo != null) {
                    finish(stageTwo.first, interactionSource, press) { currentOnLongClick() }
                    return@awaitEachGesture
                }

                // Extended threshold reached while still held.
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                view.postDelayed(
                    { view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) },
                    90L
                )
                interactionSource.tryEmit(PressInteraction.Release(press))
                currentOnExtendedLongClick()

                // Swallow the rest of this gesture so the eventual release
                // cannot be read as a tap by anything else.
                do {
                    val event = awaitPointerEvent()
                    event.changes.forEach { it.consume() }
                } while (event.changes.any { it.pressed })
            }
        }
}

/**
 * Completes a gesture that ended before the extended threshold: a real
 * release runs [action]; a cancellation (scroll took over) runs nothing.
 */
private inline fun finish(
    up: PointerInputChange?,
    interactionSource: MutableInteractionSource,
    press: PressInteraction.Press,
    action: () -> Unit
) {
    if (up != null) {
        up.consume()
        interactionSource.tryEmit(PressInteraction.Release(press))
        action()
    } else {
        interactionSource.tryEmit(PressInteraction.Cancel(press))
    }
}
