package com.abonva.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "preferences")
public class UserPreferences {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(optional = false)
	@JoinColumn(name = "user_id", unique = true)
	private UserAccount user;

	@Column(nullable = false, length = 3)
	private String currency = "EUR";

	@Column(nullable = false)
	private int alertDaysBefore = 3;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal monthlyBudget = new BigDecimal("200.00");

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal savingsGoal = new BigDecimal("40.00");

	/** Si es false, Gemini no recibe datos del usuario (solo lógica local). */
	@Column(nullable = false)
	private boolean aiConsent = false;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public UserAccount getUser() {
		return user;
	}

	public void setUser(UserAccount user) {
		this.user = user;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public int getAlertDaysBefore() {
		return alertDaysBefore;
	}

	public void setAlertDaysBefore(int alertDaysBefore) {
		this.alertDaysBefore = alertDaysBefore;
	}

	public BigDecimal getMonthlyBudget() {
		return monthlyBudget;
	}

	public void setMonthlyBudget(BigDecimal monthlyBudget) {
		this.monthlyBudget = monthlyBudget;
	}

	public BigDecimal getSavingsGoal() {
		return savingsGoal;
	}

	public void setSavingsGoal(BigDecimal savingsGoal) {
		this.savingsGoal = savingsGoal;
	}

	public boolean isAiConsent() {
		return aiConsent;
	}

	public void setAiConsent(boolean aiConsent) {
		this.aiConsent = aiConsent;
	}
}
