package com.nammakelsa.app
import com.google.firebase.firestore.DocumentId

data class Worker(
    @DocumentId val docId: String = "",
    val name: String = "",
    val skill: String = "",
    val phone: String = "",
    val location: String = "",
    val wage: String = "",
    val available: Boolean = false
)
