package com.example.komprobapp.model.DataSource

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import jakarta.inject.Inject
import com.example.komprobapp.model.Model.Problem
import com.example.komprobapp.model.Model.User
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await

interface ProblemRemoteDataSourceInterface {
    suspend fun addProblem(
        title: String ,
        description: String ,
        category: String ,
        location: LatLng,

    ): Result<Unit>
    suspend fun getAllProblems():Result<List<Problem>>

    suspend fun handleThankYou(problemId: String)
    suspend fun hasUserThanked(problemId: String): Boolean
    suspend fun  problemSolved(problemId: String)
    fun getProblemById(problemId: String, onResult: (Problem?) -> Unit)
}
class ProblemRemoteDataSource @Inject constructor() : ProblemRemoteDataSourceInterface {
        private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    override suspend fun addProblem(
        title: String,
        description: String,
        category: String,
        location: LatLng
    ): Result<Unit> {
        val currentUser = auth.currentUser
        return if (currentUser != null) {
            val geoLocation = GeoPoint(
                location.latitude,
                location.longitude
            )
            val problem = Problem(
                uid = currentUser.uid,
                title = title,
                description = description,
                category = category,
                location = geoLocation
            )

            try {
                db.collection("problems").add(problem).await()

                val userDocRef = db.collection("users").document(currentUser.uid)
                val userSnapshot = userDocRef.get().await()
                val currentPoints = userSnapshot.getLong("points") ?: 0

                userDocRef.update("points", currentPoints + 10).await()

                Result.success(Unit)

            } catch (e: Exception) {
                Result.failure(e)
            }
        } else {
            Result.failure(Exception("User is not logged in"))
        }
    }

    override suspend fun getAllProblems(): Result<List<Problem>> {
        return try {
            val problems = db.collection("problems")
                .get()
                .await()
                .toObjects(Problem::class.java)
            Result.success(problems)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun handleThankYou(problemId: String)
    {

        val currentUser = auth.currentUser
        val currentUserId = currentUser!!.uid

        val problemRef = db.collection("problems").document(problemId)
        val problemSnapshot = problemRef.get().await()


        val alreadyThanked = problemSnapshot.get("thanksFrom") as? List<*> ?: emptyList<String>()


        if (currentUserId !in alreadyThanked)
        {
            problemRef.update("thanksFrom", FieldValue.arrayUnion(currentUserId)).await()

            val autUser = problemSnapshot.getString("uid")
            val autUserRef = db.collection("users").document(autUser!!)
            val userSnapshot = autUserRef.get().await()
            val currentPoints = userSnapshot.getLong("points") ?: 0
            autUserRef.update("points", currentPoints + 5).await()
        }
    }

    override suspend fun hasUserThanked(problemId: String): Boolean
    {
        val snapshot = db.collection("problems").document(problemId).get().await()
        val list = snapshot.get("thanksFrom") as? List<*> ?: emptyList<String>()
        val currentUser = auth.currentUser
        val currentUserId = currentUser!!.uid

        return currentUserId in list
    }

    override suspend fun problemSolved(problemId: String) {
        val problemRef = db.collection("problems").document(problemId)
        problemRef.update("solved", true).await()
    }

    override fun getProblemById(problemId: String, onResult: (Problem?) -> Unit) {
        val problemDocRef = db.collection("problems").document(problemId)
        problemDocRef.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val problem = document.toObject(Problem::class.java)
                    if (problem != null) {
                        val problemWithId = problem.copy(id = document.id)
                        onResult(problemWithId)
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
}