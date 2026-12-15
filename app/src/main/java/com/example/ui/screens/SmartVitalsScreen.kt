package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TriageEngine
import com.example.data.model.TriageRisk
import com.example.data.model.VitalRecordEntity
import com.example.ui.AppStrings
import com.example.ui.HospitalUiState
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberBg
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.CriticalRedBg
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SafeEmeraldBg
import kotlin.math.roundToInt

@Composable
fun SmartVitalsScreen(
    state: HospitalUiState,
    strings: AppStrings,
    onSaveReading: (String, Float, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var patientLabel by remember { mutableStateOf("") }
    var temperatureF by remember { mutableFloatStateOf(98.6f) }
    var spo2Percent by remember { mutableIntStateOf(98) }
    var heartRateBpm by remember { mutableIntStateOf(76) }
    var systolicBp by remember { mutableIntStateOf(120) }

    val evaluation = remember(temperatureF, spo2Percent, heartRateBpm, systolicBp) {
        TriageEngine.evaluate(temperatureF, spo2Percent, heartRateBpm, systolicBp)
    }

    val riskColor by animateColorAsState(
        targetValue = when (evaluation.risk) {
            TriageRisk.NORMAL -> SafeEmerald
            TriageRisk.CONSULT -> CautionAmber
            TriageRisk.CRITICAL -> CriticalRed
        },
        label = "risk_color"
    )
    val riskBg by animateColorAsState(
        targetValue = when (evaluation.risk) {
            TriageRisk.NORMAL -> SafeEmeraldBg
            TriageRisk.CONSULT -> CautionAmberBg
            TriageRisk.CRITICAL -> CriticalRedBg
        },
        label = "risk_bg"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title + Quick Presets for Science Fair Demo
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.vitalsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.presetsLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            temperatureF = 98.4f
                            spo2Percent = 99
                            heartRateBpm = 74
                            systolicBp = 118
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_healthy")
                    ) {
                        Text(strings.presetHealthy)
                    }
                    FilledTonalButton(
                        onClick = {
                            temperatureF = 101.8f
                            spo2Percent = 96
                            heartRateBpm = 104
                            systolicBp = 128
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_fever")
                    ) {
                        Text(strings.presetFever)
                    }
                    FilledTonalButton(
                        onClick = {
                            temperatureF = 103.6f
                            spo2Percent = 87
                            heartRateBpm = 138
                            systolicBp = 184
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_critical")
                    ) {
                        Text(strings.presetCritical)
                    }
                }
            }
        }

        // Animated MEWS Gauge + Diagnosis Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = riskBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MewsGauge(
                        score = evaluation.mewsScore,
                        maxScore = 11,
                        accentColor = riskColor,
                        label = strings.mewsScoreLabel
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (strings.isGu) evaluation.titleGu else evaluation.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = riskColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (strings.isGu) evaluation.adviceGu else evaluation.adviceEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF1F2D30)
                        )
                    }
                }
            }
        }

        // Vital Sliders Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    VitalSliderRow(
                        label = strings.tempLabel,
                        valueText = "${((temperatureF * 10f).roundToInt() / 10f)} °F",
                        icon = Icons.Default.Thermostat,
                        isAlert = evaluation.tempAlert,
                        value = temperatureF,
                        valueRange = 94f..105f,
                        onValueChange = { temperatureF = (it * 10f).roundToInt() / 10f }
                    )

                    VitalSliderRow(
                        label = strings.spo2Label,
                        valueText = "$spo2Percent %",
                        icon = Icons.Default.Air,
                        isAlert = evaluation.spo2Alert,
                        value = spo2Percent.toFloat(),
                        valueRange = 80f..100f,
                        onValueChange = { spo2Percent = it.roundToInt() }
                    )

                    VitalSliderRow(
                        label = strings.hrLabel,
                        valueText = "$heartRateBpm BPM",
                        icon = Icons.Default.Favorite,
                        isAlert = evaluation.heartRateAlert,
                        value = heartRateBpm.toFloat(),
                        valueRange = 40f..160f,
                        onValueChange = { heartRateBpm = it.roundToInt() }
                    )

                    VitalSliderRow(
                        label = strings.bpLabel,
                        valueText = "$systolicBp mmHg",
                        icon = Icons.Default.Speed,
                        isAlert = evaluation.bpAlert,
                        value = systolicBp.toFloat(),
                        valueRange = 70f..195f,
                        onValueChange = { systolicBp = it.roundToInt() }
                    )

                    OutlinedTextField(
                        value = patientLabel,
                        onValueChange = { patientLabel = it },
                        label = { Text(strings.patientLabelHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vitals_patient_input")
                    )

                    Button(
                        onClick = {
                            onSaveReading(
                                patientLabel.trim(),
                                temperatureF,
                                spo2Percent,
                                heartRateBpm,
                                systolicBp
                            )
                            patientLabel = ""
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_vitals_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdded,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.saveReadingBtn,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        // Recent Patient Vitals History
        item {
            Text(
                text = strings.recentVitalsHeader,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(
            items = state.recentVitals,
            key = { it.id }
        ) { record ->
            VitalHistoryCard(record = record, strings = strings)
        }
    }
}

@Composable
private fun MewsGauge(
    score: Int,
    maxScore: Int,
    accentColor: Color,
    label: String
) {
    val sweepFraction by animateFloatAsState(
        targetValue = (score.toFloat() / maxScore).coerceIn(0.06f, 1f),
        animationSpec = spring(),
        label = "mews_sweep"
    )

    Box(
        modifier = Modifier.size(96.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            drawArc(
                color = accentColor.copy(alpha = 0.2f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor,
                startAngle = 140f,
                sweepAngle = 260f * sweepFraction,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF334144)
            )
        }
    }
}

@Composable
private fun VitalSliderRow(
    label: String,
    valueText: String,
    icon: ImageVector,
    isAlert: Boolean,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val activeColor = if (isAlert) CriticalRed else MaterialTheme.colorScheme.primary
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = activeColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                color = if (isAlert) CriticalRedBg else MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isAlert) CriticalRed else MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = activeColor,
                activeTrackColor = activeColor
            )
        )
    }
}

@Composable
private fun VitalHistoryCard(record: VitalRecordEntity, strings: AppStrings) {
    val (bg, fg, label) = when (record.riskLevel) {
        TriageRisk.NORMAL -> Triple(SafeEmeraldBg, SafeEmerald, if (strings.isGu) "સામાન્ય" else "Normal")
        TriageRisk.CONSULT -> Triple(CautionAmberBg, CautionAmber, if (strings.isGu) "સલાહ" else "Consult")
        TriageRisk.CRITICAL -> Triple(CriticalRedBg, CriticalRed, if (strings.isGu) "ગંભીર" else "Critical")
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MonitorHeart,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.patientLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${record.temperatureF}°F • SpO₂ ${record.spo2Percent}% • ${record.heartRateBpm} BPM • BP ${record.systolicBp}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(color = bg, shape = RoundedCornerShape(50)) {
                Text(
                    text = "$label (${record.mewsScore})",
                    style = MaterialTheme.typography.labelMedium,
                    color = fg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
