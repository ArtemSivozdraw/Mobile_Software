package com.sivozdraw.mobileSoftwarePr1.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import kotlin.math.abs
import com.sivozdraw.mobileSoftwarePr1.navigation.Route
import com.sivozdraw.mobileSoftwarePr1.screens.components.*
import com.sivozdraw.mobileSoftwarePr1.calculation.FuelInput
import com.sivozdraw.mobileSoftwarePr1.calculation.FuelResult
import com.sivozdraw.mobileSoftwarePr1.calculation.compute

@Composable
fun Pr1(
    onNavigate : (Route) -> Unit
) {
    // Варіант 7 з табл. 1.3: H=1.4, C=71.7, S=1.80, N=0.80, O=1.40, W=6.0, A=16.9
    var hp by remember { mutableStateOf("1.4") }
    var cp by remember { mutableStateOf("71.7") }
    var sp by remember { mutableStateOf("1.80") }
    var np by remember { mutableStateOf("0.80") }
    var op by remember { mutableStateOf("1.40") }
    var wp by remember { mutableStateOf("6.0") }
    var ap by remember { mutableStateOf("16.9") }

    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<FuelResult?>(null) }

    fun onCalculate() {
        error = null
        result = null

        val h = parseDouble(hp)
        val c = parseDouble(cp)
        val s = parseDouble(sp)
        val n = parseDouble(np)
        val o = parseDouble(op)
        val w = parseDouble(wp)
        val a = parseDouble(ap)

        if (listOf(h, c, s, n, o, w, a).any { it == null }) {
            error = "Заповни всі поля числами (можна з комою або крапкою)."
            return
        }

        val input = FuelInput(h!!, c!!, s!!, n!!, o!!, w!!, a!!)
        val sum = input.h + input.c + input.s + input.n + input.o + input.w + input.a

        if (input.w >= 100.0 || (100.0 - input.w) <= 0.0) {
            error = "Некоректна вологість W: має бути < 100."
            return
        }
        if (input.w + input.a >= 100.0 || (100.0 - input.w - input.a) <= 0.0) {
            error = "Некоректні W та A: W + A має бути < 100."
            return
        }
        // Легка перевірка суми (в навчальних даних інколи є округлення)
        if (abs(sum - 100.0) > 1.0) {
            error = "Увага: сума компонентів = ${format(sum)}% (очікується ~100%). Розрахунок виконано."
        }

        result = compute(input)
    }

    fun onResetToVariant7() {
        hp = "1.4"
        cp = "71.7"
        sp = "1.80"
        np = "0.80"
        op = "1.40"
        wp = "6.0"
        ap = "16.9"
        error = null
        result = null
    }
    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Калькулятор складу палива (робоча/суха/горюча маса)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Введи склад на робочу масу (%).", style = MaterialTheme.typography.bodyMedium)

            InputGrid(
                hp = hp, onHp = { hp = it },
                cp = cp, onCp = { cp = it },
                sp = sp, onSp = { sp = it },
                np = np, onNp = { np = it },
                op = op, onOp = { op = it },
                wp = wp, onWp = { wp = it },
                ap = ap, onAp = { ap = it }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { onCalculate() }) { Text("Розрахувати") }
                OutlinedButton(onClick = { onResetToVariant7() }) { Text("Скинути (варіант 7)") }
            }

            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error)
            }

            result?.let { r ->
                ResultCard(title = "Коефіцієнти переходу") {
                    Text("K₍РС₎ (робоча → суха) = ${format(r.kRs)}")
                    Text("K₍РГ₎ (робоча → горюча) = ${format(r.kRg)}")
                }

                ResultCard(title = "Склад сухої маси (%): Hᶜ, Cᶜ, Sᶜ, Nᶜ, Oᶜ, Aᶜ") {
                    Text("Hᶜ = ${format(r.dryH)}%")
                    Text("Cᶜ = ${format(r.dryC)}%")
                    Text("Sᶜ = ${format(r.dryS)}%")
                    Text("Nᶜ = ${format(r.dryN)}%")
                    Text("Oᶜ = ${format(r.dryO)}%")
                    Text("Aᶜ = ${format(r.dryA)}%")
                }

                ResultCard(title = "Склад горючої маси (%): Hᵍ, Cᵍ, Sᵍ, Nᵍ, Oᵍ") {
                    Text("Hᵍ = ${format(r.combH)}%")
                    Text("Cᵍ = ${format(r.combC)}%")
                    Text("Sᵍ = ${format(r.combS)}%")
                    Text("Nᵍ = ${format(r.combN)}%")
                    Text("Oᵍ = ${format(r.combO)}%")
                }

                ResultCard(title = "Нижча теплота згоряння (МДж/кг)") {
                    Text("Qʳ (робоча) = ${format(r.q_r)} МДж/кг")
                    Text("Qᵈ (суха) = ${format(r.q_d)} МДж/кг")
                    Text("Qᵈᵃᶠ (горюча) = ${format(r.q_daf)} МДж/кг")
                }
            }
        }

        // Футер (низ)
        FooterBar(
            current = Route.Page1,
            onNavigate = onNavigate
        )

    }

}
fun parseDouble(text: String): Double? {
    val normalized = text.trim().replace(',', '.')
    if (normalized.isEmpty()) return null
    return normalized.toDoubleOrNull()
}
@Composable
private fun InputGrid(
    hp: String, onHp: (String) -> Unit,
    cp: String, onCp: (String) -> Unit,
    sp: String, onSp: (String) -> Unit,
    np: String, onNp: (String) -> Unit,
    op: String, onOp: (String) -> Unit,
    wp: String, onWp: (String) -> Unit,
    ap: String, onAp: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField(label = "Hᵖ (%)", value = hp, onValue = onHp, modifier = Modifier.weight(1f))
            NumField(label = "Cᵖ (%)", value = cp, onValue = onCp, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField(label = "Sᵖ (%)", value = sp, onValue = onSp, modifier = Modifier.weight(1f))
            NumField(label = "Nᵖ (%)", value = np, onValue = onNp, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField(label = "Oᵖ (%)", value = op, onValue = onOp, modifier = Modifier.weight(1f))
            NumField(label = "Wᵖ (%)", value = wp, onValue = onWp, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField(label = "Aᵖ (%)", value = ap, onValue = onAp, modifier = Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
        }
    }
}
@Composable
private fun ResultCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
fun format(x: Double): String = "%,.4f".format(x).replace(',', ' ')