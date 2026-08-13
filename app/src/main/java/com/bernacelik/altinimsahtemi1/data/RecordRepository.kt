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

    suspend fun addRecord(record: RecordItem): Int {
        return recordDao.insert(record.toRecordEntity()).toInt()
    }

    suspend fun deleteRecord(record: RecordItem) {
        recordDao.delete(record.toRecordEntity())
    }

    suspend fun getRecordById(id: Int): RecordItem? {
        return recordDao.getById(id)?.toRecordItem()
    }

    suspend fun getUnsyncedRecords(): List<RecordItem> {
        return recordDao.getUnsyncedRecords().map { it.toRecordItem() }
    }

    suspend fun updateSyncStatus(id: Int, isSynced: Boolean, remoteAudioUrl: String?) {
        recordDao.updateSyncStatus(id, isSynced, remoteAudioUrl)
    }

    suspend fun clearAll() {
        recordDao.clearAll()
    }
}
