<%-- 
    Document   : propaganda
    Author     : Aluno
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="pacote.WebPropagandaReceiver"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta http-equiv="refresh" content="5"> 
        <title>Ad</title>
        <style>
            /* Resetamos estilos pois o HTML vindo do sender já tem estilo inline */
            body { 
                margin: 0; padding: 0; 
                background-color: transparent; 
                overflow: hidden; 
                font-family: Arial, sans-serif;
            }
            /* O Sender manda HTML com o botão X estilizado como link.
               Este script é necessário para o clique funcionar no contexto do browser */
        </style>
        <script>
            // Intercepta cliques nos links para ver se é o "fechar"
            document.addEventListener('click', function(e) {
                if (e.target && e.target.getAttribute('href') === 'fechar') {
                    e.preventDefault(); // Impede navegação
                    var div = document.getElementById('divPropaganda');
                    if(!div) div = document.querySelector('div'); // Pega a div raiz que veio no HTML
                    if(div) div.style.display = 'none';
                }
            });
        </script>
    </head>
    <body>
        <%
            // Apenas pegamos o HTML pronto do Java e cuspimos na tela.
            String htmlPronto = WebPropagandaReceiver.propagandaAtual;
            
            if (htmlPronto != null && !htmlPronto.isEmpty()) {
                // Removemos as tags <html> e <body> extras que vêm do sender para não duplicar, 
                // embora browsers modernos ignorem isso, é bom limpar.
                // Mas para manter simples, vamos imprimir direto, o browser resolve.
        %>
            <!-- Início do HTML vindo do Multicast -->
            <%= htmlPronto %>
            <!-- Fim do HTML vindo do Multicast -->
        <%
            } else {
                out.print("<!-- Aguardando propaganda... -->");
            }
        %>
    </body>
</html>