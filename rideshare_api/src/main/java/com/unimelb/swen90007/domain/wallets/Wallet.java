package com.unimelb.swen90007.domain.wallets;

public class Wallet {
	private String userEmail;
	private Double balance;
	private int version;

	public Wallet(String userEmail, Double balance,  int version) {
		this.userEmail = userEmail;
		this.balance = balance;
		this.version = version;
	}

	public Double getBalance() {
		return balance;
	}

	public int getVersion() {
		return version;
	}

	public String getUserEmail() {
		return userEmail;
	}

	public void deduct(Double amount) {
		this.balance -= amount;
	}

	public void add(Double amount) {
		this.balance += amount;
	}
}
