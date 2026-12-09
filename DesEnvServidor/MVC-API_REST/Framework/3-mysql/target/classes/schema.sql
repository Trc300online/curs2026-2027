-- S'executa a cada arrencada. IF NOT EXISTS: la segona vegada, la taula ja hi és, i no la torna a crear
CREATE TABLE IF NOT EXISTS tasca (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    titol      VARCHAR(100) NOT NULL,
    feta       BOOLEAN NOT NULL,
    data_limit DATE
);
