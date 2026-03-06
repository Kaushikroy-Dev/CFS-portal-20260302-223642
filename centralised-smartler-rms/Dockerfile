FROM fedora:38

FROM ghcr.io/graalvm/jdk-community:21

WORKDIR /usr/local

RUN mkdir smartler

VOLUME /usr/local/smartler

VOLUME /var/log/smartler

RUN ln -s /usr/local/smartler/config /usr/local/config

COPY ./target/SMARTLER_CENTRAL-1.0.1.jar SMARTLER_CENTRAL-1.0.1.jar

RUN chmod 777 SMARTLER_CENTRAL-1.0.1.jar

ENTRYPOINT ["java", "-jar", "/usr/local/SMARTLER_CENTRAL-1.0.1.jar"]