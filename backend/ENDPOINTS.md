# NexStudy API (Flask)

## Auth

### `POST /api/auth/login`
Request:
```json
{
  "email": "nathan@nexstudy.com.tn",
  "password": "nexstudy123"
}
```

Response:
```json
{
  "success": true,
  "tokenType": "Bearer",
  "accessToken": "<jwt>",
  "student": {
    "id": 1,
    "fullName": "Nathan Paul",
    "matricule": "2022CI008",
    "email": "nathan@nexstudy.com.tn",
    "filiere": "Genie Logiciel",
    "moyenne": 14.2,
    "classement": "7/34"
  }
}
```

## Dashboard

### `GET /api/student/dashboard`
Response:
```json
{
  "student": {
    "fullName": "Nathan Paul",
    "moyenne": 14.2,
    "semaine": "S8",
    "classement": "7/34"
  },
  "modules": [
    {
      "id": "MOB101",
      "name": "Programmation Mobile",
      "grade": 15.4,
      "progressPercent": 77
    }
  ],
  "notifications": {
    "unread": 3
  }
}
```

## Notes

### `GET /api/student/notes`
Response:
```json
{
  "moyenneGenerale": 14.2,
  "mention": "Bien",
  "rang": "7/34",
  "credits": 23,
  "radar": {
    "algo": 73,
    "mobile": 81,
    "ia": 68,
    "archi": 76,
    "reseaux": 64
  },
  "modules": []
}
```

## Absences

### `GET /api/student/absences`
Response:
```json
{
  "totalUsedHours": 20,
  "totalMaxHours": 72,
  "items": [
    {
      "moduleId": "MOB101",
      "module": "Programmation Mobile",
      "usedHours": 6,
      "maxHours": 18
    }
  ]
}
```

## Messages

### `GET /api/student/messages`
Response:
```json
{
  "threads": [
    {
      "id": "MSG-1",
      "thread": "Administration",
      "subject": "Mise a jour calendrier",
      "preview": "Les examens blancs debutent lundi prochain.",
      "unreadCount": 2
    }
  ],
  "suggestions": [
    {
      "id": "SUG-1",
      "title": "Ajouter mode hors-ligne",
      "status": "traitee"
    }
  ]
}
```

## Profile

### `GET /api/student/profile`
Response:
```json
{
  "student": {},
  "personalInfo": {
    "cin": "11122233",
    "nationalite": "Tunisienne",
    "telephone": "+216 95 000 000",
    "adresse": "EPI Sousse, Route de Ceinture"
  },
  "settings": {
    "notificationsNouvellesNotes": true,
    "themeSombre": true
  }
}
```
