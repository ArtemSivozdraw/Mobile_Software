package com.sivozdraw.mobileSoftwarePr1.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sivozdraw.mobileSoftwarePr1.calculation.GroupCalc
import com.sivozdraw.mobileSoftwarePr1.calculation.ElectricalLoadLib
import com.sivozdraw.mobileSoftwarePr1.navigation.Route
import com.sivozdraw.mobileSoftwarePr1.screens.components.FooterBar

@Composable
fun Pr6(
    onNavigate : (Route) -> Unit
) {
    // Стан для змінних параметрів (Варіант користувача)
    // За замовчуванням значення з контрольного прикладу
    var grindingPn by remember { mutableStateOf("20.0") }     // Шліфувальний верстат Pn
    var polishingKv by remember { mutableStateOf("0.2") }     // Полірувальний верстат Kv (в прикладі 0.2, в варіантах інші)
    var sawTgPhi by remember { mutableStateOf("1.52") }       // Циркулярна пила tgPhi

    var shrResult by remember { mutableStateOf<GroupCalc?>(null) }
    var tpResult by remember { mutableStateOf<GroupCalc?>(null) }
    var calculated by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Калькулятор для розрахунку електричних навантажень об’єктів",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Параметри варіанту",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = grindingPn,
                        onValueChange = { grindingPn = it },
                        label = { Text("Шліф. верстат Pн (кВт)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = polishingKv,
                        onValueChange = { polishingKv = it },
                        label = { Text("Полір. верстат Kв") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sawTgPhi,
                        onValueChange = { sawTgPhi = it },
                        label = { Text("Цирк. пила tgφ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    try {
                        // 1. Отримуємо базовий список
                        val baseList = ElectricalLoadLib.getInitialEquipment()

                        // 2. Модифікуємо список згідно введених даних
                        val modifiedList = baseList.map { eq ->
                            when (eq.id) {
                                1 -> eq.copy(Pn = grindingPn.toDouble()) // Шліфувальний
                                6 -> eq.copy(Kv = polishingKv.toDouble()) // Полірувальний
                                4 -> eq.copy(tgPhi = sawTgPhi.toDouble()) // Пила
                                else -> eq
                            }
                        }

                        // 3. Розрахунок для кожного ЕП
                        val calcItems = modifiedList.map { ElectricalLoadLib.calculateEquipment(it) }

                        // 4. Розрахунок ШР1 (фільтруємо групу ШР1)
                        val shr1Items = calcItems.filter { it.equipment.group == "ШР1" }
                        shrResult = ElectricalLoadLib.calculateGroup(shr1Items, useTable25 = false)

                        // 5. Розрахунок ТП (всі прилади разом)
                        tpResult = ElectricalLoadLib.calculateGroup(calcItems, useTable25 = true)

                        calculated = true

                    } catch (e: Exception) {
                        // Handle error (e.g., parsing)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Розрахувати")
            }

            if (calculated) {
                Spacer(modifier = Modifier.height(16.dp))

                ResultCard(
                    title = "Результати для ШР1 (T₀=10 хв)",
                    data = shrResult
                )

                Spacer(modifier = Modifier.height(8.dp))

                ResultCard(
                    title = "Результати для ТП (В цілому, T₀=2.5 год)",
                    data = tpResult
                )
            }

            // Список обладнання (для довідки)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Склад обладнання:", style = MaterialTheme.typography.titleMedium)
            ElectricalLoadLib.getInitialEquipment().forEach {
                Text(
                    "${it.id}. ${it.name} (n=${it.n})",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
        FooterBar(
            current = Route.Page6,
            onNavigate = onNavigate
        )
    }

}

@Composable
fun ResultCard(title: String, data: GroupCalc?) {
    if (data == null) return

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            ResultRow("Коеф. використання (Кв)", "%.4f".format(data.Kv))
            ResultRow("Ефект. кількість ЕП (nₑ)", "${data.ne}")
            ResultRow("Розрахунковий коеф. (Kp)", "%.2f".format(data.Kp))
            ResultRow("Активне навант. (Pp)", "%.2f кВт".format(data.Pp))
            ResultRow("Реактивне навант. (Qp)", "%.2f квар".format(data.Qp))
            ResultRow("Повна потужність (Sp)", "%.2f кВ·А".format(data.Sp))
            ResultRow("Розрахунковий струм (Ip)", "%.2f А".format(data.Ip))
        }
    }
}

@Composable
fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}