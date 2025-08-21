package com.example.komprobapp.model.Model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint
import java.util.Date

data class Problem(
    @DocumentId val id: String = "",
    val uid: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val location: GeoPoint = GeoPoint(0.0, 0.0),
    val date: Timestamp = Timestamp(Date()),
    val thanksFrom: List<String> = emptyList<String>(),
    val solved: Boolean= false
){
    fun doesMatchSearchQuery(query: String): Boolean {
        val regex = query.split(" ").joinToString(".*"){
            Regex.escape(it)
        }.toRegex(RegexOption.IGNORE_CASE)
        return regex.containsMatchIn(title)
    }
}

