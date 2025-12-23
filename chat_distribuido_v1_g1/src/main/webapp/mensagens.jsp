<%-- 
    Document   : mensagens
    Created on : 4 de set.
    Author     : Aluno
--%>

<%@page import="java.net.Socket"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.io.*"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta http-equiv="refresh" content="2">
        <title>Mensagens</title>
        <style>
            body {
                margin: 0;
                padding: 20px;
                font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
                background-color: #e5ddd5; /* Fundo cinza claro */
                /* Opcional: Padrão de fundo suave */
                background-image: url("https://www.transparenttextures.com/patterns/cubes.png");
                color: #333;
            }

            /* Estilizando o conteúdo que vem do Java */
            /* Como o Java envia tags <font> e <b>, vamos tentar suavizar via CSS global */
            div.msg-line {
                background: white;
                padding: 10px 15px;
                margin-bottom: 8px;
                border-radius: 0 10px 10px 10px;
                box-shadow: 0 1px 1px rgba(0,0,0,0.1);
                max-width: fit-content;
                line-height: 1.4;
                font-size: 15px;
            }

            img {
                vertical-align: middle;
                border-radius: 5px;
                margin: 0 5px;
            }
            
            /* Custom Scrollbar */
            ::-webkit-scrollbar {
                width: 8px;
            }
            ::-webkit-scrollbar-track {
                background: rgba(0,0,0,0.05);
            }
            ::-webkit-scrollbar-thumb {
                background: #bbb;
                border-radius: 4px;
            }
        </style>
        
        <script>
            // Script para manter o chat rolado para baixo automaticamente
            window.onload = function() {
                window.scrollTo(0, document.body.scrollHeight);
            }
        </script>
    </head>
    <body>
        <%
            int versaoAnterior = (int) session.getAttribute("versaoAnterior");
            Socket socket = new Socket("127.0.0.1", 3325);
            DataInputStream inputStream = new DataInputStream(socket.getInputStream());
            DataOutputStream outputStream = new DataOutputStream (socket.getOutputStream());

            outputStream.writeInt(versaoAnterior);
            outputStream.flush();
            int versaoAtual = inputStream.readInt();
            String message = inputStream.readUTF();

            System.out.println("Versão Atual: " + versaoAtual);
            System.out.println("Versão Anterior: " + versaoAnterior);
            if (!message.isEmpty()) {
                System.out.println("Versão diferente: atualizando mensagem");
                session.setAttribute("msg", message);
                session.setAttribute("versaoAnterior", versaoAtual);
            }
            String msg = (String) session.getAttribute("msg");
            if (msg != null) {
                out.print(msg);
            }
        %>
    </body>
</html>