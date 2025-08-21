package com.example.komprobapp.model.Repository

import com.example.komprobapp.model.DataSource.UserRemoteDataSource
import com.example.komprobapp.model.Model.User
import com.google.firebase.firestore.GeoPoint
import jakarta.inject.Inject
import com.example.komprobapp.model.DataSource.ProblemRemoteDataSource
import com.example.komprobapp.model.Model.Problem
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.tasks.await

interface ProblemRepositoryInterface {

    suspend fun addProblem(
    title: String ,
    description: String ,
    category: String ,
    location: LatLng,

    ):Result<Unit>

    suspend fun getAllProblems():Result<List<Problem>>

    suspend fun handleThankYou(problemId: String)

    suspend fun  hasUserThanked(problemId: String): Boolean

    suspend fun  problemSolved(problemId: String)

    fun getProblemById(problemId: String, onResult: (Problem?) -> Unit)

}

data class ProblemRepository@Inject constructor(
    private val problemRemoteDataSource: ProblemRemoteDataSource
) : ProblemRepositoryInterface {

    override suspend fun addProblem(
        title: String,
        description: String,
        category: String,
        location: LatLng
    ): Result<Unit> {
        return problemRemoteDataSource.addProblem(
            title,
            description,
            category,
            location
        )
    }

    override suspend fun getAllProblems(): Result<List<Problem>> {
        return problemRemoteDataSource.getAllProblems()
    }

    override suspend fun handleThankYou(problemId: String)
    {
        problemRemoteDataSource.handleThankYou(problemId)
    }

    override suspend fun hasUserThanked(problemId: String): Boolean
    {
        return problemRemoteDataSource.hasUserThanked(problemId)
    }

    override suspend fun problemSolved(problemId: String)
    {
         problemRemoteDataSource.problemSolved(problemId)
    }

    override  fun getProblemById(problemId: String,onResult : (Problem?) -> Unit)
    {
        problemRemoteDataSource.getProblemById (
            problemId = problemId,
            onResult = onResult

        )
    }
}

