package com.example.loginapp.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UserDao {
    @Insert
    fun insertUser(user: User)

    @Query ("SELECT * FROM user WHERE username = :username AND password = :password")
    fun getUser(username: String, password: String): User?
}
