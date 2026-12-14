/**
 * Исключение: на счёте недостаточно средств для снятия или перевода.
 */
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException(int accountId, long balance, long amount) {
        super("Недостаточно средств на счёте " + accountId
                + ": баланс " + balance + ", требуется " + amount);
    }
}