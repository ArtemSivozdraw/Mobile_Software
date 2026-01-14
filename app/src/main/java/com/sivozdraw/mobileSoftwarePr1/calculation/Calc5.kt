package com.sivozdraw.mobileSoftwarePr1.calculation

// === ЗАВДАННЯ 1: ПОРІВНЯННЯ НАДІЙНОСТІ ===

/**
 * Вхідні параметри для розрахунку надійності одноколової системи.
 * Можна вводити сумарні дані або дані окремих елементів, тут спрощено до основних компонентів з прикладу 3.1.
 */
data class ReliabilityParams(
    val plLength: Double,           // Довжина ПЛ-110 кВ (км)
    val plOmega0: Double,           // Питома частота відмов ПЛ (рік^-1 * км^-1)
    val plTv: Double,               // Час відновлення ПЛ (год)

    val breakerHvOmega: Double,     // Частота відмов вимикача 110 кВ
    val breakerHvTv: Double,        // Час відновлення вимикача 110 кВ (год)

    val transformerOmega: Double,   // Частота відмов трансформатора 110/10 кВ
    val transformerTv: Double,      // Час відновлення трансформатора (год)

    val breakerLvOmega: Double,     // Частота відмов ввідного вимикача 10 кВ
    val breakerLvTv: Double,        // Час відновлення вимикача 10 кВ (год)

    val connectionsCount: Int,      // Кількість приєднань 10 кВ
    val connectionOmega: Double,    // Частота відмов одного приєднання
    val connectionTv: Double,       // Час відновлення приєднання (год)

    val maxPlannedDowntime: Double, // Тривалість планового простою (год/рік) - k_p.max

    val sectionBreakerOmega: Double // Частота відмов секційного вимикача (для двоколової системи)
)

data class ReliabilityResult(
    val wOc: Double,        // Частота відмов одноколової системи
    val tvOc: Double,       // Середній час відновлення одноколової системи
    val kaOc: Double,       // Коефіцієнт аварійного простою
    val kpOc: Double,       // Коефіцієнт планового простою
    val wDk: Double,        // Частота відмов одночасно двох кіл
    val wDc: Double         // Частота відмов двоколової системи (з урахуванням секційного)
)

// === ЗАВДАННЯ 2: РОЗРАХУНОК ЗБИТКІВ ===

data class LossParams(
    val omega: Double,      // Частота відмов (рік^-1)
    val tv: Double,         // Середній час відновлення (рік) !! Увага: в прикладі 3.2 дано в роках (45*10^-3)
    val pm: Double,         // Середня потужність (кВт)
    val tm: Double,         // Час використання максимуму навантаження (год)
    val kp: Double,         // Коефіцієнт планового простою (рік) !! (4*10^-3)
    val zPerA: Double,      // Питомі збитки (аварійні) грн/кВт*год
    val zPerP: Double       // Питомі збитки (планові) грн/кВт*год
)

data class LossResult(
    val mwNedA: Double,     // Математичне сподівання аварійного недовідпущення (кВт*год)
    val mwNedP: Double,     // Математичне сподівання планового недовідпущення (кВт*год)
    val mZPer: Double       // Математичне сподівання збитків (грн)
)

object EnergyCalculatorLib {

    fun calculateReliability(p: ReliabilityParams): ReliabilityResult {
        // 1. Розрахунок частоти відмов одноколової системи (w_oc)
        // w_oc = sum(w_i)
        // Для ПЛ: питома * довжина
        val wPl = p.plOmega0 * p.plLength
        val wConnections = p.connectionsCount * p.connectionOmega

        val wOc = p.breakerHvOmega + wPl + p.transformerOmega + p.breakerLvOmega + wConnections

        // 2. Розрахунок середнього часу відновлення (t_v.oc)
        // t_v.oc = sum(w_i * t_vi) / w_oc
        val numerator = (p.breakerHvOmega * p.breakerHvTv) +
                (wPl * p.plTv) +
                (p.transformerOmega * p.transformerTv) +
                (p.breakerLvOmega * p.breakerLvTv) +
                (wConnections * p.connectionTv)

        val tvOc = numerator / wOc

        // 3. Коефіцієнт аварійного простою (k_a.oc)
        // k_a.oc = (w_oc * t_v.oc) / 8760
        val kaOc = (wOc * tvOc) / 8760.0

        // 4. Коефіцієнт планового простою (k_p.oc)
        // Згідно прикладу 3.1: k_p.oc = 1.2 * (max_planned_downtime / 8760)
        val kpOc = 1.2 * (p.maxPlannedDowntime / 8760.0)

        // 5. Частота відмов двоколової системи (w_dk)
        // w_dk = 2 * w_oc * (k_a.oc + k_p.oc)
        val wDk = 2 * wOc * (kaOc + kpOc)

        // 6. Частота відмов двоколової системи з урахуванням секційного вимикача (w_dc)
        // w_dc = w_dk + w_sv
        val wDc = wDk + p.sectionBreakerOmega

        return ReliabilityResult(wOc, tvOc, kaOc, kpOc, wDk, wDc)
    }

    fun calculateLosses(p: LossParams): LossResult {
        // 1. Математичне сподівання аварійного недовідпущення
        // M(W_ned.a) = w * t_v * Pm * Tm
        val mwNedA = p.omega * p.tv * p.pm * p.tm

        // 2. Математичне сподівання планового недовідпущення
        // M(W_ned.p) = k_p * Pm * Tm
        val mwNedP = p.kp * p.pm * p.tm

        // 3. Математичне сподівання збитків
        // M(Z_per) = z_a * W_a + z_p * W_p
        val mZPer = (p.zPerA * mwNedA) + (p.zPerP * mwNedP)

        return LossResult(mwNedA, mwNedP, mZPer)
    }
}