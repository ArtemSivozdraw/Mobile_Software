package com.sivozdraw.mobileSoftwarePr1.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sivozdraw.mobileSoftwarePr1.calculation.ReliabilityParams
import com.sivozdraw.mobileSoftwarePr1.calculation.ReliabilityResult
import com.sivozdraw.mobileSoftwarePr1.calculation.LossResult
import com.sivozdraw.mobileSoftwarePr1.calculation.EnergyCalculatorLib
import com.sivozdraw.mobileSoftwarePr1.calculation.LossParams
import com.sivozdraw.mobileSoftwarePr1.navigation.Route
import com.sivozdraw.mobileSoftwarePr1.screens.components.FooterBar
@Composable
fun Pr5(
    onNavigate : (Route) -> Unit
) {
    val scrollState = rememberScrollState()

    // --- СТАН ДЛЯ ЗАВДАННЯ 1 (Надійність) ---
    // Значення за замовчуванням з Прикладу 3.1
    var plOmega by remember { mutableStateOf("0.007") } // на 1 км (у прикладі 0.07 на 10 км)
    var plLength by remember { mutableStateOf("10") }
    var plTv by remember { mutableStateOf("10") }

    var brHvOmega by remember { mutableStateOf("0.01") } // Елегазовий
    var brHvTv by remember { mutableStateOf("30") }

    var trOmega by remember { mutableStateOf("0.015") }
    var trTv by remember { mutableStateOf("100") }

    var brLvOmega by remember { mutableStateOf("0.02") } // Ввідний 10кВ
    var brLvTv by remember { mutableStateOf("15") }

    var connCount by remember { mutableStateOf("6") }
    var connOmega by remember { mutableStateOf("0.03") }
    var connTv by remember { mutableStateOf("2") }

    var sectBrOmega by remember { mutableStateOf("0.02") } // Секційний
    var maxPlanTime by remember { mutableStateOf("43") }   // Тмакс планове (год)

    var reliabilityResult by remember { mutableStateOf<ReliabilityResult?>(null) }

    // --- СТАН ДЛЯ ЗАВДАННЯ 2 (Збитки) ---
    // Значення за замовчуванням з Прикладу 3.2
    var lossOmega by remember { mutableStateOf("0.01") }
    var lossTv by remember { mutableStateOf("0.045") } // 45 * 10^-3 року
    var lossPm by remember { mutableStateOf("5120") }  // 5.12 * 10^3 кВт
    var lossTm by remember { mutableStateOf("6451") }
    var lossKp by remember { mutableStateOf("0.004") } // 4 * 10^-3 року
    var lossZa by remember { mutableStateOf("23.6") }
    var lossZp by remember { mutableStateOf("17.6") }

    var lossResult by remember { mutableStateOf<LossResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(scrollState)
                .weight(1f)) {

            Text(
                "Калькулятор для порівняння надійності одноколової та двоколової систем електропередачі",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // === КАРТКА ЗАВДАННЯ 1 ===
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Завдання 1: Порівняння надійності", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Елементи системи:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    InputRow("ПЛ-110 кВ: w (1/рік*км)", plOmega, "L (км)", plLength) { plOmega = it; plLength = it } // Note: callback logic below
                    // Custom inputs for layout
                    Row(Modifier.fillMaxWidth()) {
                        OutlinedTextField(value = plOmega, onValueChange = { plOmega = it }, label = { Text("w (ПЛ 1/км)") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(value = plLength, onValueChange = { plLength = it }, label = { Text("L (км)") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(value = plTv, onValueChange = { plTv = it }, label = { Text("t_в (год)") }, modifier = Modifier.weight(1f))
                    }

                    InputSingle("Вимикач 110 кВ: w", brHvOmega, "t_в (год)", brHvTv) { a, b -> brHvOmega = a; brHvTv = b }
                    InputSingle("Трансформатор: w", trOmega, "t_в (год)", trTv) { a, b -> trOmega = a; trTv = b }
                    InputSingle("Вимикач 10 кВ: w", brLvOmega, "t_в (год)", brLvTv) { a, b -> brLvOmega = a; brLvTv = b }

                    Text("Приєднання 10 кВ:", modifier = Modifier.padding(top = 4.dp))
                    Row(Modifier.fillMaxWidth()) {
                        OutlinedTextField(value = connCount, onValueChange = { connCount = it }, label = { Text("К-сть") }, modifier = Modifier.weight(0.8f))
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(value = connOmega, onValueChange = { connOmega = it }, label = { Text("w") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(value = connTv, onValueChange = { connTv = it }, label = { Text("t_в") }, modifier = Modifier.weight(1f))
                    }

                    InputSingle("Секційний вим.: w", sectBrOmega, "T_план (год)", maxPlanTime) { a, b -> sectBrOmega = a; maxPlanTime = b }

                    Button(
                        onClick = {
                            try {
                                val params = ReliabilityParams(
                                    plLength = plLength.toDouble(),
                                    plOmega0 = plOmega.toDouble(),
                                    plTv = plTv.toDouble(),
                                    breakerHvOmega = brHvOmega.toDouble(),
                                    breakerHvTv = brHvTv.toDouble(),
                                    transformerOmega = trOmega.toDouble(),
                                    transformerTv = trTv.toDouble(),
                                    breakerLvOmega = brLvOmega.toDouble(),
                                    breakerLvTv = brLvTv.toDouble(),
                                    connectionsCount = connCount.toInt(),
                                    connectionOmega = connOmega.toDouble(),
                                    connectionTv = connTv.toDouble(),
                                    maxPlannedDowntime = maxPlanTime.toDouble(),
                                    sectionBreakerOmega = sectBrOmega.toDouble()
                                )
                                reliabilityResult = EnergyCalculatorLib.calculateReliability(params)
                            } catch (e: Exception) { /* Ignore parsing errors */ }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text("Розрахувати надійність")
                    }

                    reliabilityResult?.let { res ->
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Text("Результати:", fontWeight = FontWeight.Bold)
                        Text("Одноколова (w_oc): ${"%.4f".format(res.wOc)} рік⁻¹")
                        Text("Час відн. (t_v.oc): ${"%.2f".format(res.tvOc)} год")
                        Text("Коеф. авар. (k_a.oc): ${"%.5f".format(res.kaOc)}")
                        Text("Коеф. план. (k_p.oc): ${"%.5f".format(res.kpOc)}")
                        Text("Двоколова (w_dk): ${"%.6f".format(res.wDk)} рік⁻¹")
                        Text("З секційним (w_dc): ${"%.4f".format(res.wDc)} рік⁻¹")
                    }
                }
            }

            // === КАРТКА ЗАВДАННЯ 2 ===
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Завдання 2: Розрахунок збитків", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    InputSingle("Частота відмов w", lossOmega, "t_в (рік)", lossTv) { a, b -> lossOmega = a; lossTv = b }
                    InputSingle("Потужність Pm (кВт)", lossPm, "Tm (год)", lossTm) { a, b -> lossPm = a; lossTm = b }

                    OutlinedTextField(
                        value = lossKp,
                        onValueChange = { lossKp = it },
                        label = { Text("k_p (план. простій, рік)") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    InputSingle("Збитки авар. (грн/кВт)", lossZa, "Збитки план.", lossZp) { a, b -> lossZa = a; lossZp = b }

                    Button(
                        onClick = {
                            try {
                                val params = LossParams(
                                    omega = lossOmega.toDouble(),
                                    tv = lossTv.toDouble(),
                                    pm = lossPm.toDouble(),
                                    tm = lossTm.toDouble(),
                                    kp = lossKp.toDouble(),
                                    zPerA = lossZa.toDouble(),
                                    zPerP = lossZp.toDouble()
                                )
                                lossResult = EnergyCalculatorLib.calculateLosses(params)
                            } catch (e: Exception) { /* Ignore */ }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text("Розрахувати збитки")
                    }

                    lossResult?.let { res ->
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Text("Результати:", fontWeight = FontWeight.Bold)
                        Text("Недовід. авар. (W_a): ${"%.2f".format(res.mwNedA)} кВт·год")
                        Text("Недовід. план. (W_p): ${"%.2f".format(res.mwNedP)} кВт·год")
                        Text("Збитки (M_z): ${"%.2f".format(res.mZPer)} грн")
                    }
                }
            }
        }
        FooterBar(
            current = Route.Page5,
            onNavigate = onNavigate
        )

    }
}


// Допоміжні функції UI для зменшення дублювання коду
@Composable
fun InputRow(label1: String, val1: String, label2: String, val2: String, onUpdate: (String) -> Unit) {
    // This is just a placeholder signature to separate logic, mostly customized inline above
}

@Composable
fun InputSingle(label1: String, val1: String, label2: String, val2: String, onUpdate: (String, String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        OutlinedTextField(
            value = val1,
            onValueChange = { onUpdate(it, val2) },
            label = { Text(label1) },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = val2,
            onValueChange = { onUpdate(val1, it) },
            label = { Text(label2) },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}