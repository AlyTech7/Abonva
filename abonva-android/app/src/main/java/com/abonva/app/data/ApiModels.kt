package com.abonva.app.data

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val email: String, val password: String, val displayName: String)
data class GoogleLoginRequest(val idToken: String)
data class AuthResponse(val token: String, val user: UserDto)
data class UserDto(val id: Long, val email: String, val displayName: String)

data class DashboardDto(
    val monthlySpend: Double,
    val yearlySpend: Double,
    val monthlyBudget: Double,
    val budgetUsagePercent: Int,
    val healthScore: Int,
    val upcoming: List<UpcomingDto> = emptyList(),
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
    val cuts: List<CutDto> = emptyList(),
    val summary: String = "",
    val potentialMonthlySaving: Double = 0.0,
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
    val subscriptionId: Long? = null,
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
    val steps: List<CrisisStepDto> = emptyList(),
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
    val status: String = "ACTIVE",
    val sharePercent: Double,
)

data class SpaceDto(
    val id: Long,
    val name: String,
    val kind: String,
    val ownerId: Long,
    val ownerName: String,
    val members: List<SpaceMemberDto> = emptyList(),
    val sharedMonthlyEstimate: Double = 0.0,
)

data class SpaceRequest(val name: String, val kind: String)

data class MemberRequest(
    val email: String,
    val role: String = "EDITOR",
    val sharePercent: Double = 50.0,
)

data class PendingInviteDto(
    val spaceId: Long,
    val spaceName: String,
    val membershipId: Long,
    val email: String,
    val displayName: String,
    val status: String,
)

data class SettlementLineDto(
    val fromMember: String,
    val toMember: String,
    val amount: Double,
    val detail: String,
)

data class SettlementDto(
    val spaceId: Long,
    val spaceName: String,
    val totalMonthly: Double,
    val members: List<SpaceMemberDto> = emptyList(),
    val transfers: List<SettlementLineDto> = emptyList(),
    val narrative: String = "",
)

data class SubscriptionDto(
    val id: Long,
    val name: String,
    val price: Double,
    val billingPeriod: String = "MONTHLY",
    val nextBillingDate: String? = null,
    val categoryName: String? = null,
    val categoryColor: String? = null,
    val categoryId: Long? = null,
    val paymentMethodId: Long? = null,
    val paymentMethodLabel: String? = null,
    val spaceId: Long? = null,
    val status: String = "ACTIVE",
    val notes: String? = null,
    val monthlyEquivalent: Double = 0.0,
    val pinned: Boolean = false,
)

data class SubscriptionRequest(
    val name: String,
    val price: Double,
    val billingPeriod: String = "MONTHLY",
    val nextBillingDate: String,
    val categoryId: Long? = null,
    val paymentMethodId: Long? = null,
    val status: String = "ACTIVE",
    val notes: String? = null,
)

data class CategoryDto(val id: Long, val name: String, val color: String)
data class PaymentMethodDto(
    val id: Long,
    val label: String,
    val brand: String,
    val lastFour: String? = null,
)

data class PreferencesDto(
    val currency: String = "EUR",
    val alertDaysBefore: Int = 3,
    val monthlyBudget: Double = 180.0,
    val savingsGoal: Double = 50.0,
    val aiConsent: Boolean = false,
)

data class PreferencesRequest(
    val currency: String,
    val alertDaysBefore: Int,
    val monthlyBudget: Double,
    val savingsGoal: Double,
    val aiConsent: Boolean? = null,
)

data class ChargeDto(
    val id: Long,
    val subscriptionId: Long,
    val subscriptionName: String,
    val chargeDate: String,
    val amount: Double,
    val status: String,
)

data class CsvBody(val csv: String)

data class BankDetectedDto(
    val merchant: String,
    val typicalAmount: Double,
    val occurrences: Int,
    val lastSeen: String,
    val nextLikelyDate: String,
)
