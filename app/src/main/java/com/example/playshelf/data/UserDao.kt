package com.example.playshelf.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: User): Long
    
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?
    
    @Query("SELECT * FROM users WHERE nickname = :nickname LIMIT 1")
    suspend fun getUserByNickname(nickname: String): User?
    
    @Query("SELECT * FROM users WHERE nickname = :nickname AND password = :password LIMIT 1")
    suspend fun login(nickname: String, password: String): User?
    
    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email)")
    suspend fun emailExists(email: String): Boolean
    
    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE nickname = :nickname)")
    suspend fun nicknameExists(nickname: String): Boolean
}
