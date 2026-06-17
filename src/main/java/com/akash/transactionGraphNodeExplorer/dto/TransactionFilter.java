package com.akash.transactionGraphNodeExplorer.dto;

import lombok.Data;

@Data
public class TransactionFilter {
    private Double minAmount;
    private Double maxAmount;
    private String transactionType;
}
