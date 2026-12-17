# Backlog produit – UniFlow

Format : « En tant que … je veux … afin de … ». Priorité : M = indispensable (Must), S = souhaitable (Should).

| ID | User story | Critères d'acceptation | Priorité | Statut |
| --- | --- | --- | --- | --- |
| US1 | En tant que gestionnaire, je veux **ajouter un étudiant** afin de l'enregistrer dans l'université. | Nom, prénom et email obligatoires ; email valide ; email unique (409 sinon) ; réponse 201. | M | Fait |
| US2 | En tant que gestionnaire, je veux **consulter** la liste des étudiants et la fiche d'un étudiant. | GET liste triée par nom ; GET par id ; 404 si inconnu. | M | Fait |
| US3 | En tant que gestionnaire, je veux **modifier** un étudiant. | Mêmes validations qu'à la création ; email non pris par un autre étudiant. | M | Fait |
| US4 | En tant que gestionnaire, je veux **supprimer** un étudiant. | 204 ; ses inscriptions sont supprimées ; 404 si inconnu. | M | Fait |
| US5 | En tant que gestionnaire, je veux **gérer les formations** (ajout, consultation, modification, suppression). | Code unique (20 car. max), intitulé obligatoire, capacité ≥ 1 ; suppression refusée (409) si la formation a des inscriptions. | M | Fait |
| US6 | En tant que gestionnaire, je veux **inscrire un étudiant à une formation**. | 404 si étudiant ou formation inconnus ; 409 si déjà inscrit ; 409 si la formation est complète. | M | Fait |
| US7 | En tant que gestionnaire, je veux **annuler ou réactiver une inscription**. | Statut ACTIVE / ANNULEE ; une annulation libère une place. | S | Fait |
| US8 | En tant que gestionnaire, je veux **rechercher les étudiants par nom ou par formation**. | Recherche partielle, sans tenir compte des majuscules ; filtre par code de formation (inscriptions actives). | M | Fait |
| US9 | En tant qu'utilisateur, je veux des **messages d'erreur clairs** quand je saisis de mauvaises données. | 400 avec message explicite au format JSON unique. | M | Fait |
| US10 | En tant que développeur, je veux une **documentation de l'API**. | Swagger sur /swagger-ui.html. | S | Fait |
| US11 | En tant qu'équipe DevOps, je veux que **chaque push soit testé automatiquement**. | Workflow GitHub Actions `build-test` vert obligatoire avant fusion. | M | Fait |
| US12 | En tant qu'équipe DevOps, je veux **livrer une image Docker** sûre. | Image multi-stage, non-root, publiée sur GHCR, scannée par Trivy. | M | Fait |
| US13 | En tant qu'équipe DevOps, je veux **déployer sur Kubernetes** sans coupure. | 2 réplicas, RollingUpdate, sondes, base persistante (StatefulSet + PVC). | M | Fait |
| US14 | En tant qu'exploitant, je veux **superviser l'état de l'application**. | /actuator/health, sondes liveness/readiness, logs `kubectl logs`. | S | Fait |
