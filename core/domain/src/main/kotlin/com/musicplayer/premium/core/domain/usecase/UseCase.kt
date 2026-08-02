package com.musicplayer.premium.core.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Base class for use cases. Every use case should extend this and implement [execute].
 *
 * @param T The return type of the use case
 * @param P The parameter type (use Unit if no params)
 */
abstract class UseCase<in P, out T>(
    private val dispatcher: CoroutineDispatcher
) {
    abstract suspend fun execute(params: P): T

    suspend operator fun invoke(params: P): T = withContext(dispatcher) {
        execute(params)
    }
}
