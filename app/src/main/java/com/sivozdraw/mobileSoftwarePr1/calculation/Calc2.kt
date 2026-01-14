package com.sivozdraw.mobileSoftwarePr1.calculation

import kotlin.math.round

data class VariantFuel(
    val coalT: Double,
    val oilT: Double,
    val gasM3: Double
)

data class InputsCoal(
    val B_t: Double,     // витрата, т
    val Qr_MJkg: Double, // МДж/кг
    val Ar_pct: Double,  // %
    val Gvin_pct: Double,// %
    val aVin: Double,    // частка леткої золи
)

data class InputsOil(
    val B_t: Double,
    val Qr_MJkg: Double,
    val Ar_pct: Double,
    val Gvin_pct: Double,
    val aVin: Double,
)

data class InputsGas(
    val V_m3: Double,
    val Qr_MJm3: Double, // МДж/м3 (для твердих частинок не потрібно, але залишимо)
)

data class ResultFuel(
    val k_gGJ: Double,
    val E_t: Double
)

data class ResultAll(
    val coal: ResultFuel,
    val oil: ResultFuel,
    val gas: ResultFuel,
    val totalE_t: Double
)

object EmissionsCalculator {

    /**
     * Формула (2.2):
     * kтв = (10^6 / Qr) * aвин * (Ar / (100 - Гвин)) * (1 - ηзу) + kтвS
     *
     * Qr — МДж/кг, Ar, Гвин — %, ηзу — 0..1, kтвS — г/ГДж.
     */
    fun kTv_22(
        Qr_MJkg: Double,
        Ar_pct: Double,
        Gvin_pct: Double,
        aVin: Double,
        etaZu: Double,
        kTvS_gGJ: Double
    ): Double {
        val denom = 100.0 - Gvin_pct
        return (1e6 / Qr_MJkg) * aVin * (Ar_pct / denom) * (1.0 - etaZu) + kTvS_gGJ
    }

    /**
     * Формула (2.1) для твердого/рідкого палива:
     * E(т) = 10^-6 * k(г/ГДж) * B(т) * Qr(МДж/кг)
     * бо B(т)*Qr(МДж/кг) = GДж
     */
    fun emission_21_solidLiquid(k_gGJ: Double, B_t: Double, Qr_MJkg: Double): Double =
        1e-6 * k_gGJ * B_t * Qr_MJkg

    fun calculate(
        coal: InputsCoal,
        oil: InputsOil,
        gas: InputsGas,
        etaZu: Double,
        kTvS_gGJ: Double
    ): ResultAll {

        val kCoal = kTv_22(coal.Qr_MJkg, coal.Ar_pct, coal.Gvin_pct, coal.aVin, etaZu, kTvS_gGJ)
        val eCoal = emission_21_solidLiquid(kCoal, coal.B_t, coal.Qr_MJkg)

        val kOil  = kTv_22(oil.Qr_MJkg, oil.Ar_pct, oil.Gvin_pct, oil.aVin, etaZu, kTvS_gGJ)
        val eOil  = emission_21_solidLiquid(kOil, oil.B_t, oil.Qr_MJkg)

        // За методичкою: при спалюванні природного газу тверді частинки відсутні.
        val kGas = 0.0
        val eGas = 0.0

        return ResultAll(
            coal = ResultFuel(kCoal, eCoal),
            oil  = ResultFuel(kOil, eOil),
            gas  = ResultFuel(kGas, eGas),
            totalE_t = eCoal + eOil + eGas
        )
    }
}