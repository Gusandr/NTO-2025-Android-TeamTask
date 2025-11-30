package ru.myitschool.work.domain.exception

class ServerException(val code: Int, message: String) : Exception(message)