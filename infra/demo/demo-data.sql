-- Example claims for demonstrations. All people, contracts and events are fictional, except the administrator.
-- Dates are relative to the day of loading, so the dashboard always looks current.
BEGIN;

CREATE TEMP TABLE demo_user (username TEXT PRIMARY KEY, id UUID NOT NULL, name TEXT NOT NULL) ON COMMIT DROP;
\copy demo_user FROM '/tmp/demo-users.csv' CSV

-- days_ago: submission; incident_days: days between the incident and the submission.
-- decided_by: user who accepted or rejected the claim; note: comment of that decision.
CREATE TEMP TABLE demo_claim
(
    n             INT PRIMARY KEY,
    days_ago      INT  NOT NULL,
    incident_days INT  NOT NULL,
    customer      TEXT NOT NULL,
    type          TEXT NOT NULL,
    status        TEXT NOT NULL,
    claimed       NUMERIC(15, 2) NOT NULL,
    approved      NUMERIC(15, 2),
    handler       TEXT,
    decided_by    TEXT,
    policy        TEXT NOT NULL,
    street        TEXT NOT NULL,
    postal_code   TEXT NOT NULL,
    city          TEXT NOT NULL,
    description   TEXT NOT NULL,
    note          TEXT
) ON COMMIT DROP;

INSERT INTO demo_claim VALUES
(1, 96, 2, 'claire.fontaine', 'WATER_DAMAGE', 'PAID', 2350.00, 2100.00, 'julien.mercier', 'julien.mercier',
 'HAB-20418837', '14 rue des Tilleuls', '69003', 'Lyon',
 'Le flexible du lave-vaisselle a cédé pendant la nuit. Le parquet de la cuisine et une partie du salon ont gondolé.',
 'Devis du parqueteur vérifié, vétusté déduite.'),
(2, 88, 1, 'sophie.lemoine', 'CAR_ACCIDENT', 'PAID', 1840.50, 1840.50, 'thomas.garnier', 'thomas.garnier',
 'AUTO-30527714', '3 place du Marché', '44000', 'Nantes',
 'Un véhicule a percuté mon aile arrière gauche à un feu rouge. Constat amiable signé par les deux conducteurs.',
 'Responsabilité de l’autre conducteur établie par le constat.'),
(3, 81, 3, 'karim.haddad', 'THEFT', 'REJECTED', 950.00, NULL, 'julien.mercier', 'julien.mercier',
 'HAB-20733105', '27 avenue Jean Jaurès', '31000', 'Toulouse',
 'Mon vélo électrique a été volé dans le hall de l’immeuble. Il n’était pas attaché.',
 'Le contrat exige un antivol homologué pour les vélos laissés dans les parties communes.'),
(4, 74, 1, 'mamadou.traore', 'FIRE', 'PAID', 18600.00, 16900.00, 'thomas.garnier', 'nadia.belkacem',
 'HAB-20995462', '8 impasse des Lavandes', '13008', 'Marseille',
 'Départ de feu dans la cuisine, causé par une friteuse. Les meubles, la hotte et le plafond sont détruits.',
 'Rapport d’expertise conforme, indemnisation validée après déduction de la franchise.'),
(5, 63, 2, 'claire.fontaine', 'STORM', 'PAID', 4200.00, 3900.00, 'julien.mercier', 'julien.mercier',
 'HAB-20418837', '14 rue des Tilleuls', '69003', 'Lyon',
 'Des tuiles ont été arrachées par le vent et l’eau s’est infiltrée dans les combles.',
 'Vitesse du vent confirmée par le relevé météo.'),
(6, 55, 4, 'sophie.lemoine', 'LIABILITY', 'PAID', 620.00, 620.00, 'thomas.garnier', 'thomas.garnier',
 'HAB-20861290', '3 place du Marché', '44000', 'Nantes',
 'Mon fils a cassé la baie vitrée du voisin en jouant au ballon.',
 'Facture du vitrier acceptée.'),
(7, 47, 6, 'karim.haddad', 'CAR_ACCIDENT', 'REJECTED', 3100.00, NULL, 'julien.mercier', 'julien.mercier',
 'AUTO-30641958', '27 avenue Jean Jaurès', '31000', 'Toulouse',
 'J’ai heurté un poteau en manœuvrant sur un parking. Le pare-chocs et le capot sont à remplacer.',
 'La formule au tiers ne couvre pas les dommages sans tiers identifié.'),
