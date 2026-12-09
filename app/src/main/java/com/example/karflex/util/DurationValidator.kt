package com.example.karflex.util

import androidx.annotation.StringRes
import com.example.karflex.R

object DurationValidator {

    sealed class Result {
        data class Valid(val days: Int) : Result()
        data class Invalid(@StringRes val messageRes: Int) : Result()
    }


    fun validate(input: String): Result {
        val text = input.trim()
        if (text.isEmpty()) return Result.Invalid(R.string.msg_duration_required)

        val days = text.toIntOrNull()
            ?: return Result.Invalid(R.string.msg_duration_not_number)

        if (days <= 0) return Result.Invalid(R.string.msg_duration_min)
        return Result.Valid(days)
    }
}