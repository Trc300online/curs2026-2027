-- INSERT IGNORE: s'executa a cada arrencada, i no repeteix les que ja hi són.
-- Van de l'1 al 10: el primer POST rep l'id 11. La 7 no està feta i ja ha vençut: surt "endarrerida"
INSERT IGNORE INTO tasca (id, titol, feta, data_limit, creada) VALUES
    (1, 'Instal·lar IntelliJ', TRUE, '2026-12-04', '2026-12-01 09:15:00'),
    (2, 'Llegir què és REST', FALSE, '2027-01-15', '2026-12-01 09:20:00'),
    (3, 'Provar l''API amb el navegador', FALSE, NULL, '2026-12-03 10:05:00'),
    (4, 'Entregar la pràctica de Jakarta', TRUE, '2026-12-04', '2026-12-03 10:30:00'),
    (5, 'Llegir la fitxa de ResponseEntity', TRUE, '2026-12-05', '2026-12-04 11:00:00'),
    (6, 'Arrencar MySQL amb Docker', TRUE, '2026-12-09', '2026-12-07 09:00:00'),
    (7, 'Repassar els codis d''estat HTTP', FALSE, '2026-12-08', '2026-12-07 09:10:00'),
    (8, 'Fer l''activitat del material', FALSE, '2026-12-18', '2026-12-08 10:00:00'),
    (9, 'Provar les peticions amb IntelliJ', FALSE, '2026-12-11', '2026-12-08 10:20:00'),
    (10, 'Preparar l''examen de Spring', FALSE, '2027-01-28', '2026-12-09 08:45:00');
