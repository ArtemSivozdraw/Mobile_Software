package com.sivozdraw.mobileSoftwarePr1.calculation

import kotlin.math.sqrt

/**
 * Практична №4:
 * 1) Вибір кабелю (приклад 7.1): IM, IM.pa, sek, перевірка нагріву та терм.стійкості.
 * 2) Струми КЗ на шинах 10 кВ (приклад 7.2): Xc, Xt, Xsum, Ip0(3ф).
 * 3) ХПнЕМ (приклад 7.4): Z на 110 кВ -> струми 3ф/2ф, приведення на 10 кВ -> струми.
 *
 * Однофазний КЗ реалізований через симетричні складові:
 * I1ф = 3*Uф / |Z1 + Z2 + Z0|, Z2 ≈ Z1
 */
object ShortCircuitCalc {

    // -----------------------------
    // Helpers
    // -----------------------------

    private fun requirePositive(name: String, v: Double) {
        require(v > 0.0) { "$name must be > 0" }
    }

    private fun ohmAbs(r: Double, x: Double): Double = sqrt(r * r + x * x)

    // -----------------------------
    // 1) Cable selection (Example 7.1)
    // -----------------------------

    data class CableInput(
        val Sm : Double,
        val kV : Double,
        val kA : Double,
        val Tf : Double,
        val jek : Double,
        val Ct : Double,
    )

    data class CableResult(
        val Im : Double,
        val Impa : Double,
        val Sec : Double,
        val term : Double,
    )

    fun calcCable (input : CableInput) : CableResult {
        requirePositive("Sm",input.Sm)
        requirePositive("kV",input.kV)
        requirePositive("kA",input.kA)
        requirePositive("Tf",input.Tf)
        requirePositive("jek",input.jek)
        requirePositive("Ct",input.Ct)

        // Стандартні перерізи кабелів (мм2) для вибору найближчого більшого
        val standardCrossSections = listOf(10, 16, 25, 35, 50, 70, 95, 120, 150, 185, 240)

        // 1. Розрахунок струму для нормального режиму
        // Im = (Sm / 2) / (sqrt(3) * Unom)
        val im = (input.Sm / 2) / (Math.sqrt(3.0) * input.kV)

        // 2. Післяаварійний режим
        val imPa = 2 * im
34
        // 3. Економічний переріз
        val sec = im / input.jek

        // 4. Термічна стійкість (S >= Smin)
        // s_min = (Ik * sqrt(tf)) / Ct
        val sMin = (input.kA * Math.sqrt(input.Tf)) / input.Ct

        val result = CableResult(im, imPa, sec, sMin)

        return result
    }

    // -----------------------------
    // 2) Short-circuit on 10 kV buses (Example 7.2)
    // -----------------------------

    data class GppInput(
        val uSn_kV: Double,      // Uс.н (середня номінальна напруга точки КЗ), кВ (10.5 в прикладі)
        val sK_MVA: Double,      // Потужність КЗ на стороні системи Sk, МВА (200 в прикладі)
        val uK_percent: Double,  // Uk% трансформатора
        val sNomT_MVA: Double,   // Sном.т, МВА
    )

    data class GppResult(
        val xC_ohm: Double,
        val xT_ohm: Double,
        val xSum_ohm: Double,
        val ip0_3ph_kA: Double,
    )

    /**
     * Формули (приклад 7.2):
     * Xc = U^2 / Sk
     * Xt = (Uk%/100) * (U^2 / Sном.т)
     * Xsum = Xc + Xt
     * Ip0(3ф) = U / (sqrt(3)*Xsum)
     *
     * Однофазний КЗ (універсально):
     * I1ф = 3*Uф / |Z1 + Z2 + Z0|, Z2≈Z1, Uф = Uл / sqrt(3)
     */
    fun calcGpp(input: GppInput): GppResult {
        requirePositive("uSn_kV", input.uSn_kV)
        requirePositive("sK_MVA", input.sK_MVA)
        requirePositive("uK_percent", input.uK_percent)
        requirePositive("sNomT_MVA", input.sNomT_MVA)

        val xC = (input.uSn_kV * input.uSn_kV) / input.sK_MVA
        val xT = (input.uK_percent / 100.0) * (input.uSn_kV * input.uSn_kV) / input.sNomT_MVA
        val xSum = xC + xT
        val ip0_3ph = input.uSn_kV / (sqrt(3.0) * xSum) // кА, бо кВ/Ом = кА

        return GppResult(
            xC_ohm = xC,
            xT_ohm = xT,
            xSum_ohm = xSum,
            ip0_3ph_kA = ip0_3ph,
        )
    }

