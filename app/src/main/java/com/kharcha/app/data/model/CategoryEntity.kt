package com.kharcha.app.data.model
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(
tableName = "categories",
indices = [Index(value = ["name", "type"], unique = true)]
)
data class CategoryEntity(
@PrimaryKey(autoGenerate = true)
val id: Long = 0,
val name: String,
val type: TransactionType,
val icon: String? = null,
val color: String? = null,
val isDefault: Boolean = false
)
