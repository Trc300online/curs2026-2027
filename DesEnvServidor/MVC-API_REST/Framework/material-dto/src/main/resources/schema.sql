-- La taula de material-mysql, amb dues columnes més: preu i data_alta.
-- S'executa a cada arrencada. IF NOT EXISTS: la segona vegada, la taula ja hi és, i no la torna a crear
CREATE TABLE IF NOT EXISTS equip (
    id         INT AUTO_INCREMENT PRIMARY KEY,      -- el posa MySQL. El client no el tria mai
    codi       VARCHAR(20) NOT NULL UNIQUE,         -- el tria el client, i va a la URL
    tipus      VARCHAR(20) NOT NULL,
    descripcio VARCHAR(100),
    disponible BOOLEAN NOT NULL,
    preu       DECIMAL(7, 2) NOT NULL,              -- el que va costar: per a l'inventari del departament
    data_alta  DATE NOT NULL                        -- el dia que es va donar d'alta a l'API
);
