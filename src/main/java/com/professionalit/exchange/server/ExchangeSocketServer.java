package com.professionalit.exchange.server;


import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.professionalit.service.ExchangeSimulatorService;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
public class ExchangeSocketServer {

    private final ExchangeSimulatorService simulator;
    private final int port;
    private final long interval;

    private final ExecutorService executor =
            Executors.newCachedThreadPool();

    private volatile boolean running;
    private ServerSocket serverSocket;

    public ExchangeSocketServer(
            ExchangeSimulatorService simulator,
            @Value("${exchange.socket-port}") int port,
            @Value("${exchange.interval-ms}") long interval) {

        this.simulator = simulator;
        this.port = port;
        this.interval = interval;
    }

    @PostConstruct
    public void start() {
        running = true;

        executor.submit(() -> {
            try {
                serverSocket = new ServerSocket(port);

                System.out.println(
                        "Dummy Exchange TCP server started on " + port);

                while (running) {
                    Socket client = serverSocket.accept();
                    Thread.sleep(3000);
                    executor.submit(() -> streamQuotes(client));
                }

            } catch (Exception e) {
                if (running) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void streamQuotes(Socket client) {

        try (client;
             PrintWriter writer = new PrintWriter(
                     client.getOutputStream(), true)) {

            while (running && !client.isClosed()) {

                String quotes = simulator.generateQuotes();

                for (String quote : quotes.split("\\n")) {
                    writer.println(quote);
                }

                Thread.sleep(interval);
            }

        } catch (Exception e) {
            System.out.println("Exchange client disconnected");
        }
    }

    @PreDestroy
    public void stop() {
        running = false;

        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (Exception ignored) {
        }

        executor.shutdownNow();
    }
}