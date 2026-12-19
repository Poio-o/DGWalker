package com.alanturing.dgwalker.features.digimon.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.alanturing.dgwalker.R
import com.alanturing.dgwalker.core.domain.model.Digimon
import com.alanturing.dgwalker.core.ui.components.StatusIndicator
import com.alanturing.dgwalker.core.ui.icons.arrow_back
import com.alanturing.dgwalker.core.ui.icons.arrow_back_ios
import com.alanturing.dgwalker.core.ui.icons.arrow_forward_ios
import com.alanturing.dgwalker.core.ui.icons.check
import com.alanturing.dgwalker.core.ui.icons.delete
import com.alanturing.dgwalker.core.ui.icons.directions_walk
import com.alanturing.dgwalker.core.ui.icons.edit
import com.alanturing.dgwalker.core.ui.icons.feed_icon
import com.alanturing.dgwalker.features.digimon.ui.components.FeedBottomSheet
import com.alanturing.dgwalker.features.home.ui.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigimonDetailScreen(
    digimonId: String,
    onNavigateBack: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val team = uiState.team

    var selectedIndex by remember(team, digimonId) {
        val index = team.indexOfFirst { it.id == digimonId }
        mutableStateOf(if (index >= 0) index else 0)
    }

    val currentDigimon = team.getOrNull(selectedIndex)

    var showRenameDialog by remember { mutableStateOf(false) }
    var showFeedSheet by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var newNicknameInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_pattern),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (uiState.isLoading || currentDigimon == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar con Flecha de Atrás
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigateBack() },
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = arrow_back,
                                contentDescription = stringResource(id = R.string.back),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Seccion Carrusel con Imagen Central y Flechas de Navegación
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Flecha Izquierda
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = selectedIndex > 0) {
                                if (selectedIndex > 0) selectedIndex--
                            },
                        color = if (selectedIndex > 0) MaterialTheme.colorScheme.surface else Color.Transparent,
                        border = if (selectedIndex > 0) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = arrow_back_ios,
                                contentDescription = null,
                                tint = if (selectedIndex > 0) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Artwork Grande del Digimon
                    Box(
                        modifier = Modifier.size(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (currentDigimon.spriteUrl.isNotEmpty()) {
                            AsyncImage(
                                model = currentDigimon.spriteUrl,
                                contentDescription = currentDigimon.nickname,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text(
                                text = "👾",
                                fontSize = 80.sp
                            )
                        }
                    }

                    // Flecha Derecha
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = selectedIndex < team.size - 1) {
                                if (selectedIndex < team.size - 1) selectedIndex++
                            },
                        color = if (selectedIndex < team.size - 1) MaterialTheme.colorScheme.surface else Color.Transparent,
                        border = if (selectedIndex < team.size - 1) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = arrow_forward_ios,
                                contentDescription = null,
                                tint = if (selectedIndex < team.size - 1) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nombre y Botón de Editar Apodo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentDigimon.nickname,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = edit,
                        contentDescription = stringResource(id = R.string.edit_nickname),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                newNicknameInput = currentDigimon.nickname
                                showRenameDialog = true
                            }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Botón para ponerlo como principal
                if (currentDigimon.isWalking) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Compañero principal activo ⭐",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = { viewModel.setWalkingDigimon(currentDigimon.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = directions_walk,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Establecer como principal",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Botón Alimentar Digimon
                Button(
                    onClick = { showFeedSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = feed_icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(id = R.string.feed_digimon),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { showDeleteConfirmDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = delete,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Devolver digimon al PC",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Tarjeta Inferior de Estadísticas del Digimon
                DigimonStatsCard(digimon = currentDigimon)
            }
        }

        // Diálogo Modal para Renombrar Apodo
        if (showRenameDialog && currentDigimon != null) {
            AlertDialog(
                onDismissRequest = { showRenameDialog = false },
                title = { Text(stringResource(id = R.string.edit_nickname), color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(stringResource(id = R.string.enter_new_nickname, currentDigimon.speciesName), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = newNicknameInput,
                            onValueChange = { newNicknameInput = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.updateNickname(currentDigimon.id, newNicknameInput)
                            showRenameDialog = false
                        }
                    ) {
                        Text(stringResource(id = R.string.save), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRenameDialog = false }) {
                        Text(stringResource(id = R.string.cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface
            )
        }

        // confirmacion mandar al pc
        if (showDeleteConfirmDialog && currentDigimon != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = false },
                title = { Text("Devolver digimon al PC", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = "¿Estás seguro de que deseas mandar al PC a ${currentDigimon.nickname}?",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteDigimon(currentDigimon.id)
                            showDeleteConfirmDialog = false
                            onNavigateBack()
                        }
                    ) {
                        Text("Mandar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmDialog = false }) {
                        Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface
            )
        }

        // BottomSheet para Alimentar
        if (showFeedSheet && currentDigimon != null) {
            FeedBottomSheet(
                items = uiState.inventory,
                onItemSelect = { item ->
                    viewModel.feedDigimon(currentDigimon.id, item)
                },
                onDismiss = { showFeedSheet = false }
            )
        }
    }
}

@Composable
fun DigimonStatsCard(digimon: Digimon) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(id = R.string.details_and_status),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(id = R.string.species_format, digimon.speciesName), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                Text(stringResource(id = R.string.level_format, digimon.level), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(id = R.string.generation_format, digimon.generation), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                Text(stringResource(id = R.string.type_format, digimon.type), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(stringResource(id = R.string.hunger_label), color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            StatusIndicator(progress = digimon.hunger / 100f, height = 8.dp)

            Spacer(modifier = Modifier.height(12.dp))

            Text(stringResource(id = R.string.friendship_label), color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            StatusIndicator(
                progress = digimon.friendship / 100f,
                height = 8.dp,
                progressColor = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            val requiredExp = com.alanturing.dgwalker.core.service.RewardTable.expRequiredForLevel(digimon.level)
            val expProgress = (digimon.currentExp.toFloat() / requiredExp.toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(id = R.string.exp_label), color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("${digimon.currentExp} / $requiredExp", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(4.dp))
            StatusIndicator(
                progress = expProgress,
                height = 8.dp,
                progressColor = MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
