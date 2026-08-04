package com.learn.rest;

/*
 * EXERCISE 2.3 — Global exception handler with ProblemDetail
 * =====================================================================
 *
 * GOAL
 *   Catch exceptions thrown by the controller and turn them into
 *   RFC 7807 ProblemDetail responses.
 *
 * WHAT TO TYPE
 *
 *   1. Class-level: @RestControllerAdvice
 *      Import: import org.springframework.web.bind.annotation.RestControllerAdvice;
 *
 *   2. Handler for WidgetNotFoundException → 404:
 *
 *      @ExceptionHandler(WidgetNotFoundException.class)
 *      public ProblemDetail handleNotFound(WidgetNotFoundException ex) {
 *          return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
 *      }
 *
 *   3. Handler for validation failures → 400 with field errors:
 *
 *      @ExceptionHandler(MethodArgumentNotValidException.class)
 *      public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
 *          ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
 *          pd.setTitle("Validation failed");
 *          pd.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
 *                  .map(fe -> Map.of("field", fe.getField(), "message", fe.getDefaultMessage()))
 *                  .toList());
 *          return pd;
 *      }
 *
 *   4. Catch-all handler → 500:
 *
 *      @ExceptionHandler(Exception.class)
 *      public ProblemDetail handleAll(Exception ex) {
 *          return ProblemDetail.forStatusAndDetail(
 *                  HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
 *      }
 *
 *   Imports:
 *      import org.springframework.http.HttpStatus;
 *      import org.springframework.http.ProblemDetail;
 *      import org.springframework.web.bind.annotation.ExceptionHandler;
 *      import org.springframework.web.bind.MethodArgumentNotValidException;
 *      import java.util.Map;
 *
 * RESOLUTION ORDER
 *   - Controller-local @ExceptionHandler beats global advice.
 *   - More specific exception type beats less specific.
 *   - Otherwise, the Exception.class handler catches.
 *
 * VERIFY
 *   - GET /api/widgets/999  → 404 ProblemDetail with detail "Widget not found: 999"
 *   - POST with bad body    → 400 ProblemDetail with errors[] array
 *   - Force a NullPointerException somewhere → 500 generic message
 * =====================================================================
 */
public class GlobalExceptionHandler {
    // TODO: type the three @ExceptionHandler methods.
}
