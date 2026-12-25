# =====================================================================
#  Image du BACKEND gestion-stages (Spring Boot) — build multi-étapes
#  Étape 1 : compile le JAR avec le Maven Wrapper (JDK complet)
#  Étape 2 : exécute le JAR sur une image JRE plus légère, sans root
# =====================================================================

# ---------- Étape 1 : compilation ----------
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Dépendances d'abord : cette couche reste en cache tant que pom.xml ne change pas
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
# Le dépôt Maven (~/.m2) est un cache Docker conservé entre deux builds :
# un build interrompu reprend sans retélécharger. Plusieurs tentatives si le réseau coupe.
RUN --mount=type=cache,target=/root/.m2 \
    chmod +x mvnw && ./mvnw -B dependency:go-offline \
    -Daether.connector.http.retryHandler.count=5 -Dmaven.wagon.http.retryHandler.count=5

# Code source ensuite, puis construction du JAR (les tests se lancent à part : ./mvnw test)
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -q package -DskipTests \
    -Daether.connector.http.retryHandler.count=5 -Dmaven.wagon.http.retryHandler.count=5

# ---------- Étape 2 : exécution ----------
FROM eclipse-temurin:25-jre
WORKDIR /app

# Utilisateur système dédié : l'application ne tourne pas en root dans le conteneur
RUN groupadd --system spring && useradd --system --gid spring --no-create-home spring

COPY --from=build /app/target/*.jar app.jar
USER spring

# La JVM s'adapte à la mémoire allouée au conteneur
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
