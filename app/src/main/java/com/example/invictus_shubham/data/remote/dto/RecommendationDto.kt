package com.example.invictus_shubham.data.remote.dto

data class RecommendationRequest(
    val userId: String,
    val branch: String?,
    val semester: String?,
    val limit: Int
)

data class RecommendationResponse(
    val items: List<BookDto>
)
