# 🚗 DM Veículos — Locadora de Veículos

Trabalho Final — **Eduardo e Miguel**

Sistema web de locadora de veículos feito em **Java (Servlets + JSP)**, **Maven**, **Tomcat 9** e **MySQL**.
Os visitantes consultam os carros disponíveis sem login, os locadores anunciam seus carros
(com foto) e os clientes se cadastram e alugam.

---

## ✅ Requisitos do trabalho

| Requisito | Como foi atendido |
|---|---|
| **1. Tela principal abrindo outras telas** | O catálogo (`/`) é a tela principal e leva a: detalhes do veículo, login, cadastro, minhas locações, painel do locador e painel do admin — **11 telas** no total. |
| **2. Conexão com banco de dados** | MySQL via JDBC (`config/Conexao.java`). O banco e as tabelas são criados automaticamente na primeira execução. |
| **3. Dois ou mais CRUDs** | **3 CRUDs completos:** Usuários (admin), Veículos (locador/admin) e Locações (cliente/locador/admin). |
| **4. App funcionando** | Basta configurar a senha do MySQL e rodar `mvn package cargo:run`. |

---

## 👥 Perfis de acesso

| Perfil | O que pode fazer |
|---|---|
| **Visitante** (sem login) | Ver o catálogo, buscar e filtrar carros, ver detalhes e datas já reservadas. |
| **Cliente** | Se cadastra sozinho, aluga carros escolhendo as datas, vê e cancela as suas locações. |
| **Locador** | Anuncia carros (com foto), edita, pausa/publica, exclui; vê as locações dos seus carros e as finaliza. |
| **Admin** | Painel com números gerais; cria/edita/exclui usuários de qualquer perfil (inclusive locadores); gerencia todos os veículos e locações. |

### Logins de demonstração (já vêm cadastrados)

| Perfil | E-mail | Senha |
|---|---|---|
| Admin | `admin@dmveiculos.com` | `admin123` |
| Locador | `locador@dmveiculos.com` | `locador123` |
| Locador | `autoprime@dmveiculos.com` | `locador123` |
| Cliente | `cliente@gmail.com` | `cliente123` |

Na tela de login há botões que preenchem essas contas automaticamente (útil na apresentação).

---

## ✨ Funcionalidades

- **Catálogo público** com fotos dos veículos.
- **Busca e filtros:** marca/modelo, categoria, câmbio, combustível, faixa de preço, nº de lugares,
  ordenação (preço, ano) e **disponibilidade por datas** (mostra só os carros livres no período).
- **Imagens:** o locador pode **enviar uma foto do computador** (fica salva no banco) ou informar um link.
  Os carros de exemplo usam ilustrações que já vêm no projeto.
- **Aluguel com cálculo automático** do valor (diárias × preço) e **bloqueio de datas em conflito**
  (dois clientes não conseguem alugar o mesmo carro no mesmo período).
- **Senhas com hash** (SHA-256 + salt) — nunca ficam em texto puro no banco.
- **Controle de acesso por perfil** (`AuthFilter`): cada área só abre para quem tem permissão.
- Funciona **sem internet**: Bootstrap, ícones e fonte estão dentro do projeto (`webapp/vendor`).
- Layout responsivo (funciona no celular).

---

## ▶️ Como rodar

### Pré-requisitos
- **JDK 11 ou superior**
- **Maven 3.6+**
- **MySQL 8** rodando na porta 3306

### 1. Configure o acesso ao MySQL
Edite o arquivo **`src/main/resources/db.properties`** e coloque o usuário e a senha do **seu** MySQL:

```properties
db.host=localhost
db.porta=3306
db.nome=dmveiculos
db.usuario=root
db.senha=SUA_SENHA_AQUI
```

> Não precisa criar o banco: na primeira vez que o sistema sobe ele cria o banco `dmveiculos`,
> as tabelas e os dados de exemplo sozinho.
> (Se preferir criar manualmente, rode `mysql -u root -p < schema.sql`.)

### 2. Rode a aplicação
Na pasta do projeto:

```bash
mvn package cargo:run
```

Aguarde aparecer `[DM Veículos] Banco de dados pronto.` no console e acesse:
**http://localhost:8080/**

Para parar, aperte `Ctrl + C` no terminal.

