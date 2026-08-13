package com.bernacelik.altinimsahtemi1.data.local

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bernacelik.altinimsahtemi1.ui.screens.RecordItem

/**
 * RecordItem UI modelinin Room tablosundaki karşılığı.
 * Compose'a özgü [Color] tipi Room tarafından doğrudan saklanamadığı için
 * burada paketlenmiş bir ARGB [Int] (colorArgb) olarak tutulur; dönüşüm
 * [toRecordItem] ve [RecordItem.toRecordEntity] uzantı fonksiyonlarında yapılır.
 */
@Entity(tableName = "records")
data class RecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val material: String,
    val objectType: String,
    val time: String,
    val details: String,
    val colorArgb: Int,
    val dateGroup: String,
    val audioFilePath: String? = null, // Kaydın .m4a dosyasının tam yolu; oynatma (AudioPlayerManager) için kullanılır
    val remoteAudioUrl: String? = null, // Firebase Storage'daki uzak ses dosyası URL'si
    val isSynced: Boolean = false       // Sunucuya yedeklenip yedeklenmediği bilgisi
)

fun RecordEntity.toRecordItem(): RecordItem = RecordItem(
    id = id,
    material = material,
    objectType = objectType,
    time = time,
    details = details,
    color = Color(colorArgb),
    dateGroup = dateGroup,
    audioFilePath = audioFilePath,
    remoteAudioUrl = remoteAudioUrl,
    isSynced = isSynced
)

fun RecordItem.toRecordEntity(): RecordEntity = RecordEntity(
    id = id,
    material = material,
    objectType = objectType,
    time = time,
    details = details,
    colorArgb = color.toArgb(),
    dateGroup = dateGroup,
    audioFilePath = audioFilePath,
    remoteAudioUrl = remoteAudioUrl,
    isSynced = isSynced
)
