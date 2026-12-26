package com.gametinder.app.domain.repository

import com.gametinder.app.core.common.ApiResult
import com.gametinder.app.domain.model.FilterState
import com.gametinder.app.domain.model.GameCard

interface DiscoveryRepository {
    suspend fun fetchNextBatch(
        filters: FilterState,
        excludeTitles: Set<String>
    ): ApiResult<List<GameCard>>
}
