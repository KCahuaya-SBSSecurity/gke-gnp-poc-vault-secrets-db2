FROM us-docker.pkg.dev/gnp-auth/gitlab/eclipse-temurin:21-jdk
RUN echo "GNP cloud docker version 1.0"
# Establecer la zona horaria en Ciudad de México
RUN ln -sf /usr/share/zoneinfo/America/Mexico_City /etc/localtime

RUN groupadd --gid 5000 appadmin \
    && useradd --home-dir /home/appadmin --create-home --uid 5000 \
        --gid 5000 --shell /bin/sh --skel /dev/null appadmin

RUN chmod 775 /home/appadmin
RUN mkdir /secrets
RUN mkdir /secrets/cloudsql
RUN chown -R appadmin:appadmin /secrets/cloudsql
RUN chmod 777 /secrets/cloudsql

RUN mkdir /secret-intermediaries-notifications
RUN chown -R appadmin:appadmin /secret-intermediaries-notifications
RUN chmod 777 /secret-intermediaries-notifications

RUN mkdir /home/appadmin/AutosExtraccionTarifa
RUN chown -R appadmin:appadmin /home/appadmin/AutosExtraccionTarifa

RUN mkdir -p /IWCFD/emision/facturas/pdf/xsl/
RUN mkdir -p /IWCFD/emision/ec/pdf/xsl/
RUN chown -R appadmin:appadmin /IWCFD/emision/
RUN chown -R appadmin:appadmin /IWCFD/emision/facturas/pdf/xsl/
RUN chown -R appadmin:appadmin /IWCFD/emision/ec/pdf/xsl/

RUN mkdir /apicifrado
RUN chown -R appadmin:appadmin /apicifrado
RUN chmod 777 /apicifrado

RUN mkdir /descargas
RUN chown -R appadmin:appadmin /descargas
RUN chmod 777 /descargas

COPY tzupdater.jar /home/appadmin/tzupdater.jar

RUN rm -rf /home/appadmin/tzupdater.jar
RUN echo "GNP cloud docker version 2.0" > /home/appadmin/info.txt

# Configurar la variable de entorno PATH para incluir el directorio bin de  JDK
RUN echo "America/Mexico_City" > /etc/timezone
RUN dpkg-reconfigure -f noninteractive tzdata

WORKDIR /home/appadmin
USER appadmin

COPY build/libs/ /home/appadmin/JAR
COPY run.sh /home/appadmin/run.sh

ENV JAVA_APP_DIR=/home/appadmin/JAR

CMD ["sh","run.sh"]
EXPOSE 8080/tcp