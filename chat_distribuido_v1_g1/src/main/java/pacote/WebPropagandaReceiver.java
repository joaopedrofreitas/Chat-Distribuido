package pacote;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.util.zip.GZIPInputStream; // Importante para descompactar

public class WebPropagandaReceiver extends Thread {

    public static String propagandaAtual = ""; 
    
    private static boolean rodando = false;
    private static WebPropagandaReceiver instancia;

    public static void iniciar() {
        if (!rodando) {
            instancia = new WebPropagandaReceiver();
            instancia.start();
            rodando = true;
            System.out.println("Receptor de Propagandas Web Iniciado!");
        }
    }

    @Override
    public void run() {
        try {
            InetAddress mcastaddr = InetAddress.getByName("239.0.0.1");
            InetSocketAddress group = new InetSocketAddress(mcastaddr, 6666);
            
            NetworkInterface netIf = null;
            try {
                 netIf = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
                 if(netIf == null) netIf = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
            } catch (Exception e) {
                 netIf = NetworkInterface.networkInterfaces().findFirst().orElse(null);
            }

            MulticastSocket socket = new MulticastSocket(6666);
            
            if(netIf != null) {
                socket.joinGroup(group, netIf);
                System.out.println("WEB: Conectado ao grupo multicast na interface " + netIf.getDisplayName());
            } else {
                 System.out.println("WEB: Nenhuma interface de rede encontrada.");
                 return;
            }

            byte[] buffer = new byte[8192]; 
            
            while (true) { 
                DatagramPacket pkt = new DatagramPacket(buffer, buffer.length);
                socket.receive(pkt);
                
                // --- ALTERAÇÃO AQUI: Descompactar GZIP antes de virar String ---
                try {
                    String htmlRecebido = decompress(pkt.getData(), pkt.getLength());
                    propagandaAtual = htmlRecebido;
                    System.out.println("WEB RECEBEU PROPAGANDA DESCOMPACTADA (Tamanho: " + htmlRecebido.length() + ")");
                } catch (IOException e) {
                    System.out.println("Erro ao descompactar propaganda WEB: " + e.getMessage());
                }
            }
            
        } catch (IOException e) {
            System.out.println("Erro no Multicast Web: " + e.getMessage());
            rodando = false; 
        }
    }

    // Método auxiliar para descompactar os dados GZIP recebidos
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