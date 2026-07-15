package com.example.citamed.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import java.util.UUID

@Entity(
    tableName = "password_reset_codes",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuario_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PasswordResetCode(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val usuario_id: String,
    val codigo: String,
    val expira_en: Long,
    val usado: Boolean = false,
    val created_at: Long = System.currentTimeMillis()
)