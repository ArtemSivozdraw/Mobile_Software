package com.sivozdraw.mobileSoftwarePr1.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.sivozdraw.mobileSoftwarePr1.calculation.ShortCircuitCalc
import com.sivozdraw.mobileSoftwarePr1.navigation.Route
import com.sivozdraw.mobileSoftwarePr1.screens.components.*
import java.lang.Math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Pr4(
    onNavigate : (Route) -> Unit
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Кабель (7.1)", "Шини 10кВ (7.2)", "ХПнЕМ (7.4)")

    Column(Modifier.fillMaxSize()) {
        Column(modifier = Modifier
            .weight(1f)
            .fillMaxSize()
        ){
            Text(
                "Калькулятор для розрахунку струму трифазного КЗ, струму однофазного КЗ, та перевірки на термічну та динамічну стійкість",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(16.dp)
            )
            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { i, t ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
                }
            }

            when (tab) {
                0 -> CableTab()
                1 -> GppTab()
                2 -> HpnEmTab()
            }
        }
        FooterBar(
            current = Route.Page4,
            onNavigate = onNavigate
        )
    }
}

/* ---------------------------
   Small UI helpers
---------------------------- */


private fun String.toDoubleOrNullSafe(): Double? =
    this.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()

private fun Double.f(n: Int = 3): String {
    val k = 10.0.pow(n)
    return ((this * k).roundToInt() / k).toString()
}

private fun Double.pow(p: Int): Double {
    var r = 1.0
    repeat(p) { r *= this }
    return r
}

/* ---------------------------
   TAB 1 — Cable (Example 7.1)
---------------------------- */

@Composable
private fun CableTab() {
// Змінні стану для введення даних (за замовчуванням дані з Прикладу 7.1)
    var Sm by remember { mutableStateOf("1300") } // Sm, кВ*А [cite: 204]
    var kV by remember { mutableStateOf("10") } // Unom, кВ [cite: 203]
    var kA by remember { mutableStateOf("2.5") } // Ik, кА [cite: 204]
    var Tf by remember { mutableStateOf("2.5") } // tф, с [cite: 204]
    var jek by remember { mutableStateOf("1.4") } // jek
    var Ct by remember { mutableStateOf("92") } // Ct


    // Змінні для результатів
    var result by remember { mutableStateOf<ShortCircuitCalc.CableResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var recommendation by remember {mutableStateOf<String?>(null)}


    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Ввід даних (приклад 7.1)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        // Поля введення
        NumField("Розрахункове навантаження Sm (кВ·А)",Sm, { Sm = it })
        NumField("Номінальна напруга Unom (кВ)",kV, { kV = it })
        NumField("Струм КЗ Ik (кА)", kA, { kA = it })
        NumField("Час вимкнення tф (с)",Tf, { Tf = it } )

        Spacer(modifier = Modifier.height(8.dp))
        Text("Коефіцієнти:", style = MaterialTheme.typography.labelLarge)
        NumField("Економічна густина jек (А/мм²)",jek, { jek = it })
        NumField("Термічний коефіцієнт Ct", Ct, { Ct = it })

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                error = null
                result = null
                try {
                    val inp = ShortCircuitCalc.CableInput(
                        Sm.toDoubleOrNullSafe() ?: error("Sm"),
                        kV.toDoubleOrNullSafe() ?: error("kV"),
                        (kA.toDoubleOrNullSafe()?.times(1000)) ?: error("kA"),
                        Tf.toDoubleOrNullSafe() ?: error("Tf"),
                        jek.toDoubleOrNullSafe() ?: error("jek"),
                        Ct.toDoubleOrNullSafe() ?: error("Ct"),
                    )
                    result = ShortCircuitCalc.calcCable(inp)

                    val standardCrossSections = listOf(10, 16, 25, 35, 50, 70, 95, 120, 150, 185, 240)
                    // Вибір стандартного кабелю
                    val neededSection = maxOf(result!!.Sec, result!!.term)
                    val selectedCable = standardCrossSections.firstOrNull { it >= neededSection }
                        ?: standardCrossSections.last()
                    recommendation = "Рекомендовано кабель перерізом: ${selectedCable} мм²" +
                            "\n(Визначено за умовою: ${if (result!!.term > result!!.Sec) "Термічної стійкості" else "Економічної густини"})"

                } catch (t: Throwable) {
                    error = t.message ?: "Помилка"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Розрахувати")
        }

        Spacer(modifier = Modifier.height(16.dp))

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        result?.let { r ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Результати", style = MaterialTheme.typography.titleMedium)
                    Text("Im = ${r.Im.f(4)} A")
                    Text("Impa = ${r.Impa.f(4)} A")
                    Text("Sec = ${r.Sec.f(4)} мм")
                    Text("term  = ${r.term.f(4)} мм")
                    recommendation?.let { Text(it,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary) }
                }
            }
        }

    }
}


