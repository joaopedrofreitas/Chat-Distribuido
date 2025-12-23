<%-- 
    Document   : topo
    Created on : 4 de set.
    Author     : Aluno
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Topo</title>
        <style>
            body {
                margin: 0;
                padding: 0 20px;
                font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                background: linear-gradient(90deg, #075E54 0%, #128C7E 100%); /* Cor estilo WhatsApp */
                display: flex;
                align-items: center;
                height: 100vh; /* O iframe limita a altura real, isso garante centralização vertical */
                overflow: hidden;
                color: white;
                box-shadow: 0 2px 5px rgba(0,0,0,0.2);
            }

            .user-container {
                display: flex;
                align-items: center;
                gap: 15px;
            }

            .avatar {
                width: 60px;
                height: 60px;
                border-radius: 50%; /* Deixa a imagem redonda */
                border: 2px solid white;
                object-fit: cover;
                background-color: #fff;
            }

            .info {
                display: flex;
                flex-direction: column;
            }

            .nick {
                font-size: 24px;
                font-weight: bold;
                text-shadow: 1px 1px 2px rgba(0,0,0,0.3);
            }

            .status {
                font-size: 12px;
                opacity: 0.8;
            }
        </style>
    </head>
    <body>
        <div class="user-container">
            <img class="avatar" src="<%= session.getAttribute("avatar") %>" alt="Avatar">
            
            <div class="info">
                <span class="nick" style="color: <%= session.getAttribute("cor") %>;">
                    <%= session.getAttribute("nick") %>
                </span>
                <span class="status">Online</span>
            </div>
        </div>
    </body>
</html>