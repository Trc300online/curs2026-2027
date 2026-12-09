-- També s'executa a cada arrencada. INSERT IGNORE: si ja hi ha una fila amb aquest id, no la toca.
-- Les tasques que creau es queden. Si esborrau una d'aquestes tres, en reiniciar torna a ser-hi
INSERT IGNORE INTO tasca (id, titol, feta, data_limit) VALUES
    (1, 'Instal·lar IntelliJ', TRUE, '2026-12-04'),
    (2, 'Llegir què és REST', FALSE, '2027-01-15'),
    (3, 'Provar l''API amb el navegador', FALSE, NULL);
