package com.bernacelik.altinimsahtemi1.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    // En yeni kayıt en üstte görünsün diye id'ye göre azalan sırada listeliyoruz
    @Query("SELECT * FROM records ORDER BY id DESC")
    fun getAll(): Flow<List<RecordEntity>>

    @Insert
    suspend fun insert(record: RecordEntity)

    @Delete
    suspend fun delete(record: RecordEntity)

    @Query("DELETE FROM records WHERE id = :recordId")
    suspend fun deleteById(recordId: Int)
}
