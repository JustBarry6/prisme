<p align="center">
  <img src="frontend/public/favicon.svg" width="88" alt="">
</p>

<h1 align="center">PRISME</h1>

<p align="center">
  <b>De la déclaration au paiement : chaque sinistre suit un chemin clair, et chaque décision porte un nom.</b>
</p>

<p align="center">
  <a href="../../actions/workflows/ci.yml"><img src="../../actions/workflows/ci.yml/badge.svg" alt="État des contrôles automatiques"></a>
</p>

<p align="center">
  <a href="https://www.youtube.com/watch?v=Ygusu3cHEaM"><img src="docs/captures/video-demo.png" width="800" alt="Voir la démonstration de PRISME en vidéo"></a>
</p>

<p align="center">
  <b><a href="https://www.youtube.com/watch?v=Ygusu3cHEaM">▶ Voir la démonstration en vidéo</a></b>
</p>

Un prisme décompose la lumière en couleurs. PRISME fait la même chose avec un dossier d'assurance : il le décompose en étapes, et chaque étape a sa couleur, son responsable et ses règles.

⚪ Déclaré → 🔵 En examen → 🟣 En expertise → 🟢 Accepté → 🩵 Payé, avec 🔴 Refusé comme autre issue possible.

L'assuré déclare son sinistre et le suit en ligne. Le gestionnaire l'instruit. Le gestionnaire senior tranche les gros montants. L'administrateur gère les accès.

## Essayer en trois commandes

