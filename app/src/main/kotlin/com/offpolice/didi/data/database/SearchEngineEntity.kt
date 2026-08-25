package com.offpolice.didi.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.offpolice.didi.model.SearchEngine

@Entity(tableName = "search_engines")
data class SearchEngineEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val searchUrl: String,
    val homeUrl: String,
    val isCustom: Boolean = false,
    val isDefault: Boolean = false,
    val iconKey: String = "default"
) {
    fun toDomain(): SearchEngine = SearchEngine(
        id = id,
        name = name,
        searchUrl = searchUrl,
        homeUrl = homeUrl,
        isCustom = isCustom,
        iconKey = iconKey
    )

    companion object {
        fun fromDomain(domain: SearchEngine, isDefault: Boolean = false): SearchEngineEntity =
            SearchEngineEntity(
                id = domain.id,
                name = domain.name,
                searchUrl = domain.searchUrl,
                homeUrl = domain.homeUrl,
                isCustom = domain.isCustom,
                isDefault = isDefault,
                iconKey = domain.iconKey
            )
    }
}
