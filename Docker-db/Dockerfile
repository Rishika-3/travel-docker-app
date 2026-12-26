FROM mysql:8.4
ENV MYSQL_DATABASE=travel
# Runs once, when the data volume is empty
COPY init.sql /docker-entrypoint-initdb.d/
