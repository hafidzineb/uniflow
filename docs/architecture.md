# Architecture – UniFlow

## Modèle de données

```mermaid
classDiagram
    class Etudiant {
        Long id
        String nom
        String prenom
        String email (unique)
    }
    class Formation {
        Long id
        String code (unique)
        String intitule
        String description
        Integer capacite
    }
    class Inscription {
        Long id
        LocalDate dateInscription
        StatutInscription statut
    }
    class StatutInscription {
        <<enumeration>>
        ACTIVE
        ANNULEE
    }
    Etudiant "1" -- "0..*" Inscription
    Formation "1" -- "0..*" Inscription
    Inscription --> StatutInscription
```

Un étudiant peut suivre plusieurs formations, et une formation accueille plusieurs étudiants : c'est une relation plusieurs-à-plusieurs, portée par l'entité `Inscription` (qui ajoute la date et le statut). Une contrainte d'unicité (etudiant_id, formation_id) interdit la double inscription.

## Architecture en couches

```mermaid
flowchart LR
    Client[Navigateur / Swagger / curl] -->|HTTP JSON| C[Controllers REST]
    C --> S[Services : règles métier]
    S --> R[Repositories Spring Data JPA]
    R --> DB[(PostgreSQL)]
    C -.erreurs.-> H[ApiExceptionHandler : 400 / 404 / 409]
```

## Chaîne DevOps

```mermaid
flowchart LR
    Dev[Développeur] -->|git push / PR| GH[GitHub]
    GH --> BT[build-test : mvn verify]
    BT --> IMG[image : docker build + Trivy]
    IMG -->|push| GHCR[(GHCR)]
    GHCR --> K8S[deploy-k8s : Minikube + smoke tests]
```

## Déploiement Kubernetes

```mermaid
flowchart TB
    U[Utilisateur] -->|NodePort 30080| SVC[Service uniflow]
    subgraph ns[Namespace uniflow]
        SVC --> P1[Pod uniflow 1]
        SVC --> P2[Pod uniflow 2]
        P1 --> PS[Service postgres]
        P2 --> PS
        PS --> DB[StatefulSet postgres-0]
        DB --- PVC[(PVC 1 Gi)]
        CM[ConfigMap] -.-> P1
        SEC[Secret] -.-> P1
        SEC -.-> DB
    end
```
