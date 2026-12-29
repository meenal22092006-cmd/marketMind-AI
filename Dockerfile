FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM tomcat:10.1-jdk17-temurin-noble
RUN sed -i 's/port="8080"/port="${http.port}"/' /usr/local/tomcat/conf/server.xml
RUN printf '#!/bin/sh\nexport CATALINA_OPTS="$CATALINA_OPTS -Dhttp.port=${PORT:-8080}"\n' > /usr/local/tomcat/bin/setenv.sh
COPY --from=build /app/target/ai-marketing.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
