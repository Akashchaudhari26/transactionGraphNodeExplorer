package com.akash.transactionGraphNodeExplorer.model;

import java.util.List;

import lombok.Data;

/**
 * {
 * "id": "N1",
 * "parentId": null,
 * "name": "Node 1",
 * "accountNumber": "ACC1001",
 * "transactions": [
 * {
 * "txnId": "T1",
 * "direction": "CREDIT",
 * "txnType": "TRANSFER",
 * "amount": 1050.0,
 * "currency": "INR",
 * "timestamp": "2025-01-01T10:00:00Z",
 * "description": "TRANSFER transaction T1 on ACC1001"
 * },
 * {
 * "txnId": "T2",
 * "direction": "DEBIT",
 * "txnType": "POS",
 * "amount": 1100.0,
 * "currency": "INR",
 * "timestamp": "2025-01-01T11:00:00Z",
 * "description": "POS transaction T2 on ACC1001"
 * },
 * {
 * "txnId": "T3",
 * "direction": "CREDIT",
 * "txnType": "ATM",
 * "amount": 1150.0,
 * "currency": "INR",
 * "timestamp": "2025-01-01T12:00:00Z",
 * "description": "ATM transaction T3 on ACC1001"
 * },
 * {
 * "txnId": "T4",
 * "direction": "DEBIT",
 * "txnType": "SALARY",
 * "amount": 1200.0,
 * "currency": "INR",
 * "timestamp": "2025-01-01T13:00:00Z",
 * "description": "SALARY transaction T4 on ACC1001"
 * },
 * {
 * "txnId": "T5",
 * "direction": "CREDIT",
 * "txnType": "TRANSFER",
 * "amount": 1250.0,
 * "currency": "INR",
 * "timestamp": "2025-01-01T14:00:00Z",
 * "description": "TRANSFER transaction T5 on ACC1001"
 * }
 * ]
 * }
 */

@Data
public class Node {
    private String id;
    private String parentId;
    private String name;
    private String accountNumber;
    private List<Transaction> transactions;
}
