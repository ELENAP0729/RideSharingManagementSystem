import React, { useState, useEffect } from 'react';
import { apiClientObject, getRoleType } from '../tokenManagement.ts';

export function WalletPage() {
    const [balance, setBalance] = useState<number>(0);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);
    const [amount, setAmount] = useState<string>('');
    const [updating, setUpdating] = useState(false);
    const roleType = getRoleType();
    // Fetch wallet balance
    const fetchBalance = async () => {
        try {
            setLoading(true);
            setError(null);

            const response = await apiClientObject.doCall(
                                                            `/${roleType}/wallet/view`, 
                                                            'GET',
                                                            undefined, 
                                                            undefined, 
                                                            {}
                                                        );
            console.log(response);
            setBalance(response.balance);
        } catch (err) {
            const errorMessage = err instanceof Error ? err.message : 'Failed to load wallet balance';
            setError(errorMessage);
            console.error('Error fetching balance:', err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchBalance();
    }, []);

    const handleUpdateBalance = async (e: React.FormEvent) => {
        e.preventDefault();
        
        if (!amount || isNaN(parseFloat(amount)) || parseFloat(amount) <= 0) {
            setError('Please enter a valid amount');
            return;
        }

        try {
            setUpdating(true);
            setError(null);
            
            const amountValue = parseFloat(amount);
            
            // In a real implementation, this would call an API endpoint to update the balance
            // For now, we'll just update the local state
            const response = await apiClientObject.doCall(
                                                            '/rider/wallet/update', 
                                                            'POST',
                                                            undefined, 
                                                            undefined, 
                                                            {"deposit" : amountValue}
                                                        );
            console.log("Wallet update response");
            console.log(response);
            setBalance(prev => prev + amountValue);
            setSuccess(`Successfully added $${amountValue.toFixed(2)} to your wallet!`);
            setTimeout(() => setSuccess(null), 3000);
        } catch (err) {
            const errorMessage = err instanceof Error ? err.message : 'Failed to update wallet balance';
            setError(errorMessage);
            console.error('Error updating balance:', err);
        } finally {
            setUpdating(false);
        }
    };

    if (loading) {
        return (
            <div className="container">
                <div className="card">
                    <h1>Wallet</h1>
                    <p>Loading wallet information...</p>
                </div>
            </div>
        );
    }

    return (
        <div className="container">
            <div className="card">
                <h1>Wallet</h1>
                
                {error && <div className="alert error">❌ {error}</div>}
                {success && <div className="alert success">✅ {success}</div>}
                
                <div className="wallet-balance-section">
                    <h2>Current Balance</h2>
                    <div className="balance-display">
                        <span className="balance-amount">${balance.toFixed(2)}</span>
                    </div>
                </div>
                
                <div className="wallet-update-section">
                    <h2>Add Funds</h2>
                    <form onSubmit={handleUpdateBalance}>
                        <div className="field">
                            <label>Amount ($)</label>
                            <input
                                type="number"
                                value={amount}
                                onChange={(e) => setAmount(e.target.value)}
                                placeholder="Enter amount to add"
                                step="0.01"
                                min="0.01"
                            />
                        </div>
                        
                        <div className="actions">
                            <button 
                                type="submit" 
                                disabled={updating}
                                className="btn primary"
                            >
                                {updating ? 'Updating...' : 'Add Funds'}
                            </button>
                        </div>
                    </form>
                </div>
                
                <div className="wallet-history-section">
                    <h2>Recent Transactions</h2>
                    <div className="alert info">
                        <p>Transaction history would be displayed here in a full implementation.</p>
                    </div>
                </div>
            </div>
        </div>
    );
}