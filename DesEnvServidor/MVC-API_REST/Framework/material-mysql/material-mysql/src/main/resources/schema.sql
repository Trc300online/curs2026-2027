-- S'executa a cada arrencada, si application.properties du spring.sql.init.mode=always.
-- IF NOT EXISTS: la segona vegada, la taula ja hi és, i no la torna a crear
CREATE TABLE IF NOT EXISTS equip (
    id         INT AUTO_INCREMENT PRIMARY KEY,      -- el posa MySQL. El client no el tria mai
    codi       VARCHAR(20) NOT NULL UNIQUE,         -- el tria el client, i va a la URL
    tipus      VARCHAR(20) NOT NULL,
    descripcio VARCHAR(100),
    disponible BOOLEAN NOT NULL
);