(8, 38, 1, 'mamadou.traore', 'WATER_DAMAGE', 'PAID', 5480.00, 5200.00, 'thomas.garnier', 'thomas.garnier',
 'HAB-20995462', '8 impasse des Lavandes', '13008', 'Marseille',
 'Fuite chez le voisin du dessus. Le plafond de la salle de bains s’est effondré et la peinture est à refaire.',
 'Convention entre assureurs appliquée.'),
(9, 29, 2, 'karim.haddad', 'STORM', 'APPROVED', 14250.00, 12800.00, 'julien.mercier', 'nadia.belkacem',
 'HAB-20733105', '27 avenue Jean Jaurès', '31000', 'Toulouse',
 'Un arbre est tombé sur la véranda pendant la tempête. La structure et le vitrage sont à remplacer.',
 'Accord après visite de l’expert, paiement à lancer.'),
(10, 21, 1, 'claire.fontaine', 'CAR_ACCIDENT', 'APPROVED', 2760.00, 2500.00, 'thomas.garnier', 'thomas.garnier',
 'AUTO-30388021', '14 rue des Tilleuls', '69003', 'Lyon',
 'Une voiture m’a refusé la priorité à droite. La portière et le rétroviseur côté passager sont endommagés.',
 'Devis du garage agréé retenu.'),
(11, 16, 3, 'sophie.lemoine', 'FIRE', 'ASSESSMENT', 32500.00, NULL, 'julien.mercier', NULL,
 'HAB-20861290', '3 place du Marché', '44000', 'Nantes',
 'Un court-circuit dans le tableau électrique a provoqué un incendie dans l’entrée. Le logement est inhabitable.', NULL),
(12, 11, 2, 'mamadou.traore', 'THEFT', 'ASSESSMENT', 7300.00, NULL, 'thomas.garnier', NULL,
 'HAB-20995462', '8 impasse des Lavandes', '13008', 'Marseille',
 'Cambriolage pendant mes vacances. Des bijoux, un ordinateur et un appareil photo ont disparu. Plainte déposée.', NULL),
(13, 7, 1, 'claire.fontaine', 'THEFT', 'IN_REVIEW', 1290.00, NULL, 'julien.mercier', NULL,
 'HAB-20418837', '14 rue des Tilleuls', '69003', 'Lyon',
 'La porte de la cave a été forcée. Deux vélos et des outils ont été volés.', NULL),
(14, 4, 2, 'karim.haddad', 'WATER_DAMAGE', 'IN_REVIEW', 3650.00, NULL, 'thomas.garnier', NULL,
 'HAB-20733105', '27 avenue Jean Jaurès', '31000', 'Toulouse',
 'Le chauffe-eau a fui dans la buanderie. Le sol et les cloisons sont imbibés.', NULL),
(15, 2, 1, 'sophie.lemoine', 'OTHER', 'SUBMITTED', 480.00, NULL, NULL, NULL,
 'HAB-20861290', '3 place du Marché', '44000', 'Nantes',
 'Une surtension a mis hors service le réfrigérateur et la box internet.', NULL),
(16, 1, 1, 'claire.fontaine', 'WATER_DAMAGE', 'SUBMITTED', 1750.00, NULL, NULL, NULL,
 'HAB-20418837', '14 rue des Tilleuls', '69003', 'Lyon',
 'Le joint de la douche a lâché. L’eau a traversé le plancher et taché le plafond de l’entrée.', NULL);

DO
$$
BEGIN
    IF EXISTS (SELECT FROM (SELECT customer AS username FROM demo_claim
                            UNION SELECT handler FROM demo_claim
                            UNION SELECT decided_by FROM demo_claim) needed
               WHERE username IS NOT NULL AND username NOT IN (SELECT username FROM demo_user)) THEN
        RAISE EXCEPTION 'Demo users are missing in the realm prisme, see infra/keycloak/prisme-realm.json';
    END IF;
END;
$$;

