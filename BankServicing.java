package ATM_GUI;
import java.util.HashMap;
import java.util.Map;

public class BankServicing implements BankService {
    private Map<String, UserAccount> accounts;

    public BankServicing() {
        accounts = new HashMap<>();
        accounts.put("1234", new UserAccount("1234","Jenny", "123456789", 6000.0));
        accounts.put("1211", new UserAccount("1211", "Trizha", "234567890", 5500.0));
        accounts.put("5678", new UserAccount("5678", "Francine", "345678901", 6000.0));
    }

    @Override
    public UserAccount getUserAccount(String pin) {
        return accounts.get(pin);
    }

    @Override
    public void withdraw(UserAccount user, double amount) {
        if (user.getBalance() >= amount) {
            user.setBalance(user.getBalance() - amount);
        } else {
            throw new IllegalArgumentException("Insufficient funds");
        }
    }

    @Override
    public void deposit(UserAccount user, double amount) {
        user.setBalance(user.getBalance() + amount);
    }

    @Override
    public void wireTransfer(UserAccount user, double amount, String recipientAccountNumber) {
        if (user.getBalance() >= amount) {
            user.setBalance(user.getBalance() - amount);
            UserAccount recipient = accounts.get(recipientAccountNumber);
            if (recipient != null) {
                recipient.setBalance(recipient.getBalance() + amount);
            } else {
                throw new IllegalArgumentException("Recipient account not found");
            }
        } else {
            throw new IllegalArgumentException("Insufficient funds");
        }
    }

    @Override
    public void onlinePayment(UserAccount user, double amount, String recipient) {
        if (user.getBalance() >= amount) {
            user.setBalance(user.getBalance() - amount);
        } else {
            throw new IllegalArgumentException("Insufficient funds");
        }
    }

    @Override
    public void printReceipt(TransactionType type, double amount, double fee, double balance, String accountNumber) {
        System.out.println("Receipt: " + type + ", Amount: " + amount + ", Balance: " + balance + ", Account: " + accountNumber);
    }
}
