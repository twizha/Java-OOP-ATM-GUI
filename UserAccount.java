package ATM_GUI;

public class UserAccount {
    private String pin;
    private String accountNumber;
    private String accountName;
    private double balance;

    public UserAccount(String pin, String accountName, String accountNumber, double balance) {
        this.pin = pin;
        this.accountName = accountName;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public String getPin() {
        return pin;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
    
    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}