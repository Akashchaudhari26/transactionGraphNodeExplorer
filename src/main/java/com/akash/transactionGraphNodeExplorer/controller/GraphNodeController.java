package com.akash.transactionGraphNodeExplorer.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.akash.transactionGraphNodeExplorer.dto.NodeResponseDto;
import com.akash.transactionGraphNodeExplorer.dto.TransactionFilter;
import com.akash.transactionGraphNodeExplorer.service.GraphNodeService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/graph")
public class GraphNodeController {

    private final GraphNodeService graphNodeService;

    public GraphNodeController(GraphNodeService graphNodeService) {
        this.graphNodeService = graphNodeService;
    }

    @GetMapping("/node/{id}")
    public ResponseEntity<NodeResponseDto> getNodeById(@PathVariable String id,
            @RequestParam(required = false, defaultValue = "1") int maxDepth) {
        if (maxDepth < 0 || maxDepth > 10) {
            throw new IllegalArgumentException("maxDepth must be between 0 and 10");
        }

        // Pass maxDepth to the service
        NodeResponseDto nodeResponse = graphNodeService.getNodeById(id, maxDepth);
        return ResponseEntity.ok(nodeResponse);
    }

    @PostMapping("/node/{id}/children-transactions")
    public ResponseEntity<NodeResponseDto> getFilteredNodeByChildTransaction(
            @RequestBody TransactionFilter transactionFilter, @PathVariable String id) {
        // TODO: process POST request
        NodeResponseDto nodeResponse = graphNodeService.getNodeByIdAndChildTransaction(id, transactionFilter);
        return ResponseEntity.ok(nodeResponse);
    }

}
