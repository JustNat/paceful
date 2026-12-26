package com.g3tech.paceful.data

import kotlinx.coroutines.CancellationException

internal inline fun <T> runCatchingDb(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (err: CancellationException) {
    throw err
} catch (err: Exception) {
    Result.failure(err)
}
