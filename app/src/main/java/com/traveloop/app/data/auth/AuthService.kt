package com.traveloop.app.data.auth

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import android.content.Context

data class TravelUser(
    val uid: String,
    val email: String,
    val displayName: String
)

interface AuthService {
    val currentUser: StateFlow<TravelUser?>
    val isMockMode: Boolean

    suspend fun login(email: String, password: String): Result<TravelUser>
    suspend fun signup(email: String, name: String, password: String): Result<TravelUser>
    fun logout()
    suspend fun deleteAccount(): Result<Unit>
}

@Singleton
class DynamicAuthService @Inject constructor(
    private val context: Context
) : AuthService {

    private val _currentUser = MutableStateFlow<TravelUser?>(null)
    override val currentUser: StateFlow<TravelUser?> = _currentUser.asStateFlow()

    private var firebaseAuth: FirebaseAuth? = null
    override var isMockMode: Boolean = true
        private set

    init {
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                firebaseAuth = FirebaseAuth.getInstance()
                isMockMode = false
                
                firebaseAuth?.addAuthStateListener { auth ->
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        _currentUser.value = TravelUser(
                            uid = firebaseUser.uid,
                            email = firebaseUser.email ?: "",
                            displayName = firebaseUser.displayName ?: firebaseUser.email?.substringBefore("@") ?: "Explorer"
                        )
                    } else {
                        _currentUser.value = null
                    }
                }
            } else {
                isMockMode = true
            }
        } catch (e: Exception) {
            isMockMode = true
        }
    }

    override suspend fun login(email: String, password: String): Result<TravelUser> {
        if (isMockMode || firebaseAuth == null) {
            if (email.contains("@") && password.length >= 6) {
                val mockUser = TravelUser(
                    uid = "mock_uid_${email.hashCode()}",
                    email = email,
                    displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                )
                _currentUser.value = mockUser
                return Result.success(mockUser)
            }
            return Result.failure(Exception("Invalid email or password (min 6 characters)."))
        } else {
            return try {
                val result = firebaseAuth!!.signInWithEmailAndPassword(email, password).await()
                val user = result.user
                if (user != null) {
                    val travelUser = TravelUser(
                        uid = user.uid,
                        email = user.email ?: "",
                        displayName = user.displayName ?: email.substringBefore("@")
                    )
                    Result.success(travelUser)
                } else {
                    Result.failure(Exception("Authentication failed: User is null."))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun signup(email: String, name: String, password: String): Result<TravelUser> {
        if (isMockMode || firebaseAuth == null) {
            if (email.contains("@") && name.isNotBlank() && password.length >= 6) {
                val mockUser = TravelUser(
                    uid = "mock_uid_${email.hashCode()}",
                    email = email,
                    displayName = name
                )
                _currentUser.value = mockUser
                return Result.success(mockUser)
            }
            return Result.failure(Exception("Signup validation failed (check email and password length)."))
        } else {
            return try {
                val result = firebaseAuth!!.createUserWithEmailAndPassword(email, password).await()
                val user = result.user
                if (user != null) {
                    val travelUser = TravelUser(
                        uid = user.uid,
                        email = user.email ?: "",
                        displayName = name
                    )
                    _currentUser.value = travelUser
                    Result.success(travelUser)
                } else {
                    Result.failure(Exception("Signup failed."))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override fun logout() {
        if (isMockMode || firebaseAuth == null) {
            _currentUser.value = null
        } else {
            firebaseAuth?.signOut()
        }
    }

    override suspend fun deleteAccount(): Result<Unit> {
        if (isMockMode || firebaseAuth == null) {
            _currentUser.value = null
            return Result.success(Unit)
        } else {
            return try {
                val user = firebaseAuth?.currentUser
                user?.delete()?.await()
                _currentUser.value = null
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
