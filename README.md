# TaskMate — Student Task Planner

> Organisez votre temps, atteignez vos objectifs.

## Présentation du projet

TaskMate est une application mobile Android conçue pour aider
les étudiants à organiser leurs tâches académiques, gérer leurs
priorités, planifier leurs révisions et suivre leur progression.

L'application combine une interface moderne et intuitive avec
des outils de gestion des tâches, de concentration et de
recommandation personnalisée.

## Équipe du projet

EMSI Marrakech — 4ème année IIR
Année universitaire 2026-2027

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
- Suivre la progression des tâches académiques.
- Favoriser la concentration pendant les révisions.
- Proposer des programmes de travail personnalisés.
- Réduire les oublis grâce aux rappels automatiques.

## Fonctionnalités principales

### 1. Gestion des tâches

- Ajouter une nouvelle tâche.
- Consulter les détails d'une tâche.
- Modifier une tâche existante.
- Supprimer une tâche avec confirmation.
- Marquer une tâche comme terminée.
- Définir une matière, une priorité et une échéance.
- Filtrer les tâches selon leur état.

### 2. Tableau de bord

Le tableau de bord permet de suivre l'avancement des tâches :

- Nombre total de tâches.
- Nombre de tâches en cours.
- Nombre de tâches terminées.
- Pourcentage de progression.
- Barre de progression dynamique.

Les statistiques sont actualisées après chaque modification.

### 3. Planning étudiant

- Consultation des tâches par jour.
- Organisation des tâches selon leur date et leur heure.
- Affichage des tâches restantes.
- Accès aux détails des tâches.

### 4. Mode concentration — Pomodoro

Le mode concentration repose sur la méthode Pomodoro,
qui consiste à alterner des sessions de travail et des pauses.

- Sessions de concentration de 25 minutes.
- Pauses de 5 minutes.
- Démarrage et mise en pause du minuteur.
- Réinitialisation du minuteur.
- Compteur de sessions terminées.
- Sauvegarde du compteur avec SharedPreferences.

### 5. TaskMate Smart Assistant

Le Smart Assistant est un système intelligent de recommandation
basé sur un algorithme à règles.

Il analyse les tâches non terminées en tenant compte de
leurs priorités et de leurs échéances.

Il permet de :

- Identifier les tâches urgentes.
- Détecter les tâches en retard.
- Recommander un ordre de travail.
- Générer un programme de révision personnalisé.
- Proposer des sessions de concentration.
- Accéder directement au mode Pomodoro.

L'assistant fonctionne localement, sans API d'intelligence
artificielle externe ni connexion Internet obligatoire.

### 6. Rappels automatiques

TaskMate intègre un système de rappels automatiques
permettant d'accompagner l'étudiant dans son organisation.

- Rappel des tâches de la journée.
- Rappel des échéances proches.
- Détection des tâches en retard.
- Activation et désactivation des rappels.
- Vérification périodique en arrière-plan.

Cette fonctionnalité utilise WorkManager pour programmer
des vérifications périodiques des tâches enregistrées dans SQLite.

Les rappels sont transmis sous forme de notifications Android.

L'intervalle de vérification est configuré à 15 minutes.
L'heure réelle d'exécution dépend du système Android.

### 7. Base de données SQLite

Les tâches sont enregistrées dans une base de données locale
afin de conserver les informations après la fermeture
de l'application.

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
| ReminderWorker | Analyse des tâches en arrière-plan |
| ReminderScheduler | Planification des rappels automatiques |

## Modèle de données

La base de données locale contient une table `tasks`.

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
| WorkManager | Rappels automatiques en arrière-plan |
| NotificationManager | Affichage des rappels Android |
| Intent | Navigation et échange de données entre Activities |
| Gradle | Compilation et gestion des dépendances |
| Git et GitHub | Gestion des versions du projet |

## Installation de l'application

### Installation depuis le fichier APK

Le fichier APK est disponible dans le dossier `apk`.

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
Android, la conception des interfaces graphiques, la
navigation entre Activities, les opérations CRUD,
la persistance des données avec SQLite, les algorithmes
de recommandation et les traitements en arrière-plan.

---

EMSI Marrakech — 2026-2027.