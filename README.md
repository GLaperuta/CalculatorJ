# 🧮 Calculator Desktop (JavaFX + Spring Boot + SQLite)

Calculadora desktop em Java com interface em JavaFX, backend em Spring Boot e persistência local em SQLite.  
Suporta operações básicas, uso pelo teclado, histórico das últimas 20 operações, e formatação pt-BR (vírgula decimal e data formatada).

---

## ✨ Funcionalidades

- Operações: `+`, `-`, `*`, `/`, parênteses
- Botões + suporte ao teclado (Enter, Backspace, números e operadores)
- Histórico das últimas **20** contas no SQLite
- Clique no histórico para recarregar expressão **e resultado**
- Formatação pt-BR:
  - `2,5` em vez de `2.5`
  - Resultado sem casas decimais quando inteiro
  - Data formatada (ex: `22/02/2026 18:06`)

---

## 🧰 Tecnologias

- Java 17+  
- JavaFX  
- Spring Boot  
- Hibernate/JPA  
- SQLite  
- Maven  

---

## ✅ Pré-requisitos

- **JDK 17** (ou superior)
  - Verifique:
    ```bash
    java -version
    ```
- **Maven** (opcional, o NetBeans já costuma vir com Maven embutido)
  - Verifique:
    ```bash
    mvn -v
    ```

---

## 📦 Configuração do SQLite

O banco é um arquivo local. Exemplo de config:

`src/main/resources/application.properties`

```properties
# se a 8080 estiver ocupada, use 8081 (ou outra)
server.port=8081

spring.datasource.url=jdbc:sqlite:calculator.db
spring.datasource.driver-class-name=org.sqlite.JDBC

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect

-O arquivo calculator.db será criado na pasta onde você executar o app (ou na raiz do projeto, se rodar por lá).

▶️ Como rodar em modo DEV (NetBeans ou Terminal)
A) Rodar o backend (Spring Boot)

No NetBeans

Botão direito no projeto → Run Maven → Other Goals...

Digite:

- spring-boot:run

No terminal
Na pasta onde está o pom.xml:

- mvn spring-boot:run

✅ Backend sobe em:

http://localhost:8080 (ou a porta que você colocou)

B) Rodar a UI JavaFX (se estiver separado)

Se você estiver rodando JavaFX separado do backend:

deixe o backend rodando

e rode JavaFX em outra execução/terminal

No NetBeans

Run Maven → Other Goals...

- javafx:run

No terminal

- mvn javafx:run


🧪 Teste rápido da API (opcional)

GET /api/history

curl http://localhost:8081/api/history

POST /api/calc

curl -X POST http://localhost:8081/api/calc \
  -H "Content-Type: application/json" \
  -d "{\"expression\":\"2.5+2.5\"}"

🏗️ Build (gerar o JAR)
No NetBeans

Botão direito no projeto → Run Maven → Clean and Build

No terminal
- mvn clean package

O JAR final fica em:

target/
  calculator-0.0.1-SNAPSHOT.jar
▶️ Como rodar o JAR (release)

Abra um terminal na pasta target e rode:

- java -jar calculator-0.0.1-SNAPSHOT.jar

⛔ Como parar o backend

No terminal/Output: Ctrl + C

No NetBeans: botão Stop (■)


🟦 Gerar “release” que abre com 2 cliques (Windows .exe)

JAR geralmente não abre com duplo clique. Para isso, gere um .exe com jpackage.

Requisitos

JDK 17+ instalado (jpackage vem junto)

O JAR deve rodar via java -jar primeiro

Passos

Gere o JAR:

mvn clean package

Entre na pasta:

cd target

Gere o .exe:

jpackage ^
  --name Calculator ^
  --input . ^
  --main-jar calculator-0.0.1-SNAPSHOT.jar ^
  --type exe ^
  --win-console

Resultado: uma pasta com Calculator.exe (duplo clique abre).
obs: Depois, para não abrir console, remova --win-console.