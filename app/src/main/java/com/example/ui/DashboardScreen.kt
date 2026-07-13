package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CreatorProfile
import com.example.data.Idea
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToWorkspace: () -> Unit,
    onNavigateToVault: () -> Unit,
    onNavigateToBrandKit: () -> Unit,
    onNavigateToTrends: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToCopyrightShield: () -> Unit,
    onNavigateToMediaVault: () -> Unit,
    onReboard: () -> Unit
) {
    val profile by viewModel.creatorProfile.collectAsState()
    val generatedIdeas by viewModel.generatedIdeas.collectAsState()
    val isGeneratingIdeas by viewModel.isGeneratingIdeas.collectAsState()

    var customTopicInput by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    // Trigger initial generation if empty
    LaunchedEffect(profile) {
        if (profile != null && generatedIdeas.isEmpty()) {
            viewModel.generateNewVideoIdeas()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("dashboard_screen"),
        containerColor = DeepMidnight,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = CyberGreen,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "CreatorMind AI",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = IceWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepMidnight,
                    titleContentColor = IceWhite
                ),
                actions = {
                    IconButton(onClick = onReboard) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Rebuild Profile",
                            tint = SilverGray
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {
            // 1. Hero Banner Layer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(CosmicSlate)
            ) {
                // Background generated banner
                AsyncImage(
                    model = R.drawable.creatormind_hero_1783972716050,
                    contentDescription = "Studio banner background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    error = painterResource(id = android.R.drawable.stat_notify_error),
                    fallback = painterResource(id = android.R.drawable.ic_dialog_map)
                )

                // Overlay Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, DeepMidnight.copy(alpha = 0.95f))
                            )
                        )
                )

                // Creator Profile Summary inside hero overlay
                profile?.let { p ->
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(CyberViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = p.name.take(1).uppercase(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IceWhite
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Welcome, ${p.name}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IceWhite
                                )
                                Text(
                                    text = "${p.handle} • ${p.niche} Content Creator",
                                    fontSize = 13.sp,
                                    color = CyberGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // 2. Action Grid / Quick Shortcuts (2x2 Grid)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Workspace / Idea Vault
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToVault() }
                            .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderSpecial,
                                contentDescription = "Idea Vault",
                                tint = CyberViolet,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Idea Vault", fontWeight = FontWeight.Bold, color = IceWhite, fontSize = 12.sp)
                            Text("Saved Drafts", color = SilverGray, fontSize = 9.sp)
                        }
                    }

                    // Brand Kit
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToBrandKit() }
                            .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Brand Kit",
                                tint = CyberGreen,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Brand Kit", fontWeight = FontWeight.Bold, color = IceWhite, fontSize = 12.sp)
                            Text("Design DNA", color = SilverGray, fontSize = 9.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Trend Explorer
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToTrends() }
                            .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = "Trend Finder",
                                tint = CoralPink,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Trend Lab", fontWeight = FontWeight.Bold, color = IceWhite, fontSize = 12.sp)
                            Text("Hacking Trends", color = SilverGray, fontSize = 9.sp)
                        }
                    }

                    // Asset Copyright Shield
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToCopyrightShield() }
                            .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Asset Shield",
                                tint = CyberGreen,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Asset Shield", fontWeight = FontWeight.Bold, color = IceWhite, fontSize = 12.sp)
                            Text("Watermark & DRM", color = SilverGray, fontSize = 9.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Media Vault
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToMediaVault() }
                            .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp))
                            .testTag("dashboard_media_vault_card"),
                        colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudQueue,
                                contentDescription = "Media Vault",
                                tint = CyberGreen,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Media Vault", fontWeight = FontWeight.Bold, color = IceWhite, fontSize = 12.sp)
                            Text("Clips & Brand Assets", color = SilverGray, fontSize = 9.sp)
                        }
                    }

                    // Studio Stats (Analytics)
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToAnalytics() }
                            .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = "Analytics",
                                tint = CyberViolet,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Studio Stats", fontWeight = FontWeight.Bold, color = IceWhite, fontSize = 12.sp)
                            Text("Performance Metrics", color = SilverGray, fontSize = 9.sp)
                        }
                    }
                }
            }

            // AI Coach Metric Reminder / Insights
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clickable { onNavigateToAnalytics() }
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(CoralPink.copy(alpha = 0.3f), Color.Transparent)),
                        RoundedCornerShape(16.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = CosmicSlate.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "AI Coach Alert",
                        tint = CoralPink,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Coach Warning Alert",
                            fontWeight = FontWeight.Bold,
                            color = CoralPink,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Audience drop-off alert: 40% leave in the first 20 seconds. Click to get customized retention recovery guidelines.",
                            fontSize = 11.sp,
                            color = IceWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "View Coach", tint = SilverGray)
                }
            }

            // 3. Search / Custom Niche Generator
            Text(
                text = "Generate Custom Concepts",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = IceWhite,
                modifier = Modifier.padding(start = 24.dp, top = 20.dp, bottom = 10.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customTopicInput,
                    onValueChange = { customTopicInput = it },
                    placeholder = { Text("Search or input specific topic/concept", fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_topic_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberGreen,
                        unfocusedBorderColor = CosmicSlate,
                        focusedContainerColor = ObsidianNavy,
                        unfocusedContainerColor = ObsidianNavy
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        viewModel.generateNewVideoIdeas(customTopicInput)
                    },
                    enabled = !isGeneratingIdeas,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("generate_ideas_button")
                ) {
                    if (isGeneratingIdeas) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PitchBlack)
                    } else {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Generate", tint = PitchBlack)
                    }
                }
            }

            // 4. Today's Personalized Content Ideas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Personalized Ideas For You",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = IceWhite
                )
                TextButton(onClick = { viewModel.generateNewVideoIdeas() }) {
                    Text("Refresh", color = CyberGreen)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh Ideas", modifier = Modifier.size(16.dp), tint = CyberGreen)
                }
            }

            if (isGeneratingIdeas && generatedIdeas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = CyberGreen)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Analyzing profile, references, and style...",
                            color = SilverGray,
                            fontSize = 13.sp
                        )
                    }
                }
            } else if (generatedIdeas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No personalized ideas found. Double check internet and key.",
                        color = SilverGray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    generatedIdeas.forEach { idea ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(CyberViolet.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            idea.platform.uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = CyberViolet
                                        )
                                    }
                                    
                                    // Viral Rating badge
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = "Viral CTR",
                                            tint = CyberGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            "CTR Potential: ${idea.viralScore}%",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberGreen
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = idea.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IceWhite
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = idea.concept,
                                    fontSize = 12.sp,
                                    color = SilverGray,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Divider(color = CosmicSlate)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "AI Strategy: ${idea.viralAnalysis}",
                                    fontSize = 11.sp,
                                    color = CyberGreen,
                                    lineHeight = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        viewModel.importGeneratedIdea(idea)
                                        onNavigateToWorkspace()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = "Import", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open Workspace", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
