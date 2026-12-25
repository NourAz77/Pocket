package com.moneytracker.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIcons {
    private val map: Map<String, ImageVector> = mapOf(
        "restaurant" to Icons.Filled.Restaurant,
        "directions_car" to Icons.Filled.DirectionsCar,
        "receipt_long" to Icons.Filled.ReceiptLong,
        "shopping_bag" to Icons.Filled.ShoppingBag,
        "local_hospital" to Icons.Filled.LocalHospital,
        "movie" to Icons.Filled.Movie,
        "school" to Icons.Filled.School,
        "home" to Icons.Filled.Home,
        "payments" to Icons.Filled.Payments,
        "swap_horiz" to Icons.Filled.SwapHoriz,
        "shopping_cart" to Icons.Filled.ShoppingCart,
        "local_grocery_store" to Icons.Filled.LocalGroceryStore,
        "local_cafe" to Icons.Filled.LocalCafe,
        "fitness_center" to Icons.Filled.FitnessCenter,
        "flight" to Icons.Filled.Flight,
        "local_gas_station" to Icons.Filled.LocalGasStation,
        "pets" to Icons.Filled.Pets,
        "card_giftcard" to Icons.Filled.CardGiftcard,
        "child_care" to Icons.Filled.ChildCare,
        "subscriptions" to Icons.Filled.Subscriptions,
        "security" to Icons.Filled.Security,
        "devices" to Icons.Filled.Devices,
        "checkroom" to Icons.Filled.Checkroom,
        "spa" to Icons.Filled.Spa,
        "bolt" to Icons.Filled.Bolt,
        "wifi" to Icons.Filled.Wifi,
        "phone_android" to Icons.Filled.PhoneAndroid,
        "menu_book" to Icons.Filled.MenuBook,
        "music_note" to Icons.Filled.MusicNote,
        "volunteer_activism" to Icons.Filled.VolunteerActivism,
        "savings" to Icons.Filled.Savings,
        "trending_up" to Icons.Filled.TrendingUp,
        "build" to Icons.Filled.Build,
        "weekend" to Icons.Filled.Weekend,
        "local_bar" to Icons.Filled.LocalBar,
        "local_parking" to Icons.Filled.LocalParking,
        "directions_bus" to Icons.Filled.DirectionsBus,
        "train" to Icons.Filled.Train,
        "local_laundry_service" to Icons.Filled.LocalLaundryService,
        "content_cut" to Icons.Filled.ContentCut,
        "sports_esports" to Icons.Filled.SportsEsports,
        "beach_access" to Icons.Filled.BeachAccess,
        "confirmation_number" to Icons.Filled.ConfirmationNumber,
        "more_horiz" to Icons.Filled.MoreHoriz,
    )

    val availableKeys: List<String> = map.keys.toList()

    fun iconFor(key: String): ImageVector = map[key] ?: Icons.Filled.MoreHoriz
}
