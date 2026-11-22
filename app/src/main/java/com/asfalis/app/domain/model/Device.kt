package com.asfalis.app.domain.model

data class Device(
    val id: String,
    val childId: String,
    val deviceName: String,
    val pairedAt: Long,
    val lastSeenAt: Long
)
