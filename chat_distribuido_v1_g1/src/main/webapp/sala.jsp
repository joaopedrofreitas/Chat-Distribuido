<%-- 
    Document   : sala
    Created on : 4 de set.
    Author     : Aluno
--%>

<%@page import="java.io.DataInputStream"%>
<%@page import="java.net.Socket"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="pacote.WebPropagandaReceiver"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Página de Sala de Chat</title>
        <style>
            body { margin: 0; padding: 0; overflow: hidden; }
        </style>
    </head>
    <body>
        <%
            WebPropagandaReceiver.iniciar();
        %>
        <%
            if(session.getAttribute("versaoAnterior") == null) {
                session.setAttribute("versaoAnterior", 0);
                session.setAttribute("msg", "");
            }
            
            if(request.getParameter("txtnick") != null) {
                session.setAttribute("nick", request.getParameter("txtnick"));
                session.setAttribute("cor", request.getParameter("radcor"));
                session.setAttribute("avatar", request.getParameter("radavatar"));
            }
            
//            session.setAttribute("propagandaAtual", WebPropagandaReceiver.propagandaAtual);
        %>
        
        <iframe src="topo.jsp" style="width:100%; height:15vh; border:none;"></iframe>
        
        <iframe src="mensagens.jsp" style="width:100%; height:60vh; border:none;"></iframe>
        
        <iframe src="conversa.jsp" style="width:100%; height:15vh; border:none;"></iframe>
        
        <iframe src="propaganda.jsp" style="width:100%; height:10vh; border:none;"></iframe>
    </body>
</html>