    // -----------------------------
    // 3) HPnEM substation (Example 7.4)
    // -----------------------------

    enum class Mode { NORMAL, MINIMUM, EMERGENCY }

    data class HpnEmModeInput(
        val rSystem_ohm: Double,   // Rс.н / Rс.min / Rав
        val xSystem_ohm: Double    // Xс.н / Xс.min / Xав
    )

    data class HpnEmInput(
        val uHigh_kV: Double,        // Uв.н (115)
        val uLow_kV: Double,         // Uн.н (11)
        val sNomT_MVA: Double,       // Sном.т (6.3 для 6300 кВА)
        val uKmax_percent: Double,   // Uk.max (%), (11.1)
        val normal: HpnEmModeInput,
        val minimum: HpnEmModeInput,
        val emergency: HpnEmModeInput
    )

    data class HpnEmModeResult(
        val rTotal_ohm: Double,
        val xTotal_ohm: Double,
        val zTotal_ohm: Double,
        val i3_high_A: Double,
        val i2_high_A: Double,
        val kPr: Double,
        val rLow_ohm: Double,
        val xLow_ohm: Double,
        val zLow_ohm: Double,
        val i3_low_A: Double,
        val i2_low_A: Double
    )

    data class HpnEmResult(
        val xT_ohm: Double,
        val normal: HpnEmModeResult,
        val minimum: HpnEmModeResult,
        val emergency: HpnEmModeResult
    )

    /**
     * Формули (приклад 7.4):
     * Xt = (Ukmax/100) * (Uв.н^2 / Sном.т)
     * Rш = Rс
     * Xш = Xс + Xt
     * Zш = sqrt(Rш^2 + Xш^2)
     * I(3)ш = Uв.н*10^3 / (sqrt(3)*Zш)   (A)
     * I(2)ш = I(3)ш * sqrt(3)/2         (A)
     *
     * kпр = Uн.н^2 / Uв.н^2
     * R(10кВ) = Rш * kпр
     * X(10кВ) = Xш * kпр
     * Z(10кВ) = sqrt(R^2+X^2)
     * I(3)10 = Uн.н*10^3/(sqrt(3)*Z10)
     * I(2)10 = I(3)10*sqrt(3)/2
     */
    fun calcHpnEm(input: HpnEmInput): HpnEmResult {
        requirePositive("uHigh_kV", input.uHigh_kV)
        requirePositive("uLow_kV", input.uLow_kV)
        requirePositive("sNomT_MVA", input.sNomT_MVA)
        requirePositive("uKmax_percent", input.uKmax_percent)

        val xT = (input.uKmax_percent / 100.0) * (input.uHigh_kV * input.uHigh_kV) / input.sNomT_MVA

        fun modeCalc(m: HpnEmModeInput): HpnEmModeResult {
            val rTotal = m.rSystem_ohm
            val xTotal = m.xSystem_ohm + xT
            val zTotal = ohmAbs(rTotal, xTotal)

            val i3_high = (input.uHigh_kV * 1000.0) / (sqrt(3.0) * zTotal)
            val i2_high = i3_high * sqrt(3.0) / 2.0

            val kPr = (input.uLow_kV * input.uLow_kV) / (input.uHigh_kV * input.uHigh_kV)
            val rLow = rTotal * kPr
            val xLow = xTotal * kPr
            val zLow = ohmAbs(rLow, xLow)

            val i3_low = (input.uLow_kV * 1000.0) / (sqrt(3.0) * zLow)
            val i2_low = i3_low * sqrt(3.0) / 2.0

            return HpnEmModeResult(
                rTotal_ohm = rTotal,
                xTotal_ohm = xTotal,
                zTotal_ohm = zTotal,
                i3_high_A = i3_high,
                i2_high_A = i2_high,
                kPr = kPr,
                rLow_ohm = rLow,
                xLow_ohm = xLow,
                zLow_ohm = zLow,
                i3_low_A = i3_low,
                i2_low_A = i2_low
            )
        }

        return HpnEmResult(
            xT_ohm = xT,
            normal = modeCalc(input.normal),
            minimum = modeCalc(input.minimum),
            emergency = modeCalc(input.emergency)
        )
    }
}
