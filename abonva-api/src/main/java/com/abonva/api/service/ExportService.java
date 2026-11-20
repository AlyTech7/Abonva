package com.abonva.api.service;

import com.abonva.api.domain.Subscription;
import com.abonva.api.domain.SubscriptionStatus;
import com.abonva.api.dto.DashboardDtos.DashboardResponse;
import com.abonva.api.repository.SubscriptionRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ExportService {

	private final SubscriptionRepository subscriptions;
	private final DashboardService dashboardService;

	public ExportService(SubscriptionRepository subscriptions, DashboardService dashboardService) {
		this.subscriptions = subscriptions;
		this.dashboardService = dashboardService;
	}

	public byte[] exportCsv(Long userId) {
		List<Subscription> list = subscriptions.findByUserIdOrderByNextBillingDateAsc(userId);
		StringBuilder sb = new StringBuilder();
		sb.append("id,name,price,billingPeriod,nextBillingDate,category,status,monthlyEquivalent\n");
		for (Subscription s : list) {
			BigDecimal monthly = MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod());
			sb.append(s.getId()).append(',')
					.append(csv(s.getName())).append(',')
					.append(s.getPrice()).append(',')
					.append(s.getBillingPeriod()).append(',')
					.append(s.getNextBillingDate()).append(',')
					.append(csv(s.getCategory() != null ? s.getCategory().getName() : "")).append(',')
					.append(s.getStatus()).append(',')
					.append(monthly).append('\n');
		}
		return sb.toString().getBytes(StandardCharsets.UTF_8);
	}

	public byte[] exportReport(Long userId) {
		DashboardResponse dash = dashboardService.dashboard(userId);
		List<Subscription> active = subscriptions.findByUserIdAndStatusIn(
				userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.TRIAL, SubscriptionStatus.PENDING_RENEWAL));

		StringBuilder sb = new StringBuilder();
		sb.append("Abonva - Informe de gasto recurrente\n");
		sb.append("Fecha: ").append(LocalDate.now()).append('\n');
		sb.append("====================================\n\n");
		sb.append("Gasto mensual: ").append(dash.monthlySpend()).append(" EUR\n");
		sb.append("Gasto anual:   ").append(dash.yearlySpend()).append(" EUR\n");
		sb.append("Presupuesto:   ").append(dash.monthlyBudget()).append(" EUR (").append(dash.budgetUsagePercent()).append("%)\n");
		sb.append("Health score:  ").append(dash.healthScore()).append("\n\n");
		sb.append("Por categoría\n");
		dash.byCategory().forEach(c -> sb.append("- ").append(c.category()).append(": ").append(c.amount()).append(" EUR\n"));
		sb.append("\nSuscripciones activas\n");
		for (Subscription s : active) {
			sb.append("- ").append(s.getName())
					.append(" | ").append(MoneyMath.toMonthly(s.getPrice(), s.getBillingPeriod())).append(" EUR/mes")
					.append(" | próximo ").append(s.getNextBillingDate())
					.append(" | ").append(s.getStatus()).append('\n');
		}
		sb.append("\nPrevisión\n");
		dash.forecast().forEach(f -> sb.append("- ").append(f.label()).append(": ").append(f.amount()).append(" EUR\n"));
		sb.append("\nGenerado por Abonva\n");
		return sb.toString().getBytes(StandardCharsets.UTF_8);
	}

	private String csv(String value) {
		String v = value == null ? "" : value.replace("\"", "\"\"");
		return "\"" + v + "\"";
	}
}
