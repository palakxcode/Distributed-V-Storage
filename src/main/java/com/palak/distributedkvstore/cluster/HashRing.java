package com.palak.distributedkvstore.cluster;

import com.palak.distributedkvstore.node.Node;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class HashRing {

    private final TreeMap<Integer, Node> ring = new TreeMap<>();

    private static final int VIRTUAL_NODES = 100;
    private static final int REPLICATION_FACTOR = 3;

    public void addNode(Node node) {
        for (int i = 0; i < VIRTUAL_NODES; i++) {
            int position = hash(node.getNodeId() + "#" + i);
            ring.put(position, node);
        }

        System.out.println("Ring size: " + ring.size());
    }

    public void printRing() {
        for (Map.Entry<Integer, Node> entry : ring.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue().getNodeId());
        }
    }

    public Node getNode(String key) {
        if (ring.isEmpty()) {
            return null;
        }

        int hashVal = hash(key);

        Map.Entry<Integer, Node> storageNode = ring.ceilingEntry(hashVal);

        if (storageNode == null) {
            storageNode = ring.firstEntry();
        }

        return storageNode.getValue();
    }

    /**
     * Returns primary node + replica nodes.
     */
    public List<Node> getReplicaNodes(String key) {

        List<Node> replicas = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        if (ring.isEmpty()) {
            return replicas;
        }

        int hashVal = hash(key);

        // Start from primary position
        SortedMap<Integer, Node> tailMap = ring.tailMap(hashVal);

        // Traverse clockwise from primary to end
        for (Node node : tailMap.values()) {
            if (visited.add(node.getNodeId())) {
                replicas.add(node);

                if (replicas.size() == REPLICATION_FACTOR) {
                    return replicas;
                }
            }
        }

        // Wrap around to beginning
        for (Node node : ring.headMap(hashVal).values()) {
            if (visited.add(node.getNodeId())) {
                replicas.add(node);

                if (replicas.size() == REPLICATION_FACTOR) {
                    return replicas;
                }
            }
        }

        return replicas;
    }

    public Node getAvailableNode(String key) {

        if (ring.isEmpty()) {
            return null;
        }

        int hashVal = hash(key);

        // Start searching from the key's position
        SortedMap<Integer, Node> tailMap = ring.tailMap(hashVal);

        Set<String> visited = new HashSet<>();

        // Traverse clockwise from the key position
        for (Node node : tailMap.values()) {

            // Ignore duplicate virtual nodes
            if (visited.add(node.getNodeId()) && node.isActive()) {
                return node;
            }
        }

        // Wrap around to the beginning of the ring
        for (Node node : ring.headMap(hashVal).values()) {

            if (visited.add(node.getNodeId()) && node.isActive()) {
                return node;
            }
        }

        // No active nodes available
        return null;
    }

    private int hash(String input) {

        try {

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));

            return ByteBuffer.wrap(digest).getInt() & Integer.MAX_VALUE;

        } catch (NoSuchAlgorithmException e) {

            throw new RuntimeException(e);

        }
    }
}