> **Alternativa:** gere o `target/dmveiculos.war` com `mvn package` e faça o deploy em um Tomcat 9
> (no IntelliJ/Eclipse/NetBeans, adicionando o Tomcat 9 como servidor).
> Atenção: use **Tomcat 9** (o Tomcat 10+ usa `jakarta.*` em vez de `javax.*`).

### Problemas comuns
- **"Banco de dados indisponível"** na tela → o MySQL não está rodando ou a senha em `db.properties` está errada.
  Corrija e recarregue a página (não precisa reiniciar).
- **Porta 8080 ocupada** → altere `cargo.servlet.port` no `pom.xml`.

---

## 🗂️ Estrutura do projeto

```
src/main/java/com/dmveiculos/
├── config/
│   ├── Conexao.java              # conexão JDBC com o MySQL (lê db.properties)
│   └── InicializadorBanco.java   # cria banco, tabelas e dados de exemplo ao iniciar
├── controller/                   # Servlets (um por tela/ação)
│   ├── CatalogoServlet.java      # /            catálogo público com filtros
│   ├── VeiculoServlet.java       # /veiculo     detalhes + formulário de aluguel
│   ├── ImagemServlet.java        # /imagem      entrega a foto do carro
│   ├── LoginServlet.java         # /login
│   ├── LogoutServlet.java        # /logout
│   ├── CadastroServlet.java      # /cadastro    cadastro de cliente
│   ├── PainelServlet.java        # /painel      leva cada perfil para sua área
│   ├── AlugarServlet.java        # /alugar      cliente aluga (CREATE locação)
│   ├── LocacoesServlet.java      # /locacoes    lista/cancela/finaliza/exclui locações
│   ├── LocadorVeiculoServlet.java# /locador/veiculos  CRUD de veículos com upload
│   ├── AdminServlet.java         # /admin       painel com estatísticas
│   └── AdminUsuarioServlet.java  # /admin/usuarios    CRUD de usuários
├── dao/                          # acesso ao banco (SQL)
│   ├── UsuarioDAO.java
│   ├── VeiculoDAO.java
│   └── LocacaoDAO.java
├── filter/
│   ├── ConfiguracaoFilter.java   # UTF-8 + aviso se o banco estiver fora
│   └── AuthFilter.java           # login obrigatório e permissões por perfil
├── model/                        # Usuario, Veiculo, Locacao, Perfil, StatusLocacao
└── util/                         # Senha (hash), Web (atalhos dos servlets)

src/main/resources/
├── db.properties                 # usuário/senha do MySQL
└── schema.sql                    # tabelas (usado automaticamente)

src/main/webapp/
├── WEB-INF/views/                # telas JSP (protegidas, só abrem pelos servlets)
│   ├── catalogo.jsp, veiculo.jsp, login.jsp, cadastro.jsp, locacoes.jsp, erro.jsp
│   ├── locador/veiculos.jsp, locador/veiculo-form.jsp
│   └── admin/painel.jsp, admin/usuarios.jsp, admin/usuario-form.jsp
├── css/estilo.css
├── img/                          # imagens dos carros de exemplo
└── vendor/                       # Bootstrap, ícones e fonte (offline)
```

O projeto segue o padrão **MVC**: *Model* (classes em `model`), *View* (JSPs em `WEB-INF/views`)
e *Controller* (Servlets em `controller`), com os **DAOs** isolando o SQL.

---

## 🛢️ Banco de dados

```
usuarios (id, nome, email, senha, cpf, telefone, perfil[ADMIN|LOCADOR|CLIENTE], data_criacao)
    │ 1
    │        N
    ├──────────── veiculos (id, locador_id, marca, modelo, ano, categoria, cambio, combustivel,
    │                       lugares, placa, preco_diaria, descricao, imagem_url, imagem[BLOB], ativo)
    │ 1                         │ 1
    │        N                  │        N
    └──────────── locacoes (id, veiculo_id, cliente_id, data_inicio, data_fim, valor_total,
                            status[CONFIRMADA|CANCELADA|FINALIZADA])
```

---

## 🧰 Tecnologias
Java 11 · Servlets 4 / JSP / JSTL · Maven · Tomcat 9 (Cargo) · MySQL 8 (Connector/J) · Bootstrap 5.3 · Bootstrap Icons
