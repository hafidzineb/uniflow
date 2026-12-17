# Déploiement Kubernetes de UniFlow

| Fichier | Rôle |
| --- | --- |
| `namespace.yaml` | Espace de noms `uniflow` qui isole toutes les ressources |
| `configmap.yaml` | Configuration non sensible (URL de la base, données de démo) |
| `secret.yaml` | Identifiants de la base (valeurs de dev ; base64, pas chiffré) |
| `postgres-statefulset.yaml` | PostgreSQL avec un volume persistant (PVC de 1 Gi) |
| `postgres-service.yaml` | Service interne `postgres:5432` |
| `deployment.yaml` | Application, 2 réplicas, RollingUpdate, sondes startup/readiness/liveness |
| `service.yaml` | Exposition NodePort 30080 |

## Déployer sur Minikube

```bash
minikube start
kubectl apply -f kubernetes/namespace.yaml
kubectl apply -f kubernetes/
kubectl -n uniflow get pods -w          # attendre 2 Pods uniflow Running et 1 Pod postgres
minikube service uniflow -n uniflow     # ouvre l'application dans le navigateur
```

Si l'image GHCR est privée, construire l'image directement dans Minikube :

```bash
minikube image build -t uniflow:local .
kubectl -n uniflow set image deployment/uniflow uniflow=uniflow:local
```

## Démonstrations

```bash
# Persistance : supprimer le Pod de la base, les données restent (PVC)
kubectl -n uniflow delete pod postgres-0

# Réplicas et auto-réparation : supprimer un Pod, Kubernetes en recrée un
kubectl -n uniflow delete pod -l app=uniflow --wait=false
kubectl -n uniflow scale deployment uniflow --replicas=3

# Mise à jour progressive puis retour arrière
kubectl -n uniflow set image deployment/uniflow uniflow=ghcr.io/hafidzineb/uniflow:1.0.0
kubectl -n uniflow rollout status deployment/uniflow
kubectl -n uniflow rollout undo deployment/uniflow

# Pod en échec : image inexistante -> ImagePullBackOff, l'ancienne version continue de servir
kubectl -n uniflow set image deployment/uniflow uniflow=ghcr.io/hafidzineb/uniflow:inexistante
kubectl -n uniflow get pods
kubectl -n uniflow rollout undo deployment/uniflow
```

## Mot de passe réel

Ne jamais versionner un vrai mot de passe. Créer le secret à la main :

```bash
kubectl -n uniflow create secret generic uniflow-db \
  --from-literal=POSTGRES_DB=uniflow \
  --from-literal=POSTGRES_USER=uniflow \
  --from-literal=POSTGRES_PASSWORD="$(openssl rand -hex 16)"
```
