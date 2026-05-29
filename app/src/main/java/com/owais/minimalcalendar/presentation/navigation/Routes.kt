package com.owais.minimalcalendar.presentation.navigation

sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Calendar : AppRoute("calendar")
    data object Spaces : AppRoute("spaces")
    data object Settings : AppRoute("settings")
    data object EventEditor : AppRoute("event_editor?eventId={eventId}") {
        fun create(eventId: Long? = null) = "event_editor?eventId=${eventId ?: ""}"
    }
    data object TodoEditor : AppRoute("todo_editor?todoId={todoId}") {
        fun create(todoId: Long? = null) = "todo_editor?todoId=${todoId ?: ""}"
    }
    data object SpaceDetail : AppRoute("space_detail/{spaceId}") {
        fun create(spaceId: Long) = "space_detail/$spaceId"
    }
}
