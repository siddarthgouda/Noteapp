package com.example.noteapp.data.api

import com.example.noteapp.data.models.Note
import com.example.noteapp.data.models.NoteRequest
import com.example.noteapp.data.models.AuthResponse
import com.example.noteapp.data.models.LoginRequest
import com.example.noteapp.data.models.SignupRequest
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Auth endpoints
    @POST("api/auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    // Notes endpoints
    @GET("api/notes")
    suspend fun getNotes(@Header("Authorization") token: String): Response<List<Note>>

    @POST("api/notes")
    suspend fun createNote(
        @Header("Authorization") token: String,
        @Body request: NoteRequest
    ): Response<Note>

    @PUT("api/notes/{id}")
    suspend fun updateNote(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body request: NoteRequest
    ): Response<Note>

    @DELETE("api/notes/{id}")
    suspend fun deleteNote(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<Unit>
}

object RetrofitInstance {
    private const val BASE_URL = "http://10.0.2.2:5000/" // For emulator

    private val retrofit by lazy {
        retrofit2.Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
    }

    val api: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}