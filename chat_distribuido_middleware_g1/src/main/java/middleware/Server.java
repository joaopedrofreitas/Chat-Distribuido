/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package middleware;

import java.awt.CheckboxMenuItem;
import java.awt.Menu;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File; 
import java.io.IOException; 
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

/**
 * ORQUESTRADOR DO CLUSTER
 * Inicia Servidor A, Servidor B e o Load Balancer.
 */
public class Server {
   Menu mnuActions;
   CheckboxMenuItem mnuItemExec;
   CheckboxMenuItem mnuItemExecWeb;
   PopupMenu mnuPopup;
   MenuItem mnuItemAbout;
   TrayIcon Trayicon;
   SystemTray Tray;
   
   
   // Servidor A (Portas 4XXX)
   SocketServerThread WebA = new SocketServerThread(4322, "Servidor A");
   SocketServerThreadRepo RepoWebA = new SocketServerThreadRepo(4325, "Servidor A");
   SocketServerThreadFRMSala DesktopA = new SocketServerThreadFRMSala(4327, "Servidor A");
   SocketServerThreadRepoFRMSala RepoDeskA = new SocketServerThreadRepoFRMSala(4329, "Servidor A");
   
   // Servidor B (Portas 5XXX)
   SocketServerThread WebB = new SocketServerThread(5322, "Servidor B");
   SocketServerThreadRepo RepoWebB = new SocketServerThreadRepo(5325, "Servidor B");
   SocketServerThreadFRMSala DesktopB = new SocketServerThreadFRMSala(5327, "Servidor B");
   SocketServerThreadRepoFRMSala RepoDeskB = new SocketServerThreadRepoFRMSala(5329, "Servidor B");
   
   // Load Balancer (Portas Originais 3XXX)
   SimpleLoadBalancer loadBalancer = new SimpleLoadBalancer();
   
   // Multicast (Independente do LB, geralmente 1 só na rede)
   MulticastAdSender ADsender = new MulticastAdSender();

   public Server(){
        // Isso garante que a pasta C:\Repositorio e os arquivos existam antes de qualquer coisa
        verificarEConfigurarRepositorio();
        // --------------------------------------------------

        try {
            if(SystemTray.isSupported() == false){
                System.out.println("Sem suporte a System Tray");
            } else {
                mnuActions = new Menu("Cluster Control");
                mnuItemExec = new CheckboxMenuItem("Executar Todos");
                mnuItemExecWeb = new CheckboxMenuItem("Iniciar Cluster Distribuído");
                mnuActions.add(mnuItemExec);
                mnuActions.add(mnuItemExecWeb);
                mnuPopup = new PopupMenu();
                mnuPopup.add(mnuActions);
                mnuPopup.addSeparator();
                mnuItemAbout = new MenuItem("Sobre");
                mnuPopup.add(mnuItemAbout);
                
                mnuItemExecWeb.addItemListener(new ItemListener(){
                    @Override
                    public void itemStateChanged(ItemEvent e) {
                        if(e.getStateChange()==ItemEvent.SELECTED){
                            
                            System.out.println(">>> INICIANDO INFRAESTRUTURA DE CLUSTER <<<");
                            
                            // 1. Sobe Servidor A
                            WebA.start();
                            RepoWebA.start();
                            DesktopA.start();
                            RepoDeskA.start();
                            
                            // 2. Sobe Servidor B
                            WebB.start();
                            RepoWebB.start();
                            DesktopB.start();
                            RepoDeskB.start();
                            
                            // 3. Sobe o Load Balancer (Frente)
                            new Thread(() -> loadBalancer.start()).start();
                            
                            // 4. Sobe ADS
                            ADsender.start();
                            
                            JOptionPane.showMessageDialog(null, "Cluster (LB + Nodes A/B) Iniciado!");
                        } else {
                            WebA.CloseServer(); WebB.CloseServer();
                            DesktopA.CloseServer(); DesktopB.CloseServer();
                            RepoWebA.CloseServer(); RepoDeskA.CloseServer();
                            RepoWebB.CloseServer(); RepoDeskB.CloseServer();
                            
                            JOptionPane.showMessageDialog(null, "Parada solicitada (Reinicie o app para limpar portas)");
                            System.exit(0);
                        }
                    }
                    
                });
                
                ImageIcon icone = new ImageIcon("src/main/java/imgs/server.gif");
                if (icone.getImageLoadStatus() != java.awt.MediaTracker.COMPLETE) {
                     icone = new ImageIcon("D:/chat_distribuido_middleware_g1/src/main/java/imgs/server.gif");
                }
                
                Trayicon = new TrayIcon(icone.getImage());
                Trayicon.setPopupMenu(mnuPopup);
                Tray = SystemTray.getSystemTray();
                Tray.add(Trayicon);
            }
        }  
        catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Problema no Server: " + e.getMessage());
        }
   }
   
   /**
    * Verifica se a pasta C:\Repositorio e os arquivos de texto existem.
    * Se não existirem, cria-os automaticamente para evitar erros de FileNotFoundException.
    */
   private void verificarEConfigurarRepositorio() {
       System.out.println("[SERVER] Verificando integridade do repositório de dados...");
       
       String diretorioPath = "C:\\Repositorio";
       String arquivoMsgPath = "C:\\Repositorio\\repositorio.txt";
       String arquivoSemImgPath = "C:\\Repositorio\\repositorio_sem_imagem.txt";
       
       File diretorio = new File(diretorioPath);
       
       // 1. Cria a pasta C:\Repositorio se não existir
       if (!diretorio.exists()) {
           System.out.println("[SERVER] Diretório " + diretorioPath + " não encontrado. Criando...");
           boolean criado = diretorio.mkdirs();
           if (criado) {
               System.out.println("[SERVER] Diretório criado com sucesso.");
           } else {
               System.err.println("[SERVER] ERRO: Não foi possível criar o diretório " + diretorioPath + ". Verifique permissões.");
           }
       }
       
       // 2. Cria repositorio.txt se não existir
       File arquivoMsg = new File(arquivoMsgPath);
       if (!arquivoMsg.exists()) {
           try {
               arquivoMsg.createNewFile();
               System.out.println("[SERVER] Arquivo repositorio.txt criado.");
           } catch (IOException e) {
               System.err.println("[SERVER] Erro ao criar repositorio.txt: " + e.getMessage());
           }
       }
       
       // 3. Cria repositorio_sem_imagem.txt se não existir
       File arquivoSemImg = new File(arquivoSemImgPath);
       if (!arquivoSemImg.exists()) {
           try {
               arquivoSemImg.createNewFile();
               System.out.println("[SERVER] Arquivo repositorio_sem_imagem.txt criado.");
           } catch (IOException e) {
               System.err.println("[SERVER] Erro ao criar repositorio_sem_imagem.txt: " + e.getMessage());
           }
       }
       
       System.out.println("[SERVER] Verificação de repositório concluída. Pronto para iniciar.");
   }
}