package com.akash.transactionGraphNodeExplorer.dto;

import java.util.List;

import com.akash.transactionGraphNodeExplorer.model.Node;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TreeNodeDto {
    private String id;
    private String name;
    private String accountNumber;
    private List<TreeNodeDto> childrenTree;

    public TreeNodeDto(Node node) {
        this.id = node.getId();
        this.name = node.getName();
        this.accountNumber = node.getAccountNumber();
    }

}
