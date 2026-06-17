package com.akash.transactionGraphNodeExplorer.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.akash.transactionGraphNodeExplorer.datastore.GraphDataStore;
import com.akash.transactionGraphNodeExplorer.dto.NodeResponseDto;
import com.akash.transactionGraphNodeExplorer.dto.TransactionFilter;
import com.akash.transactionGraphNodeExplorer.dto.TreeNodeDto;
import com.akash.transactionGraphNodeExplorer.exception.CycleDetectedException;
import com.akash.transactionGraphNodeExplorer.exception.NodeNotFoundException;
import com.akash.transactionGraphNodeExplorer.model.HierarchyDetails;
import com.akash.transactionGraphNodeExplorer.model.Node;
import com.akash.transactionGraphNodeExplorer.model.Transaction;

@Service
public class GraphNodeService {

    private final GraphDataStore graphDataStore;

    public GraphNodeService(GraphDataStore graphDataStore) {
        this.graphDataStore = graphDataStore;
    }

    public NodeResponseDto getNodeById(String nodeId, int maxDepth) {
        Node node = graphDataStore.getGraphNodeById(nodeId);
        if (node == null) {
            throw new NodeNotFoundException("Node with ID " + nodeId + " not found");
        }

        HierarchyDetails hierarchy = getHierarchyDetails(node);

        List<Node> directChildren = graphDataStore.getChildrenByParentId(nodeId);
        List<Transaction> nextLevelTransactions = new ArrayList<>();
        for (Node child : directChildren) {
            if (child.getTransactions() != null) {
                nextLevelTransactions.addAll(child.getTransactions());
            }
        }
        boolean isRoot = (node.getParentId() == null || graphDataStore.getGraphNodeById(node.getParentId()) == null);
        boolean isLeaf = directChildren.isEmpty();

        List<TreeNodeDto> childrenTree = null;
        if (maxDepth > 1) {
            Set<String> visitedDown = new HashSet<>();
            visitedDown.add(nodeId);
            childrenTree = buildChildrenTree(nodeId, 1, maxDepth, visitedDown);
        }

        NodeResponseDto responseDto = new NodeResponseDto(node, hierarchy.level(), hierarchy.parentChain(),
                directChildren,
                nextLevelTransactions, isRoot, isLeaf, null);

        if (childrenTree != null) {
            responseDto.setChildrenTree(childrenTree);
        }

        return responseDto;
    }

    private List<TreeNodeDto> buildChildrenTree(String nodeId, int currentDepth, int maxDepth, Set<String> visited) {
        // Implementation for building the children tree
        List<Node> children = graphDataStore.getChildrenByParentId(nodeId);
        if (children.isEmpty()) {
            return new ArrayList<>();
        }
        List<TreeNodeDto> childrenTree = new ArrayList<>();
        for (Node child : children) {
            if (visited.contains(child.getId())) {
                throw new CycleDetectedException("Cycle detected in the graph at node ID: " + child.getId());
            }
            visited.add(child.getId());
            TreeNodeDto childTreeNode = new TreeNodeDto(child);
            if (currentDepth < maxDepth) {
                List<TreeNodeDto> grandChildrenTree = buildChildrenTree(child.getId(), currentDepth + 1, maxDepth,
                        visited);
                childTreeNode.setChildrenTree(grandChildrenTree);
            }
            childrenTree.add(childTreeNode);
            visited.remove(child.getId());
        }
        return childrenTree;
    }

    private HierarchyDetails getHierarchyDetails(Node node) {
        List<String> parentChain = new ArrayList<>();
        int level = 0;

        Set<String> visitedNodes = new HashSet<>();
        visitedNodes.add(node.getId());

        Node currentNode = node;
        while (currentNode.getParentId() != null) {
            String parentId = currentNode.getParentId();
            if (visitedNodes.contains(parentId)) {
                throw new CycleDetectedException("Cycle detected in the graph at node ID: " + parentId);
            }
            Node parentNode = graphDataStore.getGraphNodeById(parentId);
            if (parentNode == null) {
                break;
            }
            parentChain.add(0, parentNode.getId());
            visitedNodes.add(parentId);
            currentNode = parentNode;
            level++;
        }

        return new HierarchyDetails(level, parentChain);
    }

    public NodeResponseDto getNodeByIdAndChildTransaction(String nodeId, TransactionFilter transactionFilter) {
        NodeResponseDto nodeResponse = getNodeById(nodeId, 1);

        List<Transaction> filteredTransactions = new ArrayList<>();
        for (Node child : nodeResponse.getDirectChildren()) {
            if (child.getTransactions() != null) {
                for (Transaction transaction : child.getTransactions()) {
                    if (matchesFilter(transaction, transactionFilter)) {
                        filteredTransactions.add(transaction);
                    }
                }
            }
        }
        nodeResponse.setNextLevelTransactions(filteredTransactions);
        return nodeResponse;
    }

    private boolean matchesFilter(Transaction transaction, TransactionFilter filter) {
        if (filter.getMinAmount() != null && transaction.getAmount() < filter.getMinAmount()) {
            return false;
        }
        if (filter.getMaxAmount() != null && transaction.getAmount() > filter.getMaxAmount()) {
            return false;
        }
        if (filter.getTransactionType() != null
                && !transaction.getTxnType().equalsIgnoreCase(filter.getTransactionType())) {
            return false;
        }
        return true;
    }
}
