public class Main {

    public static void main(String[] args) throws InterruptedException {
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
        // ждём завершения всех потоков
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
    }
}