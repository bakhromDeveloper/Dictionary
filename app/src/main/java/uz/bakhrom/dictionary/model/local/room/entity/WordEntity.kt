package uz.bakhrom.dictionary.model.local.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dictionary")
data class WordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val english: String?,
    val type: String?,
    val transcript: String?,
    val uzbek: String?,
    val countable: String?,
    @ColumnInfo("is_favourite")
    val isFavourite: Int?
) {
    val favorite: Boolean get() = isFavourite == 1

    fun toggled(): WordEntity = copy(isFavourite = if (favorite) 0 else 1)
}
