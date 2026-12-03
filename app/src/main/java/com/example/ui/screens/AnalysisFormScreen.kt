package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CompareCareersToolSection
import com.example.ui.screens.analyze.CareerDiscoveryToolSection
import com.example.ui.screens.analyze.JobDescriptionToolSection
import com.example.ui.screens.analyze.ResumeIntelligenceToolSection
import com.example.ui.screens.analyze.SkillGapToolSection
import com.example.ui.theme.*
import com.example.ui.viewmodel.AnalyzeMode
import com.example.ui.viewmodel.HorizonMapViewModel

@Composable
fun AnalysisFormScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val analyzeMode by viewModel.analyzeMode.collectAsStateWithLifecycle()
    val availableModes = HorizonMapViewModel.allowedAnalyzeModes()
    val effectiveMode = if (analyzeMode in availableModes) {
        analyzeMode
    } else {
        AnalyzeMode.SKILL_GAP
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header + Intelligence Engine Selector
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "CAREER INTELLIGENCE ENGINE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp
                ),
                color = AccentMutedBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Career Analysis Tools",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableModes.forEach { mode ->
                val selected = effectiveMode == mode
                Surface(
                    onClick = { viewModel.setAnalyzeMode(mode) },
                    shape = CircleShape,
                    color = if (selected) AccentMutedBlue else CardWhite,
                    border = BorderStroke(
                        1.dp,
                        if (selected) AccentMutedBlue else BorderHairline
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("analyze_tab_${mode.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (selected) Color.White else TextSecondaryMutedSlate,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        when (effectiveMode) {
            AnalyzeMode.SKILL_GAP -> SkillGapToolSection(viewModel = viewModel)
            AnalyzeMode.CAREER_DISCOVERY -> CareerDiscoveryToolSection(viewModel = viewModel)
            AnalyzeMode.COMPARE_CAREERS -> CompareCareersToolSection(viewModel = viewModel)
            AnalyzeMode.RESUME_ANALYSIS -> ResumeIntelligenceToolSection(viewModel = viewModel)
            AnalyzeMode.JOB_DESCRIPTION -> JobDescriptionToolSection(viewModel = viewModel)
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}
