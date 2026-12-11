package com.example.worldclocks

/** A country (or city, for countries with several time zones) and its time zone ID. */
data class Place(val name: String, val zoneId: String)

object Countries {
    val list: List<Place> = listOf(
        Place("Pakistan", "Asia/Karachi"),
        Place("Afghanistan", "Asia/Kabul"),
        Place("Argentina", "America/Argentina/Buenos_Aires"),
        Place("Australia (Sydney)", "Australia/Sydney"),
        Place("Australia (Perth)", "Australia/Perth"),
        Place("Bangladesh", "Asia/Dhaka"),
        Place("Brazil (São Paulo)", "America/Sao_Paulo"),
        Place("Canada (Toronto)", "America/Toronto"),
        Place("Canada (Vancouver)", "America/Vancouver"),
        Place("China", "Asia/Shanghai"),
        Place("Egypt", "Africa/Cairo"),
        Place("France", "Europe/Paris"),
        Place("Germany", "Europe/Berlin"),
        Place("Hong Kong", "Asia/Hong_Kong"),
        Place("India", "Asia/Kolkata"),
        Place("Indonesia (Jakarta)", "Asia/Jakarta"),
        Place("Iran", "Asia/Tehran"),
        Place("Iraq", "Asia/Baghdad"),
        Place("Italy", "Europe/Rome"),
        Place("Japan", "Asia/Tokyo"),
        Place("Kenya", "Africa/Nairobi"),
        Place("Kuwait", "Asia/Kuwait"),
        Place("Malaysia", "Asia/Kuala_Lumpur"),
        Place("Mexico (Mexico City)", "America/Mexico_City"),
        Place("Nepal", "Asia/Kathmandu"),
        Place("Netherlands", "Europe/Amsterdam"),
        Place("New Zealand", "Pacific/Auckland"),
        Place("Nigeria", "Africa/Lagos"),
        Place("Oman", "Asia/Muscat"),
        Place("Philippines", "Asia/Manila"),
        Place("Qatar", "Asia/Qatar"),
        Place("Russia (Moscow)", "Europe/Moscow"),
        Place("Saudi Arabia", "Asia/Riyadh"),
        Place("Singapore", "Asia/Singapore"),
        Place("South Africa", "Africa/Johannesburg"),
        Place("South Korea", "Asia/Seoul"),
        Place("Spain", "Europe/Madrid"),
        Place("Sri Lanka", "Asia/Colombo"),
        Place("Sweden", "Europe/Stockholm"),
        Place("Switzerland", "Europe/Zurich"),
        Place("Thailand", "Asia/Bangkok"),
        Place("Turkey", "Europe/Istanbul"),
        Place("UAE", "Asia/Dubai"),
        Place("United Kingdom", "Europe/London"),
        Place("USA (New York)", "America/New_York"),
        Place("USA (Chicago)", "America/Chicago"),
        Place("USA (Denver)", "America/Denver"),
        Place("USA (Los Angeles)", "America/Los_Angeles"),
        Place("USA (Hawaii)", "Pacific/Honolulu"),
        Place("Vietnam", "Asia/Ho_Chi_Minh"),
    )

    /** Countries shown the first time the app opens. */
    val defaults = listOf(
        "Pakistan", "United Kingdom", "USA (New York)",
        "UAE", "Japan", "Australia (Sydney)"
    )
}
