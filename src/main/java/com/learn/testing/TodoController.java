package com.learn.testing;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService service;
    public TodoController(TodoService service) { this.service = service; }

    @PostMapping
    public Todo create(@RequestBody CreateRequest req) {
        return service.create(req.title());
    }

    @GetMapping("/{id}")
    public Todo get(@PathVariable long id) {
        return service.find(id);
    }

    @PostMapping("/{id}/complete")
    public Todo complete(@PathVariable long id) {
        return service.complete(id);
    }

    public record CreateRequest(String title) {}
}
