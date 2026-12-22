package com.dukaansaathi.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dukaansaathi.ui.theme.Ds

/** Done and Now are the steps reached and the one being waited for; Stopped is a rejected or cancelled order. */
enum class StepState { Done, Now, Todo, Stopped }

data class TimelineStep(val name: String, val note: String, val state: StepState)

/** The vertical progress line of an order, one row per step. [compact] closes up the rows. */
@Composable
fun OrderTimeline(steps: List<TimelineStep>, modifier: Modifier = Modifier, compact: Boolean = false) {
    Column(modifier) {
        steps.forEachIndexed { i, step ->
            val last = i == steps.lastIndex
            Row(
                Modifier.height(IntrinsicSize.Min).heightIn(min = if (last) 0.dp else if (compact) 44.dp else 60.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.width(30.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    StepNode(step.state)
                    if (!last) {
                        Box(
                            Modifier
                                .weight(1f)
                                .width(4.dp)
                                .background(if (step.state == StepState.Done) Ds.Green else Ds.Line),
                        )
                    }
                }
                Column(Modifier.padding(bottom = if (compact) 4.dp else 10.dp)) {
                    Text(
                        step.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (step.state) {
                            StepState.Todo -> Ds.Sub
                            StepState.Stopped -> Ds.Stamp
                            else -> Ds.Ink
                        },
                        lineHeight = 26.sp,
                    )
                    if (step.note.isNotEmpty()) {
                        Text(
                            step.note,
                            fontSize = 18.sp,
                            fontWeight = if (step.state == StepState.Now) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (step.state == StepState.Now) Ds.AmberText else Ds.Sub,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepNode(state: StepState) {
    when (state) {
        StepState.Done -> Box(Modifier.size(30.dp).clip(CircleShape).background(Ds.Green), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Check, null, Modifier.size(18.dp), tint = Color.White)
        }
        StepState.Stopped -> Box(Modifier.size(30.dp).clip(CircleShape).background(Ds.Stamp), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Close, null, Modifier.size(18.dp), tint = Color.White)
        }
        StepState.Now -> Box(
            Modifier
                .size(30.dp)
                .border(2.dp, Ds.Gold, CircleShape)
                .padding(2.dp)
                .clip(CircleShape)
                .background(Ds.GoldTint)
                .padding(4.dp)
                .clip(CircleShape)
                .background(Ds.Gold),
        )
        StepState.Todo -> Box(Modifier.size(30.dp).border(4.dp, Ds.LineStrong, CircleShape).background(Color.White, CircleShape))
    }
}
