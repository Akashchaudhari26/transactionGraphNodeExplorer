package com.akash.transactionGraphNodeExplorer.model;

import lombok.Data;

/**
 * {
 * "txnId": "T1",
 * "direction": "CREDIT",
 * "txnType": "TRANSFER",
 * "amount": 1050.0,
 * "currency": "INR",
 * "timestamp": "2025-01-01T10:00:00Z",
 * "description": "TRANSFER transaction T1 on ACC1001"
 * }
 */

@Data
public class Transaction {
    private String txnId;
    private String direction;
    private String txnType;
    private Double amount;
    private String currency;
    private String timestamp;
    private String description;
}
