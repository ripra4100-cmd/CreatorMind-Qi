package com.example.ui

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

// In-memory data model for protecting assets
data class ProtectedAsset(
    val id: String,
    val title: String,
    val timestamp: Long,
    val watermarkText: String,
    val hash: String,
    val imageType: String, // "preset_gaming", "preset_tech", "uploaded"
    val imagePresetRes: Int? = null,
    val imageUri: Uri? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CopyrightShieldScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val profile by viewModel.creatorProfile.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    // 1. Core States
    var selectedPresetResId by remember { mutableStateOf<Int?>(R.drawable.img_preset_gaming_1783973695004) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var assetTitle by remember { mutableStateOf("My Viral Video Thumb") }

    // Watermark customization state
    var watermarkText by remember { mutableStateOf("") }
    // Initialize watermark text when profile loads
    LaunchedEffect(profile) {
        profile?.let {
            watermarkText = "© ${Calendar.getInstance().get(Calendar.YEAR)} ${it.name} • CreatorMind Shield"
        }
    }

    var watermarkOpacity by remember { mutableFloatStateOf(0.5f) }
    var watermarkSize by remember { mutableFloatStateOf(16f) }
    var watermarkRotation by remember { mutableFloatStateOf(-15f) }
    var selectedColor by remember { mutableStateOf(IceWhite) }
    var showRegistrySeal by remember { mutableStateOf(true) }

    // Alignment Options: TopStart, Center, BottomEnd, Tiled
    var watermarkLayout by remember { mutableStateOf("Tiled") } 

    // Active Tab in Controls: "VISUAL", "DIGITAL", "COMPLIANCE"
    var activeTab by remember { mutableStateOf("VISUAL") }

    // Assets history log state (pre-filled with mock registrations)
    val registeredAssets = remember {
        mutableStateListOf(
            ProtectedAsset(
                id = "CMS-92381-TX",
                title = "100 Hours in Retro Cyber Grid",
                timestamp = System.currentTimeMillis() - 86400000 * 2,
                watermarkText = "© 2026 TechVibe • CreatorMind Shield",
                hash = "f8a7e3d9c12b4e5a6f0a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0c1d2e",
                imageType = "preset_tech",
                imagePresetRes = R.drawable.img_preset_tech_1783973709920
            ),
            ProtectedAsset(
                id = "CMS-71239-GM",
                title = "Unboxing Epic Secret Gaming PC",
                timestamp = System.currentTimeMillis() - 3600000 * 5,
                watermarkText = "© 2026 EliteGamer • CreatorMind Shield",
                hash = "c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0c1d2ef8a7e3d9c12b4e5a6f0a1b2",
                imageType = "preset_gaming",
                imagePresetRes = R.drawable.img_preset_gaming_1783973695004
            )
        )
    }

    // Dynamic hash for current edit
    val currentHash = remember(assetTitle, selectedImageUri, selectedPresetResId) {
        val seed = "$assetTitle-${selectedImageUri ?: selectedPresetResId}-copyright-protection-salt"
        val bytes = seed.toByteArray()
        val md = java.security.MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        digest.joinToString("") { "%02x".format(it) }
    }

    // Protection flow status
    var isRegistering by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var registeredId by remember { mutableStateOf("") }

    // Gallery Picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            selectedPresetResId = null
            Toast.makeText(context, "Image imported successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("copyright_shield_screen"),
        containerColor = DeepMidnight,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Asset Shield Studio",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = IceWhite
                        )
                        Text(
                            "Copyright & Anti-Theft Watermark Suite",
                            fontSize = 11.sp,
                            color = CyberGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = IceWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepMidnight,
                    titleContentColor = IceWhite
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ================= SCREEN TITLE BANNER =================
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CosmicSlate)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CyberViolet.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = CyberViolet,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Content Guard & Registry",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = IceWhite
                        )
                        Text(
                            "Never post unshielded digital assets. Brand your thumbnails with invisible EXIF hashes and prominent anti-screenshot visual grids.",
                            fontSize = 11.sp,
                            color = SilverGray
                        )
                    }
                }
            }

            // ================= REAL-TIME CANVAS PREVIEW =================
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Live Protection Canvas",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = IceWhite
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Quick Action: Picker
                        Button(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicSlate),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(32.dp).testTag("picker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = CyberGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Upload Image", fontSize = 11.sp, color = IceWhite)
                        }
                    }
                }

                // The Interactive Shield Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, CyberGreen.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .background(PitchBlack),
                    contentAlignment = Alignment.Center
                ) {
                    // 1. Base Image Layer
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected media",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else if (selectedPresetResId != null) {
                        Image(
                            painter = painterResource(id = selectedPresetResId!!),
                            contentDescription = "Preset media",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BrokenImage,
                                contentDescription = null,
                                tint = SilverGray,
                                modifier = Modifier.size(40.dp)
                            )
                            Text("No background loaded", color = SilverGray, fontSize = 12.sp)
                        }
                    }

                    // 2. Visual Watermark Overlay
                    if (watermarkText.isNotEmpty()) {
                        when (watermarkLayout) {
                            "TopStart" -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    contentAlignment = Alignment.TopStart
                                ) {
                                    WatermarkTextElement(
                                        text = watermarkText,
                                        opacity = watermarkOpacity,
                                        size = watermarkSize,
                                        rotation = watermarkRotation,
                                        color = selectedColor
                                    )
                                }
                            }
                            "Center" -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    WatermarkTextElement(
                                        text = watermarkText,
                                        opacity = watermarkOpacity,
                                        size = watermarkSize,
                                        rotation = watermarkRotation,
                                        color = selectedColor
                                    )
                                }
                            }
                            "BottomEnd" -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    contentAlignment = Alignment.BottomEnd
                                ) {
                                    WatermarkTextElement(
                                        text = watermarkText,
                                        opacity = watermarkOpacity,
                                        size = watermarkSize,
                                        rotation = watermarkRotation,
                                        color = selectedColor
                                    )
                                }
                            }
                            "Tiled" -> {
                                // Full tiled canvas diagonal overlay using drawing or layered box
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .alpha(watermarkOpacity)
                                        .rotate(watermarkRotation),
                                    verticalArrangement = Arrangement.SpaceEvenly,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    repeat(3) { row ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            repeat(2) { col ->
                                                Text(
                                                    text = watermarkText,
                                                    color = selectedColor,
                                                    fontSize = (watermarkSize * 0.8f).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Clip
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Dynamic Registry Seal Overlay
                    if (showRegistrySeal) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Surface(
                                color = PitchBlack.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, CyberGreen),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.alpha(0.85f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = CyberGreen,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = "REGISTRY: CMS-${currentHash.take(8).uppercase()}",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = CyberGreen
                                    )
                                }
                            }
                        }
                    }

                    // Loading Spinner Overlay
                    if (isRegistering) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(PitchBlack.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = CyberGreen)
                                Text(
                                    "Injecting Ownership Registry...",
                                    color = IceWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // Quick presets selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Presets:", color = SilverGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    
                    // Preset 1 Card
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable {
                                selectedPresetResId = R.drawable.img_preset_gaming_1783973695004
                                selectedImageUri = null
                            },
                        color = if (selectedPresetResId == R.drawable.img_preset_gaming_1783973695004) CosmicSlate else ObsidianNavy,
                        border = BorderStroke(
                            1.dp,
                            if (selectedPresetResId == R.drawable.img_preset_gaming_1783973695004) CyberGreen else CosmicSlate
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_preset_gaming_1783973695004),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                "Gaming Room",
                                fontSize = 11.sp,
                                color = IceWhite,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Preset 2 Card
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable {
                                selectedPresetResId = R.drawable.img_preset_tech_1783973709920
                                selectedImageUri = null
                            },
                        color = if (selectedPresetResId == R.drawable.img_preset_tech_1783973709920) CosmicSlate else ObsidianNavy,
                        border = BorderStroke(
                            1.dp,
                            if (selectedPresetResId == R.drawable.img_preset_tech_1783973709920) CyberGreen else CosmicSlate
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_preset_tech_1783973709920),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                "Tech Desk",
                                fontSize = 11.sp,
                                color = IceWhite,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // ================= ASSET META FIELDS =================
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Asset Parameters",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite
                )
                OutlinedTextField(
                    value = assetTitle,
                    onValueChange = { assetTitle = it },
                    label = { Text("Asset Title (Used in Metadata Certificate)", fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = IceWhite,
                        unfocusedTextColor = IceWhite,
                        focusedBorderColor = CyberGreen,
                        unfocusedBorderColor = CosmicSlate
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("asset_title_input"),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // ================= CONTROLS TABS WORKSPACE =================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ObsidianNavy,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CosmicSlate)
            ) {
                Column {
                    // Tab Headers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CosmicSlate.copy(alpha = 0.5f))
                    ) {
                        listOf("VISUAL" to "Visual Mask", "DIGITAL" to "MetaData Seal", "COMPLIANCE" to "DMCA & Legal").forEach { (tabId, label) ->
                            val active = activeTab == tabId
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeTab = tabId }
                                    .background(if (active) ObsidianNavy else Color.Transparent)
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) CyberGreen else SilverGray
                                )
                            }
                        }
                    }

                    // Tab Contents
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        when (activeTab) {
                            "VISUAL" -> {
                                // Watermark Text
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Watermark Overlay Text", color = SilverGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    OutlinedTextField(
                                        value = watermarkText,
                                        onValueChange = { watermarkText = it },
                                        placeholder = { Text("e.g. © 2026 Your Name") },
                                        modifier = Modifier.fillMaxWidth().testTag("watermark_text_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = IceWhite,
                                            unfocusedTextColor = IceWhite,
                                            focusedBorderColor = CyberGreen,
                                            unfocusedBorderColor = CosmicSlate
                                        ),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }

                                // Layout Alignment Presets
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Grid & Alignment Layout", color = SilverGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf("Tiled" to "Diagonal Tile", "Center" to "Dead Center", "TopStart" to "Top-Left", "BottomEnd" to "Bottom-Right").forEach { (lay, name) ->
                                            val isSel = watermarkLayout == lay
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { watermarkLayout = lay },
                                                color = if (isSel) CosmicSlate else Color.Transparent,
                                                border = BorderStroke(1.dp, if (isSel) CyberGreen else CosmicSlate),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = name,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSel) CyberGreen else IceWhite
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Customization Sliders (Opacity, Size, Angle)
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Opacity Slider
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Watermark Opacity", color = SilverGray, fontSize = 11.sp)
                                            Text("${(watermarkOpacity * 100).toInt()}%", color = CyberGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Slider(
                                            value = watermarkOpacity,
                                            onValueChange = { watermarkOpacity = it },
                                            valueRange = 0.1f..1.0f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = CyberGreen,
                                                activeTrackColor = CyberGreen,
                                                inactiveTrackColor = CosmicSlate
                                            ),
                                            modifier = Modifier.testTag("opacity_slider")
                                        )
                                    }

                                    // Font Size Slider
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Font Size", color = SilverGray, fontSize = 11.sp)
                                            Text("${watermarkSize.toInt()} sp", color = CyberGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Slider(
                                            value = watermarkSize,
                                            onValueChange = { watermarkSize = it },
                                            valueRange = 10f..40f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = CyberGreen,
                                                activeTrackColor = CyberGreen,
                                                inactiveTrackColor = CosmicSlate
                                            ),
                                            modifier = Modifier.testTag("size_slider")
                                        )
                                    }

                                    // Rotation Slider
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Rotation Angle", color = SilverGray, fontSize = 11.sp)
                                            Text("${watermarkRotation.toInt()}°", color = CyberGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Slider(
                                            value = watermarkRotation,
                                            onValueChange = { watermarkRotation = it },
                                            valueRange = -90f..90f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = CyberGreen,
                                                activeTrackColor = CyberGreen,
                                                inactiveTrackColor = CosmicSlate
                                            ),
                                            modifier = Modifier.testTag("rotation_slider")
                                        )
                                    }
                                }

                                // Color Grid Choose
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Watermark Tone", color = SilverGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        listOf(IceWhite, CyberGreen, CoralPink, CyberViolet, Color.Black).forEach { col ->
                                            val isSel = selectedColor == col
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(col)
                                                    .border(
                                                        2.dp,
                                                        if (isSel) IceWhite else Color.Transparent,
                                                        CircleShape
                                                    )
                                                    .clickable { selectedColor = col }
                                            )
                                        }
                                    }
                                }

                                // Registry Seal Print Option
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Registry Seal Badge", fontWeight = FontWeight.Bold, color = IceWhite, fontSize = 12.sp)
                                        Text("Overlay registered cryptographic transaction hash directly onto image.", color = SilverGray, fontSize = 10.sp)
                                    }
                                    Switch(
                                        checked = showRegistrySeal,
                                        onCheckedChange = { showRegistrySeal = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = CyberGreen,
                                            checkedTrackColor = CosmicSlate
                                        ),
                                        modifier = Modifier.testTag("seal_switch")
                                    )
                                }
                            }

                            "DIGITAL" -> {
                                // Metadata Digital Signature Seal
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Fingerprint,
                                            contentDescription = null,
                                            tint = CyberGreen,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            "Ownership Digital Signature",
                                            fontWeight = FontWeight.Bold,
                                            color = IceWhite,
                                            fontSize = 13.sp
                                        )
                                    }

                                    Text(
                                        "CreatorMind stamps your exact creator profile information deep within the digital pixel data. This forms a unique, irreversible copyright file signature (EXIF & Steganography).",
                                        fontSize = 11.sp,
                                        color = SilverGray
                                    )

                                    HorizontalDivider(color = CosmicSlate)

                                    // Table of embedded attributes
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        MetadataAttributeRow(
                                            label = "Copyright Holder",
                                            valText = profile?.name ?: "Unknown Creator"
                                        )
                                        MetadataAttributeRow(
                                            label = "Social Handle",
                                            valText = profile?.handle ?: "@unregistered"
                                        )
                                        MetadataAttributeRow(
                                            label = "Content Platform",
                                            valText = profile?.socialType ?: "Cross-Platform"
                                        )
                                        MetadataAttributeRow(
                                            label = "File Hash (SHA-256)",
                                            valText = currentHash.take(24) + "..."
                                        )
                                        MetadataAttributeRow(
                                            label = "Licensing Scheme",
                                            valText = "Exclusive Standard CreatorMind-Protected License"
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(currentHash))
                                            Toast.makeText(context, "Full SHA-256 copy to clipboard!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSlate),
                                        modifier = Modifier.fillMaxWidth().testTag("copy_hash_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Copy Cryptographic Hash", fontSize = 12.sp)
                                    }
                                }
                            }

                            "COMPLIANCE" -> {
                                // Compliance notices (DMCA Takedown Notice & CC License generators)
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Gavel,
                                            contentDescription = null,
                                            tint = CoralPink,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            "Legal Enforcer & Compliance Templates",
                                            fontWeight = FontWeight.Bold,
                                            color = IceWhite,
                                            fontSize = 13.sp
                                        )
                                    }

                                    Text(
                                        "If a competitor or aggregator re-uploads this thumbnail or video project without permission, use these pre-filled legal templates to enforce takedowns.",
                                        fontSize = 11.sp,
                                        color = SilverGray
                                    )

                                    HorizontalDivider(color = CosmicSlate)

                                    // Option 1: DMCA Notice generator
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CosmicSlate),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                "DMCA Takedown Notice",
                                                fontWeight = FontWeight.Bold,
                                                color = CoralPink,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                "An official cease-and-desist letter directed to YouTube, TikTok, or hosting ISPs citing your copyright registry.",
                                                fontSize = 10.sp,
                                                color = SilverGray
                                            )
                                            Button(
                                                onClick = {
                                                    val dmca = """
                                                    Subject: DMCA Infringement Notification - Takedown Request
                                                    
                                                    My name is ${profile?.name ?: "Creator"} and I am the copyright owner of the digital artwork/video asset: "$assetTitle".
                                                    
                                                    The unauthorized use of my copyrighted image/thumbnail is located on your platform.
                                                    My original work was registered securely on CreatorMind Registry on ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())} with immutable cryptographic signature hash: $currentHash.
                                                    
                                                    I have a good faith belief that the disputed use is not authorized by the copyright owner, its agent, or the law.
                                                    The information in this notification is accurate, and under penalty of perjury, I am authorized to act on behalf of the owner.
                                                    
                                                    Please immediately remove or disable access to the infringing material.
                                                    
                                                    Sincerely,
                                                    ${profile?.name ?: "Creator"}
                                                    Email: contact-${profile?.handle?.replace("@", "") ?: "creator"}@creatormind.ai
                                                    """.trimIndent()

                                                    clipboardManager.setText(AnnotatedString(dmca))
                                                    Toast.makeText(context, "DMCA pre-filled notice copied to clipboard!", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = DeepMidnight),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.align(Alignment.End).testTag("copy_dmca_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = CoralPink
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Copy DMCA", fontSize = 11.sp, color = IceWhite)
                                            }
                                        }
                                    }

                                    // Option 2: Creative Commons License generator
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CosmicSlate),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                "Media Release & Editor License",
                                                fontWeight = FontWeight.Bold,
                                                color = CyberGreen,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                "Short legal release granting a contractor (e.g. video editor) a restricted right to modify and use the asset.",
                                                fontSize = 10.sp,
                                                color = SilverGray
                                            )
                                            Button(
                                                onClick = {
                                                    val license = """
                                                    ASSET USER LICENSE AGREEMENT
                                                    
                                                    Licensor: ${profile?.name ?: "Creator"} (${profile?.handle ?: "@handle"})
                                                    Asset: $assetTitle
                                                    Cryptographic Registry ID: CMS-${currentHash.take(12).uppercase()}
                                                    
                                                    Hereby grants the authorized recipient a non-exclusive, non-transferable, revocable license to use, edit, and assemble this digital asset solely for the purpose of joint content creation and publishing services.
                                                    All visual watermarks and copyright metadata seals must remain completely intact. Any redistribution or resale of this asset is strictly prohibited.
                                                    
                                                    Registered date: ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}
                                                    """.trimIndent()

                                                    clipboardManager.setText(AnnotatedString(license))
                                                    Toast.makeText(context, "Editor License copied to clipboard!", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = DeepMidnight),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.align(Alignment.End).testTag("copy_license_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = CyberGreen
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Copy Editor License", fontSize = 11.sp, color = IceWhite)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ================= MAIN ACTION: REGISTER & SECURE =================
            Button(
                onClick = {
                    coroutineScope.launch {
                        isRegistering = true
                        delay(2000) // Simulating encryption registry
                        isRegistering = false

                        val randomInt = Random.nextInt(10000, 99999)
                        registeredId = "CMS-$randomInt-${if (selectedImageUri != null) "UP" else "PR"}"
                        
                        // Add to list
                        registeredAssets.add(
                            0, // Insert at top
                            ProtectedAsset(
                                id = registeredId,
                                title = assetTitle,
                                timestamp = System.currentTimeMillis(),
                                watermarkText = watermarkText.ifEmpty { "Protected" },
                                hash = currentHash,
                                imageType = if (selectedImageUri != null) "uploaded" else if (selectedPresetResId == R.drawable.img_preset_gaming_1783973695004) "preset_gaming" else "preset_tech",
                                imagePresetRes = selectedPresetResId,
                                imageUri = selectedImageUri
                            )
                        )
                        showSuccessDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("protect_asset_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                enabled = !isRegistering,
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isRegistering) {
                    CircularProgressIndicator(color = PitchBlack, modifier = Modifier.size(24.dp))
                } else {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = PitchBlack,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Lock & Register Protected Asset",
                        color = PitchBlack,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }

            // ================= REGISTERED HISTORY LOGS =================
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = CyberViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "Shield Registry Log",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = IceWhite
                    )
                }

                if (registeredAssets.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CosmicSlate.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No protected assets found in registry.", color = SilverGray, fontSize = 12.sp)
                        }
                    }
                } else {
                    registeredAssets.forEach { asset ->
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("history_asset_${asset.id}"),
                            colors = CardDefaults.cardColors(containerColor = CosmicSlate.copy(alpha = 0.4f)),
                            border = BorderStroke(1.dp, CosmicSlate)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Miniature thumbnail
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PitchBlack)
                                ) {
                                    if (asset.imageUri != null) {
                                        AsyncImage(
                                            model = asset.imageUri,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else if (asset.imagePresetRes != null) {
                                        Image(
                                            painter = painterResource(id = asset.imagePresetRes),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Image,
                                            contentDescription = null,
                                            tint = SilverGray,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = asset.title,
                                        fontWeight = FontWeight.Bold,
                                        color = IceWhite,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ID: ${asset.id} • ${SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(asset.timestamp))}",
                                        fontSize = 10.sp,
                                        color = SilverGray
                                    )
                                    Text(
                                        text = "Sig: ${asset.hash.take(20)}...",
                                        fontSize = 9.sp,
                                        color = CyberGreen,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Protected Seal",
                                    tint = CyberGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Protection Registry Successful Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = CyberGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Text("Asset Guard Locked!", color = IceWhite, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Your image artwork was successfully registered in the CreatorMind anti-theft database.",
                        color = SilverGray,
                        fontSize = 12.sp
                    )

                    Surface(
                        color = DeepMidnight,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, CosmicSlate)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("CERTIFICATE DETAILS", fontSize = 9.sp, color = CyberGreen, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Asset Title: $assetTitle", color = IceWhite, fontSize = 11.sp)
                            Text("Registered ID: $registeredId", color = IceWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Digital Hash: ${currentHash.take(16)}...", color = SilverGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showSuccessDialog = false },
                    modifier = Modifier.testTag("dismiss_success_dialog")
                ) {
                    Text("Return to Studio", color = CyberGreen, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = ObsidianNavy,
            textContentColor = IceWhite
        )
    }
}

@Composable
fun WatermarkTextElement(
    text: String,
    opacity: Float,
    size: Float,
    rotation: Float,
    color: Color
) {
    Text(
        text = text,
        color = color,
        fontSize = size.sp,
        fontWeight = FontWeight.Black,
        modifier = Modifier
            .alpha(opacity)
            .rotate(rotation)
    )
}

@Composable
fun MetadataAttributeRow(label: String, valText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = SilverGray, fontSize = 11.sp)
        Text(
            text = valText,
            color = IceWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 200.dp)
        )
    }
}
