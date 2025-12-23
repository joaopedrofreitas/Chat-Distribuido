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
public class SocketServerThreadRepoFRMSala extends Thread{
    private ServerSocket server;
    private Socket client;
    public  StringBuilder msg;
    private boolean statusServer = false;
    
    private int myPort;
    private String serverName;
    
    public SocketServerThreadRepoFRMSala(int port, String name) {
        this.myPort = port;
        this.serverName = name;
    }
    
    @Override
    public void run(){
        try {
            server = new ServerSocket(myPort);
            server.setReuseAddress(true);
            statusServer = true;
            
            System.out.println(serverName + " (Desktop Repo) ouvindo na porta: " + myPort);
            
            while (statusServer && !this.isInterrupted()){
                client = server.accept();
                
                try (DataInputStream reader = new DataInputStream(client.getInputStream());
                    DataOutputStream writer = new DataOutputStream(client.getOutputStream())) {
                    
                    int versaoAtual, versaoAtualFRMSala;
                    String conversaAtualSemImg, conversaAtualSemImgFRMSala;
                    
                    synchronized(SocketServerThread.class) {
                        versaoAtual = SocketServerThread.versaoMensagens;
                        conversaAtualSemImg = SocketServerThread.conversaGlobalSemImg;
                    }
                    
                    synchronized(SocketServerThreadFRMSala.class) {
                        versaoAtualFRMSala = SocketServerThreadFRMSala.versaoMensagens;
                        conversaAtualSemImgFRMSala = SocketServerThreadFRMSala.conversaGlobalSemImg;
                    }
                    
                    int versaoAnterior = reader.readInt();
                    
                    writer.writeInt(versaoAtual);
                    
                    if(versaoAnterior < (versaoAtual + versaoAtualFRMSala)){
                        if(conversaAtualSemImg.length() < conversaAtualSemImgFRMSala.length())
                        {
                            writer.writeUTF(conversaAtualSemImgFRMSala);
                        }
                        else
                        {
                            writer.writeUTF(conversaAtualSemImg);
                        }
                        
                    } else {
                        writer.writeUTF("");
                    }
                    
                    writer.flush();
                    
                    System.out.println("[" + serverName + "] Repository Desktop atendeu requisição.");
                    
                } catch (Exception e) {
                    System.out.println("Erro na comunicação Repo Desktop (" + serverName + "): " + e.getMessage());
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