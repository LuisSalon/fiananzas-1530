package com.finanzas1530.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movimientos")
data class MovimientoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val monto: Double,
    val tipo: String,          // "INGRESO", "GASTO", "AHORRO"
    val subtipo: String,       // "FIJO", "VARIABLE", "META"
    val quincena: Int,         // 15 o 30
    val pagado: Boolean = true,
    val fechaMillis: Long = System.currentTimeMillis()
)
