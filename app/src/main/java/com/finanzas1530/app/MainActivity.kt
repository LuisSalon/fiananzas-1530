package com.finanzas1530.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DashboardInicial()
                }
            }
        }
    }
}

@Composable
fun DashboardInicial() {
    val hoy = remember { LocalDate.now() }
    val esPrimeraQuincena = hoy.dayOfMonth < 15 || hoy.dayOfMonth >= 30
    val etiquetaCiclo = if (esPrimeraQuincena) "Ciclo del 30 (Q1)" else "Ciclo del 15 (Q2)"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Finanzas 15/30",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Activo: $etiquetaCiclo",
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Disponible de la quincena", fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("$0.00", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Fijos: $0.00  •  Variables: $0.00", fontSize = 13.sp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ahorros", fontSize = 13.sp)
                    Text("$0.00", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pendientes", fontSize = 13.sp)
                    Text("0 pagos", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
