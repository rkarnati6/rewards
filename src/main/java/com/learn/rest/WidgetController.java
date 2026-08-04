package com.learn.rest;

/*
 * EXERCISE 2.2 — REST controller
 * =====================================================================
 *
 * GOAL
 *   Build a five-verb REST controller using Spring MVC + DTOs.
 *
 * WHAT TO TYPE
 *
 *   1. Class-level annotations:
 *        @RestController
 *        @RequestMapping("/api/widgets")
 *      Imports:
 *        import org.springframework.web.bind.annotation.*;
 *
 *   2. Constructor inject WidgetService:
 *        private final WidgetService service;
 *        public WidgetController(WidgetService service) { this.service = service; }
 *
 *   3. Five endpoints:
 *
 *      // List
 *      @GetMapping
 *      public List<WidgetResponse> list(@RequestParam(required = false) String status) {
 *          return service.list(status).stream().map(WidgetResponse::from).toList();
 *      }
 *
 *      // Get one — throws if missing → handled in advice
 *      @GetMapping("/{id}")
 *      public WidgetResponse get(@PathVariable long id) {
 *          return service.findById(id)
 *              .map(WidgetResponse::from)
 *              .orElseThrow(() -> new WidgetNotFoundException(id));
 *      }
 *
 *      // Create — 201 Created + Location header
 *      @PostMapping
 *      public ResponseEntity<WidgetResponse> create(
 *              @Valid @RequestBody CreateWidgetRequest req,
 *              UriComponentsBuilder uri) {
 *          var w = service.create(req.name(), req.price(), req.status());
 *          var location = uri.path("/api/widgets/{id}").buildAndExpand(w.id()).toUri();
 *          return ResponseEntity.created(location).body(WidgetResponse.from(w));
 *      }
 *
 *      // Patch — partial update
 *      @PatchMapping("/{id}")
 *      public WidgetResponse update(@PathVariable long id, @RequestBody UpdateWidgetRequest req) {
 *          return WidgetResponse.from(service.update(id, req.name(), req.price(), req.status()));
 *      }
 *
 *      // Delete — 204 No Content
 *      @DeleteMapping("/{id}")
 *      @ResponseStatus(HttpStatus.NO_CONTENT)
 *      public void delete(@PathVariable long id) {
 *          service.delete(id);
 *      }
 *
 *   Imports you'll need:
 *      import jakarta.validation.Valid;
 *      import org.springframework.http.HttpStatus;
 *      import org.springframework.http.ResponseEntity;
 *      import org.springframework.web.util.UriComponentsBuilder;
 *      import java.util.List;
 *
 * VERIFY
 *   Run RestApiApp. Curl examples are in the README at
 *   docs/prep/exercises/02-rest-api/README.md.
 *
 *   Key observations:
 *     - POST returns 201 with Location: /api/widgets/1
 *     - GET on missing id returns 404 ProblemDetail (after you build the advice)
 *     - DELETE returns 204 with no body
 *     - Bad request body returns 400 with errors[] array (ProblemDetail extension)
 *
 * BREAK IT
 *   - Remove @Valid → invalid bodies are accepted; the validation never fires.
 *   - Change PathVariable type from long to UUID → 400 on numeric paths.
 * =====================================================================
 */
public class WidgetController {
    // TODO: type the controller as described in the comment block above.
}
