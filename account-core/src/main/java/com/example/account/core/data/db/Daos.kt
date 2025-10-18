package com.example.account.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.account.core.data.model.AccountEntity
import com.example.account.core.data.model.ContactEntity
import com.example.account.core.data.model.DomainTokenEntity

@Dao
interface AccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: AccountEntity): Long

    @Query("SELECT * FROM accounts WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): AccountEntity?

    @Query("DELETE FROM accounts WHERE username = :username")
    suspend fun deleteByUsername(username: String)
}

@Dao
interface DomainTokenDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(token: DomainTokenEntity)

    @Query("SELECT * FROM domain_tokens WHERE accountId = :accountId AND domain = :domain LIMIT 1")
    suspend fun get(accountId: Long, domain: String): DomainTokenEntity?

    @Query("DELETE FROM domain_tokens WHERE accountId = :accountId")
    suspend fun deleteForAccount(accountId: Long)
}

@Dao
interface ContactDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(contacts: List<ContactEntity>): List<Long>

    @Query("SELECT * FROM contacts WHERE accountId = :accountId ORDER BY name ASC")
    suspend fun getForAccount(accountId: Long): List<ContactEntity>

    @Query("DELETE FROM contacts WHERE accountId = :accountId")
    suspend fun deleteForAccount(accountId: Long)
}
