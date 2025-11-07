package com.example.kharcha.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing an expense category.
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val isDefault: Boolean = false
)
