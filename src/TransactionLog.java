package bank;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Журнал транзакций. В него пишут сразу много потоков,
 * поэтому все методы синхронизированы.
 */
public class TransactionLog {

    private final List<Transaction> records = new ArrayList<>();

    public synchronized void add(Transaction.Type type, int fromId, int toId,
            long amount, boolean success, String message) {
        // номер записи определяется внутри synchronized, поэтому номера не повторяются
        int number = records.size() + 1;
        records.add(new Transaction(number, type, fromId, toId, amount, success, message));
    }

    public synchronized int size() {
        return records.size();
    }

    public synchronized int countByResult(boolean success) {
        int count = 0;
        for (Transaction t : records) {
            if (t.isSuccess() == success) {
                count++;
            }
        }
        return count;
    }

    /** Возвращает копию списка, чтобы снаружи нельзя было испортить журнал. */
    public synchronized List<Transaction> getAll() {
        return new ArrayList<>(records);
    }

    /** Сохраняет весь журнал в текстовый файл, одна запись - одна строка. */
    public synchronized void saveToFile(String fileName) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            for (Transaction t : records) {
                writer.println(t);
            }
        }
    }
}