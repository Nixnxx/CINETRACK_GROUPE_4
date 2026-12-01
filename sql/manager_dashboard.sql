-- =====================================================================
-- Tableau de bord manager : rôle "manager" + table des avis clients
-- (PostgreSQL) À exécuter UNE SEULE FOIS dans pgAdmin, sur la base CinéTrack
-- =====================================================================

-- 1) Autoriser le rôle "manager" (la contrainte d'origine n'accepte que
--    admin et gestionnaire)
ALTER TABLE utilisateur DROP CONSTRAINT IF EXISTS utilisateur_role_check;
ALTER TABLE utilisateur
    ADD CONSTRAINT utilisateur_role_check
    CHECK (role IN ('admin', 'gestionnaire', 'manager'));

-- 2) Compte manager (identifiant : manager / mot de passe : manager)
--    Le mot de passe est haché avec pgcrypto, comme les autres comptes.
INSERT INTO utilisateur (login, mot_de_passe, role)
SELECT 'manager', crypt('manager', gen_salt('bf', 10)), 'manager'
WHERE NOT EXISTS (SELECT 1 FROM utilisateur WHERE LOWER(login) = 'manager');

-- 3) Table des avis clients (note sur 10)
CREATE TABLE IF NOT EXISTS avis (
    id_avis     SERIAL PRIMARY KEY,
    id_film     INTEGER   NOT NULL REFERENCES film(id_film)     ON DELETE CASCADE,
    id_client   INTEGER   NOT NULL REFERENCES client(id_client) ON DELETE CASCADE,
    note        INTEGER   NOT NULL CHECK (note BETWEEN 0 AND 10),
    commentaire TEXT,
    date_avis   TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (id_film, id_client)      -- un client ne donne qu'un avis par film
);

-- 4) Avis de test (ne fait rien si le film n'existe pas)
INSERT INTO client (nom, date_naissance) VALUES
    ('Sophie Martin', '1995-03-12'),
    ('Karim Benali',  '1988-07-04'),
    ('Julie Dupont',  '2009-11-20'),
    ('Lucas Moreau',  '2001-01-30')
ON CONFLICT (nom, date_naissance) DO NOTHING;

INSERT INTO avis (id_film, id_client, note, commentaire)
SELECT f.id_film, c.id_client, v.note, v.commentaire
FROM (VALUES
    ('Inception',   'Sophie Martin', 9, 'Superbe film, je recommande !'),
    ('Inception',   'Karim Benali',  7, 'Très bien mais un peu long.'),
    ('Dune',        'Julie Dupont',  8, 'Visuellement magnifique.'),
    ('Intouchables','Lucas Moreau',  10, 'Un film drôle et touchant.'),
    ('Toy Story 4', 'Sophie Martin', 6, 'Sympa pour les enfants.')
) AS v(titre, nom, note, commentaire)
JOIN film   f ON f.titre = v.titre
JOIN client c ON c.nom   = v.nom
ON CONFLICT (id_film, id_client) DO NOTHING;

-- ---------------------------------------------------------------------
-- (Optionnel) Billets de test pour voir un chiffre d'affaires sans passer
-- par la billetterie. Décommente ce bloc pour l'exécuter.
-- ---------------------------------------------------------------------
-- INSERT INTO billet (id_client, id_seance, id_place, prix, remise)
-- SELECT c.id_client, s.id_seance,
--        (SELECT p.id_place FROM place p WHERE p.id_salle = s.id_salle
--         ORDER BY p.id_place OFFSET 0 LIMIT 1),
--        s.prix, FALSE
-- FROM client c CROSS JOIN seance s
-- WHERE c.nom = 'Sophie Martin';
