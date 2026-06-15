package com.unimelb.swen90007.domain.wallets;

public class WalletViewResponse {
    private Double balance;

    public WalletViewResponse(Double balance) {
        this.balance = balance;
    }

    public Double getBalance() {return this.balance;}
}
