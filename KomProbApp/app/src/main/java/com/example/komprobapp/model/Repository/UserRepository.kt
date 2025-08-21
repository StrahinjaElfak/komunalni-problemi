package com.example.komprobapp.model.Repository
import android.net.Uri
import android.util.Log
import com.example.komprobapp.model.DataSource.UserRemoteDataSource
import com.example.komprobapp.model.Model.User
import jakarta.inject.Inject


interface UserRepositoryInterface {
     fun registerUser(username: String, email: String, password: String, fullname: String, phoneNumber: String,
                             /*imageUri: Uri?,*/ onResult: (Boolean, String?) -> Unit)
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

data class UserRepository@Inject constructor(
    private val userRemoteDataSource: UserRemoteDataSource
) : UserRepositoryInterface {

    override  fun registerUser(username: String, email: String, password: String, fullname: String, phoneNumber: String, /* imageUri: Uri?,*/ onResult: (Boolean, String?) -> Unit) {
        userRemoteDataSource.registerUser(
            username = username,
            email = email,
            password = password,
            fullname = fullname,
            phoneNumber = phoneNumber,
            //imageUri = imageUri,
            onResult = onResult
        )
    }
    override  fun loginUser(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        userRemoteDataSource.loginUser(
            email = email,
            password = password,
            onResult = onResult
        )
    }


    override  fun getUserById(userId: String,onResult : (User?) -> Unit)
    {
        userRemoteDataSource.getUserById (
            userId = userId,
            onResult = onResult

        )
    }
    override  fun logout()
    {
        userRemoteDataSource.logout()
    }

    override suspend fun getAllUsers():Result<List<User>> {
        return userRemoteDataSource.getAllUsers()
    }

    override suspend fun getThankedUsers(problemId: String):Result<List<User>> {
        return userRemoteDataSource.getThankedUsers(problemId)
    }

}
