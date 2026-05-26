package edu.cit.rosero.orderhq.feature.orders

enum class SortField { NONE, DATE_ORDERED, DATE_TO_DELIVER, AMOUNT }
enum class SortDirection { ASC, DESC }

data class SortFilterState(
    val activeStatuses: Set<String> = emptySet(),
    val sortField: SortField = SortField.NONE,
    val sortDirection: SortDirection = SortDirection.ASC
)
