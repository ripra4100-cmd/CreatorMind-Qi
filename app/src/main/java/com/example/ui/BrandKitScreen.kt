package com.example.ui

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatorProfile
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandKitScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val profile by viewModel.creatorProfile.collectAsState()
    val context = LocalContext.current

    var brandColors by remember { mutableStateOf("") }
    var brandFonts by remember { mutableStateOf("") }
    var commonWords by remember { mutableStateOf("") }
    var guidelines by remember { mutableStateOf("") }

    LaunchedEffect(profile) {
        profile?.let { p ->
            brandColors = p.brandColors
            brandFonts = p.brandFonts
            commonWords = p.commonWords
            guidelines = p.customAIPersonaGuidelines
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("brand_kit_screen"),
        containerColor = DeepMidnight,
        topBar = {
            TopAppBar(
                title = { Text("Brand DNA Kit", fontWeight = FontWeight.Bold, color = IceWhite) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IceWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianNavy),
                actions = {
                    IconButton(onClick = {
                        profile?.let { p ->
                            viewModel.saveProfile(
                                p.copy(
                                    brandColors = brandColors,
                                    brandFonts = brandFonts,
                                    commonWords = commonWords,
                                    customAIPersonaGuidelines = guidelines
                                )
                            )
                            Toast.makeText(context, "Brand Kit Updated!", Toast.LENGTH_SHORT).show()
                            onNavigateBack()
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save", tint = CyberGreen)
                    }
                }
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
            Text("Visual Styling & Aesthetic", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
            Text("These settings shape the style vectors the AI generates for your thumbnails and editing instructions.", fontSize = 12.sp, color = SilverGray, modifier = Modifier.padding(bottom = 16.dp))

            // Brand Colors
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Brand Palette Hex values", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = IceWhite)
                    Text("Comma separated list of color hexes", fontSize = 11.sp, color = SilverGray, modifier = Modifier.padding(bottom = 8.dp))
                    OutlinedTextField(
                        value = brandColors,
                        onValueChange = { brandColors = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Color indicator row
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        brandColors.split(",").forEach { hex ->
                            val cleanHex = hex.trim()
                            if (cleanHex.isNotEmpty()) {
                                val colorHex = try {
                                    Color(android.graphics.Color.parseColor(cleanHex))
                                } catch (e: Exception) {
                                    null
                                }
                                if (colorHex != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(colorHex)
                                            .border(1.dp, IceWhite, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Brand Fonts
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Branding Font Pairings", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = IceWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = brandFonts,
                        onValueChange = { brandFonts = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen)
                    )
                }
            }

            Text("Creator Vibe & Vocabulary", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
            Text("Teach the AI how you sound in scripts and captions.", fontSize = 12.sp, color = SilverGray, modifier = Modifier.padding(bottom = 16.dp))

            // Catchphrases
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Signature phrases & catchphrases", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = IceWhite)
                    Text("Comma separated catchphrases you repeat on stream", fontSize = 11.sp, color = SilverGray, modifier = Modifier.padding(bottom = 8.dp))
                    OutlinedTextField(
                        value = commonWords,
                        onValueChange = { commonWords = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen)
                    )
                }
            }

            // Custom Guidelines
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Custom AI Persona Directives", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = IceWhite)
                    Text("Strict guidelines you want your AI copywriter to obey.", fontSize = 11.sp, color = SilverGray, modifier = Modifier.padding(bottom = 8.dp))
                    OutlinedTextField(
                        value = guidelines,
                        onValueChange = { guidelines = it },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen)
                    )
                }
            }

            Button(
                onClick = {
                    profile?.let { p ->
                        viewModel.saveProfile(
                            p.copy(
                                brandColors = brandColors,
                                brandFonts = brandFonts,
                                commonWords = commonWords,
                                customAIPersonaGuidelines = guidelines
                            )
                        )
                        Toast.makeText(context, "Brand Kit Saved Successfully!", Toast.LENGTH_SHORT).show()
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Apply Style Matrix", color = PitchBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}
