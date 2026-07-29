package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val email: String = "",
    val phone: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val bio: String = "",
    val role: String = "USER", // "ADMIN" or "USER"
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isBlocked: Boolean = false
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String = "",
    val content: String,
    val mediaUrl: String = "",
    val mediaType: String = "NONE", // "NONE", "IMAGE", "VIDEO"
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val isLikedByMe: Boolean = false
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String = "",
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val type: String, // "PRIVATE", "GROUP", "CHANNEL"
    val lastMessage: String = "",
    val lastTimestamp: Long = System.currentTimeMillis(),
    val iconUrl: String = "",
    val participantCount: Int = 2
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderId: String,
    val senderName: String,
    val senderAvatar: String = "",
    val text: String = "",
    val attachmentUrl: String = "",
    val attachmentType: String = "NONE", // "NONE", "IMAGE", "AUDIO", "FILE"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val gameName: String,
    val description: String = "",
    val bannerUrl: String = "",
    val startDate: String = "Aujourd'hui, 20:00",
    val maxParticipants: Int = 16,
    val currentParticipants: Int = 0,
    val prizePool: String = "100 €",
    val entryType: String = "Gratuit", // "Gratuit" or "Payant"
    val status: String = "UPCOMING", // "UPCOMING", "ONGOING", "FINISHED"
    val isJoinedByMe: Boolean = false
)

@Entity(tableName = "follows")
data class FollowEntity(
    @PrimaryKey val id: String,
    val followerId: String,
    val followedId: String
)
