package com.palak.distributedkvstore.api;

import com.palak.distributedkvstore.cluster.Cluster;
import com.palak.distributedkvstore.cluster.HashRing;
import com.palak.distributedkvstore.model.KeyValueRequest;
import com.palak.distributedkvstore.node.Node;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/store")
public class Controller {

    private final Cluster cluster = new Cluster();
    private final HashRing hashRing = new HashRing();

    public Controller() {

        Node node1 = new Node("Node-1");
        Node node2 = new Node("Node-2");
        Node node3 = new Node("Node-3");

        cluster.addNode(node1);
        cluster.addNode(node2);
        cluster.addNode(node3);

        hashRing.addNode(node1);
        hashRing.addNode(node2);
        hashRing.addNode(node3);

        hashRing.printRing();
    }

    @PutMapping
    public String put(@RequestBody KeyValueRequest request) {

        List<Node> replicas = hashRing.getReplicaNodes(request.getKey());

        StringBuilder response = new StringBuilder();
        response.append("Stored in: ");

        System.out.println("Replicating key '" + request.getKey() + "' to:");

        for (Node node : replicas) {

            if (!node.isActive()) {
                System.out.println(" -> " + node.getNodeId() + " is DOWN. Skipping.");
                continue;
            }

            node.put(request.getKey(), request.getValue());

            System.out.println(" -> Stored in " + node.getNodeId());

            response.append(node.getNodeId()).append(" ");
        }

        return response.toString();
    }

    @GetMapping("/{key}")
    public String get(@PathVariable String key) {

        List<Node> replicas = hashRing.getReplicaNodes(key);

        System.out.println("Searching for key '" + key + "'");

        for (Node node : replicas) {

            if (!node.isActive()) {
                System.out.println("Skipping " + node.getNodeId() + " (DOWN)");
                continue;
            }

            System.out.println("Checking " + node.getNodeId());

            String value = node.get(key);

            if (value != null) {
                System.out.println("Found in " + node.getNodeId());
                return value;
            }
        }

        return "Key not found";
    }

    @PostMapping("/fail/{nodeId}")
    public String failNode(@PathVariable String nodeId) {

        Node node = cluster.getNodeById(nodeId);

        if (node == null) {
            return "Node not found";
        }

        if (!node.isActive()) {
            return nodeId + " is already DOWN";
        }

        node.fail();

        System.out.println(nodeId + " has FAILED.");

        return nodeId + " is now DOWN";
    }

    @PostMapping("/recover/{nodeId}")
    public String recoverNode(@PathVariable String nodeId) {

        Node node = cluster.getNodeById(nodeId);

        if (node == null) {
            return "Node not found";
        }

        if (node.isActive()) {
            return nodeId + " is already ACTIVE";
        }

        node.recover();

        System.out.println(nodeId + " has RECOVERED.");

        return nodeId + " is now ACTIVE";
    }

    @GetMapping("/status")
    public String status() {

        StringBuilder sb = new StringBuilder();

        for (Node node : cluster.getNodes()) {

            sb.append(node.getNodeId())
            .append(" : ")
            .append(node.isActive() ? "ACTIVE" : "DOWN")
            .append("\n");
        }

        return sb.toString();
    }

    @DeleteMapping("/{key}")
    public String delete(@PathVariable String key) {

        List<Node> replicas = hashRing.getReplicaNodes(key);

        System.out.println("Deleting key '" + key + "' from:");

        for (Node node : replicas) {

            if (!node.isActive()) {
                System.out.println(" -> " + node.getNodeId() + " is DOWN. Skipping.");
                continue;
            }

            node.delete(key);

            System.out.println(" -> Deleted from " + node.getNodeId());
        }

        return "Deleted from all replicas";
    }

    @GetMapping("/debug")
    public String debug() {

        for (Node node : cluster.getNodes()) {
            node.printStorage();
        }

        return "Printed";
}
}