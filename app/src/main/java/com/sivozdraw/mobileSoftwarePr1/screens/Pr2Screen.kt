package com.sivozdraw.mobileSoftwarePr1.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import  com.sivozdraw.mobileSoftwarePr1.calculation.*
import com.sivozdraw.mobileSoftwarePr1.navigation.Route
import com.sivozdraw.mobileSoftwarePr1.screens.components.*

@Composable
fun Pr2(
    onNavigate : (Route) -> Unit
) {
    // ===== Варіант 7 з табл. 2.4 =====
    val variant7 = remember {
        VariantFuel(
            coalT = 466020.76,
            oilT  = 156836.79,
            gasM3 = 175979.49
        )
    }

    // ===== Параметри установки з умови =====
    var etaZu by remember { mutableStateOf("0.985") }  // електрофільтр, ηзу=0.985
    var kTvS by remember { mutableStateOf("0") }       // сорбенту немає

    // ===== Вугілля (з умови/контролю) =====
    var coalB by remember { mutableStateOf(variant7.coalT.toString()) }
    var coalQr by remember { mutableStateOf("20.47") }
    var coalAr by remember { mutableStateOf("25.20") }
    var coalGvin by remember { mutableStateOf("1.5") }
    var coalAvin by remember { mutableStateOf("0.80") } // рідке шлаковидалення

    // ===== Мазут (перераховано до робочої маси) =====
    var oilB by remember { mutableStateOf(variant7.oilT.toString()) }
    var oilQr by remember { mutableStateOf("39.53") }   // ≈ 40.40*(100-2-0.147)/100
    var oilAr by remember { mutableStateOf("0.147") }   // 0.15*(100-2)/100
    var oilGvin by remember { mutableStateOf("0") }
    var oilAvin by remember { mutableStateOf("1.00") }

    // ===== Газ (для твердих частинок 0) =====
    var gasV by remember { mutableStateOf(variant7.gasM3.toString()) }
    var gasQrVol by remember { mutableStateOf("33.08") } // є в умові, але E=0

    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<ResultAll?>(null) }

    fun parseD(s: String): Double? = s.trim().replace(',', '.').toDoubleOrNull()

    fun resetVariant7() {
        coalB = variant7.coalT.toString()
        oilB  = variant7.oilT.toString()
        gasV  = variant7.gasM3.toString()
        result = null
        error = null
    }

    fun calculate() {
        error = null
        result = null

        val eta = parseD(etaZu) ?: run { error = "ηзу: введи число"; return }
        val kS  = parseD(kTvS)  ?: run { error = "kтвS: введи число"; return }

        val cB  = parseD(coalB) ?: run { error = "Вугілля (т): введи число"; return }
        val cQr = parseD(coalQr)?: run { error = "Qr вугілля: введи число"; return }
        val cAr = parseD(coalAr)?: run { error = "Ar вугілля: введи число"; return }
        val cGv = parseD(coalGvin)?: run { error = "Гвин вугілля: введи число"; return }
        val cAv = parseD(coalAvin)?: run { error = "aвин вугілля: введи число"; return }

        val oB  = parseD(oilB)  ?: run { error = "Мазут (т): введи число"; return }
        val oQr = parseD(oilQr) ?: run { error = "Qr мазут: введи число"; return }
        val oAr = parseD(oilAr) ?: run { error = "Ar мазут: введи число"; return }
        val oGv = parseD(oilGvin)?: run { error = "Гвин мазут: введи число"; return }
        val oAv = parseD(oilAvin)?: run { error = "aвин мазут: введи число"; return }

        val gV  = parseD(gasV) ?: run { error = "Газ (м³): введи число"; return }
        val gQr = parseD(gasQrVol) ?: run { error = "Qr газу: введи число"; return }

        if (eta !in 0.0..1.0) { error = "ηзу має бути в межах 0..1"; return }
        if (cGv >= 100.0 || oGv >= 100.0) { error = "Гвин має бути < 100"; return }
        if (cB < 0 || oB < 0 || gV < 0) { error = "Витрати мають бути ≥ 0"; return }

        result = EmissionsCalculator.calculate(
            coal = InputsCoal(cB, cQr, cAr, cGv, cAv),
            oil  = InputsOil(oB, oQr, oAr, oGv, oAv),
            gas  = InputsGas(gV, gQr),
            etaZu = eta,
            kTvS_gGJ = kS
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
                "Калькулятор для розрахунку валових викидів шкідливих речовин у вигляді суспендованих твердих частинок",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Параметри установки", style = MaterialTheme.typography.titleMedium)
                    NumField("ηзу", etaZu, { etaZu = it })
                    NumField("kтвS (якщо немає — 0), г/ГДж", kTvS, { kTvS = it })
                }
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Обсяги палива (табл. 2.4, варіант 7)", style = MaterialTheme.typography.titleMedium)
                    NumField("Вугілля, т", coalB, { coalB = it })
                    NumField("Мазут, т", oilB, { oilB = it })
                    NumField("Газ, м³", gasV, { gasV = it })

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { calculate() }) { Text("Розрахувати") }
                        OutlinedButton(onClick = { resetVariant7() }) {
                            Text("Скинути (7)")
                        }
                    }
                }
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Вугілля (для формули 2.2)", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumField(label = "Qr, МДж/кг", value = coalQr, onValue = { coalQr = it }, modifier = Modifier.weight(1f))
                        NumField(label = "Ar, %", value = coalAr, onValue = { coalAr = it }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumField(label = "Гвин, %", value = coalGvin, onValue = { coalGvin = it }, modifier = Modifier.weight(1f))
                        NumField(label = "aвин", value = coalAvin, onValue = { coalAvin = it }, modifier = Modifier.weight(1f))
                    }
                }
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Мазут (для формули 2.2)", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumField(label = "Qr, МДж/кг (робоча)", value = oilQr, onValue = { oilQr = it }, modifier = Modifier.weight(1f))
                        NumField(label = "Ar, % (робоча)", value = oilAr, onValue = { oilAr = it }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumField(label = "Гвин, %", value = oilGvin, onValue = { oilGvin = it }, modifier = Modifier.weight(1f))
                        NumField(label = "aвин", value = oilAvin, onValue = { oilAvin = it }, modifier = Modifier.weight(1f))
                    }
                    Text(
                        "Підказка: Ar(робоча)≈0.147%, Qr(робоча)≈39.53 МДж/кг (приведено з даних методички).",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Природний газ", style = MaterialTheme.typography.titleMedium)
                    NumField("Qr, МДж/м³ (для довідки)", gasQrVol, { gasQrVol = it })
                    Text("Для газу тверді частинки відсутні → kтв=0, E=0.", style = MaterialTheme.typography.bodySmall)
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            result?.let { r ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Результати", style = MaterialTheme.typography.titleMedium)

                        Text("Вугілля: kтв = ${fmt(r.coal.k_gGJ)} г/ГДж,  E = ${fmt(r.coal.E_t)} т")
                        Text("Мазут:   kтв = ${fmt(r.oil.k_gGJ)} г/ГДж,  E = ${fmt(r.oil.E_t)} т")
                        Text("Газ:     kтв = ${fmt(r.gas.k_gGJ)} г/ГДж,  E = ${fmt(r.gas.E_t)} т")

                        Divider()
                        Text("ΣE = ${fmt(r.totalE_t)} т", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        FooterBar(
            current = Route.Page2,
            onNavigate = onNavigate
        )
    }
}


private fun fmt(x: Double): String = "%,.4f".format(x).replace(',', ' ')