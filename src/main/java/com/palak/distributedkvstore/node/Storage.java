package com.palak.distributedkvstore.node;

import java.util.concurrent.ConcurrentHashMap;

public class Storage {

    private final ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();

    public void put(String key, String value) {
        map.put(key, value);
    }

    public String get(String key) {
        return map.get(key);
    }

    public void delete(String key) {
        map.remove(key);
    }

    public boolean contains(String key) {
        return map.containsKey(key);
    }
    @Override
    public String toString() {
        return map.toString();
    }
}