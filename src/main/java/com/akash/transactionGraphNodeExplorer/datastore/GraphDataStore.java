package com.akash.transactionGraphNodeExplorer.datastore;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.akash.transactionGraphNodeExplorer.model.GraphDataWrapper;
import com.akash.transactionGraphNodeExplorer.model.Node;

import jakarta.annotation.PostConstruct;
import com.fasterxml.jackson.databind.ObjectMapper; // ✓ Correct

@Component
public class GraphDataStore {

    private final Map<String, Node> graphNodeMap = new HashMap<>();
    private final Map<String, List<Node>> childrenByParentId = new HashMap<>();

    @PostConstruct
    public void init() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            InputStream inputStream = getClass().getResourceAsStream("/transactions-graph.json");
            GraphDataWrapper graphDataWrapper = objectMapper.readValue(inputStream, GraphDataWrapper.class);
            graphDataWrapper.getNodes().forEach(node -> {
                graphNodeMap.put(node.getId(), node);
                childrenByParentId.computeIfAbsent(node.getParentId(), k -> new ArrayList<>()).add(node);
            });
        } catch (Exception e) {
            throw new RuntimeException("Error initializing graph data", e);
        }
    }

    public Node getGraphNodeById(String id) {
        return graphNodeMap.get(id);
    }

    public List<Node> getChildrenByParentId(String parentId) {
        return childrenByParentId.getOrDefault(parentId, new ArrayList<>());
    }
}
