package com.example.data.model

data class TriageEvaluation(
    val mewsScore: Int,
    val risk: TriageRisk,
    val tempAlert: Boolean,
    val spo2Alert: Boolean,
    val heartRateAlert: Boolean,
    val bpAlert: Boolean,
    val titleEn: String,
    val titleGu: String,
    val adviceEn: String,
    val adviceGu: String
)

object TriageEngine {

    fun evaluate(
        temperatureF: Float,
        spo2Percent: Int,
        heartRateBpm: Int,
        systolicBp: Int
    ): TriageEvaluation {
        val tempScore = when {
            temperatureF < 95.0f || temperatureF >= 102.2f -> 2
            temperatureF < 96.8f || temperatureF >= 100.4f -> 1
            else -> 0
        }

        val spo2Score = when {
            spo2Percent <= 90 -> 3
            spo2Percent <= 94 -> 2
            else -> 0
        }

        val hrScore = when {
            heartRateBpm <= 40 || heartRateBpm >= 130 -> 3
            heartRateBpm in 111..129 -> 2
            heartRateBpm in 41..50 || heartRateBpm in 101..110 -> 1
            else -> 0
        }

        val bpScore = when {
            systolicBp <= 70 || systolicBp >= 180 -> 3
            systolicBp in 71..89 || systolicBp in 160..179 -> 2
            systolicBp in 90..99 || systolicBp in 140..159 -> 1
            else -> 0
        }

        val totalScore = tempScore + spo2Score + hrScore + bpScore
        val anyCriticalSingle = spo2Score >= 3 || hrScore >= 3 || bpScore >= 3

        val risk = when {
            totalScore >= 5 || anyCriticalSingle -> TriageRisk.CRITICAL
            totalScore >= 2 -> TriageRisk.CONSULT
            else -> TriageRisk.NORMAL
        }

        val (titleEn, titleGu, adviceEn, adviceGu) = when (risk) {
            TriageRisk.NORMAL -> Quad(
                "Stable & Healthy",
                "સામાન્ય અને સુરક્ષિત",
                "All vital signs are within safe clinical limits. Routine OPD checkup is sufficient.",
                "તમામ હેલ્થ પેરામીટર્સ સામાન્ય છે. નિયમિત OPD તપાસ પૂરતી છે."
            )
            TriageRisk.CONSULT -> Quad(
                "Doctor Review Needed",
                "ડૉક્ટરની સલાહ જરૂરી",
                "Mild vital deviation detected. Prioritize OPD consultation and monitor every 30 minutes.",
                "શરીરના તાપમાન કે ધબકારામાં ફેરફાર છે. ડૉક્ટરની તપાસ કરાવો અને ૩૦ મિનિટે ફરી તપાસો."
            )
            TriageRisk.CRITICAL -> Quad(
                "Critical ICU Alert",
                "તાત્કાલિક ICU ચેતવણી",
                "High early-warning score! Immediate oxygen support, emergency physician, and ICU bed recommended.",
                "ગંભીર સ્થિતિ! તાત્કાલિક ઓક્સિજન સપોર્ટ, ઇમરજન્સી ડૉક્ટર અને ICU બેડની જરૂર છે."
            )
        }

        return TriageEvaluation(
            mewsScore = totalScore,
            risk = risk,
            tempAlert = tempScore > 0,
            spo2Alert = spo2Score > 0,
            heartRateAlert = hrScore > 0,
            bpAlert = bpScore > 0,
            titleEn = titleEn,
            titleGu = titleGu,
            adviceEn = adviceEn,
            adviceGu = adviceGu
        )
    }

    private data class Quad(val a: String, val b: String, val c: String, val d: String)
}
