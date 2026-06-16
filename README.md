# NexStudy

Application academique mobile (Android Java MVC) + backend Flask pour EPI.

## Structure

- `app/` : client Android (MVC)
- `backend/` : API Flask (JWT, endpoints de demo)

## Lancer le backend Flask

```bash
cd backend
pip install -r requirements.txt
python app.py
```

API disponible sur `http://localhost:5000/api`.

## Ouvrir le projet Android

1. Ouvrir le dossier racine dans Android Studio.
2. Laisser Android Studio generer le Gradle Wrapper si necessaire.
3. Synchroniser le projet (`Sync Project with Gradle Files`).
4. Lancer l'app sur emulateur.

Le client Android appelle Flask via `http://10.0.2.2:5000/api/` (emulateur Android).

## Login demo

- Email: `nathan@nexstudy.com.tn`
- Mot de passe: `nexstudy123`