/* ---------------------------
   TAB 2 — GPP 10kV buses (Example 7.2)
---------------------------- */

@Composable
private fun GppTab() {
    val scroll = rememberScrollState()

    // Як у прикладі: U=10.5кВ, Sk=200МВА, Uk=10.5%, SnomT=6.3МВА
    var uSn by rememberSaveable { mutableStateOf("10.5") }
    var sK by rememberSaveable { mutableStateOf("200") }
    var uK by rememberSaveable { mutableStateOf("10.5") }
    var sNomT by rememberSaveable { mutableStateOf("6.3") }

    var result by remember { mutableStateOf<ShortCircuitCalc.GppResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Ввід даних (приклад 7.2)", style = MaterialTheme.typography.titleMedium)

        NumField("Uс.н (кВ)", uSn, { uSn = it })
        NumField("Sк (МВА)", sK, { sK = it })
        NumField("Uk% трансформатора", uK, { uK = it })
        NumField("Sном.т (МВА)", sNomT, { sNomT = it })

        Button(
            onClick = {
                error = null
                result = null
                try {
                    val inp = ShortCircuitCalc.GppInput(
                        uSn_kV = uSn.toDoubleOrNullSafe() ?: error("Uс.н"),
                        sK_MVA = sK.toDoubleOrNullSafe() ?: error("Sк"),
                        uK_percent = uK.toDoubleOrNullSafe() ?: error("Uk%"),
                        sNomT_MVA = sNomT.toDoubleOrNullSafe() ?: error("Sном.т"),
                    )
                    result = ShortCircuitCalc.calcGpp(inp)
                } catch (t: Throwable) {
                    error = t.message ?: "Помилка"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Розрахувати")
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        result?.let { r ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Результати", style = MaterialTheme.typography.titleMedium)
                    Text("Xc = ${r.xC_ohm.f(4)} Ом")
                    Text("Xt = ${r.xT_ohm.f(4)} Ом")
                    Text("XΣ = ${r.xSum_ohm.f(4)} Ом")
                    Text("Ip0 (3ф) = ${r.ip0_3ph_kA.f(4)} кА")
                }
            }
        }
    }
}

/* ---------------------------
   TAB 3 — HPnEM (Example 7.4)
---------------------------- */

@Composable
private fun HpnEmTab() {
    val scroll = rememberScrollState()

    // З прикладу 7.4:
    // Uв.н=115кВ, Uн.н=11кВ, Sном.т=6.3МВА, Ukmax=11.1%
    var uHigh by rememberSaveable { mutableStateOf("115") }
    var uLow by rememberSaveable { mutableStateOf("11") }
    var sNomT by rememberSaveable { mutableStateOf("6.3") }
    var ukMax by rememberSaveable { mutableStateOf("11.1") }

    // Дані системи (як на сторінці прикладу): норм: R=10.65, X=24.02; мін: R=34.88, X=65.68
    var rN by rememberSaveable { mutableStateOf("10.65") }
    var xN by rememberSaveable { mutableStateOf("24.02") }
    var rMin by rememberSaveable { mutableStateOf("34.88") }
    var xMin by rememberSaveable { mutableStateOf("65.68") }

    // Аварійний режим у методичному прикладі може бути “живлення з іншої сторони”.
    // Тому тут даємо користувачу ввести R/X аварійного режиму вручну:
    var rE by rememberSaveable { mutableStateOf("10.65") }
    var xE by rememberSaveable { mutableStateOf("24.02") }

    var result by remember { mutableStateOf<ShortCircuitCalc.HpnEmResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Ввід даних (приклад 7.4)", style = MaterialTheme.typography.titleMedium)

        NumField("Uв.н (кВ)", uHigh, { uHigh = it })
        NumField("Uн.н (кВ)", uLow, { uLow = it })
        NumField("Sном.т (МВА)", sNomT, { sNomT = it })
        NumField("Uk.max (%)", ukMax, { ukMax = it })

        Divider(Modifier.padding(vertical = 6.dp))
        Text("Опори системи на 110 кВ", style = MaterialTheme.typography.titleSmall)

        Text("Нормальний режим")
        NumField("Rс.н (Ом)", rN, { rN = it })
        NumField("Xс.н (Ом)", xN, { xN = it })

        Text("Мінімальний режим")
        NumField("Rс.min (Ом)", rMin, { rMin = it })
        NumField("Xс.min (Ом)", xMin, { xMin = it })

        Text("Аварійний режим (введи сам)")
        NumField("Rав (Ом)", rE, { rE = it })
        NumField("Xав (Ом)", xE, { xE = it })

        Button(
            onClick = {
                error = null
                result = null
                try {
                    val inp = ShortCircuitCalc.HpnEmInput(
                        uHigh_kV = uHigh.toDoubleOrNullSafe() ?: error("Uв.н"),
                        uLow_kV = uLow.toDoubleOrNullSafe() ?: error("Uн.н"),
                        sNomT_MVA = sNomT.toDoubleOrNullSafe() ?: error("Sном.т"),
                        uKmax_percent = ukMax.toDoubleOrNullSafe() ?: error("Uk.max"),
                        normal = ShortCircuitCalc.HpnEmModeInput(
                            rSystem_ohm = rN.toDoubleOrNullSafe() ?: error("Rс.н"),
                            xSystem_ohm = xN.toDoubleOrNullSafe() ?: error("Xс.н")
                        ),
                        minimum = ShortCircuitCalc.HpnEmModeInput(
                            rSystem_ohm = rMin.toDoubleOrNullSafe() ?: error("Rс.min"),
                            xSystem_ohm = xMin.toDoubleOrNullSafe() ?: error("Xс.min")
                        ),
                        emergency = ShortCircuitCalc.HpnEmModeInput(
                            rSystem_ohm = rE.toDoubleOrNullSafe() ?: error("Rав"),
                            xSystem_ohm = xE.toDoubleOrNullSafe() ?: error("Xав")
                        )
                    )
                    result = ShortCircuitCalc.calcHpnEm(inp)
                } catch (t: Throwable) {
                    error = t.message ?: "Помилка"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Розрахувати")
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        result?.let { r ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Xt трансформатора = ${r.xT_ohm.f(3)} Ом", style = MaterialTheme.typography.titleMedium)
                    ModeBlock("Нормальний", r.normal)
                    ModeBlock("Мінімальний", r.minimum)
                    ModeBlock("Аварійний", r.emergency)
                }
            }
        }
    }
}

@Composable
private fun ModeBlock(title: String, r: ShortCircuitCalc.HpnEmModeResult) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text("На 110 кВ: R=${r.rTotal_ohm.f(3)} Ом, X=${r.xTotal_ohm.f(3)} Ом, Z=${r.zTotal_ohm.f(3)} Ом")
        Text("I(3)110 = ${r.i3_high_A.f(1)} A,  I(2)110 = ${r.i2_high_A.f(1)} A")
        Text("kпр = ${r.kPr.f(5)}")
        Text("Приведено на 10 кВ: R=${r.rLow_ohm.f(3)} Ом, X=${r.xLow_ohm.f(3)} Ом, Z=${r.zLow_ohm.f(3)} Ом")
        Text("I(3)10 = ${r.i3_low_A.f(1)} A,  I(2)10 = ${r.i2_low_A.f(1)} A")
        Divider(Modifier.padding(vertical = 6.dp))
    }
}

