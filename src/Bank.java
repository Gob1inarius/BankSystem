import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Модель банка: хранит счета и выполняет операции над ними.
 */
public class Bank {

    private final Map<Integer, Account> accounts = new HashMap<>();
    private final TransactionLog log = new TransactionLog();
    private int nextId = 1;

    public synchronized Account createAccount(String owner, long initialBalance) {
        Account account = new Account(nextId, owner, initialBalance);
        accounts.put(nextId, account);
        nextId++;
        log.add(Transaction.Type.CREATE, 0, account.getId(), initialBalance, true,
                "создан счёт для " + owner);
        return account;
    }

    public synchronized Account getAccount(int id) {
        Account account = accounts.get(id);
        if (account == null) {
            throw new IllegalArgumentException("Счёт " + id + " не найден");
        }
        return account;
    }

    public synchronized int getAccountCount() {
        return accounts.size();
    }

    public synchronized List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public void deposit(int accountId, long amount) {
        Account account = getAccount(accountId);
        try {
            account.deposit(amount);
            log.add(Transaction.Type.DEPOSIT, 0, accountId, amount, true, "пополнение");
        } catch (IllegalArgumentException e) {
            log.add(Transaction.Type.DEPOSIT, 0, accountId, amount, false, e.getMessage());
            throw e;
        }
    }

    public void withdraw(int accountId, long amount) throws InsufficientFundsException {
        Account account = getAccount(accountId);
        try {
            account.withdraw(amount);
            log.add(Transaction.Type.WITHDRAW, accountId, 0, amount, true, "снятие");
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            log.add(Transaction.Type.WITHDRAW, accountId, 0, amount, false, e.getMessage());
            throw e;
        }
    }

    /**
     * Перевод между счетами.
     */
    public void transfer(int fromId, int toId, long amount) throws InsufficientFundsException {
        if (fromId == toId) {
            log.add(Transaction.Type.TRANSFER, fromId, toId, amount, false,
                    "перевод на тот же счёт");
            throw new IllegalArgumentException("Нельзя переводить деньги на тот же счёт");
        }
        if (amount <= 0) {
            log.add(Transaction.Type.TRANSFER, fromId, toId, amount, false,
                    "некорректная сумма");
            throw new IllegalArgumentException("Сумма перевода должна быть положительной");
        }

        Account from = getAccount(fromId);
        Account to = getAccount(toId);

        Account first = from.getId() < to.getId() ? from : to;
        Account second = (first == from) ? to : from;

        synchronized (first) {
            synchronized (second) {
                try {
                    from.withdraw(amount);
                    to.deposit(amount);
                    log.add(Transaction.Type.TRANSFER, fromId, toId, amount, true, "перевод выполнен");
                } catch (InsufficientFundsException e) {
                    log.add(Transaction.Type.TRANSFER, fromId, toId, amount, false, e.getMessage());
                    throw e;
                }
            }
        }
    }

    /**
     * Общая сумма денег во всех счетах.
     */
    public long getTotalBalance() {
        long total = 0;
        for (Account account : getAllAccounts()) {
            total += account.getBalance();
        }
        return total;
    }

    public TransactionLog getLog() {
        return log;
    }
}