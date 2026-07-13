package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Idea
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaDetailScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val selectedIdea by viewModel.selectedIdea.collectAsState()
    val isEnriching by viewModel.isGeneratingWorkspace.collectAsState()
    val profile by viewModel.creatorProfile.collectAsState()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    var activeTab by remember { mutableStateOf("script") } // "seo", "hooks", "script", "thumbnail"

    // Custom Caption generated on-the-fly
    var generatedCaptionText by remember { mutableStateOf("") }
    var showCaptionDialog by remember { mutableStateOf(false) }

    val idea = selectedIdea

    if (idea == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active workspace project selected.", color = SilverGray)
        }
        return
    }

    // Determine if the idea is an empty draft needing enrichment
    val isDraft = idea.isDraft || idea.scriptText.isEmpty()

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("idea_detail_screen"),
        containerColor = DeepMidnight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        idea.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        color = IceWhite
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IceWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite(idea) }) {
                        Icon(
                            imageVector = if (idea.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (idea.isFavorite) CoralPink else IceWhite
                        )
                    }
                    IconButton(onClick = { viewModel.toggleArchive(idea) }) {
                        Icon(
                            imageVector = if (idea.isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                            contentDescription = "Archive",
                            tint = IceWhite
                        )
                    }
                    IconButton(onClick = {
                        viewModel.deleteIdea(idea)
                        onNavigateBack()
                    }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = CoralPink)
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
        ) {
            if (isDraft) {
                // Enrichment Portal - Gamified call-to-action
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Enrich",
                        tint = CyberGreen,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Initialize AI Creative Engine",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = IceWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "CreatorMind AI will now synthesize your speaking pacing, humor, visual guidelines, and audience statistics to design custom-tailored scripts, catchy hooks, high-CTR thumbnail layouts, and alternate titles for this concept.",
                        fontSize = 12.sp,
                        color = SilverGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    if (isEnriching) {
                        CircularProgressIndicator(color = CyberGreen)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Drafting script, scoring pacing, and balancing overlays...", color = CyberViolet, fontSize = 13.sp)
                    } else {
                        Button(
                            onClick = { viewModel.enrichIdeaWorkspace() },
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("enrich_workspace_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, tint = PitchBlack)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Engage CreatorMind AI Engine", color = PitchBlack, fontWeight = FontWeight.Black)
                        }
                    }
                }
            } else {
                // Fully Enriched Workspace Workspace Tabs
                ScrollableTabRow(
                    selectedTabIndex = when (activeTab) {
                        "seo" -> 0
                        "hooks" -> 1
                        "script" -> 2
                        "thumbnail" -> 3
                        else -> 2
                    },
                    containerColor = ObsidianNavy,
                    contentColor = CyberGreen,
                    edgePadding = 12.dp
                ) {
                    Tab(
                        selected = activeTab == "seo",
                        onClick = { activeTab = "seo" },
                        text = { Text("Alternate Titles & SEO", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = activeTab == "hooks",
                        onClick = { activeTab = "hooks" },
                        text = { Text("Catchy Hooks", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = activeTab == "script",
                        onClick = { activeTab = "script" },
                        text = { Text("Script Generator", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = activeTab == "thumbnail",
                        onClick = { activeTab = "thumbnail" },
                        text = { Text("Thumbnail Studio", fontWeight = FontWeight.Bold) }
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                        .verticalScroll(scrollState)
                ) {
                    when (activeTab) {
                        "seo" -> {
                            // Alternate Titles & SEO Tab
                            Text("Click-Optimized Alternate Titles", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Add Custom Alternate Title
                            var newTitleText by remember { mutableStateOf("") }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newTitleText,
                                    onValueChange = { newTitleText = it },
                                    placeholder = { Text("Add custom title option...", fontSize = 12.sp, color = SilverGray) },
                                    modifier = Modifier.weight(1f).testTag("custom_title_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberGreen,
                                        unfocusedBorderColor = CosmicSlate,
                                        focusedContainerColor = ObsidianNavy,
                                        unfocusedContainerColor = ObsidianNavy,
                                        focusedTextColor = IceWhite,
                                        unfocusedTextColor = IceWhite
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )
                                Button(
                                    onClick = {
                                        if (newTitleText.isNotBlank()) {
                                            viewModel.addCustomAlternateTitle(newTitleText.trim())
                                            newTitleText = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text("Add Title", color = PitchBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            val titles = viewModel.deserializeList(idea.titlesListJson)
                            if (titles.isEmpty()) {
                                Text("No alternate titles generated.", color = SilverGray, fontSize = 12.sp)
                            } else {
                                titles.forEachIndexed { idx, alternateTitle ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(containerColor = CosmicSlate),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(onClick = {
                                                clipboardManager.setText(AnnotatedString(alternateTitle))
                                                Toast.makeText(context, "Copied Title!", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = CyberGreen, modifier = Modifier.size(16.dp))
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(alternateTitle, color = IceWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                            IconButton(onClick = {
                                                viewModel.deleteCustomAlternateTitle(idx)
                                                Toast.makeText(context, "Deleted Title", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Title", tint = CoralPink, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            Text("SEO Optimized Description", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(idea.descriptionText, color = IceWhite, fontSize = 12.sp, lineHeight = 16.sp)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Hashtags: ${idea.hashtags}", color = CyberViolet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(idea.descriptionText + "\n" + idea.hashtags))
                                            Toast.makeText(context, "Copied SEO Pack!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy Description", tint = CyberGreen)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            Text("Algorithm & Planner recommendations", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = CosmicSlate),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.CalendarToday, contentDescription = "Calendar", tint = CoralPink)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text("Best Upload Window:", fontSize = 11.sp, color = SilverGray)
                                        Text(idea.bestUploadTime, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = IceWhite)
                                    }
                                }
                            }
                        }

                        "hooks" -> {
                            // Catchy Hooks Tab
                            Text("High-Retention Hooks (First 5 Seconds)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                            Spacer(modifier = Modifier.height(12.dp))

                            // Add Custom Hook Input
                            var newHookText by remember { mutableStateOf("") }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newHookText,
                                    onValueChange = { newHookText = it },
                                    placeholder = { Text("Write/paste custom intro hook...", fontSize = 12.sp, color = SilverGray) },
                                    modifier = Modifier.weight(1f).testTag("custom_hook_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberGreen,
                                        unfocusedBorderColor = CosmicSlate,
                                        focusedContainerColor = ObsidianNavy,
                                        unfocusedContainerColor = ObsidianNavy,
                                        focusedTextColor = IceWhite,
                                        unfocusedTextColor = IceWhite
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )
                                Button(
                                    onClick = {
                                        if (newHookText.isNotBlank()) {
                                            viewModel.addCustomHook(newHookText.trim())
                                            newHookText = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text("Add Hook", color = PitchBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            val hooks = viewModel.deserializeList(idea.hooksJson)
                            if (hooks.isEmpty()) {
                                Text("No hooks generated.", color = SilverGray, fontSize = 12.sp)
                            } else {
                                hooks.forEachIndexed { idx, hook ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        colors = CardDefaults.cardColors(containerColor = CosmicSlate),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(CyberViolet),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("#${idx + 1}", color = IceWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(modifier = Modifier.width(16.dp))
                                            Text(
                                                text = hook,
                                                color = IceWhite,
                                                fontSize = 13.sp,
                                                lineHeight = 17.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = {
                                                clipboardManager.setText(AnnotatedString(hook))
                                                Toast.makeText(context, "Copied Hook!", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = CyberGreen, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = {
                                                viewModel.deleteCustomHook(idx)
                                                Toast.makeText(context, "Deleted Hook", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Hook", tint = CoralPink, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "script" -> {
                            // Script Workspace Tab
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Custom Personalized Script", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                                Row {
                                    IconButton(onClick = {
                                        clipboardManager.setText(AnnotatedString(idea.scriptText))
                                        Toast.makeText(context, "Copied Script!", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy script", tint = CyberGreen)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            var liveScriptText by remember(idea) { mutableStateOf(idea.scriptText) }

                            OutlinedTextField(
                                value = liveScriptText,
                                onValueChange = { liveScriptText = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp)
                                    .testTag("script_editor"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberGreen,
                                    unfocusedBorderColor = CosmicSlate,
                                    focusedContainerColor = ObsidianNavy,
                                    unfocusedContainerColor = ObsidianNavy
                                ),
                                shape = RoundedCornerShape(12.dp),
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, lineHeight = 16.sp, color = IceWhite)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Button(
                                    onClick = { viewModel.updateAndCheckScript(liveScriptText) },
                                    enabled = !isEnriching,
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    if (isEnriching) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = IceWhite)
                                    } else {
                                        Icon(imageVector = Icons.Default.FactCheck, contentDescription = "Verify Pacing", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Save & Rerun Script Checker", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                TextButton(onClick = {
                                    viewModel.generateCaptionOrCommunityPost("TikToK/YouTube Short/Instagram Caption") {
                                        generatedCaptionText = it
                                        showCaptionDialog = true
                                    }
                                }) {
                                    Icon(imageVector = Icons.Default.Sms, contentDescription = "Caption", modifier = Modifier.size(16.dp), tint = CyberGreen)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Make Caption/Promo", fontSize = 11.sp, color = CyberGreen, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Script Checker Diagnostics Card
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
                                        Text(
                                            "AI Script Checker Diagnostics",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = CyberGreen
                                        )

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (idea.scriptScore >= 80) CyberGreen.copy(alpha = 0.2f) else CoralPink.copy(alpha = 0.2f))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                "Retention Score: ${idea.scriptScore}/100",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (idea.scriptScore >= 80) CyberGreen else CoralPink
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = idea.scriptAnalysis,
                                        fontSize = 12.sp,
                                        color = SilverGray,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        "thumbnail" -> {
                            // Thumbnail tab
                            Text("Aesthetic Visual Composition Layout", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CosmicSlate, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = idea.thumbnailComposition,
                                        color = IceWhite,
                                        fontSize = 13.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // CTR Potential Score Card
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
                                        Text(
                                            "AI Thumbnail Score Indicator",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = CyberGreen
                                        )

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CyberGreen.copy(alpha = 0.2f))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                "CTR Potential: ${idea.thumbnailScore}%",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                color = CyberGreen
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = idea.thumbnailFeedback,
                                        fontSize = 12.sp,
                                        color = SilverGray,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal dialog to present generated caption / promos
    if (showCaptionDialog) {
        AlertDialog(
            onDismissRequest = { showCaptionDialog = false },
            title = { Text("Customized Platform Promo/Caption", fontWeight = FontWeight.Bold, color = CyberGreen) },
            text = {
                OutlinedTextField(
                    value = generatedCaptionText,
                    onValueChange = { generatedCaptionText = it },
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen),
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = IceWhite)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(generatedCaptionText))
                        Toast.makeText(context, "Copied Promo Caption!", Toast.LENGTH_SHORT).show()
                        showCaptionDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen)
                ) {
                    Text("Copy & Close", color = PitchBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCaptionDialog = false }) {
                    Text("Dismiss", color = SilverGray)
                }
            },
            containerColor = ObsidianNavy
        )
    }
}
