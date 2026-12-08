FROM maven:3.10.2-eclipse-temurin-21 AS build

WORKDIR /build

COPY pom.xml .
COPY src ./src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B clean package

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B org.apache.maven.plugins:maven-dependency-plugin:3.11.0:copy \
    -Dartifact=org.postgresql:postgresql:42.7.15 \
    -Dmdep.stripVersion=true \
    -DoutputDirectory=/build/driver

FROM quay.io/wildfly/wildfly:42.0.1.Final-jdk21

USER root

RUN mkdir -p /opt/jboss/wildfly/modules/org/postgresql/main

COPY --from=build \
    /build/driver/postgresql.jar \
    /opt/jboss/wildfly/modules/org/postgresql/main/postgresql.jar

COPY docker/wildfly/module.xml \
    /opt/jboss/wildfly/modules/org/postgresql/main/module.xml

COPY docker/wildfly/configure.cli /tmp/configure.cli

RUN chown -R jboss:jboss /opt/jboss/wildfly/modules/org/postgresql

USER jboss

RUN /opt/jboss/wildfly/bin/jboss-cli.sh --file=/tmp/configure.cli \
    && rm -rf /opt/jboss/wildfly/standalone/configuration/standalone_xml_history

COPY --from=build --chown=jboss:jboss \
    /build/target/web_3.war \
    /opt/jboss/wildfly/standalone/deployments/web_3.war

EXPOSE 8080

CMD ["/opt/jboss/wildfly/bin/standalone.sh", "--read-only-server-config=standalone.xml", "-b", "0.0.0.0"]
