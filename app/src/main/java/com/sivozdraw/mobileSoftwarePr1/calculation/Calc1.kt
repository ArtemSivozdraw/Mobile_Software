package com.sivozdraw.mobileSoftwarePr1.calculation

import kotlin.div
import kotlin.times

internal data class FuelInput(
    val h: Double,
    val c: Double,
    val s: Double,
    val n: Double,
    val o: Double,
    val w: Double,
    val a: Double
)
internal data class FuelResult(
    val kRs: Double,
    val kRg: Double,

    val dryH: Double,
    val dryC: Double,
    val dryS: Double,
    val dryN: Double,
    val dryO: Double,
    val dryA: Double,

    val combH: Double,
    val combC: Double,
    val combS: Double,
    val combN: Double,
    val combO: Double,

    val q_r: Double,   // MJ/kg
    val q_d: Double,   // MJ/kg
    val q_daf: Double  // MJ/kg
)

internal fun compute(input: FuelInput): FuelResult {
    val kRs = 100.0 / (100.0 - input.w)
    val kRg = 100.0 / (100.0 - input.w - input.a)

    val dryH = input.h * kRs
    val dryC = input.c * kRs
    val dryS = input.s * kRs
    val dryN = input.n * kRs
    val dryO = input.o * kRs
    val dryA = input.a * kRs

    val combH = input.h * kRg
    val combC = input.c * kRg
    val combS = input.s * kRg
    val combN = input.n * kRg
    val combO = input.o * kRg

    // Формула Мендєлєєва (кДж/кг), потім -> МДж/кг
    val q_r_kJkg = 339.0 * input.c + 1030.0 * input.h - 108.8 * (input.o - input.s) - 25.0 * input.w
    val q_r = q_r_kJkg / 1000.0

    val q_d = q_r * 100.0 / (100.0 - input.w)
    val q_daf = q_r * 100.0 / (100.0 - input.w - input.a)

    return FuelResult(
        kRs = kRs, kRg = kRg,
        dryH = dryH, dryC = dryC, dryS = dryS, dryN = dryN, dryO = dryO, dryA = dryA,
        combH = combH, combC = combC, combS = combS, combN = combN, combO = combO,
        q_r = q_r, q_d = q_d, q_daf = q_daf
    )
}