-- La taula de material-dto, igual. Les llargades de les columnes són les que ha de comprovar EquipPeticio.
-- S'executa a cada arrencada. IF NOT EXISTS: la segona vegada, la taula ja hi és, i no la torna a crear
CREATE TABLE IF NOT EXISTS equip (
    id         INT AUTO_INCREMENT PRIMARY KEY,      -- el posa MySQL. El client no el tria mai
    codi       VARCHAR(20) NOT NULL UNIQUE,         -- el tria el client, i va a la URL. Com PORT-01
    tipus      VARCHAR(20) NOT NULL,
    descripcio VARCHAR(100),
    disponible BOOLEAN NOT NULL,
    preu       DECIMAL(7, 2) NOT NULL,              -- 7 xifres, 2 de les quals decimals: com a molt, 99999.99
    data_alta  DATE NOT NULL                        -- el dia que es va donar d'alta a l'API
);
