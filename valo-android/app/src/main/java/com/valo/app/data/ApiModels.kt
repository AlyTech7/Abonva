package com.valo.app.data

data class LoginRequest(val email: String, val password: String)
data class AuthResponse(val token: String, val user: UserDto)
data class UserDto(val id: Long, val email: String, val displayName: String)

data class DashboardDto(
    val monthlySpend: Double,
    val yearlySpend: Double,
    val monthlyBudget: Double,
    val budgetUsagePercent: Int,
    val healthScore: Int,
    val upcoming: List<UpcomingDto>,
)

data class UpcomingDto(
    val subscriptionId: Long,
    val name: String,
    val price: Double,
    val date: String,
    val categoryName: String,
    val daysUntil: Int,
)

data class AiRecommendDto(
    val cuts: List<CutDto>,
    val summary: String,
    val potentialMonthlySaving: Double,
)

data class CutDto(
    val subscriptionId: Long,
    val name: String,
    val monthlySaving: Double,
    val reason: String,
    val priority: Int,
)

data class AnomalyDto(
    val type: String,
    val severity: String,
    val subscriptionId: Long?,
    val label: String,
    val message: String,
)

data class AlertDto(
    val subscriptionId: Long,
    val name: String,
    val date: String,
    val daysUntil: Int,
    val severity: String,
    val message: String,
)

data class CrisisPlanDto(
    val currentMonthly: Double,
    val budget: Double,
    val overflow: Double,
    val afterMonthly: Double,
    val totalSaving: Double,
    val underBudget: Boolean,
    val summary: String,
    val steps: List<CrisisStepDto>,
)

data class CrisisStepDto(
    val subscriptionId: Long,
    val name: String,
    val monthlySaving: Double,
    val action: String,
    val reason: String,
)

data class SpaceMemberDto(
    val id: Long,
    val userId: Long,
    val email: String,
    val displayName: String,
    val role: String,
    val sharePercent: Double,
)

data class SpaceDto(
    val id: Long,
    val name: String,
    val kind: String,
    val ownerId: Long,
    val ownerName: String,
    val members: List<SpaceMemberDto>,
    val sharedMonthlyEstimate: Double,
)

data class SubscriptionDto(
    val id: Long,
    val name: String,
    val price: Double,
    val status: String,
    val monthlyEquivalent: Double,
)
