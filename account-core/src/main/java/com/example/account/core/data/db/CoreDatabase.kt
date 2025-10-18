package com.example.account.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.account.core.data.model.AccountEntity
import com.example.account.core.data.model.ContactEntity
import com.example.account.core.data.model.Converters
import com.example.account.core.data.model.DomainTokenEntity

@Database(
    entities = [AccountEntity::class, DomainTokenEntity::class, ContactEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CoreDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun domainTokenDao(): DomainTokenDao
    abstract fun contactDao(): ContactDao
}
