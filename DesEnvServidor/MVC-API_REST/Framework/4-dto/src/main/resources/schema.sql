-- La taula de 3-mysql, amb una columna més: creada, que posa el servidor
CREATE TABLE IF NOT EXISTS tasca (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    titol      VARCHAR(100) NOT NULL,
    feta       BOOLEAN NOT NULL,
    data_limit DATE,
    creada     DATETIME NOT NULL
);
