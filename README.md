# 📦 StockFlow — Sistema de Controle de Estoque

![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![PHP](https://img.shields.io/badge/PHP-8+-777BB4?style=for-the-badge&logo=php&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)

O **StockFlow** é um aplicativo Android nativo desenvolvido em **Kotlin** e **Jetpack Compose** para gerenciamento completo de estoque, integrado a uma API REST em **PHP (PDO)** e banco de dados **MySQL**.

---

## ✨ Funcionalidades

- **Autenticação e Cadastro de Usuários:** Login com validação de credenciais (`password_hash` / `password_verify` no PHP) e criação de novas contas diretamente pelo app.
- **Gestão de Produtos (CRUD):** Listagem, cadastro, edição e exclusão de produtos com vínculo a categorias e fornecedores, além de alerta visual automático para itens com estoque baixo.
- **Gestão de Categorias e Fornecedores (CRUD):** Cadastro, edição e remoção com proteção contra exclusão de registros vinculados a produtos ativos.
- **Movimentações de Estoque:** Registro de **Entradas** e **Saídas** com transações atômicas (`BEGIN TRANSACTION` / `FOR UPDATE` / `COMMIT`) no MySQL e bloqueio automático quando a saída excede o saldo disponível.
- **Configurações Locais (DataStore):** Persistência assíncrona no dispositivo para alternância em tempo real entre **Tema Claro e Modo Escuro** e definição do **limite de alerta de estoque mínimo**.

---

## 🏗️ Arquitetura e Tecnologias

### Aplicativo Android
- **Linguagem:** Kotlin
- **Interface:** Jetpack Compose (Material Design 3)
- **Arquitetura:** MVVM (*Model – View – ViewModel*) com gerenciamento de estado reativo via `StateFlow`
- **Navegação:** Jetpack Navigation Compose
- **Comunicação HTTP:** Retrofit 2 + Gson Converter
- **Persistência Local:** Jetpack Preferences DataStore

### Backend e Banco de Dados
- **Servidor / Linguagem:** PHP 8+ (PDO com Prepared Statements)
- **Banco de Dados:** MySQL (WAMP / XAMPP)
- **Formato de Comunicação:** JSON sobre REST HTTP

---

## 📂 Estrutura do Repositório

```text
StockFlow/
├── app/                   # Código-fonte do aplicativo Android (Kotlin + Compose)
├── stockflow_api/         # API REST em PHP (endpoints, conexão PDO e utilitários)
├── database/              # Script SQL (stockflow.sql) com estrutura e dados iniciais
├── apk/                   # Instalador Android compilado (StockFlow.apk)
└── README.md              # Documentação do projeto
```

---

## 🚀 Como Executar o Projeto Localmente

### 1. Configurar o Banco de Dados (MySQL)
1. Inicie o **WAMP** (ou XAMPP) e garanta que os serviços **Apache** e **MySQL** estejam ativos.
2. Acesse o **phpMyAdmin** (`http://localhost/phpmyadmin`).
3. Crie um banco de dados chamado `stockflow`.
4. Importe o arquivo `database/stockflow.sql` através da aba **Importar**.

### 2. Configurar a API PHP
1. Copie a pasta `stockflow_api` para o diretório raiz do seu servidor web:
   - **WAMP:** `C:\wamp64\www\stockflow_api`
   - **XAMPP:** `C:\xampp\htdocs\stockflow_api`
2. Confira as credenciais do banco em `stockflow_api/conexao.php` (padrão: host `localhost`, usuário `root`, senha vazia).
3. Teste no navegador acessando `http://localhost/stockflow_api/listar_produtos.php`.

### 3. Executar o Aplicativo Android
1. Abra o projeto no **Android Studio**.
2. Caso utilize o **Emulador Android**, a URL base já está configurada como `http://10.0.2.2/stockflow_api/` em `RetrofitClient.kt`.
   > **Nota:** Para testar em um dispositivo físico na mesma rede Wi-Fi, altere `10.0.2.2` para o endereço IPv4 do computador que executa o servidor PHP.
3. Aguarde a sincronização do Gradle e clique em **Run (`Shift + F10`)**, ou instale diretamente o arquivo `apk/StockFlow.apk`.

---

## 🎓 Sobre o Projeto

Projeto acadêmico desenvolvido para demonstrar a integração ponta a ponta entre desenvolvimento mobile nativo com **Jetpack Compose** e serviços web **RESTful** com **PHP e MySQL**.
