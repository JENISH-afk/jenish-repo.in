package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.HospitalDatabase
import com.example.data.local.LanguagePreferences
import com.example.data.model.BedStatus
import com.example.data.model.Department
import com.example.data.model.MedicalSupplyEntity
import com.example.data.model.OpdTokenEntity
import com.example.data.model.TokenPriority
import com.example.data.model.TokenStatus
import com.example.data.model.TriageRisk
import com.example.data.model.VitalRecordEntity
import com.example.data.model.WardBedEntity
import com.example.data.repository.HospitalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HospitalUiState(
    val isGujarati: Boolean = true,
    val servingToken: OpdTokenEntity? = null,
    val waitingQueue: List<OpdTokenEntity> = emptyList(),
    val beds: List<WardBedEntity> = emptyList(),
    val recentVitals: List<VitalRecordEntity> = emptyList(),
    val supplies: List<MedicalSupplyEntity> = emptyList(),
    val availableBedsCount: Int = 0,
    val criticalCasesCount: Int = 0,
    val lowStockCount: Int = 0,
    val sosReservedBedCode: String? = null,
    val showSosDialog: Boolean = false
)

class HospitalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HospitalRepository

    init {
        val db = HospitalDatabase.getInstance(application)
        val prefs = LanguagePreferences(application)
        repository = HospitalRepository(db.hospitalDao(), prefs)
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val sosState = MutableStateFlow<Pair<Boolean, String?>>(false to null)

    val uiState: StateFlow<HospitalUiState> = combine(
        repository.isGujarati,
        repository.tokens,
        repository.beds,
        repository.recentVitals,
        repository.supplies,
        sosState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val isGu = values[0] as Boolean
        @Suppress("UNCHECKED_CAST")
        val tokens = values[1] as List<OpdTokenEntity>
        @Suppress("UNCHECKED_CAST")
        val beds = values[2] as List<WardBedEntity>
        @Suppress("UNCHECKED_CAST")
        val vitals = values[3] as List<VitalRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val supplies = values[4] as List<MedicalSupplyEntity>
        @Suppress("UNCHECKED_CAST")
        val sos = values[5] as Pair<Boolean, String?>

        val serving = tokens.firstOrNull { it.status == TokenStatus.SERVING }
        val waiting = tokens
            .filter { it.status == TokenStatus.WAITING }
            .sortedWith(
                compareByDescending<OpdTokenEntity> { it.priority.weight }
                    .thenBy { it.createdAtMillis }
            )

        val emergencyWaiting = waiting.count { it.priority == TokenPriority.EMERGENCY }
        val criticalVitals = vitals.count { it.riskLevel == TriageRisk.CRITICAL }

        HospitalUiState(
            isGujarati = isGu,
            servingToken = serving,
            waitingQueue = waiting,
            beds = beds,
            recentVitals = vitals,
            supplies = supplies,
            availableBedsCount = beds.count { it.status == BedStatus.AVAILABLE },
            criticalCasesCount = emergencyWaiting + criticalVitals,
            lowStockCount = supplies.count { it.quantity <= it.minThreshold },
            showSosDialog = sos.first,
            sosReservedBedCode = sos.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HospitalUiState()
    )

    fun toggleLanguage() {
        viewModelScope.launch {
            repository.toggleLanguage(uiState.value.isGujarati)
        }
    }

    fun resetDemo() {
        viewModelScope.launch {
            repository.resetDemoData()
        }
    }

    fun addOpdToken(
        patientName: String,
        age: Int,
        department: Department,
        priority: TokenPriority,
        onIssued: (String) -> Unit
    ) {
        viewModelScope.launch {
            val code = repository.addToken(patientName, age, department, priority)
            onIssued(code)
        }
    }

    fun callNextPatient() {
        viewModelScope.launch {
            repository.callNextPatient()
        }
    }

    fun deleteToken(id: Int) {
        viewModelScope.launch {
            repository.deleteToken(id)
        }
    }

    fun saveVitalCheck(
        patientLabel: String,
        temperatureF: Float,
        spo2Percent: Int,
        heartRateBpm: Int,
        systolicBp: Int
    ) {
        viewModelScope.launch {
            repository.saveVitalRecord(
                patientLabel = patientLabel,
                temperatureF = temperatureF,
                spo2Percent = spo2Percent,
                heartRateBpm = heartRateBpm,
                systolicBp = systolicBp
            )
        }
    }

    fun cycleBed(bed: WardBedEntity) {
        viewModelScope.launch {
            val label = if (uiState.value.isGujarati) "નવો દર્દી" else "Admitted Patient"
            repository.cycleBedStatus(bed, label)
        }
    }

    fun triggerSos() {
        viewModelScope.launch {
            val label = if (uiState.value.isGujarati) "SOS ઈમરજન્સી" else "SOS Emergency"
            val bed = repository.reserveEmergencyIcuBed(label)
            sosState.value = true to bed?.bedCode
        }
    }

    fun dismissSosDialog() {
        sosState.value = false to null
    }

    fun adjustSupply(supply: MedicalSupplyEntity, delta: Int) {
        viewModelScope.launch {
            repository.adjustSupply(supply, delta)
        }
    }
}
