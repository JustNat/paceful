package com.g3tech.paceful.domain.model.settings

/** How many days before a deadline the user wants to be notified. [days] is null when disabled. */
enum class NotificationLeadTime(val days: Int?) {
    OFF(null),
    SAME_DAY(0),
    ONE_DAY(1),
    TWO_DAYS(2),
    THREE_DAYS(3),
    ONE_WEEK(7),
}
