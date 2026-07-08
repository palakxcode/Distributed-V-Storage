package com.palak.distributedkvstore.cluster;

import com.palak.distributedkvstore.node.Node;

import java.util.ArrayList;
import java.util.List;

public class Cluster {

    private final List<Node> nodes = new ArrayList<>();

    public void addNode(Node node) {
        nodes.add(node);
    }

    public void removeNode(Node node) {
        nodes.remove(node);
    }

    public List<Node> getNodes() {
        return nodes;
    }

    public Node getNodeById(String nodeId) {

        for (Node node : nodes) {
            if (node.getNodeId().equals(nodeId)) {
                return node;
            }
        }

        return null;
    }
}