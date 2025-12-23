package middleware;

import java.io.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * SIMULAÇÃO DE LOAD BALANCER (ROUND ROBIN)
 * Este componente recebe as conexões nas portas públicas e distribui
 * entre o Servidor A e o Servidor B.
 */
public class SimpleLoadBalancer {

    // Configuração das portas
    // Porta Pública -> { Porta Servidor A, Porta Servidor B }
    private static final int[][] PORT_MAP = {
        {3322, 4322, 5322}, // Web Chat (Mensagem)
        {3325, 4325, 5325}, // Web Repo (Refresh)
        {3327, 4327, 5327}, // Desktop Chat (Mensagem)
        {3329, 4329, 5329}  // Desktop Repo (Refresh)
    };

    public void start() {
        System.out.println("=== INICIANDO LOAD BALANCER (ROUND ROBIN) ===");
        
        for (int[] ports : PORT_MAP) {
            int publicPort = ports[0];
            int serverAPort = ports[1];
            int serverBPort = ports[2];

            new Thread(() -> startListener(publicPort, serverAPort, serverBPort)).start();
        }
    }

    private void startListener(int publicPort, int portA, int portB) {
        try (ServerSocket serverSocket = new ServerSocket(publicPort)) {
            System.out.println("[LB] Ouvindo na porta pública " + publicPort + " (Balanceando entre " + portA + " e " + portB + ")");
            
            int[] roundRobinCounter = {0}; 

            while (true) {
                Socket clientSocket = serverSocket.accept();
                
                int targetPort;
                String targetName;
                
                if (roundRobinCounter[0] % 2 == 0) {
                    targetPort = portA;
                    targetName = "Servidor A";
                } else {
                    targetPort = portB;
                    targetName = "Servidor B";
                }
                roundRobinCounter[0]++; // Incrementa para o próximo ser diferente

                System.out.println("[LB-" + publicPort + "] Recebido req. -> Redirecionando para " + targetName + " (Porta " + targetPort + ")");

                new Thread(new ProxyWorker(clientSocket, targetPort)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Thread que faz a "ponte" de dados entre Cliente e Servidor de Destino
     */
    private static class ProxyWorker implements Runnable {
        private Socket clientSocket;
        private int targetPort;

        public ProxyWorker(Socket client, int port) {
            this.clientSocket = client;
            this.targetPort = port;
        }

        @Override
        public void run() {
            try (Socket serverSocket = new Socket("localhost", targetPort)) {
                
                // 1. Cliente -> Servidor (Upload)
                Thread t1 = new Thread(() -> copyStream(clientSocket, serverSocket));
                
                // 2. Servidor -> Cliente (Download/Resposta)
                Thread t2 = new Thread(() -> copyStream(serverSocket, clientSocket));

                t1.start();
                t2.start();

                t1.join();
                t2.join();

            } catch (Exception e) {
                // System.err.println("Erro no proxy: " + e.getMessage());
            } finally {
                try { clientSocket.close(); } catch (IOException e) {}
            }
        }

        private void copyStream(Socket input, Socket output) {
            try {
                InputStream in = input.getInputStream();
                OutputStream out = output.getOutputStream();
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                    out.flush();
                }
            } catch (IOException e) {
            }
        }
    }
}