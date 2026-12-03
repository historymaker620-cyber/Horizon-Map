package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        shape = RoundedCornerShape(18.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PrivacyTip,
                    contentDescription = "Privacy & Terms",
                    tint = AccentMutedBlue,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Privacy Policy & Billing Terms",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimaryInk
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PolicySectionCard(
                    title = "1. Account & Cloud Workspace (Google & Firebase)",
                    body = "Horizon Map uses Google Sign-In and Firebase Authentication to secure your private career navigation workspace. Your name, email, skills, target career, completed courses, portfolio projects, saved roles, job analyses, progress snapshots, and roadmap milestones are stored in Cloud Firestore strictly isolated to your account."
                )
                PolicySectionCard(
                    title = "2. Google Play Billing, Subscriptions & Payments",
                    body = "Optional Horizon Pro subscriptions and Career Intelligence Report purchases are processed exclusively by Google Play Billing using your Google Play region's currency. Horizon Map never collects, processes, transmits, or stores bank account numbers, card numbers, UPI IDs, or payment credentials. Subscriptions auto-renew unless cancelled in Google Play Store → Payments & subscriptions at least 24 hours before the renewal date."
                )
                PolicySectionCard(
                    title = "3. AI Career Analysis & Guidance Processing",
                    body = "When you submit career queries, resumes, job descriptions, or mock interviews, relevant prompt context is sent securely via Firebase AI Logic (Gemini) to generate guidance. Career Readiness (0–100) and application readiness checks are internal preparation indicators—never hiring guarantees."
                )
                PolicySectionCard(
                    title = "4. Live Market Signals & External Resources",
                    body = "Market Signals checks network connectivity before fetching public headlines from Google News RSS and Hacker News APIs. External courses and articles open in your browser under their respective privacy policies."
                )
                PolicySectionCard(
                    title = "5. Account & Full Data Deletion",
                    body = "You control your workspace. You can permanently delete your cloud profile, analyses, projects, saved roles, application tracker, local device cache, and Firebase Auth account anytime from Profile → Delete Account & Cloud Data."
                )
                PolicySectionCard(
                    title = "6. Notifications, Photos & Career Disclaimer",
                    body = "Optional profile photos are selected through Android's system Photo Picker without broad storage access and remain on your device. Market & layoff alert notifications can be toggled anytime in Profile or system settings. Career insights and interview scores are educational tools and do not guarantee hiring outcomes."
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentMutedBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("privacy_close_button")
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }
        }
    )
}

@Composable
private fun PolicySectionCard(
    title: String,
    body: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceSecondary)
            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = AccentMutedBlue
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimaryInk
        )
    }
}
