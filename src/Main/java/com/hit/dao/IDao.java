package com.hit.dao;

import java.io.Serializable;
import java.util.Map;

public interface IDao<T extends Serializable> {
    void save(Long id, T t);

    void delete(Long id);

    T find(Long id);

    Map<Long, T> loadAll();
}