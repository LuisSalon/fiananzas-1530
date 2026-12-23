package com.finanzas1530.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {
    @Query("SELECT * FROM movimientos ORDER BY fechaMillis DESC")
    fun observarTodos(): Flow<List<MovimientoEntity>>

    @Insert
    suspend fun insertar(item: MovimientoEntity)

    @Update
    suspend fun actualizar(item: MovimientoEntity)
}
