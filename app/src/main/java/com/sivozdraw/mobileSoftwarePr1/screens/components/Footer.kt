package com.sivozdraw.mobileSoftwarePr1.screens.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sivozdraw.mobileSoftwarePr1.navigation.Route

@Composable
fun FooterBar(
    current: Route,
    onNavigate: (Route) -> Unit
) {
    val items = listOf(
        Route.Page1 to "Pr 1",
        Route.Page2 to "Pr 2",
        Route.Page3 to "Pr 3",
        Route.Page4 to "Pr 4",
        Route.Page5 to "Pr 5",
        Route.Page6 to "Pr 6"
    )

    Surface(shadowElevation = 6.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            items.forEach { (route, label) ->
                val selected = (route == current)

                val colors = if (selected) {
                    ButtonDefaults.filledTonalButtonColors()
                } else {
                    ButtonDefaults.textButtonColors()
                }

                TextButton(
                    onClick = { onNavigate(route) },
                    modifier = Modifier
                        .weight(1f)        // ✅ рівні кнопки
                        .fillMaxHeight(),
                    colors = colors
                ) {
                    Text(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}