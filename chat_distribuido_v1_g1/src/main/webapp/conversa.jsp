<%-- 
    Document   : conversa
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
        <title>Conversa</title>
        <style>
            body {
                margin: 0;
                padding: 0;
                font-family: 'Segoe UI', sans-serif;
                background-color: #f0f0f0;
                height: 100vh;
                display: flex;
                align-items: center;
                justify-content: center;
            }

            form {
                display: flex;
                align-items: center;
                width: 95%;
                background: white;
                padding: 10px;
                border-radius: 30px; /* Borda arredondada estilo app */
                box-shadow: 0 2px 5px rgba(0,0,0,0.1);
                gap: 10px;
            }

            .label-text {
                display: none; /* Escondemos os labels "Mensagem:" para limpar o visual */
            }

            /* Campo de texto principal */
            input[type="text"] {
                flex-grow: 1;
                border: none;
                padding: 10px 15px;
                font-size: 16px;
                outline: none;
                background: transparent;
            }
            
            input[type="text"]::placeholder {
                color: #999;
            }

            /* Select de Emojis */
            select {
                border: 1px solid #ddd;
                border-radius: 20px;
                padding: 8px 10px;
                background: #f9f9f9;
                color: #555;
                outline: none;
                cursor: pointer;
            }

            /* Botão Enviar */
            input[type="submit"] {
                background-color: #128C7E;
                color: white;
                border: none;
                padding: 10px 20px;
                border-radius: 20px;
                font-weight: bold;
                cursor: pointer;
                transition: background 0.2s;
                text-transform: uppercase;
                font-size: 14px;
            }

            input[type="submit"]:hover {
                background-color: #075E54;
            }
            
        </style>
    </head>
    <body>
        <form name="frmmsg">
            
            <b class="label-text"> Mensagem: </b>
            
            <input type="text" name="txtmsg" maxlength="20" size="80" placeholder="Digite uma mensagem..." autofocus autocomplete="off">
            
            <b class="label-text"> Figurinha: </b>
            <select name="slemoji">
                <option value="">Nenhum</option>
                <option value="imagens/heart.jpg"> ❤ Coração </option>
                <option value="imagens/bozonaro.jpg"> 🤡 Bolsonaro </option>
                <option value="imagens/lula.jpg"> 🦑 Lula </option>
            </select>
            
            <input type="submit" name="cmdenviar" value="enviar">
        </form>
        
        <%
            if((request.getParameter("cmdenviar") != null) && (request.getParameter("txtmsg") != null)){
                String msg = "";
                String msg_without_img = "";
                
             
                msg += "<div style='background:white; padding:5px 10px; margin:5px 0; border-radius:10px; display:inline-block;'>"; // Adicionei uma div wrapper inline para ajudar no layout
                msg += "<img src=\"" + session.getAttribute("avatar") + "\" width=\"30\" height=\"30\" style='vertical-align:middle; border-radius:50%; margin-right:5px;'>";
                msg += "<b><font size=\"4\" color=\"" + session.getAttribute("cor") + "\">" + session.getAttribute("nick") + "</font></b>: " + request.getParameter("txtmsg");
                
                msg_without_img += "<b><font size=\"4\" color=\"" + session.getAttribute("cor") + "\">" + session.getAttribute("nick") + "</font></b> Diz: " + request.getParameter("txtmsg");
                
                if(!request.getParameter("slemoji").toString().equals("")){
                    msg += " <img src=\"" + request.getParameter("slemoji")+ "\" width=\"30\" height=\"30\" style='vertical-align:middle;'>";
                    msg_without_img += "Sem suporte para figurinha...";
                }
                msg += "</div><br>"; 
                msg_without_img += "<br>"; 

                Socket client = new Socket("127.0.0.1", 3322);
                DataOutputStream writer = new DataOutputStream (client.getOutputStream());
                writer.writeUTF(msg);
                writer.writeUTF(msg_without_img);
                writer.flush();
                
            }
        %>
    </body>
</html>