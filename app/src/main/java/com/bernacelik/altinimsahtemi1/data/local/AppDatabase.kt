package com.bernacelik.altinimsahtemi1.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// version 2: RecordEntity'ye audioFilePath alanı eklendi (kayıt oynatma özelliği için)
@Database(entities = [RecordEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun recordDao(): RecordDao

    companion object {
        private const val DATABASE_NAME = "altinim_sahtemi_database"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Uygulama boyunca tek bir veritabanı bağlantısı kullanılır (Singleton);
        // @Volatile + synchronized, birden fazla thread aynı anda ilk erişimi yaptığında çift instance oluşmasını engeller.
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    // Uygulama henüz geliştirme aşamasında (yayınlanmış kullanıcı verisi yok);
                    // gerçek bir migration yazmak yerine şema değiştiğinde veritabanını sıfırlamak yeterli
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
