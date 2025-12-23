package middleware;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.net.ServerSocket;
import java.net.Socket;
import javax.swing.JOptionPane;

public class SocketServerThreadFRMSala extends Thread{
    private ServerSocket server;
    private Socket client;
    private boolean statusServer = false;
    public static int versaoMensagens = 0;
    public static String conversaGlobal = "";
    public static String conversaGlobalSemImg = "";
    
    private int myPort;
    private String serverName;
    
    public SocketServerThreadFRMSala(int port, String name) {
        this.myPort = port;
        this.serverName = name;
    }
    
    @Override
    public void run(){
        try {
            server = new ServerSocket(myPort);
            server.setReuseAddress(true);
            statusServer = true;
            
            System.out.println(serverName + " (Desktop Chat) ouvindo na porta: " + myPort);

            while (statusServer && !this.isInterrupted()){
                client = server.accept();
                DataInputStream reader = new DataInputStream(client.getInputStream());
                
                System.out.println("[" + serverName + "] Processando mensagem Desktop...");
                
                String msgRaw = reader.readUTF();

                String path = "C:\\Repositorio\\repositorio.txt";
                String path_without_imgs = "C:\\Repositorio\\repositorio_sem_imagem.txt";
                
                FileWriter FWriter = new FileWriter(path_without_imgs,true);
                FWriter.write(msgRaw);
                FWriter.close();
                
                String msg = "<div style='background:white; padding:5px 10px; margin:5px 0; border-radius:10px; display:inline-block; font-family: sans-serif;'>"
                   + "<img src='imagens/default.jpg' width='30' height='30' style='vertical-align:middle; border-radius:50%; margin-right:5px;'>"
                   + "<span style='vertical-align:middle;'>" + msgRaw + "</span>"
                   + "</div><br>";
                
                msg = msg.replace("(S2)", "&#128151;");
                msg = msg.replace("(:-|)", "&#128529;");
                msg = msg.replace("(UI)", "&#128133;");
                msg = msg.replace("(OK)", "&#128076;");
                msg = msg.replace("(F)", "&#128405;");
                
                FileWriter FWriterWithOutImgs = new FileWriter(path, true);
                FWriterWithOutImgs.write(msg);
                FWriterWithOutImgs.close();
                
                conversaGlobal = "";
                FileReader leitor = new FileReader(path);
                BufferedReader buffer = new BufferedReader(leitor);
                String linha;
                while((linha = buffer.readLine()) != null){
                    conversaGlobal += linha;
                }
                buffer.close();
                leitor.close();
                
                conversaGlobalSemImg="";
                FileReader leitor_sem_img = new FileReader(path_without_imgs);
                BufferedReader buffer_sem_img = new BufferedReader(leitor_sem_img);
                String line;
                while((line = buffer_sem_img.readLine()) != null){
                    conversaGlobalSemImg += line;
                }
                buffer_sem_img.close();
                leitor_sem_img.close();
                
                versaoMensagens++;
                reader.close();
                client.close();
            }
            
        }catch (Exception e) {
             System.out.println("Erro no " + serverName + ": " + e.getMessage());
        }
    }
    
    public void CloseServer(){
        statusServer = false;
        try {
            if((client != null) && (!client.isClosed())) client.close();
            if((server != null) && (!server.isClosed())) server.close();
        }catch (Exception e){ }
    }
}