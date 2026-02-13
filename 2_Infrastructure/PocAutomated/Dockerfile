FROM debezium/connect:2.5

USER root
WORKDIR /kafka/connect

# 1. Creamos la carpeta del plugin
RUN mkdir -p kafka-connect-jdbc

# 2. Descargamos el PLUGIN JDBC (El que ya teníamos)
RUN curl -fSL -o kafka-connect-jdbc/kafka-connect-jdbc.jar \
    https://packages.confluent.io/maven/io/confluent/kafka-connect-jdbc/10.7.4/kafka-connect-jdbc-10.7.4.jar

# 3. DESCARGAMOS EL DRIVER DE POSTGRES 
# Usamos la versión estable 42.6.0
RUN curl -fSL -o kafka-connect-jdbc/postgresql-driver.jar \
    https://repo1.maven.org/maven2/org/postgresql/postgresql/42.6.0/postgresql-42.6.0.jar

# 4. Permisos para el usuario kafka
RUN chown -R kafka:kafka /kafka/connect

USER kafka