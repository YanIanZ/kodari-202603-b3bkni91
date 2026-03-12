package me.iyan.market;

import me.iyan.Broker;
import me.iyan.data.Transaction;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class TransactionLogger {

    private final Broker plugin;
    private final File logFile;
    private final BlockingQueue<String> logQueue;
    private final SimpleDateFormat dateFormat;
    private volatile boolean running;
    private Thread writerThread;

    public TransactionLogger(Broker plugin) {
        this.plugin = plugin;
        this.logFile = new File(plugin.getDataFolder(), "transactions.log");
        this.logQueue = new LinkedBlockingQueue<>();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        this.running = true;
        startWriter();
    }

    private void startWriter() {
        writerThread = new Thread(() -> {
            while (running || !logQueue.isEmpty()) {
                try {
                    String line = logQueue.poll(500, java.util.concurrent.TimeUnit.MILLISECONDS);
                    if (line != null) {
                        writeLine(line);
                    }
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            while (!logQueue.isEmpty()) {
                String line = logQueue.poll();
                if (line != null) {
                    writeLine(line);
                }
            }
        }, "Broker-TransactionLogger");
        writerThread.setDaemon(true);
        writerThread.start();
    }

    private void writeLine(String line) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to write transaction log");
        }
    }

    public void logTransaction(Transaction tx) {
        String line = String.format("[%s] Player=%s Asset=%s Type=%s Amount=%.2f Price=%.2f PnL=%.2f",
            dateFormat.format(new Date(tx.getTimestamp())),
            tx.getPlayerId().toString(),
            tx.getAssetId(),
            tx.getType().name(),
            tx.getAmount(),
            tx.getPrice(),
            tx.getProfitLoss()
        );
        logQueue.offer(line);
    }

    public void shutdown() {
        running = false;
        if (writerThread != null) {
            writerThread.interrupt();
            try {
                writerThread.join(3000);
            } catch (InterruptedException ignored) {
            }
        }
    }
}