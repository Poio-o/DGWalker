package com.alanturing.dgwalker.features.profile.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.alanturing.dgwalker.R
import com.alanturing.dgwalker.core.ui.theme.CardBackground
import com.alanturing.dgwalker.core.ui.theme.DGWalkerTheme
import com.alanturing.dgwalker.core.ui.theme.ElectricCyan
import com.alanturing.dgwalker.core.ui.theme.InputPlaceholder
import com.alanturing.dgwalker.core.ui.theme.NeonBlueBorder

@Composable
fun ProfileScreen(
    onNavigateToHome: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileScreenContent(
        uiState = uiState,
        onNavigateToHome = onNavigateToHome,
        onNavigateToSettings = onNavigateToSettings,
        onUpdateBio = { newBio -> viewModel.updateBio(newBio) }
    )
}

@Composable
fun ProfileScreenContent(
    uiState: ProfileUiState,
    onNavigateToHome: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onUpdateBio: (String) -> Unit = {}
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var tempBio by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_pattern),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ElectricCyan)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigateToHome() },
                        color = CardBackground,
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonBlueBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.arrow_back_icon),
                                contentDescription = stringResource(id = R.string.back),
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigateToSettings() },
                        color = CardBackground,
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonBlueBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = stringResource(id = R.string.settings_title),
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                ProfileCard(
                    uiState = uiState,
                    onEditClick = {
                        tempBio = uiState.bio
                        showEditDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = {
                    Text(
                        text = stringResource(id = R.string.user_profile_title),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Descripción / Bio:",
                            color = InputPlaceholder,
                            fontSize = 14.sp
                        )
                        OutlinedTextField(
                            value = tempBio,
                            onValueChange = { tempBio = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = stringResource(id = R.string.profile_no_bio),
                                    color = InputPlaceholder
                                )
                            }
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onUpdateBio(tempBio)
                            showEditDialog = false
                        }
                    ) {
                        Text(
                            text = stringResource(id = R.string.save),
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text(
                            text = stringResource(id = R.string.cancel),
                            color = InputPlaceholder
                        )
                    }
                },
                containerColor = CardBackground
            )
        }
    }
}

@Composable
fun ProfileCard(
    uiState: ProfileUiState,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBgColor = Color(0xFFC7D7E5)
    val darkNavyText = Color(0xFF0F2B48)
    val labelTextColor = Color(0xFF4A6580)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp)),
        color = cardBgColor,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFE3EDF5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreHoriz,
                        contentDescription = null,
                        tint = darkNavyText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = stringResource(id = R.string.profile_uid_format, uiState.uid),
                    color = darkNavyText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(115.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(3.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.avatarUrl.isNotEmpty()) {
                        AsyncImage(
                            model = uiState.avatarUrl,
                            contentDescription = uiState.username,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = if (uiState.username.isNotEmpty()) uiState.username.first().uppercase() else "👤",
                            fontSize = 46.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkNavyText
                        )
                    }
                }

                Box(
                    modifier = Modifier.size(width = 150.dp, height = 135.dp)
                ) {
                    val partnerSprites = uiState.teamSprites

                    MiniPartnerCircle(
                        spriteUrl = partnerSprites.getOrNull(0) ?: "",
                        modifier = Modifier.align(Alignment.TopCenter)
                    )

                    MiniPartnerCircle(
                        spriteUrl = partnerSprites.getOrNull(1) ?: "",
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    MiniPartnerCircle(
                        spriteUrl = partnerSprites.getOrNull(2) ?: "",
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )

                    MiniPartnerCircle(
                        spriteUrl = partnerSprites.getOrNull(3) ?: "",
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(id = R.string.profile_user_label),
                        color = labelTextColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.username,
                        color = darkNavyText,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(id = R.string.edit_nickname),
                    tint = labelTextColor,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onEditClick() }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val hasBio = uiState.bio.isNotBlank()
            val bioDisplay = if (hasBio) uiState.bio else stringResource(id = R.string.profile_no_bio)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFB5C9DC))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp)
                ) {
                    Text(
                        text = bioDisplay,
                        color = if (hasBio) Color(0xFF1E354D) else InputPlaceholder,
                        fontSize = 15.sp,
                        fontWeight = if (hasBio) FontWeight.Medium else FontWeight.Normal,
                        fontStyle = if (hasBio) FontStyle.Normal else FontStyle.Italic
                    )
                }
            }
        }
    }
}

@Composable
fun MiniPartnerCircle(
    spriteUrl: String,
    modifier: Modifier = Modifier
) {
    val isFilled = spriteUrl.isNotBlank()
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (isFilled) Color.White else Color.White.copy(alpha = 0.35f))
            .border(
                width = if (isFilled) 2.dp else 1.5.dp,
                color = if (isFilled) Color(0xFF8FB4D4) else Color(0x664A6580),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isFilled) {
            AsyncImage(
                model = spriteUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun ProfileScreenPreview() {
    DGWalkerTheme {
        ProfileScreenContent(
            uiState = ProfileUiState(
                isLoading = false,
                uid = "676767696969",
                username = "Lein",
                bio = "",
                avatarUrl = "",
                teamSprites = listOf(
                    "https://digimon-api.com/images/digimon/w/Agumon.png"
                )
            )
        )
    }
}
