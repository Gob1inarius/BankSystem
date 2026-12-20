import java.util.Random;

/**
 * Задача для потока: выполняет заданное количество случайных переводов.
 */
public class TransferTask implements Runnable {

    private static final int MAX_AMOUNT = 500;

    private final Bank bank;
    private final int accountCount;
    private final int transfersCount;
    private final Random random = new Random();

    public TransferTask(Bank bank, int accountCount, int transfersCount) {
        this.bank = bank;
        this.accountCount = accountCount;
        this.transfersCount = transfersCount;
    }

    @Override
    public void run() {
        for (int i = 0; i < transfersCount; i++) {
            int from = random.nextInt(accountCount) + 1;
            int to = random.nextInt(accountCount) + 1;
            while (to == from) {
                to = random.nextInt(accountCount) + 1;
            }
            long amount = random.nextInt(MAX_AMOUNT) + 1;

            try {
                bank.transfer(from, to, amount);
            } catch (InsufficientFundsException e) {
                // денег не хватило - перевод отклонён
                // запись об отказе уже есть в журнале
            }
        }
    }
}
