package com.anangkur.budgetku.mapper

import com.anangkur.budgetku.presentation.model.budget.CategoryProjectView
import com.anangkur.budgetku.presentation.model.dashboard.ProjectView
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectMapperTest {

    private val mapper = ProjectMapper(CategoryProjectMapper())

    private fun category(value: Double, spend: Double) = CategoryProjectView(
        id = "cat",
        title = "Food",
        image = "food.png",
        value = value,
        spend = spend
    )

    private fun project(vararg categories: CategoryProjectView) = ProjectView(
        id = "p1",
        title = "Holiday",
        startDate = "2026-01-01",
        endDate = "2026-01-31",
        listCategory = categories.toList()
    )

    @Test
    fun `totals are summed across categories`() {
        val intent = mapper.mapToIntent(
            project(category(value = 500.0, spend = 250.0), category(value = 700.0, spend = 0.0))
        )

        assertEquals(1200.0, intent.totalBudget, 0.0)
        assertEquals(250.0, intent.totalSpend, 0.0)
        assertEquals(950.0, intent.totalRemaining, 0.0)
    }

    @Test
    fun `progress is the remaining share of the budget, as a percentage string`() {
        val intent = mapper.mapToIntent(project(category(value = 1000.0, spend = 250.0)))

        assertEquals(75, intent.progress)
        assertEquals("Remaining: 75%", intent.spendPercentage)
    }

    @Test
    fun `overspending yields negative remaining and progress`() {
        val intent = mapper.mapToIntent(project(category(value = 100.0, spend = 150.0)))

        assertEquals(-50.0, intent.totalRemaining, 0.0)
        assertEquals(-50, intent.progress)
    }

    @Test
    fun `period and category fields carry through to the intent`() {
        val intent = mapper.mapToIntent(project(category(value = 100.0, spend = 40.0)))

        assertEquals("2026-01-01 - 2026-01-31", intent.period)
        assertEquals("Holiday", intent.title)
        assertEquals(1, intent.listCategory.size)
        val mapped = intent.listCategory.first()
        assertEquals("Food", mapped.title)
        assertEquals(60.0, mapped.remaining, 0.0)
    }
}
