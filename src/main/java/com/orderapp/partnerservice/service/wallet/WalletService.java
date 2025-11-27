package com.orderapp.partnerservice.service.wallet;

import com.orderapp.partnerservice.dto.wallet.*;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface WalletService {
    WalletResponse getWalletInfo();

    Page<TransactionResponse> getTransactions(
            String type, String status, LocalDate startDate, LocalDate endDate, int page, int limit
    );

    String requestDeposit(DepositRequest request, String ipAddress);

    void requestWithdraw(WithdrawRequest request);

    String getAccessCode(String password); // Lấy mã truy cập ví
}