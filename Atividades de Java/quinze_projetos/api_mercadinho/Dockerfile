# ===== Etapa 1: compilar =====
# Imagem com Maven + JDK só para gerar o .jar (não vai para a imagem final)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# Baixa as dependências primeiro: se só o código mudar, o Docker reaproveita esta camada
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

# ===== Etapa 2: rodar =====
# Imagem final pequena: só o Java (JRE) e o .jar
FROM eclipse-temurin:21-jre
WORKDIR /app
# Roda com um usuário comum, não como root (mais seguro)
RUN useradd --system --uid 1001 app
USER app
COPY --from=build /app/target/api-mercadinho.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
