<%-- 
    Document   : index
    Created on : 28 de ago. de 2025, 12:00:45
    Author     : Aluno
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Bate Papo</title>
        <style>
            /* Reset básico e Fonte */
            body {
                margin: 0;
                padding: 0;
                font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
                background-color: #e5ddd5; /* Fundo padrão estilo WhatsApp */
                background-image: url("https://www.transparenttextures.com/patterns/cubes.png"); /* Textura suave */
                height: 100vh;
                display: flex;
                align-items: center;
                justify-content: center;
            }

            /* Cartão Central (Substitui a Tabela) */
            .login-card {
                background-color: white;
                width: 100%;
                max-width: 450px;
                padding: 30px;
                border-radius: 15px;
                box-shadow: 0 4px 20px rgba(0,0,0,0.1);
                text-align: center;
            }

            /* Cabeçalho */
            .header-title {
                color: #075E54;
                font-size: 32px;
                font-weight: bold;
                margin-bottom: 25px;
                border-bottom: 2px solid #f0f0f0;
                padding-bottom: 10px;
            }

            /* Grupos de Input */
            .input-group {
                margin-bottom: 20px;
                text-align: left;
            }

            .label-title {
                display: block;
                font-weight: 600;
                color: #555;
                margin-bottom: 8px;
            }

            /* Input de Texto (Nick) */
            input[type="text"] {
                width: 100%;
                padding: 12px;
                font-size: 16px;
                border: 1px solid #ccc;
                border-radius: 8px;
                box-sizing: border-box; /* Garante que o padding não estoure a largura */
                outline: none;
                transition: border-color 0.3s;
            }

            input[type="text"]:focus {
                border-color: #128C7E;
            }

            /* Opções de Cor (Radio Buttons) */
            .color-options {
                display: flex;
                gap: 15px;
                background: #f9f9f9;
                padding: 10px;
                border-radius: 8px;
            }
            
            .radio-label {
                cursor: pointer;
                display: flex;
                align-items: center;
                font-size: 14px;
            }

            .radio-label input {
                margin-right: 5px;
            }

            /* Grade de Avatares */
            .avatar-grid {
                display: flex;
                justify-content: center;
                gap: 10px;
                flex-wrap: wrap;
                margin-top: 10px;
            }

            /* Estilo interativo do Avatar */
            .avatar-option {
                cursor: pointer;
                position: relative;
            }

            /* Esconde a bolinha do rádio original, mas mantém a lógica funcionando */
            .avatar-option input[type="radio"] {
                display: none;
            }

            .avatar-option img {
                width: 65px;
                height: 65px;
                border-radius: 50%; /* Redondo */
                border: 3px solid transparent;
                transition: all 0.2s;
                object-fit: cover;
            }

            /* Quando o rádio (escondido) estiver marcado, muda a borda da imagem */
            .avatar-option input[type="radio"]:checked + img {
                border-color: #128C7E;
                transform: scale(1.1); /* Aumenta um pouco */
                box-shadow: 0 4px 8px rgba(0,0,0,0.2);
            }

            /* Botão de Entrar */
            input[type="submit"] {
                width: 100%;
                padding: 15px;
                background-color: #128C7E;
                color: white;
                border: none;
                border-radius: 30px;
                font-size: 18px;
                font-weight: bold;
                cursor: pointer;
                text-transform: uppercase;
                margin-top: 10px;
                transition: background 0.3s;
            }

            input[type="submit"]:hover {
                background-color: #075E54;
            }

        </style>
    </head>
    <body>
        
        <form name="formchat" action="sala.jsp" method="post">
            
            <div class="login-card">
                <div class="header-title">Bate Papo</div>

                <div class="input-group">
                    <label class="label-title">NickName:</label>
                    <input type="text" name="txtnick" maxlength="20" placeholder="Digite seu apelido..." required>
                </div>

                <div class="input-group">
                    <label class="label-title">Escolha sua Cor:</label>
                    <div class="color-options">
                        <label class="radio-label" style="color: black;">
                            <input type="radio" name="radcor" value="black" checked> Preto
                        </label>
                        <label class="radio-label" style="color: blue;">
                            <input type="radio" name="radcor" value="blue"> Azul
                        </label>
                        <label class="radio-label" style="color: green;">
                            <input type="radio" name="radcor" value="green"> Verde
                        </label>
                    </div>
                </div>

                <div class="input-group">
                    <label class="label-title">Escolha seu Avatar:</label>
                    
                    <div class="avatar-grid">
                        <label class="avatar-option">
                            <input type="radio" name="radavatar" value="imagens/av1.jpg.jpg"> 
                            <img src="imagens/av1.jpg.jpg" alt="Avatar 1">
                        </label>

                        <label class="avatar-option">
                            <input type="radio" name="radavatar" value="imagens/av2.jpg.jpg"> 
                            <img src="imagens/av2.jpg.jpg" alt="Avatar 2">
                        </label>

                        <label class="avatar-option">
                            <input type="radio" name="radavatar" value="imagens/av3.jpg.jpg"> 
                            <img src="imagens/av3.jpg.jpg" alt="Avatar 3">
                        </label>

                        <label class="avatar-option">
                            <input type="radio" name="radavatar" value="imagens/av4.jpg.jpg"> 
                            <img src="imagens/av4.jpg.jpg" alt="Avatar 4">
                        </label>

                        <label class="avatar-option">
                            <input type="radio" name="radavatar" value="imagens/av5.jpg.jpg" checked> 
                            <img src="imagens/av5.jpg.jpg" alt="Avatar 5">
                        </label>
                    </div>
                </div>

                <input type="submit" name="cmdentrar" value="Entrar na Sala">
            </div>
            
        </form>
        
    </body>
</html>