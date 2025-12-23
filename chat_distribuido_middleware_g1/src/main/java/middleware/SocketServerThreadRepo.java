/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package middleware;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import javax.swing.JOptionPane;

/**
 *
 * @author Aluno
 */
public class SocketServerThreadRepo extends Thread{
    private ServerSocket server;
    private Socket client;
    public  StringBuilder msg;
    private boolean statusServer = false;
    
    private int myPort;
    private String serverName;
    
    public SocketServerThreadRepo(int port, String name) {
        this.myPort = port;
        this.serverName = name;
    }
    
    @Override
    public void run(){
        try {
            // Usa a porta dinâmica
            server = new ServerSocket(myPort);
            server.setReuseAddress(true);
            statusServer = true;
            
            System.out.println(serverName + " (Web Repo) ouvindo na porta: " + myPort);
            
            while (statusServer && !this.isInterrupted()){
                client = server.accept();
                
                try (DataInputStream reader = new DataInputStream(client.getInputStream());
                    DataOutputStream writer = new DataOutputStream(client.getOutputStream())) {
                    
                    int versaoAtual, versaoAtualFRMSala;
                    String conversaAtual, conversaAtualFRMSala;
                    
                    synchronized(SocketServerThread.class) {
                        versaoAtual = SocketServerThread.versaoMensagens;
                        conversaAtual = SocketServerThread.conversaGlobal;
                    }
                    
                    synchronized(SocketServerThreadFRMSala.class) {
                        versaoAtualFRMSala = SocketServerThreadFRMSala.versaoMensagens;
                        conversaAtualFRMSala = SocketServerThreadFRMSala.conversaGlobal;
                    }
                    
                    int versaoAnterior = reader.readInt();
                    
                    writer.writeInt(versaoAtual);
                    
                    if(versaoAnterior < (versaoAtual + versaoAtualFRMSala)){
                        if(conversaAtual.length() < conversaAtualFRMSala.length())
                        {
                            writer.writeUTF(conversaAtualFRMSala);
                        }
                        else
                        {
                            writer.writeUTF(conversaAtual);
                        }
                        
                    } else {
                        writer.writeUTF("");
                    }
                    
                    writer.flush();
                    
                    System.out.println("[" + serverName + "] Repository Web atendeu requisição.");
                    
                } catch (Exception e) {
                    System.out.println("Erro na comunicação Repo Web (" + serverName + "): " + e.getMessage());
                } finally {
                    if (client != null && !client.isClosed()) {
                        try {
                            client.close();
                        } catch (Exception e) {
                            //
                        }
                    }
                }
            }
            
        } catch (Exception e) {
            if(statusServer)
                System.out.println("Problema no Módulo Web Repo (" + serverName + "): " + e.getMessage());
        }
    }
    
    public void CloseServer(){
        statusServer = false;
        try {
            if((client != null) && (!client.isClosed()))
                client.close();
            
            if((server != null) && (!server.isClosed()))
                server.close();
            
        }catch (Exception e){
            System.out.println("Problema ao Parar Módulo Web Repo: " + e.getMessage());
        }
    }
}