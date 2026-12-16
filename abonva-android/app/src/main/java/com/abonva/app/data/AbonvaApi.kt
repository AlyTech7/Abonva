package com.abonva.app.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AbonvaApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("api/auth/google")
    suspend fun loginGoogle(@Body body: GoogleLoginRequest): AuthResponse

    @GET("api/dashboard")
    suspend fun dashboard(@Header("Authorization") auth: String): DashboardDto

    @GET("api/subscriptions")
    suspend fun subscriptions(@Header("Authorization") auth: String): List<SubscriptionDto>

    @POST("api/subscriptions")
    suspend fun createSubscription(
        @Header("Authorization") auth: String,
        @Body body: SubscriptionRequest,
    ): SubscriptionDto

    @PUT("api/subscriptions/{id}")
    suspend fun updateSubscription(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
        @Body body: SubscriptionRequest,
    ): SubscriptionDto

    @DELETE("api/subscriptions/{id}")
    suspend fun deleteSubscription(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
    ): okhttp3.ResponseBody?

    @POST("api/subscriptions/{id}/pause")
    suspend fun pause(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
    ): SubscriptionDto

    @POST("api/subscriptions/{id}/activate")
    suspend fun activate(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
    ): SubscriptionDto

    @POST("api/subscriptions/{id}/cancel")
    suspend fun cancel(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
    ): SubscriptionDto

    @GET("api/categories")
    suspend fun categories(@Header("Authorization") auth: String): List<CategoryDto>

    @GET("api/payment-methods")
    suspend fun paymentMethods(@Header("Authorization") auth: String): List<PaymentMethodDto>

    @GET("api/preferences")
    suspend fun preferences(@Header("Authorization") auth: String): PreferencesDto

    @PUT("api/preferences")
    suspend fun updatePreferences(
        @Header("Authorization") auth: String,
        @Body body: PreferencesRequest,
    ): PreferencesDto

    @GET("api/account/export")
    suspend fun exportAccount(@Header("Authorization") auth: String): okhttp3.ResponseBody

    @DELETE("api/account")
    suspend fun deleteAccount(@Header("Authorization") auth: String): okhttp3.ResponseBody?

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

    @GET("api/spaces/invites")
    suspend fun spaceInvites(@Header("Authorization") auth: String): List<PendingInviteDto>

    @POST("api/spaces")
    suspend fun createSpace(
        @Header("Authorization") auth: String,
        @Body body: SpaceRequest,
    ): SpaceDto

    @POST("api/spaces/{id}/members")
    suspend fun addSpaceMember(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
        @Body body: MemberRequest,
    ): SpaceDto

    @POST("api/spaces/{id}/accept")
    suspend fun acceptSpaceInvite(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
    ): SpaceDto

    @POST("api/spaces/{id}/decline")
    suspend fun declineSpaceInvite(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
    ): okhttp3.ResponseBody?

    @GET("api/spaces/{id}/settlement")
    suspend fun settlement(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
    ): SettlementDto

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

    @GET("api/charges")
    suspend fun charges(@Header("Authorization") auth: String): List<ChargeDto>

    @POST("api/subscriptions/{id}/mark-next-paid")
    suspend fun markNextPaid(
        @Header("Authorization") auth: String,
        @Path("id") id: Long,
    ): ChargeDto

    @POST("api/import/bank-csv/preview")
    suspend fun previewBankCsv(
        @Header("Authorization") auth: String,
        @Body body: CsvBody,
    ): List<BankDetectedDto>

    @POST("api/import/bank-csv")
    suspend fun importBankCsv(
        @Header("Authorization") auth: String,
        @Body body: CsvBody,
    ): List<SubscriptionDto>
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
    val events: List<CalendarEventDto> = emptyList(),
)

data class CalendarDto(
    val month: String,
    val days: List<CalendarDayDto> = emptyList(),
)

data class HealthFactorDto(
    val label: String,
    val impact: Int,
    val detail: String,
)

data class HealthBreakdownDto(
    val score: Int,
    val factors: List<HealthFactorDto> = emptyList(),
    val tip: String = "",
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
    val points: List<RenewalPointDto> = emptyList(),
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
    val categories: List<CategoryShareItemDto> = emptyList(),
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
    val items: List<ReminderItemDto> = emptyList(),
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
    val highlights: List<DigestHighlightDto> = emptyList(),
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
    val items: List<WatchlistItemDto> = emptyList(),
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
