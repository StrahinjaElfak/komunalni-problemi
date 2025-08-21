package com.example.komprobapp.model.Model

data class Filter(
    var category: String = "",
    var distance: Int = 10000,
    var startDate: Long? = null,
    var endDate: Long? = null

)