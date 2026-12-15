package mx.trekko.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute : NavKey

@Serializable
data object RegisterRoute : NavKey

@Serializable
data object HomeRoute : NavKey

@Serializable
data object CatalogRoute : NavKey

@Serializable
data class PoiDetailRoute(val poiId: String) : NavKey

@Serializable
data class RouteDetailRoute(val routeId: String) : NavKey

@Serializable
data object MapRoute : NavKey

@Serializable
data object GenerateRoute : NavKey

@Serializable
data class ItineraryResultRoute(val itineraryId: String) : NavKey

@Serializable
data object ItinerariesRoute : NavKey

@Serializable
data object ProfileRoute : NavKey

@Serializable
data object ProfileEditRoute : NavKey

@Serializable
data class HostPoiRoute(val poiId: String) : NavKey
