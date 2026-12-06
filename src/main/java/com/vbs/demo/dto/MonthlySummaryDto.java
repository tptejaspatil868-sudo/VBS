package com.vbs.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MonthlySummaryDto {

    private double totalDeposits;
    private double totalWithdrawals;
    private double totalSent;
    private double totalReceived;
    private int transactionCount;
}
