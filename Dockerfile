FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /build

COPY pom.xml .
COPY src ./src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B clean package

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B dependency:copy \
    -Dartifact=org.postgresql:postgresql:42.7.5 \
    -DoutputDirectory=/build/driver

FROM quay.io/wildfly/wildfly:35.0.1.Final-jdk17

USER root

RUN mkdir -p /opt/jboss/wildfly/modules/org/postgresql/main

COPY --from=build \
    /build/driver/postgresql-42.7.5.jar \
    /opt/jboss/wildfly/modules/org/postgresql/main/postgresql.jar

COPY docker/wildfly/module.xml \
    /opt/jboss/wildfly/modules/org/postgresql/main/module.xml

COPY docker/wildfly/configure.cli /tmp/configure.cli

RUN chown -R jboss:jboss /opt/jboss/wildfly/modules/org/postgresql

USER jboss

RUN /opt/jboss/wildfly/bin/jboss-cli.sh --file=/tmp/configure.cli

COPY --from=build --chown=jboss:jboss \
    /build/target/web_3.war \
    /opt/jboss/wildfly/standalone/deployments/web_3.war

EXPOSE 8080

CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0"]