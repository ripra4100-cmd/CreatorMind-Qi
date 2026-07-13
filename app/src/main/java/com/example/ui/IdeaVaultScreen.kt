package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Idea
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaVaultScreen(
    viewModel: MainViewModel,
    onNavigateToWorkspace: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val allIdeas by viewModel.allIdeas.collectAsState()
    var selectedFilter by remember { mutableStateOf("drafts") } // "drafts", "favorites", "archives"

    // Custom creation dialog states
    var showCreateDialog by remember { mutableStateOf(false) }
    var customTitle by remember { mutableStateOf("") }
    var customPlatform by remember { mutableStateOf("YouTube") }
    var customNiche by remember { mutableStateOf("") }
    var customConcept by remember { mutableStateOf("") }
    var customScript by remember { mutableStateOf("") }
    var customHooksInput by remember { mutableStateOf("") }

    val filteredIdeas = when (selectedFilter) {
        "drafts" -> allIdeas.filter { !it.isArchived }
        "favorites" -> allIdeas.filter { it.isFavorite && !it.isArchived }
        "archives" -> allIdeas.filter { it.isArchived }
        else -> allIdeas
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    text = "Upload Custom Idea & Intros",
                    fontWeight = FontWeight.Bold,
                    color = IceWhite,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Manually record your own hooks, scripts, or concepts. CreatorMind will track them in your Vault.",
                        color = SilverGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    // Title
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Video Title") },
                        placeholder = { Text("e.g. My Ultimate Survival Guide") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_input_title"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = CosmicSlate,
                            focusedContainerColor = CosmicSlate,
                            unfocusedContainerColor = CosmicSlate,
                            focusedLabelColor = CyberGreen,
                            unfocusedLabelColor = SilverGray,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Platform Selectors
                    Column {
                        Text("Platform Target", color = SilverGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("YouTube", "TikTok", "Instagram", "Other").forEach { platform ->
                                val isSelected = customPlatform == platform
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) CyberViolet else CosmicSlate)
                                        .clickable { customPlatform = platform }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = platform,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) IceWhite else SilverGray
                                    )
                                }
                            }
                        }
                    }

                    // Niche/Topic
                    OutlinedTextField(
                        value = customNiche,
                        onValueChange = { customNiche = it },
                        label = { Text("Topic / Niche") },
                        placeholder = { Text("e.g. Gaming, Tech, Cooking") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_input_niche"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = CosmicSlate,
                            focusedContainerColor = CosmicSlate,
                            unfocusedContainerColor = CosmicSlate,
                            focusedLabelColor = CyberGreen,
                            unfocusedLabelColor = SilverGray,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Core Hook Concept
                    OutlinedTextField(
                        value = customConcept,
                        onValueChange = { customConcept = it },
                        label = { Text("Core Hook Concept") },
                        placeholder = { Text("e.g. A fast-paced intro with high visual tension...") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_input_concept"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = CosmicSlate,
                            focusedContainerColor = CosmicSlate,
                            unfocusedContainerColor = CosmicSlate,
                            focusedLabelColor = CyberGreen,
                            unfocusedLabelColor = SilverGray,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Custom Intro Hooks
                    OutlinedTextField(
                        value = customHooksInput,
                        onValueChange = { customHooksInput = it },
                        label = { Text("Your Hooks (One per line, optional)") },
                        placeholder = { Text("Hook 1: You won't believe...\nHook 2: I spent 100 days...") },
                        modifier = Modifier.fillMaxWidth().height(80.dp).testTag("dialog_input_hooks"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = CosmicSlate,
                            focusedContainerColor = CosmicSlate,
                            unfocusedContainerColor = CosmicSlate,
                            focusedLabelColor = CyberGreen,
                            unfocusedLabelColor = SilverGray,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Custom Draft Intro Script
                    OutlinedTextField(
                        value = customScript,
                        onValueChange = { customScript = it },
                        label = { Text("Draft Intro Script (Optional)") },
                        placeholder = { Text("Paste your full written script intro/speech here...") },
                        modifier = Modifier.fillMaxWidth().height(100.dp).testTag("dialog_input_script"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = CosmicSlate,
                            focusedContainerColor = CosmicSlate,
                            unfocusedContainerColor = CosmicSlate,
                            focusedLabelColor = CyberGreen,
                            unfocusedLabelColor = SilverGray,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customTitle.isNotBlank()) {
                            val parsedHooks = customHooksInput.split("\n")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                            
                            viewModel.addCustomIdea(
                                title = customTitle.trim(),
                                platform = customPlatform,
                                concept = customConcept.trim().ifEmpty { "Manually added video idea and intro script." },
                                niche = customNiche.trim().ifEmpty { "Custom" },
                                hooks = parsedHooks,
                                script = customScript.trim()
                            )
                            
                            // Reset state
                            customTitle = ""
                            customNiche = ""
                            customConcept = ""
                            customScript = ""
                            customHooksInput = ""
                            showCreateDialog = false
                            
                            onNavigateToWorkspace()
                        }
                    },
                    enabled = customTitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen)
                ) {
                    Text("Save & Open", color = PitchBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = SilverGray)
                }
            },
            containerColor = ObsidianNavy
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("idea_vault_screen"),
        containerColor = DeepMidnight,
        topBar = {
            TopAppBar(
                title = { Text("Idea Vault & Studio", fontWeight = FontWeight.Bold, color = IceWhite) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IceWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianNavy),
                actions = {
                    // Quick add dialog button
                    IconButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.testTag("upload_custom_idea_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Custom Idea", tint = CyberGreen)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filter Selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "drafts" to "Workspace",
                    "favorites" to "Favorites ❤️",
                    "archives" to "Archive 🗄️"
                ).forEach { (filter, label) ->
                    val isSelected = selectedFilter == filter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) CyberViolet else ObsidianNavy)
                            .clickable { selectedFilter = filter }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) IceWhite else SilverGray
                        )
                    }
                }
            }

            if (filteredIdeas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = "Empty",
                            tint = CosmicSlate,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No ideas saved inside this section yet.",
                            color = SilverGray,
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredIdeas) { idea ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CosmicSlate, RoundedCornerShape(16.dp))
                                .clickable {
                                    viewModel.selectIdea(idea)
                                    onNavigateToWorkspace()
                                },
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
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            color = CyberViolet
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = "CTR Score",
                                            tint = CyberGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            "CTR: ${idea.viralScore}%",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberGreen
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = idea.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IceWhite
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = idea.concept,
                                    fontSize = 12.sp,
                                    color = SilverGray,
                                    maxLines = 2,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            viewModel.selectIdea(idea)
                                            onNavigateToWorkspace()
                                        }
                                    ) {
                                        Text("Enter Workspace", color = CyberGreen, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
