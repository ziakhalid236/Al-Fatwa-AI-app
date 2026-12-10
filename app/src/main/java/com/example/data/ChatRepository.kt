package com.example.data

import com.example.ai.FatwaMode
import com.example.data.local.ChatDao
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import kotlinx.coroutines.flow.Flow

class ChatRepository(private val chatDao: ChatDao) {
    val conversations: Flow<List<ConversationEntity>> = chatDao.observeConversations()
    val bookmarkedAnswers: Flow<List<MessageEntity>> = chatDao.observeBookmarkedAnswers()
    val totalMessageCount: Flow<Int> = chatDao.observeTotalMessageCount()
    val totalTextBytes: Flow<Long> = chatDao.observeTotalTextBytes()

    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> =
        chatDao.observeMessages(conversationId)

    suspend fun getMessagesOnce(conversationId: Long): List<MessageEntity> =
        chatDao.getMessagesOnce(conversationId)

    suspend fun getAllMessagesOnce(): List<MessageEntity> =
        chatDao.getAllMessagesOnce()

    suspend fun createConversation(title: String, mode: FatwaMode): Long {
        val now = System.currentTimeMillis()
        return chatDao.insertConversation(
            ConversationEntity(
                title = title,
                mode = mode.name,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun touchConversation(id: Long, title: String) {
        chatDao.updateConversationMeta(id, title, System.currentTimeMillis())
    }

    suspend fun updateConversationMode(id: Long, mode: FatwaMode) {
        chatDao.updateConversationMode(id, mode.name, System.currentTimeMillis())
    }

    suspend fun addMessage(message: MessageEntity): Long {
        return chatDao.insertMessage(message)
    }

    suspend fun setBookmarked(messageId: Long, bookmarked: Boolean) {
        chatDao.updateBookmark(messageId, bookmarked)
    }

    suspend fun deleteMessagesFrom(conversationId: Long, fromMessageId: Long) {
        chatDao.deleteMessagesFrom(conversationId, fromMessageId)
    }

    suspend fun deleteConversation(id: Long) {
        chatDao.deleteConversation(id)
    }

    suspend fun clearUnbookmarkedConversations() {
        chatDao.deleteUnbookmarkedConversations()
    }

    suspend fun clearAllConversations() {
        chatDao.deleteAllConversations()
    }
}
