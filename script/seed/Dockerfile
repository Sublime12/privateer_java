FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
RUN wget -q https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.3/postgresql-42.7.3.jar -O postgresql.jar
COPY Seed.java .
ENTRYPOINT ["java", "-cp", "postgresql.jar:.", "Seed.java"]
