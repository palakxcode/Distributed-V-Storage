package com.palak.distributedkvstore.node;

public class Node {

    private final String nodeId;
    private final Storage storage;
    private boolean active;

    public Node(String nodeId) {
        this.nodeId = nodeId;
        this.storage = new Storage();
        this.active = true;
    }

    public void put(String key, String value) {
        storage.put(key, value);
    }

    public String get(String key) {
        return storage.get(key);
    }

    public void delete(String key) {
        storage.delete(key);
    }

    public boolean contains(String key) {
        return storage.contains(key);
    }

    public String getNodeId() {
        return nodeId;
    }

    // Returns whether the node is available
    public boolean isActive() {
        return active;
    }

    // Simulate a node failure
    public void fail() {
        this.active = false;
    }

    // Simulate node recovery
    public void recover() {
        this.active = true;
    }

    public void printStorage() {
        System.out.println(nodeId + " -> " + storage);
    }
}