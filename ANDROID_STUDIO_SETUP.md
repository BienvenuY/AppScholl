# Configuration Android Studio — NexStudy

## Erreur « Module not specified »

1. Fermer Android Studio.
2. Rouvrir le projet `D:\Code\AppScholl`.
3. **File → Sync Project with Gradle Files** (attendre la fin).
4. **Run → Edit Configurations → app** :
   - **Module** : choisir **`NexStudy.app`** (pas `<no module>`, pas `FlashTech.app`).
   - **Launch** : Default Activity.
   - Cocher **Clear app storage before deployment**.
5. **Apply** → **OK**.

## Erreur `com.flashtech / LoginController`

Désinstaller l’ancienne app sur l’appareil :

```bash
adb uninstall com.flashtech
adb uninstall com.nexstudy
```

Puis **Build → Rebuild Project** et Run.

## Identifiants

- Email : `nathan@nexstudy.com.tn`
- Mot de passe : `nexstudy123`

## Backend

```bash
cd backend
python app.py
```
