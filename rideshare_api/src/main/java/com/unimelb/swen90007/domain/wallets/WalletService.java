package com.unimelb.swen90007.domain.wallets;

import com.unimelb.swen90007.data_source.PaymentMapper;
import com.unimelb.swen90007.data_source.TransactionManager;
import com.unimelb.swen90007.data_source.WalletMapper;
import com.unimelb.swen90007.domain.rides.Payment;
import com.unimelb.swen90007.domain.rides.Ride;

import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;

public class WalletService {
    private final WalletMapper walletMapper;
    private final TransactionManager transactionManager;
    private final PaymentMapper paymentMapper;
    private static final Double DEFAULT_BALANCE = 0.0;
    private static final Integer DEFAULT_VERSION = 1;

    public WalletService(WalletMapper walletMapper, PaymentMapper paymentMapper, TransactionManager transactionManager) {
        this.walletMapper = walletMapper;
        this.transactionManager = transactionManager;
        this.paymentMapper = paymentMapper;
    }

    public Wallet getWallet(String userEmail) throws RuntimeException {

        Wallet wallet = this.walletMapper.findById(userEmail);
        if (wallet == null) {
            throw new RuntimeException("No wallet found for " + userEmail);
        }
        return wallet;
    }

    public Double getBalance(String userEmail) {
        return this.getWallet(userEmail).getBalance();
    }

    public void createWallet(String userEmail) {
        this.walletMapper.insert(new Wallet(userEmail, DEFAULT_BALANCE, DEFAULT_VERSION));
    }

    public void createPayment(Ride ride) throws SQLException {
        transactionManager.executeInTransaction(conn->{
            // get rider wallet
            Wallet riderWallet = getWallet(ride.getRiderEmail());

            Double fare = ride.getFare();

            // insufficient balance
            if (riderWallet.getBalance() < fare) {
                throw new RuntimeException("riderWallet insufficient balance");
            }

            Wallet driverWallet = getWallet(ride.getDriverEmail());

            driverWallet.add(fare);
            riderWallet.deduct(fare);

            Timestamp time = Timestamp.from(Instant.now());
            Payment payment = new Payment(ride.getId(), ride.getFare(), time);


            this.walletMapper.update(driverWallet);
            this.walletMapper.update(riderWallet);
            this.paymentMapper.insert(payment);
            return null;
        });

    }

    public void updateBalance(String userEmail, Double newBalance) {
        System.out.println("Fetching wallet for update");
        Wallet riderWallet = getWallet(userEmail);
        System.out.println("Previous balance: " + riderWallet.getBalance());
        riderWallet.add(newBalance);
        System.out.println("New balance: " + riderWallet.getBalance());
        this.walletMapper.update(riderWallet);
    }
}
