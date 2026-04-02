package com.pec.vasilyeva.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as ComposeColor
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

import androidx.compose.ui.platform.LocalContext
import com.pec.vasilyeva.ui.utils.ImageUtils

@Composable
fun ProfileScreen(
    viewModel: StudentViewModel,
    onNavigateToAvatar: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onLogout: () -> Unit
) {
    val student by viewModel.currentStudent.collectAsState()
    val context = LocalContext.current
    
    // Auto-navigate on logout
    LaunchedEffect(student) {
        if (student == null) {
            onLogout()
        }
    }

    val qrBitmap = remember(student?.id, student?.hash) {
        student?.let { s ->
            QRGenerator.generateQRCode(s.hash ?: s.id, qrColor = android.graphics.Color.WHITE) 
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradient)
    ) {
        val mainScrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(mainScrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header (Tab) - Move to very top
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .zIndex(2f),
                color = ComposeColor(0xFFFDB4C8), // Softer Pink
                shape = RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp),
                border = androidx.compose.foundation.BorderStroke(3.dp, ComposeColor.White)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "П Р О Ф И Л Ь",
                        color = Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Attached Card - Negative offset, top corners flat
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f) // Slightly wider for better space
                    .offset(y = (-25).dp)
                    .zIndex(1f),
                shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp),
                colors = CardDefaults.cardColors(containerColor = ComposeColor.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    student?.let { s ->
                        Spacer(modifier = Modifier.height(30.dp)) // Extra space for the overlap
                        
                        // Avatar
                        val decodedAvatar = remember(s.avatarBase64) {
                            ImageUtils.decodeBase64(s.avatarBase64)
                        }
                        val displayAvatar = decodedAvatar ?: "https://cataas.com/cat"
                        
                        Image(
                            painter = rememberAsyncImagePainter(displayAvatar),
                            contentDescription = "Profile Photo",
                            modifier = Modifier
                                .size(140.dp)
                                .clip(CircleShape)
                                .border(3.dp, PinkMain, CircleShape),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Name (First + Last only)
                        val nameParts = s.fullName.split(" ")
                        val displayName = if (nameParts.size >= 2) "${nameParts[0]} ${nameParts[1]}" else s.fullName
                        
                        Text(
                            text = displayName,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Black,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Info Fields - More compact
                        InfoFieldRow("группа", "ИСП.23А")
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoFieldRow("орг.", s.organization)
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoFieldRow("курс", "${s.course} курс")

                        Spacer(modifier = Modifier.height(12.dp))

                        // QR Code (White on tint)
                        qrBitmap?.let {
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .background(ComposeColor(0xFFFFC0CB).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .padding(8.dp)
                            ) {
                                Image(
                                    bitmap = it.asImageBitmap(),
                                    contentDescription = "QR Code",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Spacer(modifier = Modifier.height(16.dp))

                        // Change Avatar Button
                        Button(
                            onClick = onNavigateToAvatar,
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ComposeColor.Transparent),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ButtonGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "ИЗМЕНИТЬ АВАТАР", 
                                    color = Black, 
                                    fontSize = 18.sp, 
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Schedule Button
                        Button(
                            onClick = onNavigateToSchedule,
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ComposeColor.Transparent),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ButtonGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "РАСПИСАНИЕ", 
                                    color = Black, 
                                    fontSize = 18.sp, 
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Logout - Moved outside the card
            TextButton(
                onClick = onLogout,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    "ВЫЙТИ ИЗ АККАУНТА",
                    color = Black.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
        }
    }
}

@Composable
fun InfoFieldRow(label: String, value: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        color = ComposeColor.White.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, PinkMain.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                label.uppercase(), 
                color = PinkDark, 
                fontSize = 12.sp, 
                fontWeight = FontWeight.Bold, 
                fontFamily = FontFamily.Monospace
            )
            Text(
                value, 
                color = Black, 
                fontSize = 14.sp, 
                fontWeight = FontWeight.Bold, 
                fontFamily = FontFamily.Monospace,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                modifier = Modifier.weight(1f).padding(start = 12.dp)
            )
        }
    }
}
