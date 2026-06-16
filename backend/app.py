import datetime
import os
from functools import wraps

import jwt
from flask import Flask, jsonify, request

app = Flask(__name__)
app.config["SECRET_KEY"] = os.getenv("JWT_SECRET", "flash-tech-dev-secret")


DEMO_STUDENT = {
    "id": 1,
    "fullName": "Nathan Paul",
    "matricule": "2022CI008",
    "email": "nathan@nexstudy.com.tn",
    "filiere": "Genie Logiciel",
    "moyenne": 14.2,
    "classement": "7/34",
}

DEMO_MODULES = [
    {
        "id": "ALG101",
        "name": "Algorithmique",
        "subtitle": "Coeff 3 · Examen",
        "tag": "Risque haut",
        "grade": 8.5,
        "progressPercent": 42,
    },
    {
        "id": "MOB201",
        "name": "Android Dev",
        "subtitle": "PFA",
        "tag": "PFA",
        "grade": 16.0,
        "progressPercent": 80,
    },
    {
        "id": "ML301",
        "name": "Machine Learning",
        "subtitle": "Examen",
        "tag": "Examen",
        "grade": 14.5,
        "progressPercent": 72,
    },
    {
        "id": "BDD401",
        "name": "Base de donnees",
        "subtitle": "Coeff 2 · DS",
        "tag": "DS",
        "grade": 12.0,
        "progressPercent": 60,
    },
]

DEMO_AI_HOME = {
    "successScore": 76,
    "modelFile": "model_rf_v2.pkl",
    "confidencePercent": 84,
    "baseline": "Base sur 4 modules · 3 absences · engagement S4.",
    "nlpActive": True,
}

DEMO_AI_ALERT = {
    "visible": True,
    "title": "Risque eleve — Algorithmique",
    "currentGrade": 8.5,
    "riskPercent": 72,
    "message": "L'IA predit 72% de risque de rattrapage si aucune action prise.",
}

DEMO_AI_PREDICTION = {
    "globalSuccessPercent": 76,
    "semester": "S4",
    "badge": "Reussite probable",
    "insight": "Votre trajectoire est positive. L'Algorithmique reste le module critique — une amelioration de +3 points reduit le risque global de 18%.",
    "tags": [
        {"label": "Random Forest", "tone": "purple"},
        {"label": "Conf. 84%", "tone": "mint"},
        {"label": "NLP actif", "tone": "ice"},
    ],
    "chart": {
        "labels": ["S1", "S2", "S3", "S4", "S5", "S6", "Now"],
        "values": [58, 61, 64, 68, 70, 73, 76],
    },
    "risks": [
        {"module": "Algorithmique", "percent": 72},
        {"module": "Base de donnees", "percent": 38},
        {"module": "Machine Learning", "percent": 18},
    ],
    "modelFile": "model_rf_v2.pkl",
    "confidencePercent": 84,
}

DEMO_AI_STAGE = {
    "title": "Stage & ingenierie",
    "status": "Entretien planifie",
    "subtitle": "TechCorp SA · 6 mois · Mobile / IA",
    "progressPercent": 62,
    "hint": "L'IA recommande de mettre en avant votre PFA Android et vos scores ML lors du prochain echange.",
    "tags": ["Portfolio GitHub", "Lettre de motivation"],
    "proposals": [
        {
            "company": "TechCorp SA",
            "role": "Stagiaire developpement mobile (Kotlin)",
            "matchPercent": 88,
            "reason": "Aligne avec MOB201 (16/20) et votre PFA Android.",
        },
        {
            "company": "DataPulse Tunisie",
            "role": "Stagiaire data / ML",
            "matchPercent": 79,
            "reason": "ML301 solide ; projets liste sur le CV.",
        },
        {
            "company": "EduSoft",
            "role": "Stagiaire full-stack (Spring + React)",
            "matchPercent": 71,
            "reason": "Profil polyvalent ; complement sur BDD401 conseille.",
        },
        {
            "company": "CloudNine",
            "role": "Stagiaire DevOps junior",
            "matchPercent": 64,
            "reason": "Moins prioritaire : renforcer archi / reseaux avant candidature.",
        },
    ],
}

