package com.hit.dao;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class DaoFileImpl<T extends Serializable> implements IDao<T> {
    private final String filePath;

    public DaoFileImpl(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void save(Long id, T t) {
        Map<Long, T> data = loadAll();
        data.put(id, t);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<Long, T> loadAll() {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) return new HashMap<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (Map<Long, T>) ois.readObject();
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    @Override
    public void delete(Long id) {
        Map<Long, T> data = loadAll();
        data.remove(id);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public T find(Long id) {
        return loadAll().get(id);
    }
}