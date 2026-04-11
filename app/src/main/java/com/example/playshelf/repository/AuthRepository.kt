package com.example.playshelf.repository

import com.example.playshelf.data.User
import com.example.playshelf.data.UserDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(private val userDao: UserDao) {
    
    suspend fun registerUser(name: String, nickname: String, email: String, password: String): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                // Check if email already exists
                if (userDao.emailExists(email)) {
                    return@withContext Result.failure(Exception("Email already registered"))
                }
                
                // Check if nickname already exists
                if (userDao.nicknameExists(nickname)) {
                    return@withContext Result.failure(Exception("Nickname already taken"))
                }
                
                val user = User(
                    name = name,
                    nickname = nickname,
                    email = email,
                    password = password
                )
                
                val userId = userDao.insertUser(user)
                val registeredUser = user.copy(id = userId.toInt())
                Result.success(registeredUser)
                
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun loginUser(nickname: String, password: String): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val user = userDao.login(nickname, password)
                if (user != null) {
                    Result.success(user)
                } else {
                    Result.failure(Exception("Invalid nickname or password"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
