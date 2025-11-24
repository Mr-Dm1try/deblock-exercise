package org.deblock.exercise.api

import jakarta.validation.ConstraintViolationException
import mu.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    companion object {
        private val logger = KotlinLogging.logger {}
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(e: MethodArgumentNotValidException): ProblemDetail {
        logger.error(e) {}
        val details = e.bindingResult.fieldErrors.map { "${it.field}: ${it.defaultMessage}" }
        return problem(HttpStatus.BAD_REQUEST, "Validation failed", details)
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(e: ConstraintViolationException): ProblemDetail {
        logger.error(e) {}
        val details = e.constraintViolations.map { "${it.propertyPath}: ${it.message}" }
        return problem(HttpStatus.BAD_REQUEST, "Validation failed", details)
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(e: IllegalArgumentException): ProblemDetail =
        problem(HttpStatus.BAD_REQUEST, e.message ?: "Invalid request")
            .also { logger.error(e) {} }

    @ExceptionHandler(Exception::class)
    fun handleException(e: Exception): ProblemDetail =
        problem(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error")
            .also { logger.error(e) {} }

    private fun problem(status: HttpStatus, detail: String, issues: List<String> = emptyList()): ProblemDetail =
        ProblemDetail.forStatusAndDetail(status, detail).apply {
            if (issues.isNotEmpty()) {
                setProperty("details", issues)
            }
        }
}

