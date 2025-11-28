package ru.myitschool.work.domain.usecase

class IsValidCodeUseCase {
    operator fun invoke(code: String): Boolean {
        if (code.isEmpty()) return false
        if (code.length != 4) return false

        return code.all { char ->
            char in 'a'..'z' || char in 'A'..'Z' || char in '0'..'9'
        }
    }

}