DEMO_AI_UNIVERSITY = {
    "title": "Poursuite d'etudes",
    "status": "Profils Master / Ingenieur",
    "subtitle": "Tunisie & partenariats · GL / IA / Data",
    "progressPercent": 58,
    "hint": "L'IA classe les formations les plus coherentes avec ta filiere Genie Logiciel, ta moyenne et ton PFA mobile.",
    "tags": ["Master recherche", "Cycle ingenieur", "Mobilite"],
    "proposals": [
        {
            "name": "Universite Tunis El Manar — FST",
            "program": "Master en Ingenierie Logicielle",
            "city": "Tunis",
            "matchPercent": 87,
            "reason": "Alignement fort avec ALG101, MOB201 et mention attendue.",
        },
        {
            "name": "Universite de Carthage — ENSI",
            "program": "Ingenieur en Informatique (GL)",
            "city": "Mannouba",
            "matchPercent": 84,
            "reason": "Parcours type EPI ; concours et dossier a preparer des S4.",
        },
        {
            "name": "Universite de Sousse — ISITCOM",
            "program": "Master Intelligence Artificielle",
            "city": "Sousse",
            "matchPercent": 78,
            "reason": "ML301 et interet IA : bon complement avec stages data.",
        },
        {
            "name": "Universite Virtuelle de Tunis",
            "program": "Master a distance — Systemes d'information",
            "city": "En ligne",
            "matchPercent": 69,
            "reason": "Option flexible si mobilite limitee ; moins prioritaire que presentiel.",
        },
    ],
}

DEMO_AI_ACTIONS = [
    {
        "id": "review_algo",
        "title": "Revoir Algorithmique",
        "subtitle": "Videos + quiz cibles — impact estime +3 points sur la moyenne.",
    },
    {
        "id": "simulate_avg",
        "title": "Simuler la moyenne du semestre",
        "subtitle": "Mode projection IA (what-if) sur vos notes actuelles.",
    },
    {
        "id": "stage_dossier",
        "title": "Preparer le dossier de stage",
        "subtitle": "Checklist documents + synthese des absences par module.",
    },
]

MODULE_COEFFS = {
    "ALG101": 3,
    "MOB201": 2,
    "ML301": 2,
    "BDD401": 2,
}

DEMO_STAGE_CHECKLIST = [
    {"id": "cv", "label": "CV a jour (format PDF)", "done": True},
    {"id": "lm", "label": "Lettre de motivation personnalisee", "done": False},
    {"id": "portfolio", "label": "Portfolio GitHub / projets (PFA Android)", "done": True},
    {"id": "releve", "label": "Releve de notes S4 signe", "done": False},
    {"id": "absences", "label": "Synthese absences par module", "done": True},
    {"id": "convention", "label": "Convention de stage (brouillon)", "done": False},
]

DEMO_RECLAMATIONS = []

# Ecran IA complet : prediction + contexte dashboard (home/alert) + stage + universites + actions.
DEMO_AI_SCREEN = {
    **DEMO_AI_PREDICTION,
    "home": DEMO_AI_HOME,
    "alert": DEMO_AI_ALERT,
    "stage": DEMO_AI_STAGE,
    "university": DEMO_AI_UNIVERSITY,
    "actions": DEMO_AI_ACTIONS,
}

DEMO_ABSENCES = [
    {
        "moduleId": "ALG101",
        "module": "Algorithmique",
        "shortCode": "ALGO",
        "usedSessions": 3,
        "maxSessions": 4,
        "usedHours": 6,
        "maxHours": 24,
    },
    {
        "moduleId": "MOB201",
        "module": "Android Dev",
        "shortCode": "ANDROID",
        "usedSessions": 1,
        "maxSessions": 4,
        "usedHours": 2,
        "maxHours": 18,
    },
    {
        "moduleId": "ML301",
        "module": "Machine Learning",
        "shortCode": "ML",
        "usedSessions": 0,
        "maxSessions": 4,
        "usedHours": 0,
        "maxHours": 16,
    },
    {
        "moduleId": "BDD401",
        "module": "Base de donnees",
        "shortCode": "BDD",
        "usedSessions": 2,
        "maxSessions": 4,
        "usedHours": 4,
        "maxHours": 20,
    },
]

