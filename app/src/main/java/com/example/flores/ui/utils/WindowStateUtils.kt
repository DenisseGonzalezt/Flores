package com.example.flores.ui.utils

enum class FloresNavigationType {
    MODAL_DRAWER,       // Teléfono
    NAVIGATION_RAIL,    // Tablet mediana / plegable
    PERMANENT_DRAWER    // Tablet grande / horizontal
}

enum class FloresContentType {
    LIST_ONLY,          // 1 columna (Compact / Medium)
    LIST_AND_DETAIL     // 2 paneles lado a lado (Expanded)
}