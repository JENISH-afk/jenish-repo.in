package com.example.ui

import com.example.data.model.BedStatus
import com.example.data.model.Department
import com.example.data.model.TokenPriority
import com.example.data.model.WardType

data class AppStrings(
    val isGu: Boolean
) {
    val appTitle get() = if (isGu) "સ્માર્ટ હોસ્પિટલ" else "Smart Hospital"
    val scienceFairTag get() = if (isGu) "વિજ્ઞાન મેળો મોડેલ" else "Vigyan Mela Model"
    val resetDemo get() = if (isGu) "ડેમો રીસેટ" else "Reset Demo"
    val resetToast get() = if (isGu) "ડેમો ડેટા ફરી સેટ થયો" else "Demo hospital data reset"

    // Bottom Navigation
    val navHome get() = if (isGu) "હોમ" else "Home"
    val navOpd get() = if (isGu) "OPD ટોકન" else "OPD Queue"
    val navVitals get() = if (isGu) "હેલ્થ ચેક" else "Smart Vitals"
    val navBeds get() = if (isGu) "બેડ અને દવા" else "Beds & Stock"

    // Home Dashboard
    val heroHeadline get() = if (isGu) "ડિજિટલ સ્માર્ટ હોસ્પિટલ" else "Digital Smart Hospital"
    val heroSubtitle get() = if (isGu) "ઝડપી સારવાર • સ્માર્ટ ટોકન • લાઈવ હેલ્થ મોનિટર" else "Fast Triage • Smart Queue • Live Ward Care"
    val emergencySosTitle get() = if (isGu) "ઈમરજન્સી SOS એલર્ટ" else "Emergency Code Red SOS"
    val emergencySosSubtitle get() = if (isGu) "એક ટચમાં ICU બેડ અને ડૉક્ટર બુક કરો" else "1-tap ICU bed reserve & doctor dispatch"
    val emergencyBtn get() = if (isGu) "SOS દબાવો" else "TRIGGER SOS"
    val liveStatusHeader get() = if (isGu) "હોસ્પિટલ લાઈવ સ્થિતિ" else "Live Hospital Overview"
    val metricBedsFree get() = if (isGu) "ખાલી બેડ" else "Beds Free"
    val metricWaiting get() = if (isGu) "OPD લાઈન" else "OPD Waiting"
    val metricCritical get() = if (isGu) "ગંભીર કેસ" else "Critical Alerts"
    val metricLowStock get() = if (isGu) "ઓછો સ્ટોક" else "Low Stock"
    val quickActionsHeader get() = if (isGu) "ઝડપી સુવિધાઓ" else "Quick Actions"
    val actionNewToken get() = if (isGu) "નવો ટોકન બનાવો" else "New OPD Token"
    val actionCheckVitals get() = if (isGu) "તબિયત તપાસો (MEWS)" else "Check Vitals (MEWS)"
    val actionManageBeds get() = if (isGu) "બેડ અને ઓક્સિજન" else "Beds & Oxygen"
    val howItWorksTitle get() = if (isGu) "આ પ્રોજેક્ટ કેવી રીતે કામ કરે છે?" else "How This Smart Model Works"
    val howItWorksBody get() = if (isGu)
        "૧) ઈમરજન્સી અને સિનિયર દર્દીઓને ઓટોમેટિક પ્રથમ નંબર મળે છે.\n૨) MEWS વૈજ્ઞાનિક સૂત્રથી તાવ, ઓક્સિજન અને BP પરથી જોખમ માપે છે.\n૩) બેડ અને ઓક્સિજનની લાઈવ જાણકારી સમય બચાવે છે."
    else
        "1) Priority Queue automatically moves Emergency & Senior patients first.\n2) Clinical MEWS algorithm scores Temp, SpO₂, Pulse & BP in real time.\n3) Live Ward Bed & Oxygen tracking prevents delays in emergencies."

    // SOS Dialog
    val sosDispatchedTitle get() = if (isGu) "કોડ રેડ એલર્ટ એક્ટિવ!" else "Code Red Dispatched!"
    val sosBedReserved: (String) -> String = { bed ->
        if (isGu) "બેડ $bed તાત્કાલિક અનામત કરાયો છે અને એમ્બ્યુલન્સ ટીમ તૈયાર છે."
        else "Bed $bed has been auto-reserved and the Emergency Response Team is alerted."
    }
    val sosNoBed: () -> String = {
        if (isGu) "બધા બેડ ભરેલા છે! નજીકની ટ્રોમા ટીમને એલર્ટ મોકલાયો છે."
        else "All beds occupied! Trauma team alerted to prepare emergency bay."
    }
    val okClose get() = if (isGu) "સમજાઈ ગયું" else "Understood"

    // OPD Queue
    val nowServingLabel get() = if (isGu) "હાલ નંબર ચાલુ છે" else "NOW SERVING"
    val noServingYet get() = if (isGu) "કોઈ દર્દી અંદર નથી" else "Counter Ready"
    val callNextBtn get() = if (isGu) "આગળનો નંબર બોલાવો" else "Call Next Patient"
    val newTokenTitle get() = if (isGu) "નવો OPD ટોકન બનાવો" else "Generate Smart Token"
    val patientNameHint get() = if (isGu) "દર્દીનું નામ" else "Patient Name"
    val patientAgeHint get() = if (isGu) "ઉંમર" else "Age"
    val selectDept get() = if (isGu) "વિભાગ પસંદ કરો" else "Department"
    val selectPriority get() = if (isGu) "પ્રાથમિકતા" else "Priority"
    val seniorAutoNote get() = if (isGu) "નોંધ: ૬૦+ ઉંમર માટે સિનિયર પ્રાથમિકતા ઓટોમેટિક લાગુ પડશે" else "Note: Age 60+ automatically gets Senior priority"
    val generateTokenBtn get() = if (isGu) "ટોકન આપો" else "Issue Token"
    val waitingQueueTitle get() = if (isGu) "રાહ જોતા દર્દીઓ (સ્માર્ટ ક્રમ)" else "Smart Priority Queue"
    val queueEmpty get() = if (isGu) "લાઈનમાં કોઈ દર્દી નથી" else "No patients waiting in queue"
    val estWaitMins: (Int) -> String = { mins ->
        if (isGu) "અંદાજિત સમય: $mins મિનિટ" else "Est. wait: $mins min"
    }
    val tokenIssuedMsg: (String) -> String = { code ->
        if (isGu) "ટોકન $code સફળતાપૂર્વક બન્યો!" else "Token $code issued!"
    }

    // Smart Vitals
    val vitalsTitle get() = if (isGu) "સ્માર્ટ હેલ્થ સ્કેનર (MEWS)" else "Smart Vitals Triage (MEWS)"
    val presetsLabel get() = if (isGu) "ઝડપી ડેમો સેમ્પલ:" else "Quick Demo Presets:"
    val presetHealthy get() = if (isGu) "સામાન્ય" else "Healthy"
    val presetFever get() = if (isGu) "તાવ / મધ્યમ" else "Fever"
    val presetCritical get() = if (isGu) "ગંભીર" else "Critical"
    val tempLabel get() = if (isGu) "તાપમાન (°F)" else "Temperature (°F)"
    val spo2Label get() = if (isGu) "ઓક્સિજન SpO₂ (%)" else "Oxygen SpO₂ (%)"
    val hrLabel get() = if (isGu) "ધબકારા (BPM)" else "Heart Rate (BPM)"
    val bpLabel get() = if (isGu) "બ્લડ પ્રેશર (BP)" else "Systolic BP (mmHg)"
    val mewsScoreLabel get() = if (isGu) "MEWS સ્કોર" else "MEWS Score"
    val saveReadingBtn get() = if (isGu) "રિપોર્ટ સેવ કરો" else "Save Patient Reading"
    val readingSavedToast get() = if (isGu) "હેલ્થ રિપોર્ટ સેવ થયો" else "Vital reading saved to log"
    val recentVitalsHeader get() = if (isGu) "તાજેતરના હેલ્થ રિપોર્ટ" else "Recent Patient Scans"
    val patientLabelHint get() = if (isGu) "દર્દીનું નામ / ટોકન નં." else "Patient Name / Token"

    // Beds & Stock
    val bedsSectionTitle get() = if (isGu) "વોર્ડ બેડ સ્થિતિ (ટચ કરીને બદલો)" else "Ward Bed Monitor (Tap to Update)"
    val bedsLegend get() = if (isGu) "લીલો = ખાલી • લાલ = દાખલ • પીળો = સફાઈ" else "Green = Free • Red = Occupied • Amber = Cleaning"
    val oxygenReady get() = if (isGu) "ઓક્સિજન" else "O₂ Line"
    val stockSectionTitle get() = if (isGu) "ઓક્સિજન અને દવાનો સ્ટોક" else "Oxygen & Pharmacy Inventory"
    val lowStockBadge get() = if (isGu) "ઓછો સ્ટોક!" else "LOW STOCK"

    fun deptName(d: Department): String = when (d) {
        Department.GENERAL -> if (isGu) "જનરલ OPD" else "General"
        Department.PEDIATRICS -> if (isGu) "બાળ વિભાગ" else "Pediatrics"
        Department.CARDIOLOGY -> if (isGu) "હૃદય વિભાગ" else "Cardiology"
        Department.ORTHO -> if (isGu) "હાડકાં વિભાગ" else "Ortho"
        Department.EYE -> if (isGu) "આંખ વિભાગ" else "Eye Care"
    }

    fun priorityName(p: TokenPriority): String = when (p) {
        TokenPriority.NORMAL -> if (isGu) "સામાન્ય" else "Normal"
        TokenPriority.SENIOR -> if (isGu) "સિનિયર" else "Senior"
        TokenPriority.EMERGENCY -> if (isGu) "ઈમરજન્સી" else "Emergency"
    }

    fun wardName(w: WardType): String = when (w) {
        WardType.ICU -> if (isGu) "ICU" else "ICU"
        WardType.EMERGENCY -> if (isGu) "ઈમરજન્સી" else "Emergency"
        WardType.PEDIATRIC -> if (isGu) "બાળ વોર્ડ" else "Pediatric"
        WardType.GENERAL -> if (isGu) "જનરલ વોર્ડ" else "General"
    }

    fun bedStatusName(s: BedStatus): String = when (s) {
        BedStatus.AVAILABLE -> if (isGu) "ખાલી" else "Free"
        BedStatus.OCCUPIED -> if (isGu) "દાખલ" else "Occupied"
        BedStatus.CLEANING -> if (isGu) "સફાઈ" else "Cleaning"
    }
}