READ_NOTIFICATION_IDS = set()

DEMO_NOTIFICATIONS = [
    {
        "id": "NOTIF-1",
        "title": "Nouvelle note publiee",
        "preview": "Algorithmique — DS : 8.5/20",
        "body": (
            "Bonjour Nathan,\n\n"
            "Votre note de controle continu pour le module Algorithmique est disponible : 8.5/20.\n\n"
            "Consultez l'onglet Notes pour le detail et les coefficients."
        ),
        "timeLabel": "Il y a 2 h",
        "iconType": "note",
        "target": "notes",
    },
    {
        "id": "NOTIF-2",
        "title": "Alerte IA — risque eleve",
        "preview": "Algorithmique : 72% de risque de rattrapage",
        "body": (
            "Analyse NexStudy IA : le module Algorithmique presente un risque de rattrapage "
            "estime a 72%. Nous te recommandons des seances de rattrapage et des quiz cibles.\n\n"
            "Ouvre l'onglet IA pour voir les actions recommandees."
        ),
        "timeLabel": "Il y a 5 h",
        "iconType": "ai",
        "target": "ai",
    },
    {
        "id": "NOTIF-3",
        "title": "Message administration",
        "preview": "Certificat de scolarite pret au secretariat",
        "body": (
            "Bonjour Nathan,\n\n"
            "Votre demande de certificat de scolarite a ete traitee. "
            "Vous pouvez le retirer au secretariat administratif (8h30-12h, 14h-17h).\n\n"
            "Service Administration EPI"
        ),
        "timeLabel": "Hier",
        "iconType": "admin",
        "target": "messages",
    },
    {
        "id": "NOTIF-4",
        "title": "Rappel emploi du temps",
        "preview": "Android Dev demain 08h00 — Salle B12",
        "body": (
            "Rappel : cours Android Dev demain de 08h00 a 10h00 en salle B12.\n\n"
            "Pensez a apporter votre laptop pour la seance TP."
        ),
        "timeLabel": "Hier",
        "iconType": "schedule",
        "target": "detail",
    },
]


def notifications_payload():
    items = []
    unread = 0
    for item in DEMO_NOTIFICATIONS:
        read = item["id"] in READ_NOTIFICATION_IDS
        if not read:
            unread += 1
        items.append({**item, "read": read})
    return {"unread": unread, "items": items}


DEMO_MESSAGES = [
    {
        "id": "MSG-1",
        "thread": "Administration EPI",
        "subject": "Document traite",
        "preview": "Votre demande de document a ete traitee...",
        "body": "Bonjour Nathan,\n\nVotre demande de certificat de scolarite a ete traitee. Vous pouvez le retirer au secretariat administratif aux horaires d'ouverture (8h30-12h, 14h-17h).\n\nCordialement,\nService Administration EPI",
        "timeLabel": "09:14",
        "iconType": "admin",
        "unreadCount": 2,
    },
    {
        "id": "MSG-2",
        "thread": "Assistant IA NexStudy",
        "subject": "Alerte academique",
        "preview": "Alerte : risque eleve detecte en Algorithmique...",
        "body": "Analyse IA : le module Algorithmique presente un risque de rattrapage estime a 72%. Nous te recommandons des seances de rattrapage et des quiz cibles sur les structures de donnees.\n\nNexStudy AI",
        "timeLabel": "08:30",
        "iconType": "ai",
        "unreadCount": 0,
        "alertBadge": True,
    },
    {
        "id": "MSG-3",
        "thread": "Service Scolarite",
        "subject": "Rappel PFA",
        "preview": "Rappel : delai PFA — 15/03/2026",
        "body": "Bonjour,\n\nN'oublie pas de deposer ton rapport PFA avant le 15/03/2026 sur la plateforme Moodle. Le non-respect du delai entraine une penalite sur la note finale.\n\nScolarite EPI",
        "timeLabel": "Hier",
        "iconType": "scolarite",
        "unreadCount": 1,
    },
    {
        "id": "MSG-4",
        "thread": "Direction EPI",
        "subject": "Calendrier examens S4",
        "preview": "Calendrier des examens S4 disponible",
        "body": "Chers etudiants,\n\nLe calendrier detaille des examens du semestre S4 est publie sur le site de l'ecole. Consulte les salles et horaires.\n\nDirection",
        "timeLabel": "Mar",
        "iconType": "direction",
        "unreadCount": 0,
    },
]

