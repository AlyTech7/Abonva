package com.valo.app.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ValoApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @GET("api/dashboard")
    suspend fun dashboard(@Header("Authorization") auth: String): DashboardDto

    @POST("api/ai/recommend-cuts")
    suspend fun recommendCuts(@Header("Authorization") auth: String): AiRecommendDto

    @POST("api/ai/chat")
    suspend fun chat(@Header("Authorization") auth: String, @Body body: ChatRequest): ChatResponse

    @GET("api/anomalies")
    suspend fun anomalies(@Header("Authorization") auth: String): List<AnomalyDto>

    @GET("api/alerts")
    suspend fun alerts(@Header("Authorization") auth: String): List<AlertDto>

    @POST("api/crisis/plan")
    suspend fun crisisPlan(@Header("Authorization") auth: String): CrisisPlanDto

    @GET("api/spaces")
    suspend fun spaces(@Header("Authorization") auth: String): List<SpaceDto>

    @POST("api/subscriptions/{id}/pause")
    suspend fun pause(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
    ): SubscriptionDto

    @GET("api/activity")
    suspend fun activity(@Header("Authorization") auth: String): List<ActivityDto>

    @GET("api/insights")
    suspend fun insights(@Header("Authorization") auth: String): InsightsDto

    @GET("api/calendar")
    suspend fun calendar(@Header("Authorization") auth: String): CalendarDto

    @GET("api/health-breakdown")
    suspend fun healthBreakdown(@Header("Authorization") auth: String): HealthBreakdownDto

    @GET("api/analytics/renewals")
    suspend fun renewals(@Header("Authorization") auth: String): RenewalsDto

    @GET("api/analytics/categories")
    suspend fun categoryShare(@Header("Authorization") auth: String): CategoryShareDto

    @GET("api/reminders")
    suspend fun reminders(@Header("Authorization") auth: String): RemindersDto

    @GET("api/digest")
    suspend fun digest(@Header("Authorization") auth: String): DigestDto

    @GET("api/watchlist")
    suspend fun watchlist(@Header("Authorization") auth: String): WatchlistDto

    @GET("api/savings-goal")
    suspend fun savingsGoal(@Header("Authorization") auth: String): SavingsGoalDto

    @GET("api/runway")
    suspend fun runway(@Header("Authorization") auth: String): RunwayDto

    @GET("api/benchmark")
    suspend fun benchmark(@Header("Authorization") auth: String): BenchmarkDto

    @GET("api/templates")
    suspend fun templates(@Header("Authorization") auth: String): List<TemplateDto>

    @POST("api/templates/{code}/apply")
    suspend fun applyTemplate(
        @Header("Authorization") auth: String,
        @Path("code") code: String,
    ): SubscriptionDto
}

data class ActivityDto(
    val id: Long,
    val type: String,
    val message: String,
    val createdAt: String,
)

data class InsightsDto(
    val monthlySpend: Double,
    val yearlySpend: Double,
    val summary: String,
)

data class CalendarEventDto(
    val subscriptionId: Long,
    val name: String,
    val amount: Double,
    val color: String,
)

data class CalendarDayDto(
    val date: String,
    val total: Double,
    val events: List<CalendarEventDto>,
)

data class CalendarDto(
    val month: String,
    val days: List<CalendarDayDto>,
)

data class HealthFactorDto(
    val label: String,
    val impact: Int,
    val detail: String,
)

data class HealthBreakdownDto(
    val score: Int,
    val factors: List<HealthFactorDto>,
    val tip: String,
)

data class RenewalPointDto(
    val date: String,
    val dayTotal: Double,
    val cumulative: Double,
)

data class RenewalsDto(
    val horizonDays: Int,
    val totalOutflow: Double,
    val tip: String,
    val points: List<RenewalPointDto>,
)

data class CategoryShareItemDto(
    val category: String,
    val color: String,
    val amount: Double,
    val percent: Int,
    val count: Int,
)

data class CategoryShareDto(
    val monthlyTotal: Double,
    val categories: List<CategoryShareItemDto>,
)

data class ReminderItemDto(
    val type: String,
    val severity: String,
    val subscriptionId: Long,
    val name: String,
    val message: String,
    val date: String,
)

data class RemindersDto(
    val summary: String,
    val items: List<ReminderItemDto>,
)

data class DigestHighlightDto(
    val label: String,
    val tone: String,
    val detail: String,
)

data class DigestDto(
    val headline: String,
    val action: String,
    val monthlySpend: Double,
    val budget: Double,
    val budgetUsagePercent: Int,
    val chargesNext7Days: Int,
    val trials: Int,
    val anomalies: Int,
    val outflow30: Double,
    val highlights: List<DigestHighlightDto>,
)

data class WatchlistItemDto(
    val subscriptionId: Long,
    val name: String,
    val category: String,
    val monthly: Double,
    val cancelScore: Int,
    val recommendation: String,
    val reason: String,
)

data class WatchlistDto(
    val summary: String,
    val potentialMonthlySaving: Double,
    val items: List<WatchlistItemDto>,
)

data class SavingsGoalDto(
    val goal: Double,
    val progress: Double,
    val percent: Int,
    val headroom: Double,
    val onTrack: Boolean,
    val tip: String,
)

data class RunwayDto(
    val monthlySpend: Double,
    val budget: Double,
    val dailyBurn: Double,
    val daysLeft: Int,
    val status: String,
    val tip: String,
)

data class BenchmarkDto(
    val yourMonthly: Double,
    val yourCount: Int,
    val peerMonthly: Double,
    val peerCount: Int,
    val delta: Double,
    val percentVsPeer: Int,
    val verdict: String,
    val peerLabel: String,
    val tip: String,
)

data class TemplateDto(
    val code: String,
    val name: String,
    val price: Double,
    val billingPeriod: String,
    val categoryName: String,
    val blurb: String,
)

data class ChatRequest(val message: String)
data class ChatResponse(val reply: String, val engine: String)
