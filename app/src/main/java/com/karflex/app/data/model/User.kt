package com.karflex.app.data.model

/** A registered user, without the password hash. */
data class User(
    val id: Long,
    val username: String,
    val phoneNumber: String,
)

/** A user plus their stored password hash. Only used inside the login check; never shown or logged. */
data class UserCredentials(
    val user: User,
    val passwordHash: String,
)