DEMO_SUGGESTIONS = [
    {"id": "SUG-1", "title": "Ameliorer salle TP", "status": "traitee", "sentAt": "28/02/2026"},
    {"id": "SUG-2", "title": "Acces bibliotheque numerique", "status": "en_cours", "sentAt": "15/02/2026"},
]

DEMO_SCHEDULE = {
    "semester": "S4",
    "days": [
        {
            "label": "Lundi 3 mars",
            "slots": [
                {"start": "08:30", "end": "10:30", "title": "Algorithmique", "room": "Amphi A"},
                {"start": "10:45", "end": "12:45", "title": "Android Dev", "room": "TP 2"},
                {"start": "14:00", "end": "16:00", "title": "Machine Learning", "room": "Salle 204"},
            ],
        },
        {
            "label": "Mardi 4 mars",
            "slots": [
                {"start": "08:30", "end": "10:30", "title": "Base de donnees", "room": "TP SQL"},
                {"start": "10:45", "end": "12:45", "title": "Algorithmique (TD)", "room": "Salle 105"},
            ],
        },
        {
            "label": "Mercredi 5 mars",
            "slots": [
                {"start": "09:00", "end": "12:00", "title": "Projet PFA — encadrement", "room": "Labo mobile"},
            ],
        },
        {
            "label": "Jeudi 6 mars",
            "slots": [
                {"start": "08:30", "end": "10:30", "title": "Android Dev", "room": "TP 2"},
                {"start": "14:00", "end": "17:00", "title": "Machine Learning (TP)", "room": "Labo IA"},
            ],
        },
        {
            "label": "Vendredi 7 mars",
            "slots": [
                {"start": "08:30", "end": "10:30", "title": "Anglais technique", "room": "Salle 12"},
                {"start": "10:45", "end": "12:15", "title": "Base de donnees (TD)", "room": "Salle 108"},
            ],
        },
    ],
}


def token_required(handler):
    @wraps(handler)
    def wrapper(*args, **kwargs):
        auth_header = request.headers.get("Authorization", "")
        if not auth_header.startswith("Bearer "):
            return jsonify({"error": "Missing bearer token"}), 401
        token = auth_header.replace("Bearer ", "")
        try:
            jwt.decode(token, app.config["SECRET_KEY"], algorithms=["HS256"])
        except jwt.InvalidTokenError:
            return jsonify({"error": "Invalid token"}), 401
        return handler(*args, **kwargs)

    return wrapper


@app.post("/api/auth/login")
def login():
    payload = request.get_json(silent=True) or {}
    email = payload.get("email")
    password = payload.get("password")

    if email != DEMO_STUDENT["email"] or password != "nexstudy123":
        return jsonify({"success": False, "error": "Invalid credentials"}), 401

    token = jwt.encode(
        {
            # PyJWT expects "sub" to be a string when validating subject claim.
            "sub": str(DEMO_STUDENT["id"]),
            "matricule": DEMO_STUDENT["matricule"],
            "exp": datetime.datetime.now(datetime.timezone.utc) + datetime.timedelta(hours=12),
        },
        app.config["SECRET_KEY"],
        algorithm="HS256",
    )

    return jsonify(
        {
            "success": True,
            "tokenType": "Bearer",
            "accessToken": token,
            "student": DEMO_STUDENT,
        }
    )


