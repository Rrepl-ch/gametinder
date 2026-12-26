package com.gametinder.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class SwipeStatus {
    LIKED,
    SKIPPED
}
