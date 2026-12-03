package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel

@Composable
fun LoadingScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.terminalMessages.collectAsState()
    val header by viewModel.loadingHeader.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .saharaCardSurface(RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ANALYZING YOUR CAREER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        ),
                        color = AccentMutedBlue
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = header,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimaryInk,
                            modifier = Modifier.weight(1f)
                        )
                        CircularProgressIndicator(
                            color = AccentMutedBlue,
                            trackColor = SurfaceSecondary,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                LinearProgressIndicator(
                    color = AccentMutedBlue,
                    trackColor = SurfaceSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                )

                HorizontalDivider(color = BorderHairline)

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    messages.forEach { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = HorizonBodyFont,
                                fontSize = 15.sp
                            ),
                            color = if (msg.contains("Gemini", true) || msg.contains("personalized", true)) StatusPositive else TextPrimaryInk
                        )
                    }
                }
            }
        }
    }
}
