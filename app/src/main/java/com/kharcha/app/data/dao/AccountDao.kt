package com.kharcha.app.data.dao
import androidx.room.*
import com.kharcha.app.data.model.AccountEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface AccountDao {
@Insert(onConflict = OnConflictStrategy.REPLACE)
suspend fun insert(account: AccountEntity): Long
@Update
suspend fun update(account: AccountEntity)
@Delete
suspend fun delete(account: AccountEntity)
@Query("SELECT * FROM accounts")
fun getAllAccounts(): Flow<List<AccountEntity>>
@Query("SELECT * FROM accounts WHERE id = :id")
suspend fun getById(id: Long): AccountEntity?
}