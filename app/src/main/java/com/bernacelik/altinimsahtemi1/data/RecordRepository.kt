package com.bernacelik.altinimsahtemi1.data

import com.bernacelik.altinimsahtemi1.data.local.RecordDao
import com.bernacelik.altinimsahtemi1.data.local.toRecordEntity
import com.bernacelik.altinimsahtemi1.data.local.toRecordItem
import com.bernacelik.altinimsahtemi1.ui.screens.RecordItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * ViewModel'in Room/Dao detaylarını bilmesine gerek kalmadan kayıt verisine
 * erişebilmesi için ince bir soyutlama katmanı. Entity <-> UI modeli (RecordItem)
 * dönüşümü burada yapılır.
 */
class RecordRepository(private val recordDao: RecordDao) {

    val allRecords: Flow<List<RecordItem>> =
        recordDao.getAll().map { entities -> entities.map { it.toRecordItem() } }

    suspend fun addRecord(record: RecordItem) {
        recordDao.insert(record.toRecordEntity())
    }

    suspend fun deleteRecord(record: RecordItem) {
        recordDao.delete(record.toRecordEntity())
    }
}
