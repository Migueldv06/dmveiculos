# Locadora de Veículos (JSP + Maven + MySQL)
Trabalho Final - Web 3 / Desenvolvimento Móvel
Integrantes: Eduardo e Miguel

## Requisitos do Projeto
1. Múltiplas telas (index.jsp, veiculos.jsp, clientes.jsp)
2. Conexão com Banco de Dados MySQL
3. Dois CRUDs (Veículos e Clientes)
4. Aplicação funcionando e apresentação

## Como Rodar o Projeto

### 1. Banco de Dados
Importe o arquivo `schema.sql` no MySQL Workbench ou terminal:
```bash
mysql -u root -p < schema.sql
```

### 2. Rodar a Aplicação com Cargo
No terminal, dentro do diretório do projeto, rode:
```bash
mvn package cargo:run
```
Acesse no navegador em:
`http://localhost:8080/`
