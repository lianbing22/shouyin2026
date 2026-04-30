FROM eclipse-temurin:8-jre
WORKDIR /opt/fuint
ENV FUINT_SERVER_PORT=8080
ENV FUINT_ENV_PATH=/opt/fuint/configure/
COPY fuint-application/target/fuint-food-1.0.0.jar /opt/fuint/fuint-food.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${FUINT_SERVER_PORT} -Denv.properties.path=${FUINT_ENV_PATH} -Dspring.main.allow-circular-references=true -jar /opt/fuint/fuint-food.jar"]
