package com.learn.rest;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

/*
 * Already complete — in-memory widget store. Don't edit.
 *
 * The "store" is a ConcurrentHashMap keyed by id. ids are auto-assigned
 * via AtomicLong. Good enough for an exercise; not for production.
 */
@Service
public class WidgetService {

    public record Widget(long id, String name, int price, String status) {}

    private final Map<Long, Widget> store = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Widget create(String name, int price, String status) {
        long id = nextId.getAndIncrement();
        Widget w = new Widget(id, name, price, status);
        store.put(id, w);
        return w;
    }

    public Optional<Widget> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Widget> list(String statusFilter) {
        if (statusFilter == null) return List.copyOf(store.values());
        return store.values().stream()
                .filter(w -> w.status().equalsIgnoreCase(statusFilter))
                .toList();
    }

    public Widget update(long id, String name, Integer price, String status) {
        Widget existing = store.get(id);
        if (existing == null) throw new WidgetNotFoundException(id);
        Widget updated = new Widget(
                id,
                name   != null ? name   : existing.name(),
                price  != null ? price  : existing.price(),
                status != null ? status : existing.status());
        store.put(id, updated);
        return updated;
    }

    public void delete(long id) {
        if (store.remove(id) == null) throw new WidgetNotFoundException(id);
    }
}
