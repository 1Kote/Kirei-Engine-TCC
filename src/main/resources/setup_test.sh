#!/bin/bash

# Script para preparar ambiente de teste seguro do Kirei Engine

TEST_DIR="/Users/danielnascimento/Desktop/KireiTest"

echo "=== Preparando ambiente de teste do Kirei Engine ==="

# Cria estrutura de diretórios
mkdir -p "$TEST_DIR/Input"
mkdir -p "$TEST_DIR/Output/Documentos" 
mkdir -p "$TEST_DIR/Output/Imagens"
mkdir -p "$TEST_DIR/Quarentena"
mkdir -p "$TEST_DIR/TempFolder"

# Cria arquivos de teste
echo "Criando arquivos de teste..."

# Documentos de teste
echo "Este é um documento de teste" > "$TEST_DIR/Input/teste.txt"
echo "Outro documento" > "$TEST_DIR/Input/relatorio.txt"

# Simula imagens (arquivos vazios com extensão)
touch "$TEST_DIR/Input/foto1.jpg"
touch "$TEST_DIR/Input/imagem.png"

# Arquivo para testar Seiri (data antiga)
echo "Arquivo antigo" > "$TEST_DIR/Input/arquivo_antigo.txt"
# Define data de 2 dias atrás
touch -t $(date -v-2d '+%Y%m%d%H%M.%S') "$TEST_DIR/Input/arquivo_antigo.txt"

echo "=== Ambiente preparado em: $TEST_DIR ==="
echo ""
echo "Estrutura criada:"
echo "├── Input/           (pasta monitorada)"
echo "│   ├── teste.txt"
echo "│   ├── relatorio.txt" 
echo "│   ├── foto1.jpg"
echo "│   ├── imagem.png"
echo "│   └── arquivo_antigo.txt (2 dias atrás)"
echo "├── Output/"
echo "│   ├── Documentos/  (destino .txt)"
echo "│   └── Imagens/     (destino .jpg/.png)"
echo "└── Quarentena/      (arquivos antigos)"
echo ""
echo "PRONTO PARA TESTE!"