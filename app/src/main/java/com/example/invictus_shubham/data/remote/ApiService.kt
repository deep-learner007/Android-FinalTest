package com.example.invictus_shubham.data.remote

import com.example.invictus_shubham.data.remote.dto.BookDto
import com.example.invictus_shubham.data.remote.dto.ChatMessageDto
import com.example.invictus_shubham.data.remote.dto.OrderDto
import com.example.invictus_shubham.data.remote.dto.RecommendationRequest
import com.example.invictus_shubham.data.remote.dto.RecommendationResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @GET("books")
    suspend fun getBooks(): List<BookDto>

    @POST("books")
    suspend fun createBook(@Body book: BookDto): BookDto

    @POST("recommendations")
    suspend fun getRecommendations(@Body request: RecommendationRequest): RecommendationResponse

    @GET("orders/{userId}")
    suspend fun getOrders(@Path("userId") userId: String): List<OrderDto>

    @POST("orders")
    suspend fun createOrder(@Body order: OrderDto): OrderDto

    @POST("messages")
    suspend fun sendMessage(@Body message: ChatMessageDto): ChatMessageDto
}
