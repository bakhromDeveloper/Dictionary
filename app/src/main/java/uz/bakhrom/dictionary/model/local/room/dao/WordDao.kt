package uz.bakhrom.dictionary.model.local.room.dao

import androidx.room.Dao
import androidx.room.Query
import uz.bakhrom.dictionary.model.local.room.entity.WordEntity

@Dao
interface WordDao : BaseDao<WordEntity> {

    @Query("SELECT * FROM dictionary")
    fun getAllWords(): List<WordEntity>

    @Query("SELECT COUNT(*) FROM dictionary")
    fun count(): Int

    @Query("SELECT * FROM dictionary WHERE id = :id")
    fun getWord(id: Int): WordEntity?

    /** Words whose English or Uzbek side starts with [query]; English matches come first. */
    @Query(
        "SELECT * FROM dictionary WHERE english LIKE :query || '%' OR uzbek LIKE :query || '%' " +
            "ORDER BY (english LIKE :query || '%') DESC, english COLLATE NOCASE"
    )
    fun search(query: String): List<WordEntity>

    @Query("SELECT * FROM dictionary WHERE is_favourite = 1 ORDER BY english COLLATE NOCASE")
    fun favorites(): List<WordEntity>

    /** Other meanings of [word] and the words that start with it. */
    @Query(
        "SELECT * FROM dictionary WHERE english LIKE :word || '%' AND id != :exceptId " +
            "ORDER BY english COLLATE NOCASE LIMIT 30"
    )
    fun similar(word: String, exceptId: Int): List<WordEntity>

    @Query("UPDATE dictionary SET is_favourite = :favorite WHERE id = :id")
    fun updateFav(id: Int, favorite: Int)
}
