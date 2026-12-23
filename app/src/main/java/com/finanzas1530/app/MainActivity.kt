package com.finanzas1530.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finanzas1530.app.data.local.AppDatabase
import com.finanzas1530.app.data.local.MovimientoEntity
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AppDatabase.getInstance(this).movimientoDao()

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                FinanzasApp(
                    movimientosFlow = dao.observarTodos(),
                    onGuardar = { item -> dao.insertar(item) },
                    onMarcarPagado = { item -> dao.actualizar(item.copy(pagado = true)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanzasApp(
    movimientosFlow: kotlinx.coroutines.flow.Flow<List<MovimientoEntity>>,
    onGuardar: suspend (MovimientoEntity) -> Unit,
    onMarcarPagado: suspend (MovimientoEntity) -> Unit
) {
    val movimientos by movimientosFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var mostrarSheet by remember { mutableStateOf(false) }

    val hoy = remember { LocalDate.now() }
    val quincenaActual = if (hoy.dayOfMonth < 15 || hoy.dayOfMonth >= 30) 30 else 15

    val ingresos = movimientos.filter { it.tipo == "INGRESO" && it.pagado }.sumOf { it.monto }
    val fijosPagados = movimientos.filter { it.tipo == "GASTO" && it.subtipo == "FIJO" && it.pagado }.sumOf { it.monto }
    val variables = movimientos.filter { it.tipo == "GASTO" && it.subtipo == "VARIABLE" && it.pagado }.sumOf { it.monto }
    val ahorros = movimientos.filter { it.tipo == "AHORRO" && it.pagado }.sumOf { it.monto }
    val pendientes = movimientos.filter { !it.pagado }
    val totalPendientes = pendientes.sumOf { it.monto }
    val disponible = ingresos - fijosPagados - variables - ahorros - totalPendientes

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar movimiento")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Finanzas 15/30", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Quincena activa: día $quincenaActual", color = MaterialTheme.colorScheme.primary)
            }

            item {
                Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Disponible real", fontSize = 13.sp)
                        Text(formatMonto(disponible), fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Ingresos: ${formatMonto(ingresos)} • Fijos: ${formatMonto(fijosPagados)} • Var: ${formatMonto(variables)}",
                            fontSize = 12.sp
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Ahorros", fontSize = 12.sp)
                            Text(formatMonto(ahorros), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Pendientes (${pendientes.size})", fontSize = 12.sp)
                            Text(formatMonto(totalPendientes), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (pendientes.isNotEmpty()) {
                item {
                    Text("Pagos pendientes", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                items(pendientes, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.titulo, fontWeight = FontWeight.Medium)
                                Text("Quincena ${item.quincena} • ${formatMonto(item.monto)}", fontSize = 12.sp)
                            }
                            IconButton(onClick = { scope.launch { onMarcarPagado(item) } }) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Marcar pagado")
                            }
                        }
                    }
                }
            }

            item {
                Text("Historial reciente", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            items(movimientos.take(20), key = { "hist_${it.id}" }) { item ->
                ListItem(
                    headlineContent = { Text(item.titulo) },
                    supportingContent = { Text("${item.tipo} • ${item.subtipo} • Q${item.quincena}") },
                    trailingContent = {
                        val signo = if (item.tipo == "INGRESO") "+" else "-"
                        Text("$signo${formatMonto(item.monto)}", fontWeight = FontWeight.SemiBold)
                    }
                )
            }
        }

        if (mostrarSheet) {
            ModalBottomSheet(onDismissRequest = { mostrarSheet = false }) {
                NuevoMovimientoSheet(
                    quincenaDefault = quincenaActual,
                    onSave = { nuevo ->
                        scope.launch {
                            onGuardar(nuevo)
                            mostrarSheet = false
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun NuevoMovimientoSheet(
    quincenaDefault: Int,
    onSave: (MovimientoEntity) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var montoTexto by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("GASTO") }
    var subtipo by remember { mutableStateOf("VARIABLE") }
    var quincena by remember { mutableStateOf(quincenaDefault) }
    var pendiente by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Nuevo registro", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Concepto (ej. Nómina 15, Mercado)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = montoTexto,
            onValueChange = { montoTexto = it },
            label = { Text("Monto") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("INGRESO", "GASTO", "AHORRO").forEach { opcion ->
                FilterChip(
                    selected = tipo == opcion,
                    onClick = {
                        tipo = opcion
                        if (opcion == "INGRESO") pendiente = false
                    },
                    label = { Text(opcion) }
                )
            }
        }

        if (tipo == "GASTO") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("FIJO", "VARIABLE").forEach { sub ->
                    FilterChip(
                        selected = subtipo == sub,
                        onClick = { subtipo = sub },
                        label = { Text(sub) }
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(15, 30).forEach { q ->
                FilterChip(
                    selected = quincena == q,
                    onClick = { quincena = q },
                    label = { Text("Q$q") }
                )
            }
            if (tipo != "INGRESO") {
                Spacer(Modifier.width(8.dp))
                FilterChip(
                    selected = pendiente,
                    onClick = { pendiente = !pendiente },
                    label = { Text("Pendiente") }
                )
            }
        }

        Button(
            onClick = {
                val monto = montoTexto.replace(",", ".").toDoubleOrNull() ?: return@Button
                val limpio = titulo.trim().ifEmpty { tipo }
                onSave(
                    MovimientoEntity(
                        titulo = limpio,
                        monto = monto,
                        tipo = tipo,
                        subtipo = if (tipo == "GASTO") subtipo else "GENERAL",
                        quincena = quincena,
                        pagado = !pendiente
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun formatMonto(valor: Double): String =
    String.format(Locale.US, "$%.2f", valor)
