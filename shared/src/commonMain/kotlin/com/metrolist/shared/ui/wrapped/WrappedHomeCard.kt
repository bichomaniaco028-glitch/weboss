@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.wrapped

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.wrapped
import com.metrolist.shared.generated.resources.wrapped_home_body
import com.metrolist.shared.generated.resources.wrapped_home_card_dismissed
import com.metrolist.shared.settings.Settings
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

internal fun wrappedHomeCardPending(today: LocalDate): Boolean =
    today.month == Month.DECEMBER && Settings.shared.wrappedCardDismissedYear != today.year

/** The Home card runs from December 3 until it is swiped away or the recap is watched to its last chapter. */
internal fun wrappedHomeCardDue(today: LocalDate): Boolean = wrappedHomeCardPending(today) && today.day >= 3

/**
 * A December Home card announcing this year's Metrolist Wrapped. Tapping opens the recap; swiping it away
 * retires it for the year and reports where Wrapped stays available through [onDismissed].
 */
@Composable
fun WrappedHomeCard(
    onClick: () -> Unit,
    onDismissed: (message: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    var dismissed by remember { mutableStateOf(false) }
    if (dismissed || !wrappedHomeCardDue(today)) return
    val message = stringResource(Res.string.wrapped_home_card_dismissed, today.year.toString())
    val state =
        remember {
            SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, positionalThreshold = { it * 0.4f })
        }
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = {},
        onDismiss = {
            Settings.shared.wrappedCardDismissedYear = today.year
            dismissed = true
            onDismissed(message)
        },
    ) {
        WrappedHomeCardContent(today.year.toString(), onClick)
    }
}

@Composable
internal fun WrappedHomeCardContent(
    year: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = shape,
        color = Color(0xFF32147E),
        contentColor = Color.White,
    ) {
        Box(
            Modifier.fillMaxWidth().heightIn(min = 132.dp).clip(shape)
                .background(Brush.horizontalGradient(listOf(Color(0xFF361181), Color(0xFF170E32), Color(0xFF5940D8)))),
        ) {
            Box(Modifier.matchParentSize()) {
                Box(
                    Modifier.align(Alignment.TopEnd).offset(x = 48.dp, y = (-48).dp).size(178.dp)
                        .background(Brush.linearGradient(listOf(Color(0xFF762AFA), Color(0xFF1557F4), Color(0xFF15D2EA))), CircleShape),
                )
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 64.dp, y = 96.dp).size(174.dp)
                        .background(Brush.linearGradient(listOf(Color(0xFF171037), Color(0xFF7E23F3))), CircleShape),
                )
            }
            Column(
                Modifier.fillMaxWidth(0.62f).padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(stringResource(Res.string.wrapped), style = MaterialTheme.typography.titleMedium)
                Text(year, style = MaterialTheme.typography.displaySmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text(stringResource(Res.string.wrapped_home_body), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
