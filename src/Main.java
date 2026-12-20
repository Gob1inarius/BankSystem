import java.io.IOException;

public class Main {

    /**
     * Небольшая демонстрация основных операций на отдельном банке:
     * создание счетов, пополнение, снятие, перевод и запрет отрицательного баланса.
     */
    private static void demonstrateOperations() {
        System.out.println("=== Демонстрация операций ===");
        Bank bank = new Bank();

        Account anna = bank.createAccount("Анна", 500);
        Account boris = bank.createAccount("Борис", 200);
        System.out.println("Созданы счета:");
        System.out.println("  " + anna);
        System.out.println("  " + boris);

        bank.deposit(anna.getId(), 300);
        System.out.println("Пополнили счёт #" + anna.getId() + " на 300: " + anna);

        try {
            bank.withdraw(boris.getId(), 50);
            System.out.println("Сняли со счёта #" + boris.getId() + " 50: " + boris);
        } catch (InsufficientFundsException e) {
            System.out.println("Отказ: " + e.getMessage());
        }

        try {
            bank.withdraw(boris.getId(), 1000);
        } catch (InsufficientFundsException e) {
            System.out.println("Снять 1000 не удалось: " + e.getMessage());
        }

        try {
            bank.transfer(anna.getId(), boris.getId(), 400);
            System.out.println("Перевод 400 со счёта #" + anna.getId()
                    + " на счёт #" + boris.getId() + " выполнен:");
            System.out.println("  " + anna);
            System.out.println("  " + boris);
        } catch (InsufficientFundsException e) {
            System.out.println("Отказ: " + e.getMessage());
        }

        try {
            bank.transfer(boris.getId(), anna.getId(), 5000);
        } catch (InsufficientFundsException e) {
            System.out.println("Перевод 5000 отклонён: " + e.getMessage());
        }

        System.out.println("Записей в журнале демонстрации: " + bank.getLog().size());
        System.out.println();
        System.out.println("=== Симуляция: тысячи случайных переводов ===");
    }

    public static void main(String[] args) throws InterruptedException {
        demonstrateOperations();

        final int accountCount = 10;
        final long initialBalance = 1000;
        final int threadCount = 10;
        final int transfersPerThread = 1000;

        Bank bank = new Bank();
        for (int i = 1; i <= accountCount; i++) {
            bank.createAccount("Клиент " + i, initialBalance);
        }

        long totalBefore = bank.getTotalBalance();
        System.out.println("Счетов: " + bank.getAccountCount());
        System.out.println("Сумма денег до переводов: " + totalBefore);

        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(new TransferTask(bank, accountCount, transfersPerThread),
                    "worker-" + (i + 1));
        }

        long startTime = System.currentTimeMillis();
        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        long time = System.currentTimeMillis() - startTime;

        long totalAfter = bank.getTotalBalance();
        System.out.println();
        System.out.println("Переводы завершены за " + time + " мс");
        System.out.println("Сумма денег после переводов: " + totalAfter);
        System.out.println(totalBefore == totalAfter
                ? "Общая сумма сохранилась"
                : "ОШИБКА: общая сумма изменилась!");

        boolean negative = false;
        for (Account account : bank.getAllAccounts()) {
            System.out.println(account);
            if (account.getBalance() < 0) {
                negative = true;
            }
        }
        System.out.println(negative ? "ОШИБКА: есть отрицательный баланс!"
                : "Отрицательных балансов нет");

        TransactionLog log = bank.getLog();
        System.out.println();
        System.out.println("Записей в журнале: " + log.size());
        System.out.println("Успешных: " + log.countByResult(true));
        System.out.println("Отклонённых: " + log.countByResult(false));

        try {
            log.saveToFile("transactions.log");
            System.out.println("Журнал сохранён в файл transactions.log");
        } catch (IOException e) {
            System.out.println("Не удалось сохранить журнал: " + e.getMessage());
        }
    }
}