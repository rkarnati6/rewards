package com.learn.rest;

/*
 * EXERCISE 2.1 — Request validation
 * =====================================================================
 *
 * GOAL
 *   Convert this class to a record with Bean Validation annotations.
 *
 * WHAT TO TYPE
 *
 *   Replace the placeholder class with this record:
 *
 *      public record CreateWidgetRequest(
 *              @NotBlank @Size(max = 50)
 *              String name,
 *
 *              @Min(0) @Max(1_000_000)
 *              int price,
 *
 *              @Pattern(regexp = "ACTIVE|INACTIVE|ARCHIVED")
 *              String status
 *      ) {}
 *
 *   Imports:
 *      import jakarta.validation.constraints.Min;
 *      import jakarta.validation.constraints.Max;
 *      import jakarta.validation.constraints.NotBlank;
 *      import jakarta.validation.constraints.Pattern;
 *      import jakarta.validation.constraints.Size;
 *
 * Activation: when the controller method takes
 *   @Valid @RequestBody CreateWidgetRequest, Spring validates it before
 *   the method runs. Failures throw MethodArgumentNotValidException,
 *   which your @RestControllerAdvice converts to 400 ProblemDetail.
 *
 * BREAK IT
 *   - Send {"name":"","price":-1,"status":"NOPE"} → 400 with three
 *     errors in the response.
 * =====================================================================
 */
public class CreateWidgetRequest {

    // TODO: convert to a record with the validation constraints listed above.
    // Placeholder so the file compiles before you do the conversion:
    public String  name()   { return null; }
    public int     price()  { return 0; }
    public String  status() { return null; }
}
