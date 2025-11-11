package com.example.prueba_tecnica.data.api.models

import com.google.gson.annotations.SerializedName

data class AbilityListResponse(
    @SerializedName("count")
    val count: Int,
    
    @SerializedName("next")
    val next: String?,
    
    @SerializedName("previous")
    val previous: String?,
    
    @SerializedName("results")
    val results: List<AbilityBasic>
)

data class AbilityBasic(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("url")
    val url: String
) {
    fun getId(): Int {
        return url.split("/").dropLast(1).last().toIntOrNull() ?: 0
    }
}

