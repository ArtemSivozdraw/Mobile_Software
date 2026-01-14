package com.sivozdraw.mobileSoftwarePr1.calculation

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sqrt

data class SolarProfitInput(
    val pcMW: Double,            // Pc, МВт (номінальна/планова потужність)
    val sigmaBeforeMW: Double,   // σ1, МВт
    val sigmaAfterMW: Double,    // σ2, МВт
    val priceUahPerKWh: Double,  // B, грн/кВт·год
    val deltaPercent: Double = 5.0, // δ, % (поріг без штрафу)
    val hours: Double = 24.0        // тривалість, год (у прикладі 24)
)

data class SolarProfitCase(
    val sigmaMW: Double,
    val deltaMW: Double,         // допуск по потужності, МВт (Pc * δ%)
    val shareNoImbalance: Double,// частка енергії без небалансів (інтеграл)
    val energyTotalMWh: Double,  // загальна енергія, МВт·год
    val energyNoImbMWh: Double,  // без небалансів
    val energyImbMWh: Double,    // з небалансами
    val revenueUah: Double,      // дохід (за енергію без небалансів)
    val penaltyUah: Double,      // штраф (за енергію з небалансами)
    val netUah: Double           // чистий результат
)

data class SolarProfitResult(
    val before: SolarProfitCase,
    val after: SolarProfitCase,
    val improvementUah: Double
)

object SolarProfitCalculator {

    /**
     * Нормальна CDF Φ(z) через erf (апроксимація).
     */
    private fun normalCdf(z: Double): Double = 0.5 * (1.0 + erf(z / sqrt(2.0)))

    /**
     * erf(x) — наближено (Abramowitz–Stegun).
     * Точності більш ніж достатньо для калькулятора.
     */
    private fun erf(x: Double): Double {
        // constants
        val a1 = 0.254829592
        val a2 = -0.284496736
        val a3 = 1.421413741
        val a4 = -1.453152027
        val a5 = 1.061405429
        val p = 0.3275911

        val sign = if (x < 0) -1.0 else 1.0
        val ax = abs(x)

        val t = 1.0 / (1.0 + p * ax)
        val y = 1.0 - (((((a5 * t + a4) * t + a3) * t + a2) * t + a1) * t) * exp(-ax * ax)

        return sign * y
    }

    /**
     * Частка енергії без небалансів:
     * δm = P(Pc-Δ <= P <= Pc+Δ), де P ~ N(Pc, σ^2)
     * Це = Φ(Δ/σ) - Φ(-Δ/σ) = 2*Φ(Δ/σ) - 1
     */
    private fun shareNoImbalance(deltaMW: Double, sigmaMW: Double): Double {
        if (sigmaMW <= 0.0) return 1.0
        val z = deltaMW / sigmaMW
        return 2.0 * normalCdf(z) - 1.0
    }

    private fun calcOneCase(
        pcMW: Double,
        sigmaMW: Double,
        priceUahPerKWh: Double,
        deltaPercent: Double,
        hours: Double
    ): SolarProfitCase {
        val deltaMW = pcMW * (deltaPercent / 100.0)
        val share = shareNoImbalance(deltaMW, sigmaMW).coerceIn(0.0, 1.0)

        val totalMWh = pcMW * hours
        val noImbMWh = totalMWh * share
        val imbMWh = totalMWh * (1.0 - share)

        // 1 МВт·год = 1000 кВт·год
        val revenue = noImbMWh * 1000.0 * priceUahPerKWh
        val penalty = imbMWh * 1000.0 * priceUahPerKWh
        val net = revenue - penalty

        return SolarProfitCase(
            sigmaMW = sigmaMW,
            deltaMW = deltaMW,
            shareNoImbalance = share,
            energyTotalMWh = totalMWh,
            energyNoImbMWh = noImbMWh,
            energyImbMWh = imbMWh,
            revenueUah = revenue,
            penaltyUah = penalty,
            netUah = net
        )
    }

    fun calculate(input: SolarProfitInput): SolarProfitResult {
        require(input.pcMW >= 0) { "Pc має бути ≥ 0" }
        require(input.priceUahPerKWh >= 0) { "Ціна має бути ≥ 0" }
        require(input.deltaPercent >= 0) { "δ має бути ≥ 0" }
        require(input.hours > 0) { "Години мають бути > 0" }

        val before = calcOneCase(
            pcMW = input.pcMW,
            sigmaMW = input.sigmaBeforeMW,
            priceUahPerKWh = input.priceUahPerKWh,
            deltaPercent = input.deltaPercent,
            hours = input.hours
        )

        val after = calcOneCase(
            pcMW = input.pcMW,
            sigmaMW = input.sigmaAfterMW,
            priceUahPerKWh = input.priceUahPerKWh,
            deltaPercent = input.deltaPercent,
            hours = input.hours
        )

        return SolarProfitResult(
            before = before,
            after = after,
            improvementUah = after.netUah - before.netUah
        )
    }
}