Il faut seulement [Docker Desktop](https://www.docker.com/products/docker-desktop/) et une copie de ce dépôt.

```bash
cp .env.example .env
docker compose up -d --build --wait postgres keycloak backend frontend
docker compose --profile demo run --rm demo-data
```

La première commande crée votre configuration : remplacez-y les mots de passe `change-me` avant de continuer. La deuxième démarre l'application. La troisième charge 16 sinistres fictifs, pour ne pas arriver devant un écran vide.

Ouvrez ensuite **http://localhost:4200**. Tous les comptes de démonstration partagent le mot de passe `DEMO_USER_PASSWORD` de votre fichier `.env`.

## Visite guidée : un incendie à 32 500 €

Ce scénario utilise les sinistres d'exemple et montre l'essentiel en quelques minutes.

1. **Le gestionnaire est bloqué.** Connectez-vous avec `julien.mercier` et ouvrez l'incendie à 32 500 €, en expertise. Dans l'onglet « Traitement », acceptez-le pour 30 000 € : PRISME refuse, car ce montant dépasse son plafond de 10 000 €.
2. **La gestionnaire senior tranche.** Reconnectez-vous avec `nadia.belkacem` et accordez les 30 000 €. Le sinistre passe au vert.
3. **L'assurée est au courant.** Avec `sophie.lemoine`, qui a déclaré cet incendie, retrouvez la décision, sa date et son auteur dans l'historique.
4. **L'administrateur garde la main.** Avec `abdoulaye.barry`, regardez le tableau de bord, puis créez un compte dans « Utilisateurs ».

![Traitement d'un sinistre, étape par étape](docs/captures/traitement.png)

## Qui fait quoi

| Profil | Comptes de démonstration | Dans PRISME |
|---|---|---|
| Assuré | `claire.fontaine`, `karim.haddad`, `sophie.lemoine`, `mamadou.traore` | Déclare un sinistre, joint des photos ou des PDF, suit l'avancement de ses propres dossiers |
| Gestionnaire | `julien.mercier`, `thomas.garnier` | Filtre les sinistres, prend un dossier en charge, l'instruit, accepte ou refuse |
| Gestionnaire senior | `nadia.belkacem` | Fait la même chose sans plafond et peut reprendre le dossier d'un collègue |
| Administrateur | `abdoulaye.barry` | Consulte les chiffres, crée les comptes, change les rôles, réinitialise les mots de passe, coupe ou rétablit un accès |

Sept types de sinistres sont prévus : dégât des eaux, accident auto, vol, incendie, tempête, responsabilité civile et autre.

<details>
<summary><b>Voir d'autres écrans</b></summary>

**Le tableau de bord**

![Tableau de bord de PRISME](docs/captures/tableau-de-bord.png)

**L'espace de l'assuré**

![Liste des sinistres d'une assurée](docs/captures/espace-assure.png)

**La gestion des comptes**

![Page Utilisateurs de l'administrateur](docs/captures/comptes.png)

**La connexion**

![Page de connexion](docs/captures/connexion.png)

</details>

## Ce que PRISME refuse de faire

Le cœur du projet tient dans ses refus. Ces règles sont vérifiées par le serveur, pas seulement par l'écran.

- **Sauter une étape.** Un sinistre déclaré ne peut pas être payé directement.
- **Refuser sans dire pourquoi.** Le motif est obligatoire, et l'assuré peut le lire.
- **Accorder plus que demandé.** Le montant accordé ne dépasse jamais le montant réclamé.
- **Laisser passer un gros montant.** Au-delà du plafond, réglable dans `.env`, il faut un gestionnaire senior.
- **Mélanger les dossiers.** Pendant l'instruction, seul le gestionnaire attribué ou un senior peut agir.
- **Réécrire l'histoire.** La base de données bloque toute modification ou suppression d'une ligne de l'historique.
- **Montrer le dossier d'un autre.** Pour un assuré, le sinistre de quelqu'un d'autre est « introuvable », et non « interdit » : rien ne révèle qu'il existe.
- **Croire un fichier sur parole.** Le type d'un document est reconnu à son contenu, pas à son extension.

## L'assistant propose, le gestionnaire décide

PRISME peut demander à un modèle de langage de résumer un sinistre et ses documents, d'en extraire la date, le montant et la nature des dommages, puis de suggérer une catégorie. Le gestionnaire valide ou écarte la proposition. L'assistant ne change jamais un statut et n'accorde jamais d'argent.

Le modèle tourne avec [Ollama](https://ollama.com), sur votre machine : le contenu des dossiers n'est pas envoyé à un service extérieur. Comme tout modèle de ce type, il peut se tromper, d'où la validation humaine.

L'assistant est facultatif. Pour l'activer, lancez cette commande, qui télécharge le modèle la première fois (environ 2 Go) :

```bash
docker compose up -d ollama ollama-model
```

## Sous le capot

```mermaid
flowchart TB
    N([Navigateur]) --> F[Interface<br/>Angular 22]
    F -- connexion --> K[Keycloak 26]
    F -- API --> B
    subgraph B[Serveur : Java 21, Spring Boot 4.2]
        direction LR
        A[assistant] --> D[documents]
        A --> S
        D --> S[claims<br/>déclaration]
        S --> W[workflow<br/>étapes et règles]
        W -. événements .-> S
        S -. événements .-> R[reporting<br/>chiffres clés]
        W -. événements .-> R
        I[identity<br/>comptes et rôles]
    end
    B -- comptes --> K
    B --> P[(PostgreSQL 18)]
    B --> O[Ollama]
```

Le serveur est une seule application, découpée en six modules qui ne se parlent que par des interfaces et des événements déclarés. Des tests échouent si un module contourne ces frontières.

| Question | Réponse retenue |
|---|---|
| Pourquoi une seule application ? | Un seul déploiement à gérer, avec des modules assez séparés pour en extraire un plus tard |
| Où vivent les règles métier ? | Une classe par règle, dans [`workflow/domain/rules`](backend/src/main/java/com/prisme/workflow/domain/rules) |
| Comment ne perdre aucun événement ? | Il est enregistré dans la même transaction que le changement, puis distribué |
| Qui garde les mots de passe ? | Keycloak. PRISME ne les enregistre jamais |
| Comment les données restent-elles cohérentes ? | Un schéma PostgreSQL par module, et des contraintes qui doublent les règles du code |

## Modifier PRISME

Pour travailler sur le code, il faut aussi Java 21 et Node.js 24. Laissez Docker gérer la base et la connexion, puis lancez le serveur et l'interface dans deux terminaux :

```bash
docker compose up -d --wait postgres keycloak
```

```bash
cd backend
./mvnw spring-boot:run
```

```bash
cd frontend
npm ci
npm start
```

Sous Windows, remplacez `./mvnw` par `.\mvnw.cmd`. Si l'application complète tourne déjà, arrêtez d'abord ses deux conteneurs avec `docker compose stop backend frontend`, car ils utilisent les mêmes ports.

| Pour vérifier | Dans | Commande |
|---|---|---|
| Le serveur : règles, base réelle, frontières entre modules, format | `backend` | `./mvnw verify` |
| L'interface : tests, puis qualité du code | `frontend` | `npm test`, puis `npm run lint` |
| Les parcours complets dans un vrai navigateur, application démarrée | `frontend` | `npx playwright install chromium`, puis `npm run e2e` |

GitHub relance ces vérifications à chaque envoi sur `main`, à partir d'une installation neuve.

| Adresse | Contenu |
|---|---|
| http://localhost:4200 | PRISME |
| http://localhost:8080/swagger-ui.html | Documentation interactive de l'API |
| http://localhost:8180 | Console de Keycloak, inutile au quotidien |

## Ce qui n'existe pas encore

- Un assuré ne peut pas s'inscrire seul : l'administrateur crée son compte.
- PRISME n'envoie ni e-mail ni SMS. L'assuré suit son dossier en se connectant.
- « Payé » enregistre le paiement, mais aucun virement n'est déclenché.
- La configuration fournie sert à la démonstration. Une mise en production demanderait au minimum HTTPS, des comptes sans mot de passe commun et des sauvegardes.
