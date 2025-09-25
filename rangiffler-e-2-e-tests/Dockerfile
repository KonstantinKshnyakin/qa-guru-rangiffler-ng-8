FROM gradle:8.6.0-jdk21

WORKDIR /rangiffler
ENV TZ=Europe/Moscow

COPY gradle ./gradle
COPY build.gradle ./
COPY settings.gradle ./
COPY gradle.properties ./

COPY ./rangiffler-e-2-e-tests ./rangiffler-e-2-e-tests
COPY ./rangiffler-grpc-common ./rangiffler-grpc-common

ENTRYPOINT ["gradle", "test", "-DtestEnv=docker", "-Duser.timezone=Europe/Moscow"]