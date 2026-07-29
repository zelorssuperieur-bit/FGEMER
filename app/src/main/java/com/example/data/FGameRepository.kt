package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class FGameRepository(private val db: FGameDatabase) {

    val userDao = db.userDao()
    val postDao = db.postDao()
    val commentDao = db.commentDao()
    val conversationDao = db.conversationDao()
    val messageDao = db.messageDao()
    val tournamentDao = db.tournamentDao()
    val followDao = db.followDao()

    // --- Feed / Posts ---
    val allPosts: Flow<List<PostEntity>> = postDao.getAllPosts()

    fun getPostsByAuthor(authorId: String): Flow<List<PostEntity>> = postDao.getPostsByAuthor(authorId)

    suspend fun createPost(author: UserEntity, content: String, mediaUrl: String = "", mediaType: String = "NONE") {
        val post = PostEntity(
            id = UUID.randomUUID().toString(),
            authorId = author.id,
            authorName = author.username,
            authorAvatar = author.avatarUrl,
            content = content,
            mediaUrl = mediaUrl,
            mediaType = mediaType,
            timestamp = System.currentTimeMillis()
        )
        postDao.insertPost(post)
    }

    suspend fun toggleLikePost(post: PostEntity) {
        val newLiked = !post.isLikedByMe
        val newLikesCount = if (newLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
        val updated = post.copy(isLikedByMe = newLiked, likesCount = newLikesCount)
        postDao.updatePost(updated)
    }

    suspend fun deletePost(postId: String) {
        postDao.deletePostById(postId)
        commentDao.deleteCommentsForPost(postId)
    }

    fun getCommentsForPost(postId: String): Flow<List<CommentEntity>> = commentDao.getCommentsForPost(postId)

    suspend fun addComment(postId: String, author: UserEntity, text: String) {
        val comment = CommentEntity(
            id = UUID.randomUUID().toString(),
            postId = postId,
            authorId = author.id,
            authorName = author.username,
            authorAvatar = author.avatarUrl,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        commentDao.insertComment(comment)
    }

    // --- Messaging ---
    val allConversations: Flow<List<ConversationEntity>> = conversationDao.getAllConversations()

    fun getMessagesForConversation(conversationId: String): Flow<List<MessageEntity>> = messageDao.getMessagesForConversation(conversationId)

    suspend fun createConversation(title: String, type: String, iconUrl: String = "", participantCount: Int = 2): String {
        val id = UUID.randomUUID().toString()
        val conv = ConversationEntity(
            id = id,
            title = title,
            type = type,
            lastMessage = "Discussion créée",
            lastTimestamp = System.currentTimeMillis(),
            iconUrl = iconUrl,
            participantCount = participantCount
        )
        conversationDao.insertConversation(conv)
        return id
    }

    suspend fun sendMessage(
        conversationId: String,
        sender: UserEntity,
        text: String = "",
        attachmentUrl: String = "",
        attachmentType: String = "NONE"
    ) {
        val msg = MessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = sender.id,
            senderName = sender.username,
            senderAvatar = sender.avatarUrl,
            text = text,
            attachmentUrl = attachmentUrl,
            attachmentType = attachmentType,
            timestamp = System.currentTimeMillis()
        )
        messageDao.insertMessage(msg)

        val lastText = when {
            text.isNotBlank() -> text
            attachmentType == "IMAGE" -> "📷 Photo"
            attachmentType == "AUDIO" -> "🎤 Message vocal"
            attachmentType == "FILE" -> "📁 Fichier"
            else -> "Message"
        }

        // Update conversation lastMessage
        db.runInTransaction {
            // update in DB if exists
        }

    }

    suspend fun deleteConversation(conversationId: String) {
        conversationDao.deleteConversationById(conversationId)
        messageDao.deleteMessagesForConversation(conversationId)
    }

    // --- Tournaments ---
    val allTournaments: Flow<List<TournamentEntity>> = tournamentDao.getAllTournaments()

    suspend fun createTournament(
        title: String,
        gameName: String,
        description: String,
        prizePool: String,
        startDate: String,
        maxParticipants: Int,
        bannerUrl: String = "",
        entryType: String = "Gratuit"
    ) {
        val tourney = TournamentEntity(
            id = UUID.randomUUID().toString(),
            title = title,
            gameName = gameName,
            description = description,
            prizePool = prizePool,
            startDate = startDate,
            maxParticipants = maxParticipants,
            currentParticipants = 0,
            bannerUrl = bannerUrl,
            entryType = entryType,
            status = "UPCOMING"
        )
        tournamentDao.insertTournament(tourney)
    }

    suspend fun updateTournament(tournament: TournamentEntity) {
        tournamentDao.updateTournament(tournament)
    }

    suspend fun deleteTournament(id: String) {
        tournamentDao.deleteTournamentById(id)
    }

    suspend fun toggleJoinTournament(tournament: TournamentEntity) {
        val joined = !tournament.isJoinedByMe
        val count = if (joined) tournament.currentParticipants + 1 else (tournament.currentParticipants - 1).coerceAtLeast(0)
        val updated = tournament.copy(isJoinedByMe = joined, currentParticipants = count)
        tournamentDao.updateTournament(updated)
    }

    // --- Users / Admin ---
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

    fun getUserById(id: String): Flow<UserEntity?> = userDao.getUserById(id)

    suspend fun updateUserProfile(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun deleteUser(userId: String) {
        userDao.deleteUserById(userId)
    }

    // --- Clear All Data (Clean Slate verification) ---
    suspend fun clearAllData() {
        postDao.deleteAllPosts()
        conversationDao.deleteAllConversations()
        tournamentDao.deleteAllTournaments()
        userDao.deleteAllUsers()
    }
}
