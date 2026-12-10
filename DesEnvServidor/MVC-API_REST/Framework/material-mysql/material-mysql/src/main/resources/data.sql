-- Els cinc equips de l'inici, els mateixos que a material-crud. També s'executa a cada arrencada.
-- INSERT IGNORE: si ja hi ha una fila amb aquest id, no la toca. Els equips que creau es queden
INSERT IGNORE INTO equip (id, codi, tipus, descripcio, disponible) VALUES
    (1, 'PORT-01', 'portatil', 'Lenovo, aula 204', TRUE),
    (2, 'PORT-02', 'portatil', 'Lenovo, aula 204', FALSE),
    (3, 'PROJ-01', 'projector', 'Epson, carro 1', TRUE),
    (4, 'TAUL-01', 'tauleta', 'iPad, armari del departament', TRUE),
    (5, 'PORT-03', 'portatil', 'HP, armari del departament', TRUE);
