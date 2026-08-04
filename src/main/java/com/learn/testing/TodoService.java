package com.learn.testing;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class TodoService {

    private final Map<Long, Todo> store = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Todo create(String title) {
        long id = nextId.getAndIncrement();
        Todo t = new Todo(id, title, false);
        store.put(id, t);
        return t;
    }

    public Todo complete(long id) {
        Todo current = store.get(id);
        if (current == null) throw new TodoNotFoundException(id);
        Todo done = new Todo(current.id(), current.title(), true);
        store.put(id, done);
        return done;
    }

    public Todo find(long id) {
        return Optional.ofNullable(store.get(id))
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    public int count() { return store.size(); }
}
