package com.pec.vasilyeva.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.rememberAsyncImagePainter
import com.pec.vasilyeva.ui.theme.*
import com.pec.vasilyeva.ui.utils.QRGenerator
import com.pec.vasilyeva.ui.viewmodels.StudentViewModel

@Composable
fun ProfileScreen(
    viewModel: StudentViewModel,
    onNavigateToAvatar: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onLogout: () -> Unit
) {
    val student by viewModel.currentStudent.collectAsState()
    val localAvatarUri by viewModel.localAvatarUri.collectAsState()
    
    // Auto-navigate on logout
    LaunchedEffect(student) {
        if (student == null) {
            onLogout()
        }
    }
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.updateAvatar(it.toString()) }
    }

    val qrBitmap = remember(student) {
        student?.let { QRGenerator.generateQRCode(it.id) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Main Panel with Integrated Header anchor
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentAlignment = Alignment.TopCenter
            ) {
                // Header (Anchor/Tab)
                Surface(
                    modifier = Modifier
                        .offset(y = (-10).dp)
                        .zIndex(2f),
                    color = PinkMain,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                ) {
                    Text(
                        text = "П Р О Ф И Л Ь",
                        color = Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp)
                    )
                }

                // Main Card
                Card(
                    modifier = Modifier.fillMaxWidth().zIndex(1f),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.95f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        student?.let { s ->
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            // Avatar
                            val displayAvatar = localAvatarUri ?: "https://cataas.com/cat"
                            Image(
                                painter = rememberAsyncImagePainter(displayAvatar),
                                contentDescription = "Profile Photo",
                                modifier = Modifier
                                    .size(130.dp)
                                    .clip(RoundedCornerShape(65.dp))
                                    .border(3.dp, PinkMain, RoundedCornerShape(65.dp)),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Name
                            val nameParts = s.fullName.split(" ")
                            val displayName = if (nameParts.size >= 2) "${nameParts[0]} ${nameParts[1]}" else s.fullName
                            
                            Text(
                                text = displayName,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Info Rows
                            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                                CompactInfoRow("группа", s.specialty)
                                Spacer(modifier = Modifier.height(6.dp))
                                CompactInfoRow("орг.", s.organization)
                                Spacer(modifier = Modifier.height(6.dp))
                                CompactInfoRow("курс", "${s.course} курс")
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Larger QR Code
                            qrBitmap?.let {
                                Box(
                                    modifier = Modifier
                                        .size(180.dp)
                                        .background(White, RoundedCornerShape(12.dp))
                                        .padding(8.dp)
                                ) {
                                    Image(
                                        bitmap = it.asImageBitmap(),
                                        contentDescription = "QR Code",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Bottom Wrap (Footer)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(PinkMain)
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(
                                    onClick = { 
                                        launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    shape = RoundedCornerShape(24.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PinkLight),
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(48.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        "изменить аватар",
                                        color = Black,
                                        fontSize = 18.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Logout & Schedule Buttons
            TextButton(
                onClick = { viewModel.logout() },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "ВЫЙТИ ИЗ АККАУНТА",
                    color = Black,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                    fontWeight = FontWeight.Bold
                )
            }
            
            TextButton(
                onClick = onNavigateToSchedule,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    "РАСПИСАНИЕ ЗВОНКОВ", 
                    color = Black, 
                    fontSize = 13.sp, 
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CompactInfoRow(label: String, value: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp),
        shape = RoundedCornerShape(16.dp),
        color = White.copy(alpha = 0.7f),
        border = androidx.compose.foundation.BorderStroke(1.dp, PinkLight.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label, 
                fontWeight = FontWeight.Bold, 
                fontFamily = FontFamily.Monospace,
                color = PinkDark,
                fontSize = 12.sp
            )
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                fontWeight = FontWeight.Bold,
                color = Black,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f).padding(start = 10.dp)
            )
        }
    }
}
