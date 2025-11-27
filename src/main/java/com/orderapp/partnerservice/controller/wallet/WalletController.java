package com.orderapp.partnerservice.controller.wallet;

import com.orderapp.partnerservice.dto.wallet.*;
import com.orderapp.partnerservice.service.wallet.WalletService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/v1/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    // 5.1 & 5.2 Lấy thông tin ví & số dư
    @GetMapping
    public ResponseEntity<WalletResponse> getWallet() {
        return ResponseEntity.ok(walletService.getWalletInfo());
    }

    // 5.3 & 5.4 Lịch sử giao dịch (có lọc)
    @GetMapping("/transactions")
    public ResponseEntity<Page<TransactionResponse>> getHistory(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(walletService.getTransactions(type, status, startDate, endDate, page, limit));
    }

    // 5.5 Nạp tiền (Trả về URL thanh toán)
    @PostMapping("/deposit")
    public ResponseEntity<String> deposit(@RequestBody DepositRequest request, HttpServletRequest servletRequest) {
        String paymentUrl = walletService.requestDeposit(request, servletRequest.getRemoteAddr());
        return ResponseEntity.ok(paymentUrl);
    }

    // 5.7 Lấy mã truy cập ví (để Rút tiền)
    @PostMapping("/get-access-code")
    public ResponseEntity<Map<String, String>> getAccessCode(@RequestBody Map<String, String> body) {
        String password = body.get("password");
        String code = walletService.getAccessCode(password);
        return ResponseEntity.ok(Map.of("accessCode", code));
    }

    // 5.6 Rút tiền
    @PostMapping("/withdraw")
    public ResponseEntity<String> withdraw(@RequestBody WithdrawRequest request) {
        walletService.requestWithdraw(request);
        return ResponseEntity.ok("Yêu cầu rút tiền thành công. Vui lòng chờ Admin phê duyệt.");
    }
}