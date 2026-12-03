# ---------- Etapa 1: compilar y probar con Maven y el JDK ----------
FROM maven:3.10-eclipse-temurin-25 AS compilacion
WORKDIR /build

# Primero solo el pom.xml: si no cambia, Docker reutiliza las dependencias ya descargadas
COPY pom.xml .
RUN mvn -B dependency:go-offline

# DespuÃ©s el cÃ³digo fuente, que es lo que cambia a menudo
COPY src ./src
RUN mvn -B package

# ---------- Etapa 2: imagen final, solo con el JRE ----------
FROM eclipse-temurin:25-jre

# curl solo se usa para el HEALTHCHECK
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl \
 && rm -rf /var/lib/apt/lists/*

# Usuario sin privilegios para ejecutar la aplicaciÃ³n
RUN useradd --system --no-create-home cafeteria

WORKDIR /app
COPY --from=compilacion /build/target/cafeteria.jar app.jar

USER cafeteria
EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -fs http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
