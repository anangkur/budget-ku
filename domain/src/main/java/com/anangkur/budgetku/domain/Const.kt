package com.anangkur.budgetku.domain

object Const {
    val API_KEY: String
        get() = BuildConfig.NEWS_API_KEY.ifBlank {
            throw IllegalStateException(
                "NEWS_API_KEY is not configured. Add NEWS_API_KEY=<your-key> to local.properties and rebuild."
            )
        }

    const val CATEGORY_GENERAL = "general"
    const val CATEGORY_BUSSINESS = "business"
    const val CATEGORY_TECHNOLOGY = "technology"
    const val CATEGOGY_SPORT = "sports"

    const val COUNTRY_ID = "id"
}