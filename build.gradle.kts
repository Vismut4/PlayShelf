plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// Load local.properties for API keys
val localProperties = java.util.Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { localProperties.load(it) }
}

ext {
    val tmdbApiKey = localProperties["tmdb.api.key"] as? String ?: ""
    set("tmdb.api.key", tmdbApiKey)
    
    val igdbClientId = localProperties["igdb.client.id"] as? String ?: ""
    set("igdb.client.id", igdbClientId)
    
    val igdbClientSecret = localProperties["igdb.client.secret"] as? String ?: ""
    set("igdb.client.secret", igdbClientSecret)
}