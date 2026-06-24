package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Challenge
import com.example.MindGuardViewModel
import com.example.RedeemRequest
import com.example.User
import com.example.ScreenTimeEvidence
import com.example.ChallengeEvidence
import com.example.ResearchValidity

// Cheerful Playful Duolingo-Inspired Palette
val DarkForestGreen = Color(0xFF58CC02) // Cheerful Green
val SoftLimeGreen = Color(0xFFDDF4FF) // Cute Sky Blue background for items
val WarmCreamBackground = Color(0xFFFFFFFF) // Clean Bright white layout background
val DarkCharcoalText = Color(0xFF3C3C3C) // High-contrast soft charcoal text
val GoldenMustard = Color(0xFFFFC800) // Playful vibrant yellow
val SoftSageGreen = Color(0xFF84D8FF) // Sky Blue border accent
val CoralDonation = Color(0xFFFF4B4B) // Rosy pink-red for donation button
val LightGreyBorder = Color(0xFFE5E5E5) // Clean thick border gray

enum class DashboardTab {
    HOME, RESEARCH, REWARDS, PROFILE
}

@Composable
fun MindGuardApp(viewModel: MindGuardViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val activeDate by viewModel.activeDate.collectAsState()

    // Screen navigation state
    var isAdminMode by remember { mutableStateOf(false) }

    // Desktop container wrapper to center and scale
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFECEAE2)) // outer Bento background
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .background(WarmCreamBackground)
                .shadow(12.dp)
        ) {
            val user = currentUser
            if (user == null) {
                AuthScreen(
                    viewModel = viewModel,
                    onAuthSuccess = { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                )
            } else {
                if (isAdminMode && user.isAdmin) {
                    AdminScreen(
                        viewModel = viewModel,
                        onExitAdmin = { isAdminMode = false }
                    )
                } else {
                    ParticipantDashboard(
                        viewModel = viewModel,
                        user = user,
                        activeDate = activeDate,
                        onGoToAdmin = { isAdminMode = true }
                    )

                    if (!user.hasAgreedEthics && !user.isAdmin) {
                        EthicsAgreementDialog(
                            onAgree = {
                                viewModel.agreeToResearchEthics()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuthScreen(viewModel: MindGuardViewModel, onAuthSuccess: (String) -> Unit) {
    var isRegistering by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var namaKarakter by remember { mutableStateOf("") }
    
    // Alien Styles
    val alienOptions = listOf(
        Triple("classic", "Classic Nori", "Alien hijau imut dengan baju denim kasual."),
        Triple("cosmic", "Cosmic Nori", "Astronot imut siap berpetualang mencari fokus!"),
        Triple("explorer", "Explorer Nori", "Penjelajah tangguh berbekal topi safari."),
        Triple("crown", "Crown Nori", "Yang Mulia Nori yang bermahkota emas mewah.")
    )
    var selectedAlienIndex by remember { mutableStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "MINDGUARD APP BY RADIANT SMPN 216",
                fontSize = 13.sp,
                color = DarkForestGreen,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 2.dp)
            )
            Text(
                text = "RADIANT (Rhea and Tandi Analysis Network Team)",
                fontSize = 11.sp,
                color = GoldenMustard,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Dynamic Mascot Character Display
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(2.dp, SoftSageGreen, RoundedCornerShape(20.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                AlienMascotCharacter(
                    alienType = alienOptions[selectedAlienIndex].first,
                    mood = "happy"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Scrapbook Polaroid frame title
            Text(
                text = if (isRegistering) "Bergabung dengan MindGuard" else "Masuk Akun MindGuard",
                fontSize = 22.sp,
                color = DarkForestGreen,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Membantu melatih ketahanan digital & detoks dopamin siswa",
                fontSize = 12.sp,
                color = DarkCharcoalText.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )
        }

        item {
            // Email Input
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Alamat E-mail Aktif") },
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = DarkForestGreen) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DarkForestGreen,
                    unfocusedBorderColor = SoftSageGreen,
                    focusedLabelColor = DarkForestGreen,
                    unfocusedLabelColor = DarkCharcoalText.copy(alpha = 0.6f),
                    focusedTextColor = DarkCharcoalText,
                    unfocusedTextColor = DarkCharcoalText
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("email_input")
                    .padding(bottom = 12.dp),
                singleLine = true
            )
        }

        if (isRegistering) {
            item {
                // Name Input
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Lengkap Siswa") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = DarkForestGreen) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DarkForestGreen,
                        unfocusedBorderColor = SoftSageGreen,
                        focusedLabelColor = DarkForestGreen,
                        focusedTextColor = DarkCharcoalText,
                        unfocusedTextColor = DarkCharcoalText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true
                )

                // Character Name Input
                OutlinedTextField(
                    value = namaKarakter,
                    onValueChange = { namaKarakter = it },
                    label = { Text("Nama Teman Alien-mu") },
                    leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, tint = GoldenMustard) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DarkForestGreen,
                        unfocusedBorderColor = SoftSageGreen,
                        focusedLabelColor = DarkForestGreen,
                        focusedTextColor = DarkCharcoalText,
                        unfocusedTextColor = DarkCharcoalText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    singleLine = true
                )

                // Alien Character Selector
                Text(
                    text = "Pilih Gaya Karakter Nori-mu:",
                    fontSize = 14.sp,
                    color = DarkForestGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(alienOptions.size) { index ->
                        val item = alienOptions[index]
                        val isSelected = selectedAlienIndex == index
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) SoftLimeGreen else Color.White
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) DarkForestGreen else LightGreyBorder
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(130.dp)
                                .clickable { selectedAlienIndex = index }
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(modifier = Modifier.size(60.dp)) {
                                    AlienMascotCharacter(alienType = item.first)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.second,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkForestGreen,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = item.third,
                                    fontSize = 9.sp,
                                    color = DarkCharcoalText.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 11.sp,
                                    modifier = Modifier.height(36.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            // Main Button
            Button(
                onClick = {
                    if (isRegistering) {
                        viewModel.register(email, nama, namaKarakter, alienOptions[selectedAlienIndex].first) { success, msg ->
                            if (success) onAuthSuccess(msg) else Toast.makeText(viewModel.getApplication(), msg, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        viewModel.login(email) { success, msg ->
                            if (success) onAuthSuccess(msg) else Toast.makeText(viewModel.getApplication(), msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_button")
            ) {
                Text(
                    text = if (isRegistering) "Daftar & Berteman Sekarang" else "Masuk Aplikasi",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Swap Mode Text
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isRegistering) "Sudah punya akun?" else "Belum terdaftar sebagai siswa?",
                    fontSize = 13.sp,
                    color = DarkCharcoalText.copy(alpha = 0.7f)
                )
                Text(
                    text = if (isRegistering) " Masuk" else " Daftar Baru",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.clickable { isRegistering = !isRegistering }
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ParticipantDashboard(
    viewModel: MindGuardViewModel,
    user: User,
    activeDate: String,
    onGoToAdmin: () -> Unit
) {
    var activeTab by remember { mutableStateOf(DashboardTab.HOME) }

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .border(BorderStroke(1.dp, LightGreyBorder))
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // HOME TAB
                IconButton(
                    onClick = { activeTab = DashboardTab.HOME },
                    modifier = Modifier.testTag("nav_home")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Beranda",
                            tint = if (activeTab == DashboardTab.HOME) DarkForestGreen else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Beranda",
                            fontSize = 9.sp,
                            color = if (activeTab == DashboardTab.HOME) DarkForestGreen else Color.Gray,
                            fontWeight = if (activeTab == DashboardTab.HOME) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                // RESEARCH TAB
                IconButton(onClick = { activeTab = DashboardTab.RESEARCH }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "Riset",
                            tint = if (activeTab == DashboardTab.RESEARCH) DarkForestGreen else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Riset",
                            fontSize = 9.sp,
                            color = if (activeTab == DashboardTab.RESEARCH) DarkForestGreen else Color.Gray,
                            fontWeight = if (activeTab == DashboardTab.RESEARCH) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                // REWARDS TAB
                IconButton(onClick = { activeTab = DashboardTab.REWARDS }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "Hadiah",
                            tint = if (activeTab == DashboardTab.REWARDS) DarkForestGreen else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Hadiah",
                            fontSize = 9.sp,
                            color = if (activeTab == DashboardTab.REWARDS) DarkForestGreen else Color.Gray,
                            fontWeight = if (activeTab == DashboardTab.REWARDS) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                // PROFILE TAB
                IconButton(onClick = { activeTab = DashboardTab.PROFILE }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profil",
                            tint = if (activeTab == DashboardTab.PROFILE) DarkForestGreen else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Profil",
                            fontSize = 9.sp,
                            color = if (activeTab == DashboardTab.PROFILE) DarkForestGreen else Color.Gray,
                            fontWeight = if (activeTab == DashboardTab.PROFILE) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (activeTab) {
                DashboardTab.HOME -> HomeTabScreen(viewModel, user, activeDate)
                DashboardTab.RESEARCH -> ResearchTabScreen(viewModel, user)
                DashboardTab.REWARDS -> RewardsTabScreen(viewModel, user)
                DashboardTab.PROFILE -> ProfileTabScreen(viewModel, user, onGoToAdmin)
            }
        }
    }
}

@Composable
fun HomeTabScreen(viewModel: MindGuardViewModel, user: User, activeDate: String) {
    val context = LocalContext.current
    val challengesList by viewModel.allChallenges.collectAsState()
    val notificationLog by viewModel.notificationLog.collectAsState()
    val submissions by viewModel.allSubmissions.collectAsState()
    val screenTimeEvidences by viewModel.allScreenTimeEvidences.collectAsState()

    val todayEvidence = screenTimeEvidences.find { it.userId == user.id && it.uploadDate == activeDate }
    var showScreenTimeDialog by remember { mutableStateOf(false) }

    if (showScreenTimeDialog) {
        ScreenTimeVerificationDialog(
            activeDate = activeDate,
            existingEvidence = todayEvidence,
            onDismiss = { showScreenTimeDialog = false },
            onSave = { hours, imgUrl, note, topApps ->
                viewModel.submitScreenTimeEvidence(
                    screenTime = hours,
                    imageUrl = imgUrl,
                    note = note,
                    topApps = topApps,
                    dateStr = activeDate,
                    onResult = { success, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                )
                showScreenTimeDialog = false
            }
        )
    }

    var activeChallengeForEvidence by remember { mutableStateOf<Challenge?>(null) }

    if (activeChallengeForEvidence != null) {
        ChallengeEvidenceDialog(
            challenge = activeChallengeForEvidence!!,
            onDismiss = { activeChallengeForEvidence = null },
            onSave = { photoUrl, reflection ->
                viewModel.completeChallengeWithEvidence(
                    challenge = activeChallengeForEvidence!!,
                    dateStr = activeDate,
                    imageUrl = photoUrl,
                    reflectionText = reflection,
                    onResult = { success, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                )
                activeChallengeForEvidence = null
            }
        )
    }

    // Filter exactly 2 challenges deterministically for the active date
    val activeChallenges = viewModel.getDailyChallenges(challengesList, activeDate)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper Header
        item {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 4.dp)
                    .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                    .border(BorderStroke(1.dp, Color(0xFFD9D7CE)), RoundedCornerShape(50.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "MindGuard by Radiant SMPN 216",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = Color(0xFF1A3A34)
                )
            }
            Text(
                text = "RADIANT (Rhea and Tandi Analysis Network Team)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1A3A34).copy(alpha = 0.7f),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Automated Push Notifications Active Indicator Card (AESTHETIC)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE1F2E5)),
                border = BorderStroke(1.dp, Color(0xFFC5DED0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF22C55E), RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🔔 Notifikasi Handphone Otomatis [ACTIVE]",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2D5A41)
                    )
                }
            }

            // Polaroid character framed display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, LightGreyBorder),
                    modifier = Modifier
                        .width(260.dp)
                        .padding(top = 12.dp)
                        .shadow(6.dp, RoundedCornerShape(4.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFFA5D6A7), Color(0xFF81C784))
                                    ),
                                    RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AlienMascotCharacter(alienType = user.alienType)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Halo, I'm ${user.namaKarakter}!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A3A34),
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }

                // Washi Tape Decor
                Box(
                    modifier = Modifier
                        .background(Color(0xFFFFF59D), RoundedCornerShape(2.dp))
                        .border(BorderStroke(1.dp, Color(0xFFFBC02D)), RoundedCornerShape(2.dp))
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ACTIVE DETOX ✨",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5D4037)
                    )
                }
            }

            // Bento Grid Stats Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Streak Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, LightGreyBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFF48FB1))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("🔥", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = "STREAK",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Text(
                                text = "${user.streak} / 8 Hari",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1A3A34)
                            )
                        }
                    }
                }

                // Coins Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, LightGreyBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFFFD54F))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("🪙", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = "KOIN",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Text(
                                text = "${user.koin}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1A3A34)
                            )
                        }
                    }
                }
            }

            // SCREEN TIME EVIDENCE BANNER
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (todayEvidence != null) Color(0xFFEFF6FF) else Color(0xFFFEF2F2)
                ),
                border = BorderStroke(
                    1.dp,
                    if (todayEvidence != null) Color(0xFFBFDBFE) else Color(0xFFFCA5A5)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (todayEvidence != null) "✓ Laporan Screen Time Terkirim" else "⚠️ Laporan Screen Time Harian",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (todayEvidence != null) Color(0xFF1E40AF) else Color(0xFF991B1B)
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    if (todayEvidence != null) Color(0xFFDBEAFE) else Color(0xFFFEE2E2),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (todayEvidence != null) "DIVERIFIKASI" else "WAJIB",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (todayEvidence != null) Color(0xFF1E40AF) else Color(0xFF991B1B)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (todayEvidence != null) {
                            "Screen time kemarin: ${todayEvidence.screenTime} jam. Aplikasi teratas: ${todayEvidence.topApps}."
                        } else {
                            "Unggah laporan screen time & screenshot kemarin sebagai validasi kejujuran data eksperimen RADIANT."
                        },
                        fontSize = 10.sp,
                        color = if (todayEvidence != null) Color(0xFF1E40AF).copy(alpha = 0.8f) else Color(0xFF991B1B).copy(alpha = 0.8f),
                        lineHeight = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { showScreenTimeDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (todayEvidence != null) Color(0xFF3B82F6) else Color(0xFFEF4444)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            text = if (todayEvidence != null) "Edit Laporan" else "Kirim Laporan Screen Time",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Challenge Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Challenges (2)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A3A34).copy(alpha = 0.6f)
                )

                // Simulated Date Selector for Testing
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE4E1D5), RoundedCornerShape(50.dp))
                        .clickable {
                            val nextDay = if (activeDate.endsWith("23")) "2026-06-24" else "2026-06-25"
                            viewModel.setSimulatedDate(nextDay)
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = activeDate,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoalText
                    )
                }
            }
        }

        // Active challenges list
        if (activeChallenges.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "Tidak ada tantangan yang tersedia. Harap hubungi admin riset!",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(activeChallenges) { challenge ->
                val isCompleted = submissions.any {
                    it.userId == user.id && it.challengeId == challenge.id && it.tanggalSelesai == activeDate
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F7F2)),
                    border = BorderStroke(1.dp, Color(0xFFD9D7CE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left side circular icon container
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White, RoundedCornerShape(24.dp))
                                .border(BorderStroke(1.dp, Color(0xFFE4E1D5)), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            val emoji = when {
                                challenge.judul.lowercase().contains("baca") || challenge.judul.lowercase().contains("buku") || challenge.judul.lowercase().contains("membaca") -> "📚"
                                challenge.judul.lowercase().contains("medsos") || challenge.judul.lowercase().contains("sosmed") || challenge.judul.lowercase().contains("screen") || challenge.judul.lowercase().contains("hp") || challenge.judul.lowercase().contains("gadget") || challenge.judul.lowercase().contains("gawai") -> "📵"
                                challenge.judul.lowercase().contains("jalan") || challenge.judul.lowercase().contains("olahraga") || challenge.judul.lowercase().contains("fisik") || challenge.judul.lowercase().contains("lari") -> "🏃"
                                challenge.judul.lowercase().contains("tidur") || challenge.judul.lowercase().contains("istirahat") -> "😴"
                                challenge.judul.lowercase().contains("air") || challenge.judul.lowercase().contains("minum") || challenge.judul.lowercase().contains("liter") -> "💧"
                                challenge.judul.lowercase().contains("meja") || challenge.judul.lowercase().contains("kamar") || challenge.judul.lowercase().contains("rapi") -> "🧹"
                                else -> "✨"
                            }
                            Text(text = emoji, fontSize = 20.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Middle column for details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = challenge.judul,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A3A34)
                            )
                            Text(
                                text = challenge.deskripsi,
                                fontSize = 11.sp,
                                color = DarkCharcoalText.copy(alpha = 0.7f),
                                lineHeight = 13.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Right side action or completed badge
                        if (isCompleted) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFFE1F2E5), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selesai",
                                    tint = Color(0xFF2D5A41),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    activeChallengeForEvidence = challenge
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A3A34)),
                                shape = RoundedCornerShape(50.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(
                                    text = "SELESAI",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live In-App Notification Stream Console
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Log Notifikasi Masuk (Real-time)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DarkForestGreen,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                ) {
                    if (notificationLog.isEmpty()) {
                        item {
                            Text(
                                text = "Belum ada notifikasi baru.",
                                fontSize = 11.sp,
                                color = Color.LightGray.copy(alpha = 0.6f)
                            )
                        }
                    } else {
                        items(notificationLog) { log ->
                            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                                Text(
                                    text = "[🔔 ${log.first}]",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftLimeGreen
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = log.second,
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResearchTabScreen(viewModel: MindGuardViewModel, user: User) {
    val context = LocalContext.current

    // Post test is locked until 8 days of streak
    val isPostTestLocked = user.streak < 8

    var showHonestyDialog by remember { mutableStateOf(false) }

    if (showHonestyDialog) {
        PostTestHonestyDialog(
            onDismiss = { showHonestyDialog = false },
            onSubmit = { honestyOption ->
                viewModel.submitPostTestHonesty(honestyOption)
                showHonestyDialog = false
                val url = "https://quizizz.com/join?gc=posttest-mindguard"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
                Toast.makeText(context, "Membuka Link Evaluasi Post-Test. Terima kasih atas kejujuran Anda!", Toast.LENGTH_LONG).show()
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Halaman Research Journey",
                fontSize = 18.sp,
                color = DarkForestGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Ikuti timeline perjalanan penelitian detoks digital secara berurutan",
                fontSize = 11.sp,
                color = DarkCharcoalText.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Timeline Node 1: Pre-Test
            TimelineStepCard(
                stepNumber = "1",
                title = "Evaluasi Pre-Test Awal",
                description = "Lakukan pengisian kuesioner tingkat penggunaan gadget harian sebelum memulai riset.",
                actionLabel = "Isi Kuesioner Pre-Test",
                isCompleted = true, // pre-test is always accessible
                onAction = {
                    val url = "https://quizizz.com/join?gc=pretest-mindguard"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                }
            )

            // Connection Line
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .background(SoftSageGreen)
            )

            // Timeline Node 2: Experiment
            TimelineStepCard(
                stepNumber = "2",
                title = "Eksperimen Detoks Dopamin",
                description = "Lakukan pemenuhan minimal 2 tantangan harian di beranda aplikasi secara berkelanjutan selama 8 hari.",
                actionLabel = "Eksperimen Aktif",
                isCompleted = true,
                onAction = {
                    Toast.makeText(context, "Selesaikan 2 tantangan harian untuk mencatat hari eksperimen!", Toast.LENGTH_SHORT).show()
                },
                buttonEnabled = false
            )

            // Connection Line
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .background(if (isPostTestLocked) Color.LightGray else SoftSageGreen)
            )

            // Timeline Node 3: Post-Test (Locked unless streak >= 8 days)
            TimelineStepCard(
                stepNumber = "3",
                title = "Evaluasi Post-Test Akhir",
                description = "Isi kuesioner akhir setelah mempertahankan streak detoks dopamin digital selama minimal 8 hari.",
                actionLabel = if (isPostTestLocked) "🔒 Terkunci (Butuh Streak 8 Hari)" else "Isi Kuesioner Post-Test",
                isCompleted = !isPostTestLocked,
                onAction = {
                    showHonestyDialog = true
                },
                buttonEnabled = !isPostTestLocked
            )

            // Tester Help Simulator Card for Rhea and Tandi
            if (isPostTestLocked) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                    border = BorderStroke(1.dp, GoldenMustard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "ℹ️ Mode Pengujian Riset",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldenMustard
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Streak saat ini: ${user.streak} / 8 hari. Gunakan tombol simulasikan di bawah untuk langsung membuka kunci kuesioner Post-Test.",
                            fontSize = 11.sp,
                            color = DarkCharcoalText.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                viewModel.simulate8DaysStreak()
                                Toast.makeText(context, "Streak disimulasikan 8 Hari! Post-Test terbuka.", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenMustard),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "⚡ Simulasikan Streak 8 Hari",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineStepCard(
    stepNumber: String,
    title: String,
    description: String,
    actionLabel: String,
    isCompleted: Boolean,
    onAction: () -> Unit,
    buttonEnabled: Boolean = true
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) SoftSageGreen else LightGreyBorder
        ),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isCompleted) DarkForestGreen else Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepNumber,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = DarkCharcoalText.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onAction,
                enabled = buttonEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) DarkForestGreen else Color.LightGray,
                    disabledContainerColor = Color.LightGray
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().height(36.dp)
            ) {
                Text(
                    text = actionLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RewardsTabScreen(viewModel: MindGuardViewModel, user: User) {
    val context = LocalContext.current
    var showSwapFeedback by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Toko Penukaran Hadiah",
                fontSize = 18.sp,
                color = DarkForestGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Kumpulkan koin dari challenge untuk ditukar dengan reward aslinya",
                fontSize = 11.sp,
                color = DarkCharcoalText.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Current Coins Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, GoldenMustard),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = GoldenMustard,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Saldo Koin Aktif",
                                fontSize = 11.sp,
                                color = DarkCharcoalText.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "${user.koin} Koin",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkForestGreen
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .background(SoftLimeGreen, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Redeem Ready!",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkForestGreen
                        )
                    }
                }
            }

            if (showSwapFeedback.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftLimeGreen),
                    border = BorderStroke(1.dp, DarkForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = showSwapFeedback,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkForestGreen,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showSwapFeedback = "" },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("OK", fontSize = 10.sp)
                        }
                    }
                }
            }

            // Reward Item List (Always 50 koin)
            RewardItemCard(
                title = "Uang Saku Sehat Rp 50.000",
                description = "Reward langsung dari program RADIANT riset detoks digital.",
                cost = 50,
                userCoins = user.koin,
                onRedeem = { type ->
                    viewModel.redeemCoins(type) { success, msg ->
                        if (success) {
                            showSwapFeedback = msg
                        } else {
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun RewardItemCard(
    title: String,
    description: String,
    cost: Int,
    userCoins: Int,
    onRedeem: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, LightGreyBorder),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = DarkForestGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = DarkCharcoalText.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = GoldenMustard,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$cost Koin",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkForestGreen
                    )
                }

                val hasEnough = userCoins >= cost

                if (hasEnough) {
                    Row {
                        Button(
                            onClick = { onRedeem("DONASI") },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralDonation),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text("❤️ Donasikan", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = { onRedeem("PRIBADI") },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text("🎁 Untuk Diri Sendiri", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Koin Kurang",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileTabScreen(
    viewModel: MindGuardViewModel,
    user: User,
    onGoToAdmin: () -> Unit
) {
    val context = LocalContext.current
    var inputNamaFull by remember { mutableStateOf(user.nama) }
    var updateMessage by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Profil Siswa",
                fontSize = 18.sp,
                color = DarkForestGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Polaroid character photo frame
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, LightGreyBorder),
                modifier = Modifier
                    .size(140.dp)
                    .padding(bottom = 16.dp)
                    .shadow(3.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    AlienMascotCharacter(alienType = user.alienType)
                }
            }

            // Stats grid
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, LightGreyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ProfileStatRow("E-mail Siswa", user.email)
                    HorizontalDivider(color = LightGreyBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    ProfileStatRow("Nama Panggilan", user.nama)
                    HorizontalDivider(color = LightGreyBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    ProfileStatRow("Nama Alien Pendamping", user.namaKarakter)
                    HorizontalDivider(color = LightGreyBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    ProfileStatRow("Total Koin Terkumpul", "${user.koin} Koin")
                    HorizontalDivider(color = LightGreyBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    ProfileStatRow("Streak Saat Ini", "${user.streak} Hari")
                    HorizontalDivider(color = LightGreyBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    ProfileStatRow("Streak Tertinggi", "${user.streakTertinggi} Hari")
                    HorizontalDivider(color = LightGreyBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                    ProfileStatRow("Total Challenge Selesai", "${user.totalChallengesSolved} Challenge")
                }
            }

            // Edit Profile Name Text Field with Dark, visible text
            Text(
                text = "Identitas Riset (Nama Lengkap):",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkForestGreen,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp, start = 4.dp)
            )

            OutlinedTextField(
                value = inputNamaFull,
                onValueChange = { inputNamaFull = it },
                label = { Text("Nama Lengkap Sesuai Absen") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DarkForestGreen,
                    unfocusedBorderColor = SoftSageGreen,
                    focusedTextColor = DarkCharcoalText,
                    unfocusedTextColor = DarkCharcoalText,
                    focusedLabelColor = DarkForestGreen
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                singleLine = true
            )

            Button(
                onClick = {
                    viewModel.updateProfileName(inputNamaFull) { msg ->
                        updateMessage = msg
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text("Simpan Identitas", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            if (updateMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = updateMessage,
                    color = DarkForestGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            // Locked Admin Section: Only available for Rhea Medina Panjaitan and Tandi Dervinto
            Spacer(modifier = Modifier.height(24.dp))
            if (user.isAdmin) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                    border = BorderStroke(2.dp, GoldenMustard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = GoldenMustard,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Akses Admin Terverifikasi",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldenMustard
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Selamat Datang Moderator, Rhea/Tandi. Dashboard statistik riset siap dibuka.",
                            fontSize = 11.sp,
                            color = DarkCharcoalText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onGoToAdmin,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenMustard),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Buka Dashboard Admin",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                // Show Locked state
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Gembok",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Dashboard Riset Admin Terkunci",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { viewModel.logout() },
                border = BorderStroke(1.dp, Color.Red),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Keluar Akun", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ProfileStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.sp, color = DarkCharcoalText.copy(alpha = 0.6f))
        Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkForestGreen)
    }
}

@Composable
fun AdminScreen(viewModel: MindGuardViewModel, onExitAdmin: () -> Unit) {
    val usersList by viewModel.allUsers.collectAsState()
    val challengesList by viewModel.allChallenges.collectAsState()
    val redeemRequestsList by viewModel.redeemRequests.collectAsState()
    val screenTimeEvList by viewModel.allScreenTimeEvidences.collectAsState()
    val challengeEvList by viewModel.allChallengeEvidences.collectAsState()
    val validityList by viewModel.allResearchValidities.collectAsState()

    var activeAdminTab by remember { mutableStateOf("GENERAL") } // "GENERAL" or "VALIDITAS"

    var newChallengeTitle by remember { mutableStateOf("") }
    var newChallengeDesc by remember { mutableStateOf("") }
    var newChallengePoints by remember { mutableStateOf("10") }
    var selectedEvidenceType by remember { mutableStateOf("REFLEKSI") } // "FOTO", "REFLEKSI", "FOTO_REFLEKSI"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Dashboard Admin",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen
                )
                Button(
                    onClick = onExitAdmin,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Keluar Admin", fontSize = 11.sp)
                }
            }
            Text(
                text = "Moderasi Riset Detoks Digital oleh Rhea & Tandi (RADIANT Team)",
                fontSize = 11.sp,
                color = DarkCharcoalText.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Statistics Blocks
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminStatCard(
                    title = "Total Siswa",
                    value = "${usersList.size}",
                    color = Color(0xFFEFF6FF),
                    textColor = Color(0xFF1E40AF),
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = "Total Screenshot",
                    value = "${screenTimeEvList.size}",
                    color = Color(0xFFF5F3FF),
                    textColor = Color(0xFF6D28D9),
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = "Bukti Challenge",
                    value = "${challengeEvList.size}",
                    color = Color(0xFFECFDF5),
                    textColor = Color(0xFF065F46),
                    modifier = Modifier.weight(1f)
                )
            }

            // Tab Buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { activeAdminTab = "GENERAL" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeAdminTab == "GENERAL") DarkForestGreen else Color.LightGray
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Moderasi Umum", fontSize = 11.sp, color = Color.White)
                }
                Button(
                    onClick = { activeAdminTab = "VALIDITAS" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeAdminTab == "VALIDITAS") DarkForestGreen else Color.LightGray
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("🔍 Validitas Riset", fontSize = 11.sp, color = Color.White)
                }
            }
        }

        if (activeAdminTab == "GENERAL") {
            // General view items
            item {
                Text(
                    text = "Daftar Partisipan & Streak",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            if (usersList.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada peserta terdaftar.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            } else {
                items(usersList) { u ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightGreyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(40.dp)) {
                                AlienMascotCharacter(alienType = u.alienType)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = u.nama, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkForestGreen)
                                Text(text = "Alien: ${u.namaKarakter} (${u.alienType})", fontSize = 10.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "${u.koin} Koin", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldenMustard)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(12.dp))
                                    Text(text = "${u.streak}d", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2410C))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Tambah Tantangan Harian Baru",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = newChallengeTitle,
                    onValueChange = { newChallengeTitle = it },
                    label = { Text("Judul Tantangan") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DarkForestGreen,
                        unfocusedBorderColor = SoftSageGreen,
                        focusedTextColor = DarkCharcoalText,
                        unfocusedTextColor = DarkCharcoalText
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = newChallengeDesc,
                    onValueChange = { newChallengeDesc = it },
                    label = { Text("Deskripsi Langkah Detoks") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DarkForestGreen,
                        unfocusedBorderColor = SoftSageGreen,
                        focusedTextColor = DarkCharcoalText,
                        unfocusedTextColor = DarkCharcoalText
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = newChallengePoints,
                    onValueChange = { newChallengePoints = it },
                    label = { Text("Pemberian Hadiah Koin") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DarkForestGreen,
                        unfocusedBorderColor = SoftSageGreen,
                        focusedTextColor = DarkCharcoalText,
                        unfocusedTextColor = DarkCharcoalText
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    singleLine = true
                )

                Text(
                    text = "Jenis Bukti Kelengkapan (Wajib):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "FOTO" to "📸 Foto",
                        "REFLEKSI" to "📝 Refleksi",
                        "FOTO_REFLEKSI" to "📸+📝 Keduanya"
                    ).forEach { (code, label) ->
                        val isSelected = selectedEvidenceType == code
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) SoftLimeGreen else Color.White
                            ),
                            border = BorderStroke(1.dp, if (isSelected) DarkForestGreen else LightGreyBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedEvidenceType = code },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = DarkCharcoalText
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (newChallengeTitle.trim().isNotEmpty() && newChallengeDesc.trim().isNotEmpty()) {
                            val pts = newChallengePoints.toIntOrNull() ?: 10
                            viewModel.adminAddChallenge(newChallengeTitle, newChallengeDesc, pts, selectedEvidenceType)
                            newChallengeTitle = ""
                            newChallengeDesc = ""
                            newChallengePoints = "10"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Challenge Baru (Kirim Notifikasi)", fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Pool Tantangan Aktif saat ini:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (challengesList.isEmpty()) {
                item {
                    Text("Belum ada tantangan dalam database.", fontSize = 11.sp, color = Color.Gray)
                }
            } else {
                items(challengesList) { c ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightGreyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = c.judul, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkForestGreen)
                                Text(text = "Deskripsi: ${c.deskripsi}", fontSize = 10.sp, color = Color.Gray)
                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(SoftLimeGreen, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = "Koin: ${c.poin}", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E40AF))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFFEF3C7), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = "Bukti: ${c.evidenceType}", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                                    }
                                }
                            }
                            IconButton(onClick = { viewModel.adminDeleteChallenge(c.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus",
                                    tint = Color.Red,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Kelola Permintaan Penukaran Koin",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (redeemRequestsList.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada pengajuan redeem.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                }
            } else {
                items(redeemRequestsList) { req ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightGreyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = req.userNama,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkForestGreen
                                )
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (req.redeemType == "DONASI") Color(0xFFFFE4E6) else Color(0xFFFEF3C7),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (req.redeemType == "DONASI") "❤️ Donasi" else "🎁 Pribadi",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (req.redeemType == "DONASI") Color(0xFFBE123C) else Color(0xFFB45309)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Email: ${req.userEmail}", fontSize = 10.sp, color = Color.Gray)
                            Text(text = "Tanggal: ${req.tanggalRedeem}", fontSize = 10.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Status: ${req.status}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (req.status == "PENDING") GoldenMustard else if (req.status == "DISETUJUI") Color.Green else Color.Red
                                )

                                if (req.status == "PENDING") {
                                    Row {
                                        OutlinedButton(
                                            onClick = { viewModel.adminUpdateRedeemStatus(req, "DITOLAK") },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                            border = BorderStroke(1.dp, Color.Red),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("Tolak", fontSize = 9.sp)
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Button(
                                            onClick = { viewModel.adminUpdateRedeemStatus(req, "DISETUJUI") },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("Setujui", fontSize = 9.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // RESEARCH VALIDITY VIEW
            item {
                Text(
                    text = "Dashboard Keabsahan Data Penelitian",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "Memverifikasi integritas, kejujuran, dan keselarasan data responden",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Warning of Flagged participants
                val flaggedUsers = usersList.filter { u ->
                    val valEntry = validityList.find { it.userId == u.id }
                    valEntry?.flaggedForReview == true
                }

                if (flaggedUsers.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = BorderStroke(1.dp, Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "⚠️ PERLU DITINJAU (Inkonsistensi Screen Time >70%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF991B1B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            flaggedUsers.forEach { u ->
                                Text(
                                    text = "• ${u.nama} (Perubahan screen time harian terlalu drastis)",
                                    fontSize = 10.sp,
                                    color = Color(0xFF7F1D1D)
                                )
                            }
                        }
                    }
                }
            }

            // User Validity Ratings List
            item {
                Text(
                    text = "Status Kepatuhan & Validitas Partisipan:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (usersList.isEmpty()) {
                item {
                    Text("Belum ada partisipan.", fontSize = 11.sp, color = Color.Gray)
                }
            } else {
                items(usersList) { u ->
                    val valEntry = validityList.find { it.userId == u.id }
                    val score = valEntry?.validityScore ?: 0
                    val honesty = valEntry?.honestyPosttest ?: "Belum isi Post-Test"

                    val (badgeText, badgeColor, textColor) = when {
                        score >= 5 -> Triple("Validitas Tinggi", Color(0xFFD1FAE5), Color(0xFF065F46))
                        score >= 2 -> Triple("Validitas Sedang", Color(0xFFFEF3C7), Color(0xFF92400E))
                        else -> Triple("Validitas Rendah", Color(0xFFFEE2E2), Color(0xFF991B1B))
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightGreyBorder),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(30.dp)) {
                                        AlienMascotCharacter(alienType = u.alienType)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = u.nama,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkCharcoalText
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(badgeColor, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = badgeText,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textColor
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Skor Kelengkapan: $score poin",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "Kejujuran Post-Test: $honesty",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (honesty.contains("Jujur")) Color(0xFF16A34A) else Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            // Screen time logs
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Screenshot Screen Time Terkumpul:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (screenTimeEvList.isEmpty()) {
                item {
                    Text("Belum ada unggahan screen time.", fontSize = 11.sp, color = Color.Gray)
                }
            } else {
                items(screenTimeEvList) { ev ->
                    val student = usersList.find { it.id == ev.userId }?.nama ?: "Siswa #${ev.userId}"
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightGreyBorder),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = student, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkForestGreen)
                                Text(text = ev.uploadDate, fontSize = 9.sp, color = Color.Gray)
                            }
                            Text(text = "Laporan: ${ev.screenTime} Jam", fontSize = 12.sp, fontWeight = FontWeight.Black, color = DarkCharcoalText)
                            Text(text = "Top 3 Apps: ${ev.topApps}", fontSize = 10.sp, color = DarkCharcoalText.copy(alpha = 0.8f))
                            if (ev.note.isNotBlank()) {
                                Text(text = "Catatan: \"${ev.note}\"", fontSize = 9.sp, color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            // Interactive Simulated Screenshot Visualizer inside Admin
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("📱", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Pemeriksaan Screenshot Terenkripsi", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                        Text("URI: ${ev.imageUrl}", fontSize = 8.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Challenge evidence list
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Bukti & Refleksi Challenge Terkumpul:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (challengeEvList.isEmpty()) {
                item {
                    Text("Belum ada bukti challenge terkumpul.", fontSize = 11.sp, color = Color.Gray)
                }
            } else {
                items(challengeEvList) { ev ->
                    val student = usersList.find { it.id == ev.userId }?.nama ?: "Siswa #${ev.userId}"
                    val chalTitle = challengesList.find { it.id == ev.challengeId }?.judul ?: "Tantangan #${ev.challengeId}"
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightGreyBorder),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = student, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkForestGreen)
                                Text(text = ev.completedDate, fontSize = 9.sp, color = Color.Gray)
                            }
                            Text(text = "Tantangan: $chalTitle", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkCharcoalText)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Refleksi Peserta:", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(text = ev.reflectionText, fontSize = 10.sp, color = DarkCharcoalText)
                            if (ev.imageUrl.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("📸", fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Bukti Foto Terlampir: ${ev.imageUrl}", fontSize = 8.sp, color = Color.Gray)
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
fun AdminStatCard(
    title: String,
    value: String,
    color: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 9.sp, color = textColor.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}

// RESEARCH ETHICS AGREEMENT DIALOG (FULL SCREEN OVERLAY)
@Composable
fun EthicsAgreementDialog(onAgree: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, SoftSageGreen),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📋 ETIKA PENELITIAN MINDGUARD",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                Text(
                    text = "Lembar Persetujuan Partisipan (Informed Consent)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkCharcoalText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(bottom = 20.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Halo! Terima kasih atas kesediaan Anda untuk berpartisipasi.\n\n" +
                                       "Data yang Anda berikan akan digunakan untuk kepentingan penelitian digital wellbeing. Mohon mengisi data secara jujur dan sesuai kondisi sebenarnya. Beberapa data akan diverifikasi melalui screenshot dan pemeriksaan konsistensi.\n\n" +
                                       "1. Keadilan & Kejujuran: Semua data screen time dan penyelesaian challenge yang Anda laporkan harus akurat dan didukung oleh screenshot otentik (Digital Wellbeing / Screen Time).\n\n" +
                                       "2. Kerahasiaan: Identitas Anda akan disamarkan dalam laporan ilmiah. Hanya tim riset (Rhea & Tandi) yang memiliki akses ke data mentah Anda.\n\n" +
                                       "3. Insentif: Koin reward penelitian diberikan atas kepatuhan, keaktifan, dan kejujuran Anda dalam mengisi data, BUKAN didasarkan pada seberapa rendah screen time Anda. Ini untuk mencegah manipulasi data.\n\n" +
                                       "Dengan menyetujui, Anda menyatakan bersedia berpartisipasi penuh dan berkomitmen mengisi data dengan jujur.",
                                fontSize = 11.sp,
                                color = DarkCharcoalText,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
                
                Button(
                    onClick = onAgree,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = "Saya Memahami dan Bersedia Berpartisipasi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// SCREEN TIME VERIFICATION DIALOG
@Composable
fun ScreenTimeVerificationDialog(
    activeDate: String,
    existingEvidence: ScreenTimeEvidence?,
    onDismiss: () -> Unit,
    onSave: (Float, String, String, String) -> Unit
) {
    var screenTimeStr by remember { mutableStateOf(existingEvidence?.screenTime?.toString() ?: "4.5") }
    var note by remember { mutableStateOf(existingEvidence?.note ?: "") }
    var app1 by remember { mutableStateOf("") }
    var app2 by remember { mutableStateOf("") }
    var app3 by remember { mutableStateOf("") }
    
    remember(existingEvidence) {
        existingEvidence?.topApps?.split(",")?.let {
            if (it.size >= 1) app1 = it[0].trim()
            if (it.size >= 2) app2 = it[1].trim()
            if (it.size >= 3) app3 = it[2].trim()
        }
    }
    
    var isScreenshotUploaded by remember { mutableStateOf(existingEvidence != null) }
    var selectedScreenshotType by remember { mutableStateOf("Digital Wellbeing (Android)") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, LightGreyBorder),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .shadow(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                        text = "📸 Verifikasi Screen Time Harian",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkForestGreen,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "Laporan harian wajib untuk validitas data riset",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftLimeGreen),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = "Tanggal Laporan: $activeDate (Otomatis)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E40AF),
                            modifier = Modifier.padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    OutlinedTextField(
                        value = screenTimeStr,
                        onValueChange = { screenTimeStr = it },
                        label = { Text("Total Durasi Penggunaan (Jam)") },
                        placeholder = { Text("Contoh: 4.5") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DarkForestGreen,
                            unfocusedBorderColor = SoftSageGreen,
                            focusedTextColor = DarkCharcoalText,
                            unfocusedTextColor = DarkCharcoalText
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        singleLine = true
                    )

                    Text(
                        text = "3 Aplikasi Teratas yang Paling Sering Dibuka:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoalText,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = app1,
                            onValueChange = { app1 = it },
                            placeholder = { Text("App 1") },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DarkForestGreen, unfocusedBorderColor = SoftSageGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = app2,
                            onValueChange = { app2 = it },
                            placeholder = { Text("App 2") },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DarkForestGreen, unfocusedBorderColor = SoftSageGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = app3,
                            onValueChange = { app3 = it },
                            placeholder = { Text("App 3") },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DarkForestGreen, unfocusedBorderColor = SoftSageGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan Singkat (Opsional)") },
                        placeholder = { Text("Bagaimana perasaanmu menggunakan gadget hari ini?") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DarkForestGreen,
                            unfocusedBorderColor = SoftSageGreen,
                            focusedTextColor = DarkCharcoalText,
                            unfocusedTextColor = DarkCharcoalText
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    )

                    Text(
                        text = "Screenshot Pendukung (Digital Wellbeing / Screen Time):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoalText,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    )
                    
                    if (isScreenshotUploaded) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "📱 [Simulated Screenshot - $selectedScreenshotType]",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF475569)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tanggal: $activeDate",
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "Penggunaan: ${screenTimeStr} Jam",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DarkForestGreen
                                )
                                Text(
                                    text = "Apps: ${listOf(app1, app2, app3).filter { it.isNotBlank() }.joinToString(", ")}",
                                    fontSize = 9.sp,
                                    color = Color.Gray,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "✓ screenshot valid terunggah ke cloud",
                                    fontSize = 8.sp,
                                    color = Color(0xFF16A34A),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            OutlinedButton(
                                onClick = { isScreenshotUploaded = false },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Hapus Screenshot", fontSize = 9.sp, color = Color.Red)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
                                .border(BorderStroke(1.dp, Color(0xFFCBD5E1)), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Pilih screenshot yang valid:",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        selectedScreenshotType = "Digital Wellbeing (Android)"
                                        isScreenshotUploaded = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("🤖 Android", fontSize = 9.sp, color = Color.White)
                                }
                                Button(
                                    onClick = {
                                        selectedScreenshotType = "Screen Time (iPhone)"
                                        isScreenshotUploaded = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("🍎 iPhone", fontSize = 9.sp, color = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "*Screenshot harus menunjukkan Tanggal & Durasi",
                                fontSize = 8.sp,
                                color = Color.Gray,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Batal", fontSize = 11.sp, color = DarkCharcoalText)
                        }
                        Button(
                            onClick = {
                                val hr = screenTimeStr.toFloatOrNull() ?: -1f
                                val topAppsStr = listOf(app1, app2, app3).filter { it.isNotBlank() }.joinToString(", ")
                                if (hr <= 0f) {
                                    // Handle invalid duration
                                } else {
                                    onSave(hr, "simulated://screentime/$selectedScreenshotType/$activeDate", note, topAppsStr)
                                }
                            },
                            enabled = isScreenshotUploaded && screenTimeStr.toFloatOrNull() != null && app1.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Simpan & Kirim", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// CHALLENGE EVIDENCE DIALOG WITH MANDATORY 30 WORD REFLECTION
@Composable
fun ChallengeEvidenceDialog(
    challenge: Challenge,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var isPhotoUploaded by remember { mutableStateOf(false) }
    var q1 by remember { mutableStateOf("") }
    var q2 by remember { mutableStateOf("") }
    var q3 by remember { mutableStateOf("") }
    
    val fullReflectionText = "Apa yang saya lakukan: $q1. Kesulitan yang saya alami: $q2. Manfaat yang saya rasakan: $q3."
    val wordCount = if (q1.isBlank() && q2.isBlank() && q3.isBlank()) 0 else fullReflectionText.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, LightGreyBorder),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .shadow(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                        text = "📝 Kumpulkan Bukti Tantangan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkForestGreen,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = challenge.judul,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkCharcoalText,
                        modifier = Modifier.padding(bottom = 12.dp),
                        textAlign = TextAlign.Center
                    )

                    val evidenceDesc = when (challenge.evidenceType) {
                        "FOTO" -> "Tantangan ini memerlukan Bukti Foto"
                        "REFLEKSI" -> "Tantangan ini memerlukan Refleksi Tertulis (Min 30 kata)"
                        else -> "Tantangan ini memerlukan Foto + Refleksi Tertulis (Min 30 kata)"
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftLimeGreen),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = "📌 $evidenceDesc",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E40AF),
                            modifier = Modifier.padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    if (challenge.evidenceType == "FOTO" || challenge.evidenceType == "FOTO_REFLEKSI") {
                        Text(
                            text = "Unggah Foto Bukti Kegiatan:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoalText,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                        )
                        
                        if (isPhotoUploaded) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .padding(bottom = 12.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("📸 [Bukti Foto Berhasil Terunggah]", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                        Text("simulated://challenge/evidence_photo_${challenge.id}.jpg", fontSize = 9.sp, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("✓ foto tersimpan di database penelitian", fontSize = 8.sp, color = Color(0xFF16A34A), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = { isPhotoUploaded = false },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(bottom = 16.dp)
                            ) {
                                Text("Ganti Foto", fontSize = 9.sp, color = Color.Red)
                            }
                        } else {
                            Button(
                                onClick = { isPhotoUploaded = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Text("📷 Ambil / Upload Foto Bukti", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }

                    if (challenge.evidenceType == "REFLEKSI" || challenge.evidenceType == "FOTO_REFLEKSI") {
                        Text(
                            text = "Pertanyaan Refleksi Wajib:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkCharcoalText,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                        
                        OutlinedTextField(
                            value = q1,
                            onValueChange = { q1 = it },
                            label = { Text("1. Apa yang kamu lakukan?") },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DarkForestGreen, unfocusedBorderColor = SoftSageGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                        
                        OutlinedTextField(
                            value = q2,
                            onValueChange = { q2 = it },
                            label = { Text("2. Apa kesulitan yang kamu alami?") },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DarkForestGreen, unfocusedBorderColor = SoftSageGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                        
                        OutlinedTextField(
                            value = q3,
                            onValueChange = { q3 = it },
                            label = { Text("3. Apa manfaat yang kamu rasakan?") },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DarkForestGreen, unfocusedBorderColor = SoftSageGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        val wordCountColor = if (wordCount >= 30) Color(0xFF16A34A) else Color.Red
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Jumlah Kata: $wordCount",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = wordCountColor
                            )
                            Text(
                                text = if (wordCount >= 30) "✓ Memenuhi syarat (>= 30 kata)" else "*Kurang ${30 - wordCount} kata",
                                fontSize = 10.sp,
                                color = wordCountColor,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Batal", fontSize = 11.sp, color = DarkCharcoalText)
                        }
                        Button(
                            onClick = {
                                val photoUrl = if (isPhotoUploaded) "simulated://evidence/photo/${challenge.id}" else ""
                                onSave(photoUrl, fullReflectionText)
                            },
                            enabled = (challenge.evidenceType == "FOTO" && isPhotoUploaded) ||
                                      (challenge.evidenceType == "REFLEKSI" && wordCount >= 30) ||
                                      (challenge.evidenceType == "FOTO_REFLEKSI" && isPhotoUploaded && wordCount >= 30),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Simpan Bukti", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// POST-TEST HONESTY COMPLIANCE DIALOG
@Composable
fun PostTestHonestyDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var selectedOption by remember { mutableStateOf("") }
    val options = listOf("Sangat Jujur", "Jujur", "Kadang Memperkirakan", "Sering Memperkirakan")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, SoftSageGreen),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .shadow(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🤔 Kuesioner Kejujuran Post-Test",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkForestGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Text(
                    text = "Pertanyaan Penelitian Wajib:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkCharcoalText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                Text(
                    text = "Seberapa jujur Anda mengisi data selama penelitian ini?",
                    fontSize = 12.sp,
                    color = DarkCharcoalText.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    options.forEach { option ->
                        val isSelected = selectedOption == option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSelected) SoftLimeGreen else Color.White,
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (isSelected) DarkForestGreen else LightGreyBorder
                                    ),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedOption = option }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        if (isSelected) DarkForestGreen else Color.White,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(BorderStroke(1.dp, Color.Gray), RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = option,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = DarkCharcoalText
                            )
                        }
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Batal", fontSize = 11.sp, color = DarkCharcoalText)
                    }
                    Button(
                        onClick = { onSubmit(selectedOption) },
                        enabled = selectedOption.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkForestGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Kirim", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
    }
}
