# build stage
FROM maven:3.9-amazoncorretto-17 AS build
WORKDIR /app

COPY . .

RUN mvn clean package -DwarName=rideShare -Dmaven.test.skip=true

# run stage
FROM tomcat:10.1.43-jre17

COPY --from=build /app/target/rideShare-1.0-SNAPSHOT.war $CATALINA_HOME/webapps/rideshare_api.war