package org.example;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Dynamic Producer:
 * - Keeps the TCP server open
 * - Reads input.txt continuously
 * - Sends new lines to Spark whenever they appear
 */
public class FileProducerNode {

    public static void main(String[] args) {

        String filePath = "data/input.txt";
        int port = 9999;

        System.out.println("Producer: starting server on port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Producer: waiting for Spark to connect...");
            Socket clientSocket = serverSocket.accept();
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);

            System.out.println("Producer: Spark connected!");

            File file = new File(filePath);
            long lastKnownSize = 0;

            // Keep watching the file forever
            while (true) {

                long fileSize = file.length();

                // If file has grown, read only the new part
                if (fileSize > lastKnownSize) {

                    RandomAccessFile raf = new RandomAccessFile(file, "r");
                    raf.seek(lastKnownSize); // move to last read position

                    String newLine;

                    while ((newLine = raf.readLine()) != null) {
                        newLine = newLine.trim();
                        if (!newLine.isEmpty()) {
                            out.println(newLine);
                            System.out.println("Producer: sent -> " + newLine);
                        }
                    }

                    lastKnownSize = raf.getFilePointer();
                    raf.close();
                }

                // Sleep briefly to avoid busy waiting
                Thread.sleep(500);
            }

        } catch (Exception e) {
            System.out.println("Producer ERROR: " + e.getMessage());
        }
    }
}
