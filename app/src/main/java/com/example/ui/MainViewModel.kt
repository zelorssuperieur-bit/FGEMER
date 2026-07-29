package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthState(
    val isLoggedIn: Boolean = true,
    val authMethod: String = "Email", // "Google", "Email", "Phone"
    val isRegistering: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FGameDatabase.getDatabase(application)
    val repository = FGameRepository(db)

    // Active User
    private val _currentUser = MutableStateFlow<UserEntity>(
        UserEntity(
            id = "user_me",
            username = "GamerFGAME",
            email = "gamer@fgame.com",
            phone = "+33612345678",
            avatarUrl = "",
            coverUrl = "",
            bio = "Nouveau joueur sur la communauté FGAME 🎮",
            role = "USER", // "USER" or "ADMIN"
            followersCount = 0,
            followingCount = 0
        )
    )
    val currentUser: StateFlow<UserEntity> = _currentUser.asStateFlow()

    // Settings
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentLanguage = MutableStateFlow("FR") // "FR" or "EN"
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    val authState = MutableStateFlow(AuthState())

    // Database reactive streams
    val posts = repository.allPosts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val conversations = repository.allConversations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val tournaments = repository.allTournaments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allUsers = repository.allUsers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current open chat conversation ID
    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    val activeMessages: StateFlow<List<MessageEntity>> = _activeConversationId.flatMapLatest { convId ->
        if (convId != null) repository.getMessagesForConversation(convId)
        else flowOf(emptyList())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Post Comments
    private val _activePostForComments = MutableStateFlow<PostEntity?>(null)
    val activePostForComments: StateFlow<PostEntity?> = _activePostForComments.asStateFlow()

    val activeComments: StateFlow<List<CommentEntity>> = _activePostForComments.flatMapLatest { post ->
        if (post != null) repository.getCommentsForPost(post.id)
        else flowOf(emptyList())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Actions ---

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _notificationsEnabled.value = enabled
    }

    fun toggleRole() {
        val current = _currentUser.value
        val newRole = if (current.role == "ADMIN") "USER" else "ADMIN"
        _currentUser.value = current.copy(role = newRole)
        viewModelScope.launch {
            repository.updateUserProfile(_currentUser.value)
        }
    }

    fun updateUserProfile(username: String, bio: String, avatarUrl: String = "", coverUrl: String = "") {
        val updated = _currentUser.value.copy(
            username = username,
            bio = bio,
            avatarUrl = avatarUrl.ifBlank { _currentUser.value.avatarUrl },
            coverUrl = coverUrl.ifBlank { _currentUser.value.coverUrl }
        )
        _currentUser.value = updated
        viewModelScope.launch {
            repository.updateUserProfile(updated)
        }
    }

    fun login(emailOrPhone: String, authMethod: String = "Email") {
        val isPhone = emailOrPhone.startsWith("+") || emailOrPhone.all { it.isDigit() || it == ' ' || it == '+' }
        val username = if (emailOrPhone.contains("@")) emailOrPhone.substringBefore("@") else "Joueur_${(100..999).random()}"
        val user = UserEntity(
            id = "user_${System.currentTimeMillis()}",
            username = username,
            email = if (!isPhone) emailOrPhone else "",
            phone = if (isPhone) emailOrPhone else "",
            bio = "Membre passionné de la communauté FGAME.",
            role = "USER"
        )
        _currentUser.value = user
        authState.value = AuthState(isLoggedIn = true, authMethod = authMethod)
        viewModelScope.launch {
            repository.userDao.insertUser(user)
        }
    }

    fun loginAsGoogle(googleName: String, googleEmail: String) {
        val user = UserEntity(
            id = "user_google_${System.currentTimeMillis()}",
            username = googleName,
            email = googleEmail,
            bio = "Connecté via Google sur FGAME.",
            role = "USER"
        )
        _currentUser.value = user
        authState.value = AuthState(isLoggedIn = true, authMethod = "Google")
        viewModelScope.launch {
            repository.userDao.insertUser(user)
        }
    }

    fun logout() {
        authState.value = AuthState(isLoggedIn = false)
    }

    // Post creation & actions
    fun createPost(content: String, mediaUrl: String = "", mediaType: String = "NONE") {
        viewModelScope.launch {
            repository.createPost(_currentUser.value, content, mediaUrl, mediaType)
        }
    }

    fun toggleLikePost(post: PostEntity) {
        viewModelScope.launch {
            repository.toggleLikePost(post)
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
        }
    }

    fun openCommentsForPost(post: PostEntity?) {
        _activePostForComments.value = post
    }

    fun addComment(postId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addComment(postId, _currentUser.value, text)
        }
    }

    // Conversations & Messages
    fun openConversation(conversationId: String?) {
        _activeConversationId.value = conversationId
    }

    fun createConversation(title: String, type: String, iconUrl: String = ""): String {
        var id = ""
        viewModelScope.launch {
            id = repository.createConversation(title, type, iconUrl)
            _activeConversationId.value = id
        }
        return id
    }

    fun sendMessage(text: String, attachmentUrl: String = "", attachmentType: String = "NONE") {
        val convId = _activeConversationId.value ?: return
        viewModelScope.launch {
            repository.sendMessage(convId, _currentUser.value, text, attachmentUrl, attachmentType)
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            repository.deleteConversation(conversationId)
            if (_activeConversationId.value == conversationId) {
                _activeConversationId.value = null
            }
        }
    }

    // Tournaments (Admin & User)
    fun createTournament(
        title: String,
        gameName: String,
        description: String,
        prizePool: String,
        startDate: String,
        maxParticipants: Int,
        bannerUrl: String = "",
        entryType: String = "Gratuit"
    ) {
        viewModelScope.launch {
            repository.createTournament(title, gameName, description, prizePool, startDate, maxParticipants, bannerUrl, entryType)
        }
    }

    fun updateTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            repository.updateTournament(tournament)
        }
    }

    fun deleteTournament(id: String) {
        viewModelScope.launch {
            repository.deleteTournament(id)
        }
    }

    fun toggleJoinTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            repository.toggleJoinTournament(tournament)
        }
    }

    // Admin user management
    fun updateUser(user: UserEntity) {
        viewModelScope.launch {
            repository.updateUserProfile(user)
        }
    }

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            repository.deleteUser(userId)
        }
    }

    fun resetAppToEmpty() {
        viewModelScope.launch {
            repository.clearAllData()
            _activeConversationId.value = null
            _activePostForComments.value = null
        }
    }
}
