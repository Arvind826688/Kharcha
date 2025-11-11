package com.kharcha.app.data.database

import androidx.room.TypeConverter
import com.kharcha.app.data.entity.AccountType
import com.kharcha.app.data.entity.RecurrenceType
import com.kharcha.app.data.entity.TransactionType

class Converters {

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromRecurrenceType(value: RecurrenceType?): String? = value?.name

    @TypeConverter
    fun toRecurrenceType(value: String?): RecurrenceType? =
        value?.let { RecurrenceType.valueOf(it) }

    @TypeConverter
    fun fromAccountType(value: AccountType): String = value.name

    @TypeConverter
    fun toAccountType(value: String): AccountType = AccountType.valueOf(value)
}
