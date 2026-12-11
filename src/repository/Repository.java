package repository;

import java.util.List;

public interface Repository<T> {
    void add(int id, T item);
    T find(int id);
    List<T> findAll();
}
