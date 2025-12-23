package middleware;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Random;
import java.util.zip.GZIPOutputStream;

public class MulticastAdSender extends Thread {
    
    private DatagramSocket socket;
    private final boolean rodando = true;
    private final String grupoMulticast = "239.0.0.1";
    private final int porta = 6666;
    
    // Dados brutos
    private final String[] textos = {
        "PROMOÇÃO: Compre nosso curso de Java!",
        "BET 365 - JOGUE AGORA E GANHE DINHEIRO",
        "RELACIONAMENTO: Mães solteiras à procura em Divinópolis.",
        "HARDWARE: Placa de vídeo em promoção na loja do Zé.",
        "IFOOD: Peça seu lanche agora com cupom!"
    };
    
    private final String[] urlsImagens = {
        "https://t.ctcdn.com.br/c-BdJW3OK7YpNr71aAlVjY5XmGQ=/1200x675/smart/i553152.jpeg", 
        "https://upload.wikimedia.org/wikipedia/commons/thumb/d/dc/Bet365_Logo.svg/1200px-Bet365_Logo.svg.png", 
        "https://jpimg.com.br/uploads/2019/01/gretchen.jpg", 
        "https://img.freepik.com/fotos-premium/pilha-de-hardware-de-computador-isolada-no-branco_266732-23923.jpg", 
        "https://zoop.blog/wp-content/uploads/2019/07/19.-Pagamentos-Presenciais.jpg" 
    };
    
    private final String[] cores = {"red", "blue", "green", "purple", "#e91e63"};

    @Override
    public void run() {
        try {
            socket = new DatagramSocket();
            InetAddress group = InetAddress.getByName(grupoMulticast);
            Random random = new Random();
            
            System.out.println("[SENDER] Iniciado com Compressão GZIP.");

            while (rodando) {
                int index = random.nextInt(textos.length);
                
                // 1. Gera o HTML
                String htmlMsg = montarHtml(index);
                
                // 2. Comprime os dados (GZIP)
                byte[] dadosOriginais = htmlMsg.getBytes("UTF-8");
                byte[] dadosComprimidos = compress(htmlMsg);

                // 3. Calcula economia para mostrar no console
                double economia = 100.0 - ((double) dadosComprimidos.length / dadosOriginais.length * 100.0);
                
                System.out.printf("[PERFORMANCE] Propaganda %d. Original: %d bytes -> GZIP: %d bytes (Economia: %.2f%%)\n", 
                        index, dadosOriginais.length, dadosComprimidos.length, economia);

                // 4. Envia o pacote comprimido
                DatagramPacket packet = new DatagramPacket(dadosComprimidos, dadosComprimidos.length, group, porta);
                socket.send(packet);

                Thread.sleep(10000); // 10 segundos
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }
    
    // Método interno de Compressão (Não precisa de classe externa)
    private byte[] compress(String data) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(data.length());
        GZIPOutputStream gzip = new GZIPOutputStream(bos);
        gzip.write(data.getBytes("UTF-8"));
        gzip.close();
        byte[] compressed = bos.toByteArray();
        bos.close();
        return compressed;
    }
    
    private String montarHtml(int idx) {
        String texto = textos[idx];
        String urlImg = urlsImagens[idx];
        String cor = cores[idx];
        
        return "<html><body style='margin:0; padding:0; font-family:sans-serif; background-color:#FFFFE0;'>"
             + "<div style='padding:5px; border: 1px solid #ff9800; border-radius: 5px; background-color: #ffeb3b;'>"
             + "<table width='100%' border='0' cellspacing='0' cellpadding='5'><tr>" 
             
             + "<td width='80' valign='middle'>"
             + "<img src='" + urlImg + "' width='80' height='80' style='display:block; border-radius:5px;'>" 
             + "</td>"
             
             + "<td align='left' valign='middle'>"
             + "<span style='color:" + cor + "; font-weight:bold; font-size:14px;'>[Patrocinado]</span><br>"
             + "<span style='color:#333; font-size:12px; font-weight:bold;'>" + texto + "</span>"
             + "</td>"
             
             + "<td width='20' align='right' valign='top'>"
             + "<a href='fechar' style='text-decoration:none; color:red; font-weight:bold; font-size:14px;'>X</a>"
             + "</td>"
             
             + "</tr></table>"
             + "</div>"
             + "</body></html>";
    }
}