package com.example.prueba_tecnica.data.api.models

import com.google.gson.annotations.SerializedName

data class AbilityDetailResponse(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("is_main_series")
    val isMainSeries: Boolean,
    
    @SerializedName("generation")
    val generation: Generation,
    
    @SerializedName("names")
    val names: List<Name>,
    
    @SerializedName("effect_entries")
    val effectEntries: List<EffectEntry>,
    
    @SerializedName("flavor_text_entries")
    val flavorTextEntries: List<FlavorText>,
    
    @SerializedName("pokemon")
    val pokemon: List<PokemonWithAbility>
) {
    fun getSpanishName(): String {
        return names.find { it.language.name == "es" }?.name ?: name
    }
    
    fun getSpanishEffect(): String {
        return effectEntries.find { it.language.name == "es" }?.effect 
            ?: effectEntries.find { it.language.name == "en" }?.effect
            ?: "No hay descripción disponible"
    }
    
    fun getSpanishFlavorText(): String {
        return flavorTextEntries.find { it.language.name == "es" }?.flavorText
            ?: flavorTextEntries.find { it.language.name == "en" }?.flavorText
            ?: ""
    }
}

data class Generation(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("url")
    val url: String
)

data class Name(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("language")
    val language: Language
)

data class Language(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("url")
    val url: String
)

data class EffectEntry(
    @SerializedName("effect")
    val effect: String,
    
    @SerializedName("short_effect")
    val shortEffect: String,
    
    @SerializedName("language")
    val language: Language
)

data class FlavorText(
    @SerializedName("flavor_text")
    val flavorText: String,
    
    @SerializedName("language")
    val language: Language,
    
    @SerializedName("version_group")
    val versionGroup: VersionGroup
)

data class VersionGroup(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("url")
    val url: String
)

data class PokemonWithAbility(
    @SerializedName("is_hidden")
    val isHidden: Boolean,
    
    @SerializedName("slot")
    val slot: Int,
    
    @SerializedName("pokemon")
    val pokemon: PokemonBasic
)

data class PokemonBasic(
    @SerializedName("name")
    val name: String,
    
    @SerializedName("url")
    val url: String
)

