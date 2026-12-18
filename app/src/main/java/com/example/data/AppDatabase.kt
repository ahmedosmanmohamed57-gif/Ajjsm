package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "reply_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryKey: String,
    val text: String,
    val promptPreview: String,
    val levelKey: String,
    val isSample: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isUser: Boolean,
    val text: String,
    val imageUri: String? = null,
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface HistoryDao {
    @Query("SELECT * FROM reply_history ORDER BY createdAt DESC LIMIT 60")
    fun observeAll(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: HistoryEntity)

    @Query("DELETE FROM reply_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM reply_history")
    suspend fun clearAll()
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY createdAt ASC, id ASC")
    fun observeAll(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity): Long

    @Query("UPDATE chat_messages SET text = :text, isSample = :isSample WHERE id = :id")
    suspend fun updateMessage(id: Long, text: String, isSample: Boolean)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun count(): Int
}

@Database(
    entities = [HistoryEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lovely_answer.db"
                ).build().also { INSTANCE = it }
            }
    }
}

class LocalHistoryRepository(
    private val historyDao: HistoryDao,
    private val chatDao: ChatDao
) {
    val history: Flow<List<HistoryEntity>> = historyDao.observeAll()
    val chatMessages: Flow<List<ChatMessageEntity>> = chatDao.observeAll()

    suspend fun saveHistory(
        category: ReplyCategory,
        text: String,
        promptPreview: String,
        level: LoveLevel,
        isSample: Boolean
    ) {
        historyDao.insert(
            HistoryEntity(
                categoryKey = category.key,
                text = text,
                promptPreview = promptPreview.take(80),
                levelKey = level.key,
                isSample = isSample
            )
        )
    }

    suspend fun deleteHistoryItem(id: Long) = historyDao.deleteById(id)

    suspend fun clearHistory() = historyDao.clearAll()

    suspend fun insertChatMessage(
        isUser: Boolean,
        text: String,
        imageUri: String? = null,
        isSample: Boolean = false
    ): Long = chatDao.insert(
        ChatMessageEntity(
            isUser = isUser,
            text = text,
            imageUri = imageUri,
            isSample = isSample
        )
    )

    suspend fun updateChatMessage(id: Long, text: String, isSample: Boolean) =
        chatDao.updateMessage(id, text, isSample)

    suspend fun clearChat() = chatDao.clearAll()

    suspend fun chatCount(): Int = chatDao.count()
}
