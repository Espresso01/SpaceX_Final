package ru.fefu.spacex.ui.common

import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorMapper {
    fun mapErrorToString(e: Throwable): String {
        return when (e) {
            is SocketTimeoutException ->
                "Timeout: сервер долго не отвечает"
            is UnknownHostException ->
                "Нет подключения к интернету"
            else ->
                "Ошибка: ${e.localizedMessage ?: "неизвестная ошибка"}"
        }
    }
}