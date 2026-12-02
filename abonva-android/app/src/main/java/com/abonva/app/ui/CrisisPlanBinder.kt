package com.abonva.app.ui

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
import com.abonva.app.data.CrisisPlanDto
import com.abonva.app.data.CrisisStepDto
import com.abonva.app.databinding.SheetPlanBinding
import com.abonva.app.formatEuro

object CrisisPlanBinder {
    fun bind(
        context: Context,
        sheet: SheetPlanBinding,
        plan: CrisisPlanDto,
        onPause: (Long) -> Unit = {},
        onCancel: (Long) -> Unit = {},
    ) {
        sheet.planSummary.text = plan.summary.ifBlank {
            if (plan.underBudget) "Ya estás bajo presupuesto." else "Hay margen que recuperar este mes."
        }
        sheet.planSavingAmount.text = "${formatEuro(context, plan.totalSaving)} / mes"
        sheet.planSavingMeta.text = buildString {
            append("Ahora ${formatEuro(context, plan.currentMonthly)}")
            append(" → ${formatEuro(context, plan.afterMonthly)}")
            if (plan.budget > 0) append(" · presupuesto ${formatEuro(context, plan.budget)}")
        }

        val stepsAdapter = PlanStepAdapter(onPause, onCancel)
        sheet.planStepsList.layoutManager = LinearLayoutManager(context)
        sheet.planStepsList.adapter = stepsAdapter
        stepsAdapter.submit(plan.steps)
    }
}