package repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MemoryRepository<T> implements Repository<T> {
    private final Map<Integer, T> items = new LinkedHashMap<>();

    @Override
    public void add(int id, T item) {
        if (id <= 0 || item == null || items.containsKey(id)) {
            throw new IllegalArgumentException("Invalid or duplicate ID: " + id);
        }
        items.put(id, item);
    }

    @Override
    public T find(int id) { return items.get(id); }

    @Override
    public List<T> findAll() { return new ArrayList<>(items.values()); }
}
