package com.spaceshare.service;

public class BookingMonitor implements Runnable {
    private volatile boolean running = true;
    private int checksCompleted;
    private Thread monitorThread;

    // Starts a quiet daemon thread that periodically records a monitor check.
    public void startMonitoring() {
        monitorThread = new Thread(this, "spaceshare-booking-monitor");
        monitorThread.setDaemon(true);
        monitorThread.start();
    }

    // Waits between checks until the application asks the thread to stop.
    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(60_000);
                if (running) {
                    recordCheck();
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    // Counts a monitor check safely and prints its progress.
    private synchronized void recordCheck() {
        checksCompleted++;
        System.out.println("Background monitor completed check " + checksCompleted + ".");
    }

    // Stops the background thread without delaying application shutdown.
    public void stopMonitoring() {
        running = false;
        if (monitorThread != null) {
            monitorThread.interrupt();
        }
    }
}
