# ---------- Étape 1 : compilation avec Maven et Java 21 ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# On copie d'abord le pom.xml seul : tant qu'il ne change pas,
# Docker réutilise la couche des dépendances (cache) et le build est rapide.
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Puis le code source, et on produit le JAR (les tests tournent dans la CI)
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Étape 2 : image d'exécution légère (JRE seulement) ----------
FROM eclipse-temurin:21-jre-jammy AS runtime
WORKDIR /app

# Utilisateur sans privilèges : le conteneur ne tourne pas en root
RUN useradd --system --uid 10001 appuser

COPY --from=build --chown=10001:10001 /build/target/*.jar /app/app.jar

USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
