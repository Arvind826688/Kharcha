package com.kharcha.app.data.dao
import androidx.room.*
import com.kharcha.app.data.model.AttachmentEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface AttachmentDao {
@Insert
suspend fun insert(attachment: AttachmentEntity): Long
@Delete
suspend fun delete(attachment: AttachmentEntity)
@Query("SELECT * FROM attachments WHERE transactionId = :transactionId")
fun getAttachmentsByTransaction(transactionId: Long): Flow<List<AttachmentEntity>>
}