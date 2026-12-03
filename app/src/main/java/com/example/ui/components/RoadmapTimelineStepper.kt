package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoadmapItem
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*

@Composable
fun RoadmapTimelineStepper(
    roadmap: List<RoadmapItem>,
    checkedMilestones: Map<String, Boolean>,
    onMilestoneChecked: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        roadmap.forEachIndexed { index, item ->
            val barColor = when (item.priority.lowercase()) {
                "high" -> AccentMutedBlue
                "medium" -> StatusPositive
                else -> TextSecondaryMutedSlate
            }

            val isLast = index == roadmap.lastIndex

            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                // Timeline column
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(32.dp).fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(SurfaceSecondary, CircleShape)
                            .border(1.5.dp, barColor, CircleShape)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.size(10.dp).background(barColor, CircleShape))
                    }

                    if (!isLast) {
                        Box(
                            modifier = Modifier
                                .width(1.5.dp)
                                .weight(1f)
                                .background(BorderHairline)
                                .padding(vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Content Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = if (isLast) 0.dp else 20.dp)
                        .saharaCardSurface(RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.week.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryMutedSlate
                            )

                            Text(
                                text = "${item.priority.uppercase()} PRIORITY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = barColor
                            )
                        }

                        Text(
                            text = item.skill,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimaryInk
                        )

                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryMutedSlate
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            item.milestones.forEach { milestone ->
                                val checkedKey = "${item.skill}-$milestone"
                                val isChecked = checkedMilestones[checkedKey] ?: false

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onMilestoneChecked(checkedKey, !isChecked) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { onMilestoneChecked(checkedKey, it) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = StatusPositive,
                                            checkmarkColor = Color.White,
                                            uncheckedColor = DisabledControl
                                        )
                                    )
                                    Text(
                                        text = milestone,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (isChecked) TextSecondaryMutedSlate else TextPrimaryInk
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
