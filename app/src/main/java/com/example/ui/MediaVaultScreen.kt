package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaAsset
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaVaultScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    val assets by viewModel.allMediaAssets.collectAsState()
    
    // Filters & categorization state
    var selectedFolder by remember { mutableStateOf("All") } // "All", "Intros", "Outros", "Watermarks", "Logos"
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Intro Clip", "Brand Asset", "Creative Asset"

    // Dialog state for uploading custom assets
    var showUploadDialog by remember { mutableStateOf(false) }
    var assetTitle by remember { mutableStateOf("") }
    var assetCategory by remember { mutableStateOf("Intro Clip") }
    var assetFolder by remember { mutableStateOf("Intros") } // "Intros", "Outros", "Watermarks", "Logos"
    var assetFileType by remember { mutableStateOf("MP4") }
    var assetFileSize by remember { mutableStateOf("5.0 MB") }
    var assetDuration by remember { mutableStateOf("") }
    var assetNotes by remember { mutableStateOf("") }

    // Simulation playing state
    var playingAssetId by remember { mutableStateOf<Int?>(null) }
    var playingProgress by remember { mutableStateOf(0f) }

    // Filtered lists
    val filteredAssets = assets.filter { asset ->
        val folderMatch = (selectedFolder == "All") || (asset.folder == selectedFolder)
        val categoryMatch = (selectedFilter == "All") || (asset.category == selectedFilter)
        folderMatch && categoryMatch
    }

    // Folder counts
    val introsCount = assets.count { it.folder == "Intros" }
    val outrosCount = assets.count { it.folder == "Outros" }
    val watermarksCount = assets.count { it.folder == "Watermarks" }
    val logosCount = assets.count { it.folder == "Logos" }

    // Progress simulation loop for playing
    LaunchedEffect(playingAssetId) {
        if (playingAssetId != null) {
            playingProgress = 0f
            while (playingProgress < 1f) {
                delay(100)
                playingProgress += 0.05f
            }
            playingAssetId = null
            playingProgress = 0f
            Toast.makeText(context, "Asset playback simulation finished", Toast.LENGTH_SHORT).show()
        }
    }

    if (showUploadDialog) {
        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = {
                Text(
                    text = "Register Creative Asset",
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
                        text = "Store brand assets, logo watermarks, intro bumpers or transition elements in physical folders using modern metadata taggers.",
                        color = SilverGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    // Title
                    OutlinedTextField(
                        value = assetTitle,
                        onValueChange = { assetTitle = it },
                        label = { Text("Asset Title / Name") },
                        placeholder = { Text("e.g. Neon Overlay Transition Sound") },
                        modifier = Modifier.fillMaxWidth().testTag("upload_input_title"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = CosmicSlate,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite,
                            focusedLabelColor = CyberGreen,
                            unfocusedLabelColor = SilverGray
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Target Folder Selection
                    Column {
                        Text("Target Folder Path", color = SilverGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Intros", "Outros", "Watermarks", "Logos").forEach { folderName ->
                                val isSelected = assetFolder == folderName
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) CyberGreen else CosmicSlate)
                                        .clickable { 
                                            assetFolder = folderName
                                            // Pre-fill categories dynamically based on folder selection
                                            when (folderName) {
                                                "Intros" -> {
                                                    assetCategory = "Intro Clip"
                                                    assetFileType = "MP4"
                                                    assetDuration = "0:03"
                                                }
                                                "Outros" -> {
                                                    assetCategory = "Intro Clip"
                                                    assetFileType = "MP4"
                                                    assetDuration = "0:05"
                                                }
                                                "Watermarks" -> {
                                                    assetCategory = "Brand Asset"
                                                    assetFileType = "PNG"
                                                    assetDuration = ""
                                                }
                                                "Logos" -> {
                                                    assetCategory = "Brand Asset"
                                                    assetFileType = "PNG"
                                                    assetDuration = ""
                                                }
                                            }
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = folderName,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) PitchBlack else IceWhite
                                    )
                                }
                            }
                        }
                    }

                    // Category Selector
                    Column {
                        Text("Asset Category Type", color = SilverGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Intro Clip", "Brand Asset", "Creative Asset").forEach { cat ->
                                val isSelected = assetCategory == cat
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) CyberViolet else CosmicSlate)
                                        .clickable { assetCategory = cat }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) IceWhite else SilverGray,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // File Type
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = assetFileType,
                            onValueChange = { assetFileType = it },
                            label = { Text("Format") },
                            placeholder = { Text("e.g. MP4, PNG, WAV") },
                            modifier = Modifier.weight(1f).testTag("upload_input_type"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberGreen,
                                unfocusedBorderColor = CosmicSlate,
                                focusedTextColor = IceWhite,
                                unfocusedTextColor = IceWhite,
                                focusedLabelColor = CyberGreen,
                                unfocusedLabelColor = SilverGray
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = assetFileSize,
                            onValueChange = { assetFileSize = it },
                            label = { Text("Size") },
                            placeholder = { Text("e.g. 1.2 MB") },
                            modifier = Modifier.weight(1f).testTag("upload_input_size"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberGreen,
                                unfocusedBorderColor = CosmicSlate,
                                focusedTextColor = IceWhite,
                                unfocusedTextColor = IceWhite,
                                focusedLabelColor = CyberGreen,
                                unfocusedLabelColor = SilverGray
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    // Duration (Only relevant for intro/outro/audio)
                    if (assetCategory == "Intro Clip" || assetCategory == "Creative Asset") {
                        OutlinedTextField(
                            value = assetDuration,
                            onValueChange = { assetDuration = it },
                            label = { Text("Duration (e.g. 0:05)") },
                            placeholder = { Text("Leave blank if none") },
                            modifier = Modifier.fillMaxWidth().testTag("upload_input_duration"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberGreen,
                                unfocusedBorderColor = CosmicSlate,
                                focusedTextColor = IceWhite,
                                unfocusedTextColor = IceWhite,
                                focusedLabelColor = CyberGreen,
                                unfocusedLabelColor = SilverGray
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    // Notes / Use case
                    OutlinedTextField(
                        value = assetNotes,
                        onValueChange = { assetNotes = it },
                        label = { Text("Usage Notes") },
                        placeholder = { Text("Describe where this file should be placed") },
                        modifier = Modifier.fillMaxWidth().testTag("upload_input_notes"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = CosmicSlate,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite,
                            focusedLabelColor = CyberGreen,
                            unfocusedLabelColor = SilverGray
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (assetTitle.isNotBlank()) {
                            viewModel.addMediaAsset(
                                title = assetTitle.trim(),
                                category = assetCategory,
                                fileType = assetFileType.trim().uppercase(),
                                fileSize = assetFileSize.trim(),
                                notes = assetNotes.trim().ifEmpty { "Registered creative resource." },
                                duration = assetDuration.trim(),
                                folder = assetFolder
                            )
                            Toast.makeText(context, "Asset successfully registered in $assetFolder!", Toast.LENGTH_SHORT).show()
                            
                            // Reset state
                            assetTitle = ""
                            assetNotes = ""
                            assetDuration = ""
                            showUploadDialog = false
                        }
                    },
                    enabled = assetTitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen)
                ) {
                    Text("Register Asset", color = PitchBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) {
                    Text("Cancel", color = SilverGray)
                }
            },
            containerColor = ObsidianNavy
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("media_vault_screen"),
        containerColor = DeepMidnight,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = CyberGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Brand Assets & Vault", fontWeight = FontWeight.Bold, color = IceWhite)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IceWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianNavy)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showUploadDialog = true },
                containerColor = CyberGreen,
                contentColor = PitchBlack,
                modifier = Modifier.testTag("upload_asset_fab")
            ) {
                Icon(imageVector = Icons.Default.CloudUpload, contentDescription = "Register Asset")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Asset", fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            
            // SECTION: PHYSICAL BRAND ASSET FOLDERS
            Text(
                text = "ACTIVE BRAND FOLDERS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = CyberGreen,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Folder All
                FolderCard(
                    name = "All Assets",
                    count = assets.size,
                    isSelected = selectedFolder == "All",
                    iconColor = CyberViolet,
                    onClick = { selectedFolder = "All" }
                )

                // Folder Intros
                FolderCard(
                    name = "Intros",
                    count = introsCount,
                    isSelected = selectedFolder == "Intros",
                    iconColor = CyberGreen,
                    onClick = { selectedFolder = "Intros" }
                )

                // Folder Outros
                FolderCard(
                    name = "Outros",
                    count = outrosCount,
                    isSelected = selectedFolder == "Outros",
                    iconColor = CoralPink,
                    onClick = { selectedFolder = "Outros" }
                )

                // Folder Watermarks
                FolderCard(
                    name = "Watermarks",
                    count = watermarksCount,
                    isSelected = selectedFolder == "Watermarks",
                    iconColor = Color(0xFF00E5FF),
                    onClick = { selectedFolder = "Watermarks" }
                )

                // Folder Logos
                FolderCard(
                    name = "Logos",
                    count = logosCount,
                    isSelected = selectedFolder == "Logos",
                    iconColor = Color(0xFFFFD600),
                    onClick = { selectedFolder = "Logos" }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sub-category filter bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianNavy)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Intro Clip", "Brand Asset", "Creative Asset").forEach { filterOption ->
                    val isSelected = selectedFilter == filterOption
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) CyberGreen else CosmicSlate)
                            .clickable { selectedFilter = filterOption }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("filter_tab_$filterOption")
                    ) {
                        Text(
                            text = filterOption + "s".takeIf { filterOption != "All" }.orEmpty(),
                            color = if (isSelected) PitchBlack else SilverGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Path & Breadcrumbs visualizer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Storage,
                    contentDescription = null,
                    tint = SilverGray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "studio://vault/",
                    color = SilverGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = selectedFolder.lowercase() + "/",
                    color = CyberGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                if (selectedFilter != "All") {
                    Text(
                        text = "?type=" + selectedFilter.replace(" ", "_").lowercase(),
                        color = CyberViolet,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Asset list
            if (filteredAssets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = "Empty Folder",
                            tint = CosmicSlate,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "This folder is empty",
                            color = IceWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "No files match studio://vault/${selectedFolder.lowercase()}/. Press 'Add Asset' below to register brand guidelines or watermarks.",
                            color = SilverGray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredAssets, key = { it.id }) { asset ->
                        val isPlayingThis = playingAssetId == asset.id
                        var showMoveDropdown by remember { mutableStateOf(false) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (isPlayingThis) CyberGreen else CosmicSlate, RoundedCornerShape(12.dp))
                                .testTag("media_asset_card_${asset.id}"),
                            colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Visual Icon representation matching type
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when (asset.category) {
                                                    "Intro Clip" -> CyberGreen.copy(alpha = 0.15f)
                                                    "Brand Asset" -> CyberViolet.copy(alpha = 0.15f)
                                                    else -> CoralPink.copy(alpha = 0.15f)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (asset.category) {
                                                "Intro Clip" -> Icons.Default.VideoLibrary
                                                "Brand Asset" -> Icons.Default.Palette
                                                else -> Icons.Default.MusicNote
                                            },
                                            contentDescription = asset.category,
                                            tint = when (asset.category) {
                                                "Intro Clip" -> CyberGreen
                                                "Brand Asset" -> CyberViolet
                                                else -> CoralPink
                                            },
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    // Details Info
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = asset.title,
                                            color = IceWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(CosmicSlate)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = asset.fileType,
                                                    fontSize = 9.sp,
                                                    color = IceWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = "Size: ${asset.fileSize}",
                                                color = SilverGray,
                                                fontSize = 11.sp
                                            )
                                            if (asset.duration.isNotEmpty()) {
                                                Text(
                                                    text = "• Dur: ${asset.duration}",
                                                    color = CyberGreen,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }

                                    // Action buttons row
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Play simulation
                                        IconButton(
                                            onClick = {
                                                playingAssetId = if (isPlayingThis) null else asset.id
                                            },
                                            modifier = Modifier.size(32.dp).testTag("play_asset_${asset.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                                                contentDescription = "Simulate Play",
                                                tint = if (isPlayingThis) CoralPink else CyberGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        // Move/Re-categorize folder icon button
                                        Box {
                                            IconButton(
                                                onClick = { showMoveDropdown = !showMoveDropdown },
                                                modifier = Modifier.size(32.dp).testTag("move_folder_button_${asset.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DriveFileMove,
                                                    contentDescription = "Move to Folder",
                                                    tint = CyberViolet,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            
                                            // Move Dropdown options
                                            DropdownMenu(
                                                expanded = showMoveDropdown,
                                                onDismissRequest = { showMoveDropdown = false },
                                                modifier = Modifier.background(ObsidianNavy).border(1.dp, CosmicSlate, RoundedCornerShape(8.dp))
                                            ) {
                                                Text(
                                                    text = " MOVE TO FOLDER:",
                                                    color = CyberGreen,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                                listOf("Intros", "Outros", "Watermarks", "Logos").forEach { targetFolder ->
                                                    if (targetFolder != asset.folder) {
                                                        DropdownMenuItem(
                                                            text = { Text("📁 " + targetFolder, color = IceWhite, fontSize = 12.sp) },
                                                            onClick = {
                                                                viewModel.moveMediaAssetToFolder(asset.id, targetFolder)
                                                                showMoveDropdown = false
                                                                Toast.makeText(context, "Moved to $targetFolder!", Toast.LENGTH_SHORT).show()
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Copy path/uri info
                                        IconButton(
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString("${asset.title} [${asset.category}, ${asset.fileType}] - folder: ${asset.folder}"))
                                                Toast.makeText(context, "Asset info copied!", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy asset info",
                                                tint = SilverGray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        // Delete asset
                                        IconButton(
                                            onClick = {
                                                viewModel.deleteMediaAsset(asset.id)
                                                Toast.makeText(context, "Deleted from Vault", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(32.dp).testTag("delete_asset_${asset.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete asset",
                                                tint = CoralPink,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                // Playback simulation progress bar
                                if (isPlayingThis) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Simulating playback...", fontSize = 9.sp, color = CyberGreen)
                                            Text("${(playingProgress * 100).toInt()}%", fontSize = 9.sp, color = CyberGreen)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { playingProgress },
                                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                            color = CyberGreen,
                                            trackColor = CosmicSlate
                                        )
                                    }
                                }

                                // Notes / Details
                                if (asset.notes.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider(color = CosmicSlate)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = asset.notes,
                                            color = SilverGray,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(CyberViolet.copy(alpha = 0.2f))
                                                .border(1.dp, CyberViolet.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "folder: ${asset.folder}",
                                                color = IceWhite,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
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
    }
}

@Composable
fun FolderCard(
    name: String,
    count: Int,
    isSelected: Boolean,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(115.dp)
            .clickable { onClick() }
            .border(
                width = 1.5.dp,
                color = if (isSelected) CyberGreen else CosmicSlate,
                shape = RoundedCornerShape(12.dp)
            )
            .testTag("folder_card_$name"),
        colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Default.FolderOpen else Icons.Default.Folder,
                    contentDescription = name,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
                
                // Item count badge
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSelected) CyberGreen else CosmicSlate)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = count.toString(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isSelected) PitchBlack else IceWhite
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = name,
                color = IceWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "storage/ref",
                color = SilverGray,
                fontSize = 9.sp
            )
        }
    }
}
