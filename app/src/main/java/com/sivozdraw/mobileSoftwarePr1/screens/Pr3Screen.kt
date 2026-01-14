package com.sivozdraw.mobileSoftwarePr1.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sivozdraw.mobileSoftwarePr1.calculation.SolarProfitCalculator
import com.sivozdraw.mobileSoftwarePr1.calculation.SolarProfitInput
import com.sivozdraw.mobileSoftwarePr1.calculation.SolarProfitResult
import com.sivozdraw.mobileSoftwarePr1.navigation.Route
import com.sivozdraw.mobileSoftwarePr1.screens.components.*
import kotlin.math.roundToLong

@Composable
fun Pr3(
    onNavigate : (Route) -> Unit
) {
    // Контрольний приклад (типовий): Pc=5, σ1=0.75, σ2=0.25, B=7, δ=5%, 24 год
    var pc by remember { mutableStateOf("5") }
    var sigma1 by remember { mutableStateOf("0.75") }
    var sigma2 by remember { mutableStateOf("0.25") }
    var price by remember { mutableStateOf("7") }
    var deltaPct by remember { mutableStateOf("5") }
    var hours by remember { mutableStateOf("24") }

    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<SolarProfitResult?>(null) }

    fun parseD(s: String): Double? = s.trim().replace(',', '.').toDoubleOrNull()

    fun resetExample() {
        pc = "5"
        sigma1 = "0.75"
        sigma2 = "0.25"
        price = "7"
        deltaPct = "5"
        hours = "24"
        error = null
        result = null
    }

    fun calculate() {
        error = null
        result = null

        val pcV = parseD(pc) ?: run { error = "Pc (МВт): введи число"; return }
        val s1 = parseD(sigma1) ?: run { error = "σ1 (МВт): введи число"; return }
        val s2 = parseD(sigma2) ?: run { error = "σ2 (МВт): введи число"; return }
        val pr = parseD(price) ?: run { error = "Ціна (грн/кВт·год): введи число"; return }
        val dP = parseD(deltaPct) ?: run { error = "δ (%): введи число"; return }
        val h = parseD(hours) ?: run { error = "Години: введи число"; return }

        if (pcV < 0 || s1 < 0 || s2 < 0 || pr < 0 || dP < 0 || h <= 0) {
            error = "Перевір: всі значення мають бути ≥ 0, а години > 0"
            return
        }

        result = SolarProfitCalculator.calculate(
            SolarProfitInput(
                pcMW = pcV,
                sigmaBeforeMW = s1,
                sigmaAfterMW = s2,
                priceUahPerKWh = pr,
                deltaPercent = dP,
                hours = h
            )
        )
    }

    Column(Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Калькулятор розрахунку прибутку від сонячних електростанцій",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )


            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumField("Pc, МВт", pc, { pc = it })
                    NumField("σ1 (до покращення), МВт", sigma1, { sigma1 = it })
                    NumField("σ2 (після покращення), МВт", sigma2, { sigma2 = it })
                    NumField("Ціна B, грн/кВт·год", price, { price = it })
                    NumField("Поріг δ, %", deltaPct, { deltaPct = it })
                    NumField("Тривалість, год", hours, { hours = it })

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { calculate() }) { Text("Розрахувати") }
                        OutlinedButton(onClick = { resetExample() }) { Text("Контрольний приклад") }
                    }
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            result?.let { r ->
                ResultCard("До покращення (σ1)", r.before)
                ResultCard("Після покращення (σ2)", r.after)

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Ефект покращення", style = MaterialTheme.typography.titleMedium)
                        Text("Δ прибуток = ${money(r.improvementUah)} грн")
                    }
                }
            }

            Text(
                "Примітка: алгоритм і дані беруться з прикладу розв’язку Задачі 1 (контрольний приклад у методичці).",
                style = MaterialTheme.typography.bodySmall
            )
        }

        FooterBar(
            current = Route.Page3,
            onNavigate = onNavigate
        )
    }
}

@Composable
private fun ResultCard(title: String, c: com.sivozdraw.mobileSoftwarePr1.calculation.SolarProfitCase) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text("Δ (допуск), МВт = ${fmt(c.deltaMW)}")
            Text("Частка без небалансів = ${fmt(c.shareNoImbalance * 100)} %")
            Text("Енергія загальна = ${fmt(c.energyTotalMWh)} МВт·год")
            Text("Енергія без небалансів = ${fmt(c.energyNoImbMWh)} МВт·год")
            Text("Енергія з небалансами = ${fmt(c.energyImbMWh)} МВт·год")
            Divider()
            Text("Дохід = ${money(c.revenueUah)} грн")
            Text("Штраф = ${money(c.penaltyUah)} грн")
            Text("Чистий результат = ${money(c.netUah)} грн", style = MaterialTheme.typography.titleSmall)
        }
    }
}

private fun fmt(x: Double): String = "%,.4f".format(x).replace(',', ' ')
private fun money(x: Double): String = (x.roundToLong()).toString().replace(",", " ")