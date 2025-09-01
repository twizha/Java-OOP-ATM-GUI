package ATM_GUI;

public interface BankService {
    UserAccount getUserAccount(String pin);
    void withdraw(UserAccount user, double amount);
    void deposit(UserAccount user, double amount);
    void wireTransfer(UserAccount user, double amount, String recipientAccountNumber);
    void onlinePayment(UserAccount user, double amount, String recipient);
    void printReceipt(TransactionType type, double amount, double fee, double balance, String accountNumber);
}

