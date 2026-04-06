package com.alex.iscrypto.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.alex.iscrypto.data.model.TickerEntity
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
    entities = [TickerEntity::class],
    version = 1,
    exportSchema = true
)
abstract class CryptoDatabase : RoomDatabase() {

    abstract fun tickerDao(): TickerDao

    companion object {
        fun create(context: Context, passphrase: ByteArray): CryptoDatabase {
            return Room.databaseBuilder(
                context,
                CryptoDatabase::class.java,
                "crypto.db"
            )
                .openHelperFactory(SupportOpenHelperFactory(passphrase))
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}