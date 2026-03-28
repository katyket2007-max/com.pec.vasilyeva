package com.pec.vasilyeva.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.rememberAsyncImagePainter
import com.pec.vasilyeva.R
import com.pec.vasilyeva.ui.theme.*
import com.pec.vasilyeva.ui.viewmodels.StudentViewModel

import com.pec.vasilyeva.ui.utils.ImageUtils

@Composable
fun AvatarScreen(viewModel: StudentViewModel, onNavigateBack: () -> Unit) {
    val student by viewModel.currentStudent.collectAsState()
    val isUploading by viewModel.isUploading.collectAsState()
    val context = LocalContext.current
    
    var selectedResId by remember { mutableStateOf<Int?>(null) }
    var selectedUri by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            selectedUri = it.toString()
            selectedResId = null
        }
    }

    val readyAvatars = listOf(
        R.drawable.avatar_dog,
        R.drawable.avatar_girl_1,
        R.drawable.avatar_girl_2,
        R.drawable.avatar_girl_1,
        R.drawable.avatar_dog,
        R.drawable.avatar_girl_2
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradient)
    ) {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header (Tab)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .zIndex(2f),
                color = ComposeColor(0xFFFDB4C8), // Softer Pink
                shape = RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp),
                border = androidx.compose.foundation.BorderStroke(3.dp, ComposeColor.White)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "А В А Т А Р К А", 
                        color = Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Attached Card
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .offset(y = (-25).dp)
                    .weight(1f, fill = false)
                    .zIndex(1f),
                shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp),
                colors = CardDefaults.cardColors(containerColor = ComposeColor.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(40.dp))

                    // Current Avatar Preview
                    val decodedAvatar = remember(student?.avatarBase64) {
                        ImageUtils.decodeBase64(student?.avatarBase64)
                    }
                    val displayAvatar = selectedUri ?: selectedResId ?: decodedAvatar ?: "https://cataas.com/cat"
                    
                    Image(
                        painter = rememberAsyncImagePainter(displayAvatar),
                        contentDescription = "Profile Photo",
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                            .border(3.dp, PinkMain, CircleShape)
                            .background(White),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // More Attractive Upload Button (Styled like InfoRow)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(55.dp)
                            .clickable { 
                                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = ComposeColor(0xFFFFF5F7),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PinkLight.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "ВЫБРАТЬ ИЗ ГАЛЕРЕИ", 
                                color = PinkDark, 
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        "ВЫБЕРИ ГОТОВЫЙ АВАТАР", 
                        fontWeight = FontWeight.Bold, 
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        color = GrayText,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Centered 2x3 Grid
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        for (row in 0..1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (col in 0..2) {
                                    val index = row * 3 + col
                                    val resId = readyAvatars[index]
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 8.dp)
                                            .size(70.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = if (selectedResId == resId) 4.dp else 0.dp,
                                                color = if (selectedResId == resId) PinkMain else ComposeColor.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { 
                                                selectedResId = resId
                                                selectedUri = null
                                            }
                                    ) {
                                        Image(
                                            painter = painterResource(resId),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    Button(
                        onClick = { 
                            when {
                                selectedUri != null -> viewModel.uploadAvatarFromUri(context, android.net.Uri.parse(selectedUri))
                                selectedResId != null -> viewModel.uploadAvatarFromResource(context, selectedResId!!)
                            }
                            onNavigateBack()
                        },
                        modifier = Modifier.fillMaxWidth(0.9f).height(55.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ComposeColor.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        enabled = !isUploading && (selectedResId != null || selectedUri != null)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(ButtonGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isUploading) {
                                CircularProgressIndicator(color = White, modifier = Modifier.size(24.dp))
                            } else {
                                Text("сохранить", color = Black, fontSize = 20.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Text(
                            "ОТМЕНА", 
                            color = GrayText, 
                            fontFamily = FontFamily.Monospace, 
                            fontSize = 14.sp,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                        )
                    }
                }
            }
        }
    }
}
