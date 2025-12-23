package pacote; 

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.zip.GZIPInputStream; // Importante para descompactar

public class MulticastClientThread extends Thread {
    
    private MulticastSocket socket;
    private final boolean rodando = true;
    private final FRMSala telaChat; 
    
    public MulticastClientThread(FRMSala telaChat) {
        this.telaChat = telaChat;
    }

    @Override
    public void run() {
        try {
            InetAddress mcastaddr = InetAddress.getByName("239.0.0.1");
            InetSocketAddress group = new InetSocketAddress(mcastaddr, 6666);
            
            NetworkInterface netIf = null;
            try {
                 // Nota: Se "Ethernet 3" não existir no seu PC, isso pode cair no catch, 
                 // mas mantive a lógica original de busca de interface.
                 netIf = NetworkInterface.getByName("Ethernet 3");
                 if(netIf == null) netIf = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
            } catch (SocketException | UnknownHostException e) {
                 netIf = NetworkInterface.networkInterfaces().findFirst().orElse(null);
            }

            socket = new MulticastSocket(6666);
            
            if(netIf != null) {
                socket.joinGroup(group, netIf);
                System.out.println("DESKTOP: Conectado ao multicast na interface " + netIf.getDisplayName());
            } else {
                 System.out.println("DESKTOP: Nenhuma interface de rede encontrada para Multicast.");
                 return;
            }

            byte[] buffer = new byte[8192]; 
            
            while (rodando) {
                DatagramPacket pkt = new DatagramPacket(buffer, buffer.length);
                socket.receive(pkt);
                
                // --- ALTERAÇÃO AQUI: Descompactar GZIP ---
                try {
                    String htmlPropaganda = decompress(pkt.getData(), pkt.getLength());
                    
                    System.out.println("DESKTOP: Recebido HTML DESCOMPACTADO (" + htmlPropaganda.length() + " chars)");
                    
                    // Envia o HTML limpo para a tela
                    telaChat.receberPropaganda(htmlPropaganda);
                } catch (IOException e) {
                    System.out.println("Erro ao descompactar propaganda Desktop: " + e.getMessage());
                }
            }
            
        } catch (IOException e) {
            System.out.println("Erro no Multicast Cliente: " + e.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Método auxiliar idêntico para descompactar
    private String decompress(byte[] compressedData, int length) throws IOException {
        ByteArrayInputStream bis = new ByteArrayInputStream(compressedData, 0, length);
        GZIPInputStream gis = new GZIPInputStream(bis);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        
        byte[] buffer = new byte[1024];
        int len;
        while ((len = gis.read(buffer)) > 0) {
            bos.write(buffer, 0, len);
        }
        
        gis.close();
        return bos.toString("UTF-8");
    }
}