package com.akash.transactionGraphNodeExplorer.dto;

import java.util.List;

import com.akash.transactionGraphNodeExplorer.model.Node;
import com.akash.transactionGraphNodeExplorer.model.Transaction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NodeResponseDto {
    Node node;
    int level;
    List<String> parentChain;
    List<Node> directChildren;
    List<Transaction> nextLevelTransactions;
    boolean isRoot;
    boolean isLeaf;
    List<TreeNodeDto> childrenTree;

}