@app.get("/api/student/dashboard")
@token_required
def get_dashboard():
    total_absences = sum(a["usedHours"] for a in DEMO_ABSENCES)
    return jsonify(
        {
            "student": {
                "fullName": DEMO_STUDENT["fullName"],
                "firstName": "Nathan",
                "moyenne": DEMO_STUDENT["moyenne"],
                "semaine": "S4",
                "classement": DEMO_STUDENT["classement"],
            },
            "ai": DEMO_AI_HOME,
            "metrics": {
                "moyenne": DEMO_STUDENT["moyenne"],
                "absences": 3,
                "semestre": "S4",
            },
            "alert": DEMO_AI_ALERT,
            "modules": DEMO_MODULES,
            "notifications": notifications_payload(),
            "meta": {"totalAbsencesHours": total_absences},
        }
    )


@app.get("/api/student/ai")
@token_required
def get_ai_prediction():
    return jsonify(DEMO_AI_SCREEN)


@app.get("/api/student/notes")
@token_required
def get_notes():
    radar = {"algo": 73, "mobile": 81, "ia": 68, "archi": 76, "reseaux": 64}
    return jsonify(
        {
            "semester": "S4",
            "moyenneGenerale": 14.2,
            "mention": "Bien",
            "rang": "7/34",
            "credits": 23,
            "radar": radar,
            "modules": DEMO_MODULES,
        }
    )


@app.get("/api/student/absences")
@token_required
def get_absences():
    return jsonify(
        {
            "semester": "S4",
            "totalUsedHours": sum(a["usedHours"] for a in DEMO_ABSENCES),
            "totalMaxHours": sum(a["maxHours"] for a in DEMO_ABSENCES),
            "items": DEMO_ABSENCES,
        }
    )


@app.get("/api/student/schedule")
@token_required
def get_schedule():
    return jsonify(DEMO_SCHEDULE)


@app.get("/api/student/messages")
@token_required
def get_messages():
    return jsonify(
        {
            "threads": DEMO_MESSAGES,
            "suggestions": DEMO_SUGGESTIONS,
        }
    )


@app.post("/api/student/suggestions")
@token_required
def post_suggestion():
    data = request.get_json() or {}
    title = (data.get("title") or "").strip()
    message = (data.get("message") or "").strip()
    if not title:
        return jsonify({"error": "Le titre est obligatoire"}), 400
    new_id = f"SUG-{len(DEMO_SUGGESTIONS) + 1}"
    entry = {
        "id": new_id,
        "title": title,
        "message": message,
        "status": "en_cours",
        "sentAt": datetime.datetime.now().strftime("%d/%m/%Y"),
    }
    DEMO_SUGGESTIONS.insert(0, entry)
    return jsonify({"ok": True, "suggestion": entry})


@app.post("/api/student/reclamations")
@token_required
def post_reclamation():
    data = request.get_json() or {}
    module_id = (data.get("moduleId") or "").strip()
    module_name = (data.get("moduleName") or "").strip()
    message = (data.get("message") or "").strip()
    if not module_name or not message:
        return jsonify({"error": "Module et message obligatoires"}), 400
    entry = {
        "id": f"REC-{len(DEMO_RECLAMATIONS) + 1}",
        "moduleId": module_id,
        "moduleName": module_name,
        "message": message,
        "status": "en_cours",
        "sentAt": datetime.datetime.now().strftime("%d/%m/%Y %H:%M"),
    }
    DEMO_RECLAMATIONS.insert(0, entry)
    return jsonify({"ok": True, "reclamation": entry, "message": "Reclamation enregistree. La scolarite vous repondra sous 5 jours ouvrables."})


@app.get("/api/student/ai/stage-checklist")
@token_required
def get_stage_checklist():
    done = sum(1 for i in DEMO_STAGE_CHECKLIST if i.get("done"))
    total = len(DEMO_STAGE_CHECKLIST)
    return jsonify(
        {
            "items": DEMO_STAGE_CHECKLIST,
            "progressPercent": int((done / total) * 100) if total else 0,
            "hint": DEMO_AI_STAGE.get("hint", ""),
            "absencesSummary": [
                {"module": a["module"], "usedHours": a["usedHours"], "maxHours": a["maxHours"]}
                for a in DEMO_ABSENCES
            ],
        }
    )


