-- La taula de 4-dto, igual. VARCHAR(100): per això TascaPeticio du @Size(max = 100)
CREATE TABLE IF NOT EXISTS tasca (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    titol      VARCHAR(100) NOT NULL,
    feta       BOOLEAN NOT NULL,
    data_limit DATE,
    creada     DATETIME NOT NULL
);
