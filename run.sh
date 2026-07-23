docker compose down -v postgres
docker compose down -v keycloak
#docker compose down -v front

docker compose build

# Postgres DB
docker compose up -d postgres

# Attente fixe pour que le dump et l'initialisation se terminent
echo "Waiting 40 seconds for Postgres to initialize..."
sleep 40

# Keycloak
docker compose up -d keycloak

#Front
#docker compose up -d front