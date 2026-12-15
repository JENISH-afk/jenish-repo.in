package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BedStatus
import com.example.data.model.MedicalSupplyEntity
import com.example.data.model.WardBedEntity
import com.example.ui.AppStrings
import com.example.ui.HospitalUiState
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberBg
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.CriticalRedBg
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SafeEmeraldBg

@Composable
fun BedsAndStockScreen(
    state: HospitalUiState,
    strings: AppStrings,
    onCycleBed: (WardBedEntity) -> Unit,
    onAdjustSupply: (MedicalSupplyEntity, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val bedRows = state.beds.chunked(2)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.bedsSectionTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.bedsLegend,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(bedRows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { bed ->
                    BedCard(
                        bed = bed,
                        strings = strings,
                        onClick = { onCycleBed(bed) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.stockSectionTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(
            items = state.supplies,
            key = { it.id }
        ) { supply ->
            SupplyCard(
                supply = supply,
                strings = strings,
                onDecrease = { onAdjustSupply(supply, -1) },
                onIncrease = { onAdjustSupply(supply, +1) }
            )
        }
    }
}

@Composable
private fun BedCard(
    bed: WardBedEntity,
    strings: AppStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (bed.status) {
        BedStatus.AVAILABLE -> Triple(SafeEmeraldBg, SafeEmerald, Icons.Default.Bed)
        BedStatus.OCCUPIED -> Triple(CriticalRedBg, CriticalRed, Icons.Default.Bed)
        BedStatus.CLEANING -> Triple(CautionAmberBg, CautionAmber, Icons.Default.CleaningServices)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("bed_card_${bed.bedCode}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = bed.bedCode,
                        tint = fg,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(color = bg, shape = RoundedCornerShape(50)) {
                    Text(
                        text = strings.bedStatusName(bed.status),
                        style = MaterialTheme.typography.labelMedium,
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = bed.bedCode,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = strings.wardName(bed.wardType),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (bed.oxygenConnected) {
                    Icon(
                        imageVector = Icons.Default.Air,
                        contentDescription = strings.oxygenReady,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            if (bed.patientName.isNotEmpty()) {
                Text(
                    text = bed.patientName,
                    style = MaterialTheme.typography.labelMedium,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SupplyCard(
    supply: MedicalSupplyEntity,
    strings: AppStrings,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    val isLow = supply.quantity <= supply.minThreshold
    val progress = (supply.quantity.toFloat() / supply.maxCapacity.coerceAtLeast(1)).coerceIn(0f, 1f)
    val barColor = if (isLow) CriticalRed else SafeEmerald

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (strings.isGu) supply.nameGu else supply.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${supply.quantity} / ${supply.maxCapacity} ${if (strings.isGu) supply.unitGu else supply.unitEn}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isLow) {
                    Surface(color = CriticalRedBg, shape = RoundedCornerShape(50)) {
                        Text(
                            text = strings.lowStockBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = CriticalRed,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = onDecrease,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("supply_minus_${supply.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease stock"
                    )
                }
                FilledTonalIconButton(
                    onClick = onIncrease,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("supply_plus_${supply.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase stock"
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = barColor,
                trackColor = Color(0xFFE1ECEC),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}
