package com.alex.iscrypto.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.alex.iscrypto.data.model.TickerEntity
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [TickerEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CryptoDatabase : RoomDatabase() {

    abstract fun tickerDao(): TickerDao

    companion object {
        fun create(context: Context, passphrase: ByteArray): CryptoDatabase {
            val factory = SupportFactory(
                SQLiteDatabase.getBytes(
                    passphrase.toString(Charsets.UTF_8).toCharArray()
                )
            )
            return Room.databaseBuilder(
                context,
                CryptoDatabase::class.java,
                "crypto.db"
            )
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}