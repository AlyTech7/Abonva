package com.abonva.app.ui

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
import com.abonva.app.data.CrisisPlanDto
import com.abonva.app.databinding.SheetPlanBinding
import com.abonva.app.formatEuro

object CrisisPlanBinder {
    fun bind(context: Context, sheet: SheetPlanBinding, plan: CrisisPlanDto) {
        sheet.planSummary.text = plan.summary.ifBlank {
            if (plan.underBudget) "Ya estás bajo presupuesto." else "Hay margen que recuperar este mes."
        }
        sheet.planSavingAmount.text = "${formatEuro(context, plan.totalSaving)} / mes"
        sheet.planSavingMeta.text = buildString {
            append("Ahora ${formatEuro(context, plan.currentMonthly)}")
            append(" → ${formatEuro(context, plan.afterMonthly)}")
            if (plan.budget > 0) append(" · presupuesto ${formatEuro(context, plan.budget)}")
        }

        val stepsAdapter = IntelScoreAdapter()
        sheet.planStepsList.layoutManager = LinearLayoutManager(context)
        sheet.planStepsList.adapter = stepsAdapter
        val steps = plan.steps.mapIndexed { index, step ->
            Triple(
                String.format("%02d", index + 1),
                "${step.name} · ${step.action}",
                "${step.reason} · ${formatEuro(context, step.monthlySaving)}/mes",
            )
        }
        stepsAdapter.submit(
            steps.ifEmpty {
                listOf(
                    Triple("01", "Sin pasos concretos", "No hay recortes prioritarios ahora mismo."),
                )
            },
        )
    }
}
