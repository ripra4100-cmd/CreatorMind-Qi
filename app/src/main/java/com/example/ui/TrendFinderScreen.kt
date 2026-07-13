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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrendFinderScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val analysisResult by viewModel.trendAnalysisResult.collectAsState()
    val isAnalyzing by viewModel.isAnalyzingTrends.collectAsState()

    var textInput by remember { mutableStateOf("") }
    var searchModeIsCompetitor by remember { mutableStateOf(false) } // False = Keyword Trend, True = Competitor Channel

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("trend_finder_screen"),
        containerColor = DeepMidnight,
        topBar = {
            TopAppBar(
                title = { Text("Trend Lab & Competitor", fontWeight = FontWeight.Bold, color = IceWhite) },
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
            Text("Discover Niche Trends & Reverse Engineer Competitors", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
            Text("Input keywords or paste competitor channel handles to analyze how they hook views.", fontSize = 12.sp, color = SilverGray, modifier = Modifier.padding(bottom = 16.dp))

            // Selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (!searchModeIsCompetitor) CyberViolet else ObsidianNavy)
                        .clickable { searchModeIsCompetitor = false }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Trend Search Keywords", color = IceWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (searchModeIsCompetitor) CyberViolet else ObsidianNavy)
                        .clickable { searchModeIsCompetitor = true }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Paste Competitor", color = IceWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Search input group
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = {
                        Text(
                            if (searchModeIsCompetitor) "Paste competitor handle, e.g. @mkbhd"
                            else "Enter topic keyword, e.g. Minecraft Update 1.21",
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberGreen,
                        unfocusedBorderColor = CosmicSlate,
                        focusedContainerColor = ObsidianNavy,
                        unfocusedContainerColor = ObsidianNavy
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (textInput.isNotEmpty()) {
                            viewModel.exploreTrendsOrCompetitor(textInput, searchModeIsCompetitor)
                        }
                    },
                    enabled = !isAnalyzing && textInput.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PitchBlack)
                    } else {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = PitchBlack)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Output Panel
            if (analysisResult.isNotEmpty() || isAnalyzing) {
                Text("AI Exploration Insight Diagnostics", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CyberGreen, modifier = Modifier.padding(bottom = 8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        if (isAnalyzing) {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = CyberGreen)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Analyzing channel strategy and content metadata...", color = SilverGray, fontSize = 11.sp)
                                }
                            }
                        } else {
                            Text(
                                text = analysisResult,
                                color = IceWhite,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            } else {
                // Empty state friendly tip
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.CompassCalibration, contentDescription = "Tip", tint = CyberViolet, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Awaiting Trend Coordinates",
                            color = IceWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Search a trend keywords to let CreatorMind AI locate viral entry angles formatted specifically to your tone guidelines and niche style.",
                            color = SilverGray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