@app.post("/api/student/ai/stage-checklist")
@token_required
def update_stage_checklist():
    data = request.get_json() or {}
    checked_ids = set(data.get("checkedIds") or [])
    for item in DEMO_STAGE_CHECKLIST:
        item["done"] = item["id"] in checked_ids
    done = sum(1 for i in DEMO_STAGE_CHECKLIST if i.get("done"))
    total = len(DEMO_STAGE_CHECKLIST)
    return jsonify(
        {
            "ok": True,
            "progressPercent": int((done / total) * 100) if total else 0,
            "items": DEMO_STAGE_CHECKLIST,
        }
    )


def _mention_from_average(avg):
    if avg >= 16:
        return "Tres bien"
    if avg >= 14:
        return "Bien"
    if avg >= 12:
        return "Assez bien"
    if avg >= 10:
        return "Passable"
    return "Insuffisant"


@app.post("/api/student/ai/simulate-average")
@token_required
def simulate_average():
    data = request.get_json() or {}
    grades_in = data.get("grades") or {}
    total_pts = 0.0
    total_coeff = 0.0
    lines = []
    for mod in DEMO_MODULES:
        mid = mod["id"]
        try:
            grade = float(grades_in.get(mid, mod["grade"]))
        except (TypeError, ValueError):
            grade = float(mod["grade"])
        grade = max(0.0, min(20.0, grade))
        coeff = MODULE_COEFFS.get(mid, 2)
        total_pts += grade * coeff
        total_coeff += coeff
        lines.append(
            {
                "moduleId": mid,
                "moduleName": mod["name"],
                "grade": round(grade, 2),
                "coeff": coeff,
            }
        )
    current_avg = round(total_pts / total_coeff, 2) if total_coeff else 0.0
    baseline_avg = DEMO_STUDENT["moyenne"]
    delta = round(current_avg - baseline_avg, 2)
    success = min(99, max(40, int(52 + current_avg * 2.4)))
    return jsonify(
        {
            "semester": "S4",
            "moyenneSimulee": current_avg,
            "moyenneActuelle": baseline_avg,
            "delta": delta,
            "mention": _mention_from_average(current_avg),
            "successPercent": success,
            "insight": (
                f"Projection IA : avec ces notes, votre moyenne passerait a {current_avg}/20 "
                f"({'+' if delta >= 0 else ''}{delta} vs actuel). "
                + (
                    "Objectif mention Bien atteignable."
                    if current_avg >= 14
                    else "Renforcez Algorithmique pour gagner +2 a +3 points."
                )
            ),
            "modules": lines,
        }
    )


@app.get("/api/student/notifications")
@token_required
def get_notifications():
    return jsonify(notifications_payload())


@app.post("/api/student/notifications/<notif_id>/read")
@token_required
def mark_notification_read(notif_id):
    known = {n["id"] for n in DEMO_NOTIFICATIONS}
    if notif_id not in known:
        return jsonify({"error": "Notification introuvable"}), 404
    READ_NOTIFICATION_IDS.add(notif_id)
    return jsonify({"success": True, "notifications": notifications_payload()})


@app.get("/api/student/profile")
@token_required
def get_profile():
    return jsonify(
        {
            "student": DEMO_STUDENT,
            "personalInfo": {
                "dateNaissance": "15/03/2002",
                "cin": "11122233",
                "nationalite": "Tunisienne",
                "telephone": "+216 28 666 341",
                "adresse": "Sousse, Gouvernorat de Sousse",
            },
            "settings": {
                "notificationsNouvellesNotes": True,
                "notificationsIaTempsReel": True,
                "themeSombre": True,
                "nexStudyAiScorePercent": DEMO_AI_HOME["successScore"],
            },
        }
    )


@app.get("/api/health")
def health():
    return jsonify({"status": "ok"})


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
