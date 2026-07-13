package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import com.example.data.CreatorProfile
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    viewModel: MainViewModel,
    onComplete: () -> Unit
) {
    var currentStep by remember { mutableStateOf(1) }
    val totalSteps = 5

    // Questionnaire States
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var languages by remember { mutableStateOf("") }
    var personality by remember { mutableStateOf("") }
    var vibeTone by remember { mutableStateOf("Energetic") } // Serious, Funny, Dry, Informative, Energetic
    var pacing by remember { mutableStateOf("Balanced") } // Fast, Calm, Balanced
    var socialType by remember { mutableStateOf("Extrovert") } // Introvert, Extrovert

    var selectedPlatforms by remember { mutableStateOf(setOf<String>()) }
    var handle by remember { mutableStateOf("") }
    var uploadFrequency by remember { mutableStateOf("Weekly") }

    var niche by remember { mutableStateOf("Tech") } // Gaming, Tech, Education, Vlogs, Cars, Music, Programming
    var subNiche by remember { mutableStateOf("") }
    var audienceAge by remember { mutableStateOf("Teenagers") } // Kids, Teenagers, Young Adults, Mature, Businesses
    var audiencePainPoints by remember { mutableStateOf("") }

    var competitorStyle by remember { mutableStateOf("MrBeast") } // MrBeast, CaseOh, Kai Cenat, Markiplier, PewDiePie
    var editingStyle by remember { mutableStateOf("Fast-paced") } // Fast, Cinematic, Minimal, Funny, Memes, Professional
    var thumbnailStyle by remember { mutableStateOf("High Contrast") }
    var thumbnailColors by remember { mutableStateOf("Bright Cyan & Yellow") }

    var brandColors by remember { mutableStateOf("#00FF88,#8B5CF6") }
    var brandFonts by remember { mutableStateOf("Space Grotesk") }
    var commonWords by remember { mutableStateOf("") }
    var goals by remember { mutableStateOf("Grow subscribers") }
    var customAIPersonaGuidelines by remember { mutableStateOf("") }
    var audienceAttentionSpanDetails by remember { mutableStateOf("Very short - needs hooks every 4 seconds") }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("onboarding_screen"),
        containerColor = DeepMidnight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Info
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = null,
                    tint = CyberGreen,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CREATORMIND AI",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = IceWhite,
                    letterSpacing = 1.5.sp
                )
            }
            Text(
                text = "Step $currentStep of $totalSteps",
                fontSize = 13.sp,
                color = SilverGray,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )

            // Dynamic Step Indicator
            LinearProgressIndicator(
                progress = { currentStep.toFloat() / totalSteps.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = CyberGreen,
                trackColor = CosmicSlate
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Form container Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Brush.linearGradient(listOf(CyberGreen, CyberViolet)), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = ObsidianNavy),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    when (currentStep) {
                        1 -> {
                            Text(
                                text = "1. Your Creator DNA 🧬",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("What's your creator name?") },
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberGreen,
                                    unfocusedBorderColor = SilverGray,
                                    focusedLabelColor = CyberGreen,
                                    unfocusedLabelColor = SilverGray
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = age,
                                    onValueChange = { age = it },
                                    label = { Text("Age") },
                                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                                )
                                OutlinedTextField(
                                    value = country,
                                    onValueChange = { country = it },
                                    label = { Text("Country") },
                                    modifier = Modifier.weight(1.5f).padding(start = 6.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = languages,
                                onValueChange = { languages = it },
                                label = { Text("Languages you speak") },
                                placeholder = { Text("English, Spanish...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = personality,
                                onValueChange = { personality = it },
                                label = { Text("Describe your personality in 3 words") },
                                placeholder = { Text("Sarcastic, analytical, upbeat...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Vibe & Speaking Tone:", fontSize = 14.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                listOf("Energetic", "Funny", "Serious", "Calm").forEach { vibe ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(3.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (vibeTone == vibe) CyberViolet else CosmicSlate)
                                            .clickable { vibeTone = vibe }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(vibe, fontSize = 12.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Pacing style:", fontSize = 14.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                listOf("Fast", "Balanced", "Slow").forEach { speed ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(3.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (pacing == speed) CyberViolet else CosmicSlate)
                                            .clickable { pacing = speed }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(speed, fontSize = 12.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        2 -> {
                            Text(
                                text = "2. Platforms & Reach 📢",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Text("Which platforms do you publish on?", fontSize = 14.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            val platformsList = listOf("YouTube", "TikTok", "Shorts", "Twitch", "Instagram", "X")
                            Column {
                                platformsList.chunked(3).forEach { chunk ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        chunk.forEach { plat ->
                                            val isSelected = selectedPlatforms.contains(plat)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(4.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isSelected) CyberGreen else CosmicSlate)
                                                    .clickable {
                                                        selectedPlatforms = if (isSelected) {
                                                            selectedPlatforms - plat
                                                        } else {
                                                            selectedPlatforms + plat
                                                        }
                                                    }
                                                    .padding(12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    plat,
                                                    fontSize = 12.sp,
                                                    color = if (isSelected) PitchBlack else IceWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedTextField(
                                value = handle,
                                onValueChange = { handle = it },
                                label = { Text("Primary Channel Handle / Name") },
                                placeholder = { Text("@creativemind_studio") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("How often do you upload?", fontSize = 14.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                listOf("Daily", "2-3 times/week", "Weekly", "Bi-weekly").forEach { freq ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(3.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (uploadFrequency == freq) CyberViolet else CosmicSlate)
                                            .clickable { uploadFrequency = freq }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(freq, fontSize = 10.sp, color = IceWhite, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }

                        3 -> {
                            Text(
                                text = "3. Niche & Target Audience 🎯",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Text("Select content category:", fontSize = 14.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            val categories = listOf("Gaming", "Tech", "Education", "Vlogs", "Cars", "Music", "Programming")
                            Column {
                                categories.chunked(3).forEach { chunk ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        chunk.forEach { cat ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(3.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (niche == cat) CyberViolet else CosmicSlate)
                                                    .clickable { niche = cat }
                                                    .padding(10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(cat, fontSize = 12.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        // Fill extra spot if chunk size is smaller than 3
                                        if (chunk.size < 3) {
                                            Spacer(modifier = Modifier.weight((3 - chunk.size).toFloat()))
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = subNiche,
                                onValueChange = { subNiche = it },
                                label = { Text("Sub-niche specifics") },
                                placeholder = { Text("Minecraft speedruns, iPhone reviews...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Who watches your videos?", fontSize = 14.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                listOf("Kids", "Teenagers", "Young Adults", "Businesses").forEach { ageGroup ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(3.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (audienceAge == ageGroup) CyberViolet else CosmicSlate)
                                            .clickable { audienceAge = ageGroup }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(ageGroup, fontSize = 10.sp, color = IceWhite, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = audiencePainPoints,
                                onValueChange = { audiencePainPoints = it },
                                label = { Text("What's your audience's biggest interest?") },
                                placeholder = { Text("Learning quickly, finding pure humor...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                        }

                        4 -> {
                            Text(
                                text = "4. Styling & Reference DNA 🎨",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Text("Which major creator style is closest to yours?", fontSize = 14.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            val competitors = listOf("MrBeast", "CaseOh", "Kai Cenat", "Markiplier", "PewDiePie", "MKBHD")
                            Column {
                                competitors.chunked(3).forEach { chunk ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        chunk.forEach { comp ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(4.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (competitorStyle == comp) CyberGreen else CosmicSlate)
                                                    .clickable { competitorStyle = comp }
                                                    .padding(10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    comp,
                                                    fontSize = 12.sp,
                                                    color = if (competitorStyle == comp) PitchBlack else IceWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Video editing style:", fontSize = 14.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            val editingList = listOf("Fast", "Cinematic", "Minimal", "Funny", "Memes", "Professional")
                            Column {
                                editingList.chunked(3).forEach { chunk ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        chunk.forEach { edit ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(3.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (editingStyle == edit) CyberViolet else CosmicSlate)
                                                    .clickable { editingStyle = edit }
                                                    .padding(8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(edit, fontSize = 11.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedTextField(
                                value = thumbnailStyle,
                                onValueChange = { thumbnailStyle = it },
                                label = { Text("Describe your thumbnail composition preference") },
                                placeholder = { Text("Saturated background, big text, arrows...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                        }

                        5 -> {
                            Text(
                                text = "5. Goals & Brand Kit 🚀",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            OutlinedTextField(
                                value = brandColors,
                                onValueChange = { brandColors = it },
                                label = { Text("Your Brand Palette Hex Colors") },
                                placeholder = { Text("#00FF88,#8B5CF6") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = brandFonts,
                                onValueChange = { brandFonts = it },
                                label = { Text("Brand Fonts") },
                                placeholder = { Text("Montserrat, Space Grotesk...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = commonWords,
                                onValueChange = { commonWords = it },
                                label = { Text("Your signature vocabulary / catchphrases") },
                                placeholder = { Text("Let's go!, Chat is this real?, Absolutely mindblowing...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("What's your primary goal right now?", fontSize = 14.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            val goalsList = listOf("Grow subscribers", "Make money", "Get sponsorships", "Teach", "Become famous")
                            Column {
                                goalsList.chunked(2).forEach { chunk ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        chunk.forEach { goal ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(3.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (goals == goal) CyberViolet else CosmicSlate)
                                                    .clickable { goals = goal }
                                                    .padding(8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(goal, fontSize = 11.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        if (chunk.size < 2) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = customAIPersonaGuidelines,
                                onValueChange = { customAIPersonaGuidelines = it },
                                label = { Text("Custom guidelines for your AI assistant (Optional)") },
                                placeholder = { Text("Never sound generic, keep sentences punchy...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberGreen, unfocusedBorderColor = SilverGray)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Wizard Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 1) {
                    FilledTonalButton(
                        onClick = { currentStep-- },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = CosmicSlate),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = IceWhite)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Back", color = IceWhite)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        if (currentStep < totalSteps) {
                            currentStep++
                        } else {
                            // Compile CreatorProfile
                            val finalProfile = CreatorProfile(
                                id = 1,
                                name = name.ifEmpty { "Elite Creator" },
                                age = age.ifEmpty { "25" },
                                country = country.ifEmpty { "United States" },
                                languages = languages.ifEmpty { "English" },
                                personality = personality.ifEmpty { "Passionate, Analytical" },
                                vibeTone = vibeTone,
                                pacing = pacing,
                                socialType = socialType,
                                platforms = selectedPlatforms.joinToString(", ").ifEmpty { "YouTube" },
                                handle = handle.ifEmpty { "@creative_mind" },
                                uploadFrequency = uploadFrequency,
                                niche = niche,
                                subNiche = subNiche.ifEmpty { "Tips & Strategies" },
                                audienceAge = audienceAge,
                                audiencePainPoints = audiencePainPoints.ifEmpty { "Learning quickly & entertainment" },
                                competitorStyle = competitorStyle,
                                editingStyle = editingStyle,
                                thumbnailStyle = thumbnailStyle.ifEmpty { "High CTR bold text" },
                                thumbnailColors = thumbnailColors.ifEmpty { "Neon colors" },
                                brandColors = brandColors,
                                brandFonts = brandFonts,
                                commonWords = commonWords.ifEmpty { "Awesome" },
                                goals = goals,
                                customAIPersonaGuidelines = customAIPersonaGuidelines,
                                audienceAttentionSpanDetails = audienceAttentionSpanDetails,
                                isCompleted = true
                            )
                            viewModel.saveProfile(finalProfile)
                            onComplete()
                        }
                    },
                    modifier = Modifier.testTag("onboarding_next_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (currentStep == totalSteps) "Build Profile" else "Next",
                        color = PitchBlack,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (currentStep == totalSteps) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Action icon",
                        tint = PitchBlack
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
