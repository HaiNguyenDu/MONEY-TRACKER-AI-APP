package com.example.moneytrackerai.feature.auth.data.mapper

import android.util.Log
import com.example.moneytrackerai.core.datastore.SessionData
import com.example.moneytrackerai.feature.auth.data.remote.dto.AuthResponseDto
import com.example.moneytrackerai.feature.auth.data.remote.dto.UserDto
import com.example.moneytrackerai.feature.auth.domain.model.AuthSession
import com.example.moneytrackerai.feature.auth.domain.model.User

fun AuthResponseDto.toDomain(): AuthSession {
    val mappedUser = user?.toDomain()
    return AuthSession(
        accessToken = accessToken,
        refreshToken = refreshToken,
        user = mappedUser,
    )
}

fun UserDto.toDomain(): User {
    return User(
        id = id.orEmpty(),
        email = email,
        username = username,
        firstName = firstName,
        lastName = lastName,
        avatar = avatar,
    )
}

fun AuthSession.toSessionData(): SessionData {
    return SessionData(
        accessToken = accessToken,
        refreshToken = refreshToken,
        userId = user?.id,
        email = user?.email,
        username = user?.username,
        firstName = user?.firstName,
        lastName = user?.lastName,
        avatar = user?.avatar,
    )
}

fun SessionData.toAuthSession(): AuthSession {
    val user = userId?.let {
        Log.d("token",this.accessToken.toString())
        User(
            id = it,
            email = email,
            username = username,
            firstName = firstName,
            lastName = lastName,
            avatar = avatar,
        )
    }

    return AuthSession(
        accessToken = accessToken,
        refreshToken = refreshToken,
        user = user,
    )
}
