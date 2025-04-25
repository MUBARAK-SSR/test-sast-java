FROM public.ecr.aws/docker/library/maven:3.9.4-amazoncorretto-17 as builder
ENV ASSOEASE-KEY=ASSOEASE_KEYS
COPY src /usr/src/app/src
COPY pom.xml /usr/src/app
RUN mvn -f /usr/src/app/pom.xml clean package

FROM public.ecr.aws/docker/library/amazoncorretto:17-alpine
LABEL authors="Dietrich Guemkan"
ENV ASSOEASE-KEY=ASSOEASE_KEYS
COPY --from=builder /usr/src/app/target/pooledprofit-1.0.0.jar /usr/app/pooledprofit-1.0.0.jar

EXPOSE 1010
ENTRYPOINT ["java", "-jar", "/usr/app/pooledprofit-1.0.0.jar"]