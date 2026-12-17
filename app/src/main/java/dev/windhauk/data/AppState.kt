package dev.windhauk.data

object AppState {
    @Volatile
    var foreground: Boolean = false

    @Volatile
    var visibleScreen: String = "home"
}
