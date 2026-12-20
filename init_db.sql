CREATE USER guild_user WITH PASSWORD 'guild_password';
CREATE DATABASE guild_db OWNER guild_user;

\c guild_db
GRANT ALL ON SCHEMA public TO guild_user;