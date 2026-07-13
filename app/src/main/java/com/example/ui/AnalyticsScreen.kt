package com.example.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val coachInsights by viewModel.coachInsights.collectAsState()
    val isGeneratingCoach by viewModel.isGeneratingCoach.collectAsState()

    // Trigger on first composition
    LaunchedEffect(Unit) {
        if (coachInsights.isEmpty()) {
            viewModel.consultCreatorCoach()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("analytics_screen"),
        containerColor = DeepMidnight,
        topBar = {
            TopAppBar(
                title = { Text("AI Retention Coach", fontWeight = FontWeight.Bold, color = IceWhite) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IceWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianNavy)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Auditing Audience Attention Spans", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
            Text("Visual breakdown of your audience dropoffs and customized retention recovery prescriptions.", fontSize = 12.sp, color = SilverGray, modifier = Modifier.padding(bottom = 16.dp))

            // Custom Drawing: Retention curve visual canvas
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Avg Video Retention Curve (Drop-off Spike)", fontSize = 11.sp, color = SilverGray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        val width = size.width
                        val height = size.height

                        // Grid lines
                        drawLine(color = CosmicSlate, start = Offset(0f, height * 0.2f), end = Offset(width, height * 0.2f), strokeWidth = 1f)
                        drawLine(color = CosmicSlate, start = Offset(0f, height * 0.5f), end = Offset(width, height * 0.5f), strokeWidth = 1f)
                        drawLine(color = CosmicSlate, start = Offset(0f, height * 0.8f), end = Offset(width, height * 0.8f), strokeWidth = 1f)

                        // Draw Retention drop-off curve (high start, deep drop-off in first 20s, stabilizes)
                        val points = mutableListOf<Offset>()
                        points.add(Offset(0f, height * 0.1f)) // 100%
                        points.add(Offset(width * 0.15f, height * 0.55f)) // 40% loss in first 15 seconds
                        points.add(Offset(width * 0.4f, height * 0.62f))
                        points.add(Offset(width * 0.7f, height * 0.68f))
                        points.add(Offset(width, height * 0.72f))

                        for (i in 0 until points.size - 1) {
                            drawLine(
                                color = CoralPink,
                                start = points[i],
                                end = points[i + 1],
                                strokeWidth = 4.dp.toPx()
                            )
                        }

                        // Draw anchor point alert at intro section
                        drawCircle(
                            color = CoralPink,
                            radius = 6.dp.toPx(),
                            center = Offset(width * 0.15f, height * 0.55f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0s (Intro)", fontSize = 9.sp, color = SilverGray)
                        Text("15s (Spike)", fontSize = 9.sp, color = CoralPink, fontWeight = FontWeight.Bold)
                        Text("1m", fontSize = 9.sp, color = SilverGray)
                        Text("5m", fontSize = 9.sp, color = SilverGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Coach query button
            Button(
                onClick = { viewModel.consultCreatorCoach() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isGeneratingCoach) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = IceWhite)
                } else {
                    Icon(imageVector = Icons.Default.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Re-Audit Retention with AI Coach", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Outputs
            Text("AI Coach Diagnosis & Action Plan", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (isGeneratingCoach && coachInsights.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = CyberGreen)
                        }
                    } else {
                        Text(
                            text = coachInsights,
                            fontSize = 12.sp,
                            color = IceWhite,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