-- Stable ids make the script repeatable
CREATE TEMP VIEW new_claim AS
SELECT d.*,
       md5('prisme-demo-claim-' || d.n)::uuid                                                  AS id,
       date_trunc('day', now()) - make_interval(days => d.days_ago, mins => -(500 + d.n * 23)) AS submitted_at
FROM demo_claim d
WHERE NOT EXISTS (SELECT FROM claims.claim c WHERE c.id = md5('prisme-demo-claim-' || d.n)::uuid);

-- Every status a claim went through, with the author and the days since the submission
CREATE TEMP TABLE demo_step ON COMMIT DROP AS
SELECT c.id AS claim_id, s.*, c.submitted_at + make_interval(days => s.day, mins => s.day * 37) AS occurred_at
FROM new_claim c
CROSS JOIN LATERAL (VALUES
    (1, NULL,         'SUBMITTED',  c.customer,   0,               NULL),
    (2, 'SUBMITTED',  'IN_REVIEW',  c.handler,    1,               NULL),
    (3, 'IN_REVIEW',  'ASSESSMENT', c.handler,    2 + c.n % 2,     'Pièces reçues, expertise demandée.'),
    (4, 'ASSESSMENT', 'APPROVED',   c.decided_by, 5 + c.n % 4,     c.note),
    (4, 'ASSESSMENT', 'REJECTED',   c.decided_by, 5 + c.n % 4,     c.note),
    (5, 'APPROVED',   'PAID',       c.handler,    7 + c.n % 6,     NULL)
) AS s (step, from_status, to_status, username, day, comment)
WHERE CASE s.to_status
          WHEN 'SUBMITTED' THEN TRUE
          WHEN 'IN_REVIEW' THEN c.status <> 'SUBMITTED'
          WHEN 'ASSESSMENT' THEN c.status NOT IN ('SUBMITTED', 'IN_REVIEW')
          WHEN 'APPROVED' THEN c.status IN ('APPROVED', 'PAID')
          ELSE c.status = s.to_status
      END;

-- Claim numbers follow the order of submission
CREATE TEMP TABLE loaded ON COMMIT DROP AS
SELECT c.*, nextval('claims.claim_number_seq') AS number
FROM (SELECT * FROM new_claim ORDER BY submitted_at) c;

INSERT INTO claims.claim (id, claim_number, policy_number, customer_id, type, status, incident_date, submitted_at,
                          description, street, postal_code, city, country, claimed_amount, currency, version)
SELECT c.id,
       'CLM-' || to_char(c.submitted_at AT TIME ZONE 'UTC', 'YYYY') || '-'
           || lpad(c.number::text, 6, '0'),
       c.policy, u.id, c.type, c.status, (c.submitted_at AT TIME ZONE 'UTC')::date - c.incident_days, c.submitted_at,
       c.description, c.street, c.postal_code, c.city, 'FR', c.claimed, :'currency', 0
FROM loaded c
JOIN demo_user u ON u.username = c.customer;

INSERT INTO workflow.claim_workflow (claim_id, customer_id, status, assignee_id, assignee_name, claimed_amount,
                                     claimed_currency, approved_amount, approved_currency, version)
SELECT c.id, u.id, c.status, h.id, h.name, c.claimed, :'currency', c.approved,
       CASE WHEN c.approved IS NOT NULL THEN :'currency' END, 0
FROM loaded c
JOIN demo_user u ON u.username = c.customer
LEFT JOIN demo_user h ON h.username = c.handler;

INSERT INTO workflow.status_transition (id, claim_id, from_status, to_status, actor_id, actor_name, comment, occurred_at)
SELECT md5(s.claim_id || '-' || s.step)::uuid, s.claim_id, s.from_status, s.to_status, u.id, u.name, s.comment, s.occurred_at
FROM demo_step s
JOIN demo_user u ON u.username = s.username;

INSERT INTO reporting.claim_report_entry (claim_id, type, status, claimed_amount, submitted_at, closed_at, version)
SELECT c.id, c.type, c.status, c.claimed, c.submitted_at,
       (SELECT s.occurred_at FROM demo_step s WHERE s.claim_id = c.id AND s.to_status IN ('PAID', 'REJECTED')), 0
FROM loaded c;

SELECT count(*) || ' example claims loaded' AS result FROM loaded;

COMMIT;
