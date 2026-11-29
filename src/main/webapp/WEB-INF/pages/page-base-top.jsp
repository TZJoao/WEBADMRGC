<%@ page language="java" 
contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    
 
 <%@ page import="java.util.List" %>
 <%@ page import="java.util.ArrayList" %>
 <%@ page import="core.Cliente" %>


<%@ taglib uri="jakarta.tags.core" prefix="c" %>
 
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>RegisChaves Luthier - Administração</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }

        body {
            display: flex;
            background-color: #f4f6f9;
            color: #333;
            height: 100vh;
            overflow: hidden;
        }

        /* Menu Lateral Fixo */
        aside {
            width: 260px;
            background-color: #1e293b;
            color: #fff;
            display: flex;
            flex-direction: column;
            position: fixed;
            top: 0;
            left: 0;
            bottom: 0;
            z-index: 100;
            box-shadow: 2px 0 5px rgba(0,0,0,0.1);
        }

        .menu-header {
            padding: 24px;
            font-size: 1.2rem;
            font-weight: bold;
            border-bottom: 1px solid #334155;
            letter-spacing: 1px;
            text-transform: uppercase;
            color: #38bdf8;
        }

        nav {
            flex: 1;
            padding: 16px 0;
            position: relative; /* Necessário para posicionar o indicador deslizante */
        }

        nav ul {
            list-style: none;
            position: relative;
        }

        nav ul li a {
            display: block;
            padding: 14px 24px;
            color: #cbd5e1;
            text-decoration: none;
            font-weight: 500;
            position: relative;
            z-index: 2;
            transition: color 0.3s ease, background-color 0.3s ease;
        }
        
        
		/* Botao de sair */
		.logout-btn {
		    display: block;
		    width: 100%;
		    text-align: left;
		    padding: 14px 24px;
		    background: transparent;
		    border: none;
		    color: #fca5a5;
		    font-size: inherit;
		    font-family: inherit;
		    font-weight: 500;
		    cursor: pointer;
		}
		
		.logout-btn:hover {
		    background-color: #334155;
		    color: #ffffff;
		}
		        
        

        /* Efeito de fundo ao passar o mouse ou estar ativo */
        nav ul li a:hover, nav ul li a.active {
            background-color: #334155;
            color: #fff;
        }

        /* O TRAÇO DESLIZANTE (Indicador Dinâmico) */
        .menu-indicator {
            position: absolute;
            left: 0;
            width: 4px;
            background-color: #38bdf8;
            transition: all 0.3s cubic-bezier(0.25, 1, 0.5, 1);
            pointer-events: none;
            z-index: 3;
            height: 0; /* Começa sem altura até o script calcular */
        }

        /* Classe utilitária para desativar opções por perfil de usuário */
        .disabled-option {
            opacity: 0.4;
            pointer-events: none;
            cursor: not-allowed;
        }

        /* Área de Conteúdo Principal */
        main {
            margin-left: 260px; /* Abandona o espaço do menu fixo */
            flex: 1;
            display: flex;
            flex-direction: column;
            height: 100vh;
            overflow-y: auto;
			min-width: 0;
        }

        /* Topo do Sistema */
        header {
            background-color: #fff;
            padding: 20px 40px;
            border-bottom: 1px solid #e2e8f0;
        }

        header h1 {
            font-size: 1.5rem;
            color: #0f172a;
            font-weight: 600;
        }

        /* Container do Formulário / Conteúdo */
        /* Container do Formulário / Conteúdo Principal */
        .content-container {
            padding: 40px;
            flex: 1;
            
            /* CONTROLE DE ALTURA E LARGURA MÁXIMA */
            height: calc(100vh - 65px); /* Ajusta a altura descontando o topo */
            width: 100%;
            
            /* ATIVAÇÃO DO SCROLL AUTOMÁTICO */
            overflow-y: auto; /* Adiciona scroll vertical se o conteúdo for muito alto */
            overflow-x: auto; /* Adiciona scroll horizontal se o conteúdo for muito largo */
            
            background-color: #f4f6f9;
        }

        /* A "Folha" branca onde o conteúdo é desenhado */
        .card {
            background: #fff;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
            
            /* DIMENSIONAMENTO DO CARD */
            width: 100%;       /* Ocupa a largura disponível até o limite abaixo */
            max-width: 700px;  /* Você pode aumentar ou diminuir esse número (ex: 800px, 1000px) para controlar a largura máxima da tela */
            min-width: 320px;  /* Garante que a tela não esmague demais em telas pequenas */
            
            margin-bottom: 20px; /* Margem de segurança para o scroll não colar no rodapé */
        }

        .card h2 {
            font-size: 1.3rem;
            margin-bottom: 24px;
            color: #1e293b;
            border-bottom: 2px solid #f1f5f9;
            padding-bottom: 10px;
        }

        /* Formulários */
        .form-group {
            margin-bottom: 20px;
        }

        .form-group label {
            display: block;
            margin-bottom: 8px;
            font-size: 0.9rem;
            font-weight: 600;
            color: #475569;
        }

        .form-group input {
            width: 100%;
            padding: 10px 14px;
            border: 1px solid #cbd5e1;
            border-radius: 6px;
            font-size: 1rem;
            outline: none;
            transition: border-color 0.2s;
        }

        .form-group input:focus {
            border-color: #38bdf8;
            box-shadow: 0 0 0 3px rgba(56, 189, 248, 0.1);
        }

        /* Botões */
        .actions-bar {
            display: flex;
            gap: 12px;
            margin-top: 30px;
        }

        .btn {
            padding: 10px 24px;
            font-size: 0.95rem;
            font-weight: 600;
            border-radius: 6px;
            cursor: pointer;
            border: none;
            transition: background-color 0.2s;
        }

        .btn-primary {
            background-color: #3b82f6;
            color: #fff;
        }

        .btn-primary:hover {
            background-color: #2563eb;
        }

        .btn-secondary {
            background-color: #e2e8f0;
            color: #475569;
        }

        .btn-secondary:hover {
            background-color: #cbd5e1; 
        }
    </style>
</head>

