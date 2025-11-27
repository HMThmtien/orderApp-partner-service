package com.orderapp.partnerservice.service.wallet.impl;

import com.orderapp.partnerservice.dto.wallet.*;
import com.orderapp.partnerservice.entity.partnerdb.Partner;
import com.orderapp.partnerservice.entity.partnerdb.Transaction;
import com.orderapp.partnerservice.entity.partnerdb.Wallet;
import com.orderapp.partnerservice.repository.partnerdb.PartnerRepository;
import com.orderapp.partnerservice.repository.partnerdb.TransactionRepository;
import com.orderapp.partnerservice.repository.partnerdb.WalletRepository;
import com.orderapp.partnerservice.service.wallet.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final PartnerRepository partnerRepository;

    private Partner getCurrentPartner() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Partner principal = (Partner) authentication.getPrincipal();
        return partnerRepository.findById(principal.getId()).orElseThrow();
    }

    private Wallet getMyWallet() {
        return walletRepository.findByPartnerId(getCurrentPartner().getId())
                .orElseThrow(() -> new RuntimeException("Chưa kích hoạt ví"));
    }

    @Override
    public WalletResponse getWalletInfo() {
        Wallet wallet = getMyWallet();
        WalletResponse res = new WalletResponse();
        res.setId(wallet.getId());
        res.setBalance(wallet.getBalance());
        return res;
    }

    @Override
    public Page<TransactionResponse> getTransactions(String typeStr, String statusStr, LocalDate startDate, LocalDate endDate, int page, int limit) {
        Wallet wallet = getMyWallet();

        // Convert String sang Enum
        Transaction.TransactionType type = typeStr != null ? Transaction.TransactionType.valueOf(typeStr) : null;
        Transaction.TransactionStatus status = statusStr != null ? Transaction.TransactionStatus.valueOf(statusStr) : null;
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime end = endDate != null ? endDate.atTime(23, 59, 59) : null;

        Page<Transaction> pageResult = transactionRepository.findTransactions(
                wallet.getId(), type, status, start, end, PageRequest.of(page, limit)
        );

        return pageResult.map(t -> {
            TransactionResponse res = new TransactionResponse();
            res.setId(t.getId());
            res.setAmount(t.getAmount());
            res.setType(t.getType().name());
            res.setSource(t.getSource().name());
            res.setStatus(t.getStatus().name());
            res.setDescription(t.getDescription());
            res.setTransactionDate(t.getTransactionDate());
            res.setOrderId(t.getOrderId());
            return res;
        });
    }

    @Override
    public String requestDeposit(DepositRequest request, String ipAddress) {
        Wallet wallet = getMyWallet();

        // 1. Tạo giao dịch PENDING
        Transaction trans = Transaction.builder()
                .walletId(wallet.getId())
                .amount(request.getAmount())
                .type(Transaction.TransactionType.DEPOSIT)
                .source(Transaction.TransactionSource.VNPAY)
                .status(Transaction.TransactionStatus.PENDING) // Chờ thanh toán
                .description("Nạp tiền vào ví")
                .ipRequest(ipAddress)
                .transactionDate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(trans);

        // 2. Giả lập trả về URL thanh toán VNPAY
        // Thực tế: Gọi SDK VNPAY để lấy URL
        return "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?token=dummy&amount=" + request.getAmount();
    }

    @Override
    public void requestWithdraw(WithdrawRequest request) {
        Wallet wallet = getMyWallet();

        // 1. Check mã bảo mật ví
        if (wallet.getAccessCode() == null || !wallet.getAccessCode().equals(request.getAccessCode())) {
            throw new RuntimeException("Mã truy cập ví không chính xác");
        }

        // 2. Check số dư
        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Số dư không đủ");
        }

        // 3. Trừ tiền ngay lập tức (hoặc đóng băng tiền)
        wallet.setBalance(wallet.getBalance().subtract(request.getAmount()));
        walletRepository.save(wallet);

        // 4. Tạo giao dịch WITHDRAW PENDING
        Transaction trans = Transaction.builder()
                .walletId(wallet.getId())
                .amount(request.getAmount())
                .type(Transaction.TransactionType.WITHDRAW)
                .source(Transaction.TransactionSource.BANK_TRANSFER)
                .status(Transaction.TransactionStatus.PENDING) // Chờ admin duyệt chuyển khoản
                .description("Rút tiền về NH: " + request.getBankName() + " - " + request.getBankAccount())
                .transactionDate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(trans);
    }

    @Override
    public String getAccessCode(String password) {
        Partner partner = getCurrentPartner();
        Wallet wallet = getMyWallet();

        // 1. Xác thực lại mật khẩu đăng nhập
        if (!partner.getPassword().equals(password)) {
            throw new RuntimeException("Mật khẩu không đúng");
        }

        // 2. Sinh mã 6 số ngẫu nhiên
        String code = String.format("%06d", new Random().nextInt(999999));

        // 3. Lưu vào DB (Thực tế nên hash mã này đi)
        wallet.setAccessCode(code);
        walletRepository.save(wallet);

        return code;
    }
}