package com.example.komprobapp.model.DataSource

import android.net.Uri
import androidx.navigation.NavHostController
import com.example.komprobapp.model.Model.User
import com.google.android.play.core.integrity.r
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import jakarta.inject.Inject
import kotlinx.coroutines.tasks.await
import com.example.komprobapp.model.Model.Problem
import com.google.firebase.firestore.FieldPath

interface UserRemoteDataSourceInterface{
     fun registerUser(
        username: String,
        email: String,
        password: String,
        fullname: String,
        phoneNumber: String,
       // imageUri: Uri?,
        onResult: (Boolean, String?) -> Unit
    )
     fun loginUser(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    )
     fun getUserById(userId: String, onResult: (User?) -> Unit)

     fun logout()
    suspend fun  getAllUsers():Result<List<User>>
    suspend fun getThankedUsers(problemId: String):Result<List<User>>
}
class UserRemoteDataSource@Inject constructor() : UserRemoteDataSourceInterface {
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    //val storage: FirebaseStorage = FirebaseStorage.getInstance()
    override  fun registerUser(
        username: String,
        email: String,
        password: String,
        fullname: String,
        phoneNumber: String,
       // imageUri: Uri?,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        // Ažuriraj profil korisnika i postavi displayName na username
                        val profileUpdates = userProfileChangeRequest {
                            displayName = username
                        }

                        user.updateProfile(profileUpdates)
                            .addOnCompleteListener { profileUpdateTask ->
                                if (profileUpdateTask.isSuccessful) {
                                    val userId = user.uid
                                    val profileData = hashMapOf(
                                        "username" to username,
                                        "fullName" to fullname,
                                        "phoneNumber" to phoneNumber,
                                        "email" to email,
                                        "points" to 0
                                    )

                                    // Čuvanje podataka u Firestore
                                    db.collection("users").document(userId).set(profileData)
                                        .addOnSuccessListener {
                                            run {
                                                onResult(true, null)
                                            }
                                        }
                                        .addOnFailureListener { exception ->
                                            onResult(false, exception.message)
                                        }
                                }
                                else {
                                    onResult(false, profileUpdateTask.exception?.message)
                                }
                            }
                    } else {
                        onResult(false, "User ID is null")
                    }
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }



    override  fun loginUser(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    override  fun logout() {
        FirebaseAuth.getInstance().signOut()

    }

    override  fun getUserById(userId: String, onResult: (User?) -> Unit) {
        val userDocRef = db.collection("users").document(userId)
        userDocRef.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val user = document.toObject(User::class.java)
                    if (user != null) {
                        val userWithUid = user.copy(uid = userId)
                        onResult(userWithUid)
                    } else {
                        onResult(null)
                    }
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    override suspend fun getAllUsers():Result<List<User>> {
        return try {
            val querySnapshot = db.collection("users")
                .orderBy("points", Query.Direction.DESCENDING)
                .get()
                .await()

            val users = querySnapshot.documents.mapNotNull { doc ->
                val user = doc.toObject(User::class.java)
                user?.copy(uid = doc.id)
            }

            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }

    }

    override suspend fun getThankedUsers(problemId: String): Result<List<User>> {
        return try {

            val problemSnapshot = db.collection("problems")
                .document(problemId)
                .get()
                .await()


            val problem = problemSnapshot.toObject(Problem::class.java)
                ?: return Result.success(emptyList()) // Ako problem ne postoji, vrati praznu listu

            // 3. Uzmi listu korisničkih ID-eva koji su zahvalili
            val thankedUserIds = problem.thanksFrom

            if (thankedUserIds.isEmpty()) {
                return Result.success(emptyList())
            }


            val batches = thankedUserIds.chunked(10)

            val users = mutableListOf<User>()
            for (batch in batches) {
                val querySnapshot = db.collection("users")
                    .whereIn(FieldPath.documentId(), batch)
                    .get()
                    .await()

                val batchUsers = querySnapshot.documents.mapNotNull { doc ->
                    doc.toObject(User::class.java)?.copy(uid = doc.id)
                }
                users.addAll(batchUsers)
            }

            Result.success(users)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
