package com.akash.transactionGraphNodeExplorer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class ErrorResponseDto {
    String errorCode;
    String errorMessage;
}
