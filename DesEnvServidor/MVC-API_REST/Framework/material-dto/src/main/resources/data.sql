-- Els cinc equips de l'inici, ara amb el preu i la data d'alta.
-- INSERT IGNORE: si ja hi ha una fila amb aquest id, no la toca. Els equips que creau es queden
INSERT IGNORE INTO equip (id, codi, tipus, descripcio, disponible, preu, data_alta) VALUES
    (1, 'PORT-01', 'portatil', 'Lenovo, aula 204', TRUE, 649.00, '2025-09-01'),
    (2, 'PORT-02', 'portatil', 'Lenovo, aula 204', FALSE, 649.00, '2025-09-01'),
    (3, 'PROJ-01', 'projector', 'Epson, carro 1', TRUE, 420.00, '2024-10-15'),
    (4, 'TAUL-01', 'tauleta', 'iPad, armari del departament', TRUE, 379.00, '2026-01-20'),
    (5, 'PORT-03', 'portatil', 'HP, armari del departament', TRUE, 712.50, '2026-09-07');
