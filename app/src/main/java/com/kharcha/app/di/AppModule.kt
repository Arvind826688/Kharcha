package com.kharcha.app.di
import android.content.Context
import androidx.room.Room
import com.kharcha.app.data.dao.AccountDao
import com.kharcha.app.data.dao.AttachmentDao
import com.kharcha.app.data.dao.CategoryDao
import com.kharcha.app.data.dao.TransactionDao
import com.kharcha.app.data.db.KharchaDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
@Provides
@Singleton
fun provideDatabase(@ApplicationContext context: Context): KharchaDatabase {
return Room.databaseBuilder(
context,
KharchaDatabase::class.java,
"kharcha_database"
)
.fallbackToDestructiveMigration()
.build()
}
@Provides
fun provideTransactionDao(database: KharchaDatabase): TransactionDao =
database.transactionDao()
@Provides
fun provideCategoryDao(database: KharchaDatabase): CategoryDao =
database.categoryDao()
@Provides
fun provideAccountDao(database: KharchaDatabase): AccountDao =
database.accountDao()
@Provides
fun provideAttachmentDao(database: KharchaDatabase): AttachmentDao =
database.attachmentDao()
}