FROM postgres:18

ENV POSTGRES_DB=internu \
    POSTGRES_USER=internu \
    TZ=America/Recife

COPY init/ /docker-entrypoint-initdb.d/
