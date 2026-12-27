# TaskMate — Student Task Planner

> Organisez votre temps, atteignez vos objectifs.

## Présentation du projet

TaskMate est une application mobile Android destinée aux étudiants
souhaitant organiser leurs tâches académiques, gérer leurs priorités,
planifier leurs révisions et suivre leur progression.

L'application propose une interface moderne et intuitive ainsi que
des outils d'organisation, de concentration et de recommandation
personnalisée.

## Équipe du projet

Projet académique réalisé à l'EMSI Marrakech
— 4ème année IIR, année universitaire 2026-2027.

- El Firdoussi Salma
- Chahrour Douae
- Bendahou Oumaima
- Ait Benlahcen Majdouline

## Problématique

Les étudiants doivent gérer plusieurs matières, travaux pratiques,
révisions et échéances simultanément.

Cette accumulation peut entraîner des difficultés d'organisation,
des oublis et une mauvaise gestion du temps.

TaskMate répond à cette problématique en centralisant les tâches
académiques dans une application unique.

## Objectifs

- Faciliter l'organisation des tâches étudiantes.
- Améliorer la gestion du temps et des priorités.
- Réduire les oublis grâce aux notifications.
- Favoriser la concentration pendant les révisions.
- Proposer un programme de travail personnalisé.

## Fonctionnalités principales

### 1. Gestion des tâches

- Ajouter une nouvelle tâche.
- Consulter les informations d'une tâche.
- Modifier une tâche existante.
- Supprimer une tâche.
- Marquer une tâche comme terminée.
- Filtrer les tâches selon leur état.
- Définir une priorité et une échéance.

### 2. Tableau de bord

- Nombre total de tâches.
- Nombre de tâches en cours.
- Nombre de tâches terminées.
- Pourcentage de progression.
- Barre de progression dynamique.

### 3. Planning étudiant

- Consultation des tâches par jour.
- Organisation des tâches selon leur date et leur heure.
- Affichage des tâches restantes.
- Accès aux détails des tâches.

### 4. Mode concentration — Pomodoro

- Sessions de concentration de 25 minutes.
- Pauses de 5 minutes.
- Démarrage, pause et réinitialisation du minuteur.
- Compteur de sessions terminées.

### 5. TaskMate Smart Assistant

Un assistant intelligent basé sur un algorithme
de recommandation par règles.

Il analyse les tâches non terminées en fonction
de leurs priorités et de leurs échéances.

Il permet de :

- Identifier les tâches urgentes.
- Détecter les tâches en retard.
- Recommander un ordre de travail.
- Générer un programme de révision personnalisé.
- Proposer des sessions de concentration.
- Accéder directement au mode Pomodoro.

L'assistant fonctionne localement, sans API d'intelligence
artificielle externe ni connexion Internet obligatoire.

### 6. Notifications et rappels

- Résumé des tâches.
- Rappels des tâches de la journée.
- Notifications des échéances proches.
- Détection des tâches en retard.
- Activation et désactivation des rappels automatiques.

Les vérifications automatiques sont programmées avec WorkManager.
Le moment exact de leur exécution dépend du système Android.

### 7. Base de données SQLite

Les tâches sont enregistrées dans une base de données locale
afin de conserver les informations après la fermeture de
l'application.

Les quatre opérations CRUD sont implémentées :

- Create : ajouter une tâche.
- Read : consulter les tâches.
- Update : modifier une tâche.
- Delete : supprimer une tâche.

## Architecture de l'application

L'application comporte exactement cinq Activities.

| Activity | Rôle |
|---|---|
| MainActivity | Tableau de bord et liste des tâches |
| AddTaskActivity | Création d'une tâche |
| TaskDetailActivity | Consultation des détails |
| EditTaskActivity | Modification des tâches |
| PlanningActivity | Planning étudiant |

### Classes complémentaires

| Classe | Rôle |
|---|---|
| Task | Modèle de données d'une tâche |
| TaskDatabase | Gestion de la base SQLite |
| PomodoroManager | Gestion du minuteur Pomodoro |
| SmartAssistant | Algorithme de recommandation |
| TaskNotificationManager | Gestion des notifications |
| ReminderWorker | Analyse des tâches en arrière-plan |
| ReminderScheduler | Planification des rappels automatiques |

## Modèle de données

La base de données contient une table `tasks`.

| Attribut | Type |
|---|---|
| id | INTEGER - Clé primaire |
| title | TEXT |
| description | TEXT |
| subject | TEXT |
| deadline_date | TEXT |
| deadline_time | TEXT |
| priority | TEXT |
| completed | INTEGER |

## Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java | Logique métier |
| XML | Interfaces graphiques |
| Android Studio | Environnement de développement |
| SQLite | Base de données locale |
| SQLiteOpenHelper | Gestion de la base de données |
| SharedPreferences | Sauvegarde des paramètres |
| WorkManager | Exécution des rappels en arrière-plan |
| NotificationManager | Notifications Android |
| Gradle | Compilation et gestion des dépendances |
| Git et GitHub | Gestion des versions du projet |

## Installation de l'application

### Installation depuis le fichier APK

Télécharger le fichier APK disponible dans le dossier `apk`.

[ Télécharger TaskMate APK ](apk/app-debug.apk)

Installer le fichier sur un appareil Android compatible.

L'application nécessite Android 7.0 ou une version supérieure.

### Installation depuis le code source

1. Cloner le dépôt GitHub.
2. Ouvrir le projet dans Android Studio.
3. Synchroniser les dépendances Gradle.
4. Sélectionner un émulateur ou un téléphone Android.
5. Exécuter l'application avec le bouton Run.

Commande de clonage :

```bash
git clone https://github.com/salma0345/TaskMate.git
```

## Perspectives d'amélioration

- Synchronisation des tâches entre plusieurs appareils.
- Intégration d'un calendrier académique.
- Statistiques avancées de productivité.
- Amélioration des recommandations personnalisées.
- Sauvegarde et restauration des données.

## Conclusion

TaskMate constitue une solution mobile d'organisation
et de productivité adaptée aux besoins des étudiants.

Ce projet permet de mettre en pratique le développement
Android, la gestion des interfaces, la navigation entre
Activities, la persistance des données avec SQLite,
les notifications et les traitements en arrière-plan.

---

EMSI Marrakech — Année universitaire 2026-2027.