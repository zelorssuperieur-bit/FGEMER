package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        PostEntity::class,
        CommentEntity::class,
        ConversationEntity::class,
        MessageEntity::class,
        TournamentEntity::class,
        FollowEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FGameDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun postDao(): PostDao
    abstract fun commentDao(): CommentDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun tournamentDao(): TournamentDao
    abstract fun followDao(): FollowDao

    companion object {
        @Volatile
        private var INSTANCE: FGameDatabase? = null

        fun getDatabase(context: Context): FGameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FGameDatabase::class.java,
                    "fgame_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
