# Chat Distribuido

## Descrição

Este trabalho é referente a matéria de Sistemas Distribuidos, e tem como objetivo implementar um MiddleWare completo com Servidores, LoadBalancer e Repositorios, além de um ADS (AD sender) Multicast para envio de anuncios para as duas aplicações [__WEB e DESKTOP__ ]; Para os repositorios foi tambem implementada uma lógica de controle de versão das mensagens além de tratamento de emojis, imagens.

---

### Aplicação Web

A aplicação Web foi densenvolvida com uma mescla de java,HTML e CSS usando de arquivos __.jsp (Java Server Pages)__. A estilização dos componenetes foi baseada no WhatsApp.

### Aplicação Desktop

A aplicação Desktop se utilizou de JFRAMES para construção das telas, e java puro para a logica de recepção e envio de dados.

---

### Resumo do Funcionamento do Sistema

O sistema opera sobre uma arquitetura distribuída orquestrada por um **Middleware** central, responsável por instanciar um *cluster* de dois nós ativos (**Servidor A** e **Servidor B**) que compartilham a persistência de dados em arquivos locais (`C:\Repositorio`). O acesso a esses servidores é mediado por um **Load Balancer** personalizado que implementa o algoritmo *Round Robin*, interceptando conexões em portas públicas e distribuindo a carga alternadamente entre o Servidor A (Portas 43xx) e o Servidor B (Portas 53xx).

A comunicação ocorre via Sockets TCP para o chat e persistência, e via UDP Multicast para o marketing:
* **Aplicação Desktop:** Conecta-se à porta pública **3327** para envio de mensagens e **3329** para *refresh* do histórico.
* **Aplicação Web:** Utiliza a porta **3322** para mensagens e **3325** para *refresh*.
* **Sistema de Propaganda:** Um serviço independente transmite anúncios HTML compactados com **GZIP** para o grupo Multicast `239.0.0.1:6666`. Tanto o cliente Web quanto o Desktop possuem *listeners* dedicados que interceptam, descompactam e renderizam esses anúncios em tempo real na interface do usuário.

### Tabela de Mapeamento de Portas (Load Balancer)

| Serviço | Porta Pública (Cliente) | Redireciona para Servidor A | Redireciona para Servidor B |
| :--- | :---: | :---: | :---: |
| **Web Chat (Msg)** | `3322` | `4322` | `5322` |
| **Web Repo (Refresh)** | `3325` | `4325` | `5325` |
| **Desktop Chat (Msg)** | `3327` | `4327` | `5327` |
| **Desktop Repo (Refresh)**| `3329` | `4329` | `5329` |