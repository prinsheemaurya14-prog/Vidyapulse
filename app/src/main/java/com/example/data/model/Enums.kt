package com.example.data.model

enum class PortalRole(val label: String) {
    STUDENT("Student"),
    TEACHER("Teacher"),
    ADMIN("Admin")
}

enum class LiveMode(val label: String) {
    WEBRTC_ROOM("Instant Camera / Screen Room"),
    YOUTUBE("YouTube / Custom Stream")
}

enum class LiveStatus {
    LIVE,
    UPCOMING,
    ENDED
}

enum class ApplicationStatus {
    PENDING,
    APPROVED,
    REJECTED
}

enum class SenderRole {
    STUDENT,
    TEACHER,
    ADMIN
}
