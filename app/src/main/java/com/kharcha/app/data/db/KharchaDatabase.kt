package com.kharcha.app.data.db
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kharcha.app.data.dao.AccountDao
import com.kharcha.app.data.dao.AttachmentDao
import com.kharcha.app.data.dao.CategoryDao
import com.kharcha.app.data.dao.TransactionDao
import com.kharcha.app.data.model.AccountEntity
import com.kharcha.app.data.model.AttachmentEntity
import com.kharcha.app.data.model.CategoryEntity
import com.kharcha.app.data.model.TransactionEntity
@Database(
entities = [
TransactionEntity::class,
CategoryEntity::class,
AccountEntity::class,
AttachmentEntity::class
],
version = 1,
exportSchema = true
)
@TypeConverters(Converters::class)
abstract class KharchaDatabase : RoomDatabase() {
abstract fun transactionDao(): TransactionDao
abstract fun categoryDao(): CategoryDao
abstract fun accountDao(): AccountDao
abstract fun attachmentDao(): AttachmentDao
}
