# Imagem usada pelo Render (runtime: docker) e testada pelo GitHub Actions.
# O Render não tem runtime Java nativo, por isso a aplicação é empacotada em Docker.

# ---------- Etapa 1: compilar e gerar o .jar ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Baixa as dependências antes de copiar o código: o Docker reaproveita essa camada
# enquanto o pom.xml não mudar, e o build fica bem mais rápido.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
# Os testes já rodaram no GitHub Actions antes do deploy; aqui só empacota.
RUN mvn -B -q package -DskipTests

# ---------- Etapa 2: imagem final, só com o Java (JRE) e o .jar ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Não roda como root
RUN groupadd --system app && useradd --system --gid app app
USER app

COPY --from=build /app/target/smart-neighborhood-web-*.jar app.jar

# O Render informa a porta pela variável PORT (application.properties: server.port=${PORT:8080})
EXPOSE 8080

# MaxRAMPercentage: o plano gratuito do Render tem 512 MB; a JVM usa no máximo 75% disso
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -Duser.timezone=America/Sao_Paulo"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
