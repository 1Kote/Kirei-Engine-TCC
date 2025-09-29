#!/bin/bash

# Script para criar arquivos duplicados para teste

TEST_INPUT="/Users/danielnascimento/Desktop/KireiTest/Input"

echo "=== Criando arquivos duplicados para teste ==="

# Cria diretório se não existir
mkdir -p "$TEST_INPUT"

# Arquivo 1 - Original
echo "Este é o conteúdo do documento original" > "$TEST_INPUT/documento_original.txt"

# Arquivo 2 - Duplicado exato
cp "$TEST_INPUT/documento_original.txt" "$TEST_INPUT/documento_copia.txt"

# Arquivo 3 - Outro duplicado com nome diferente
cp "$TEST_INPUT/documento_original.txt" "$TEST_INPUT/backup_documento.txt"

# Arquivo 4 - Imagem teste (simula duplicado)
echo "FAKE_IMAGE_DATA_12345" > "$TEST_INPUT/imagem1.jpg"
cp "$TEST_INPUT/imagem1.jpg" "$TEST_INPUT/imagem_backup.jpg"

# Arquivo 5 - Único (não duplicado)
echo "Este arquivo é único e não tem duplicados" > "$TEST_INPUT/arquivo_unico.txt"

echo ""
echo "Arquivos criados:"
echo "├── documento_original.txt"
echo "├── documento_copia.txt     (DUPLICADO)"
echo "├── backup_documento.txt    (DUPLICADO)"
echo "├── imagem1.jpg"
echo "├── imagem_backup.jpg       (DUPLICADO)"
echo "└── arquivo_unico.txt       (ÚNICO)"
echo ""
echo "RESULTADO ESPERADO:"
echo "- 2 grupos de duplicados detectados"
echo "- 4 arquivos duplicados total"
echo "- Economia de espaço possível"