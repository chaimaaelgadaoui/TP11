# TP11 — Localisation d'un Smartphone et Envoi des Coordonnées vers un Serveur Distant

<p align="center">
  <strong>Programmation Mobile — Android avec Java</strong><br>
  Application Android de géolocalisation connectée à un backend PHP/MySQL.
</p>

---

## 📌 Présentation

Ce projet a pour objectif de développer une application Android capable de :

- Détecter la position géographique d'un smartphone
- Afficher les coordonnées GPS
- Envoyer les données vers un serveur distant via HTTP POST
- Enregistrer les positions dans une base de données MySQL

---

## 🏗️ Architecture du Projet

```text
TP11/
│
├── app/                         → Application Android
│
├── localisation/                → Backend PHP/MySQL
│   ├── classe/
│   ├── connexion/
│   ├── dao/
│   ├── service/
│   └── createPosition.php
│
├── demo_tp11.mp4                → Vidéo démonstration
│
└── README.md
```

---

## ⚙️ Technologies Utilisées

### Partie Mobile
- Java
- Android Studio
- Volley
- GPS / LocationManager

### Partie Backend
- PHP
- MySQL
- PDO
- Apache (XAMPP)

---

## 📱 Fonctionnalités

- ✅ Récupération des coordonnées GPS
- ✅ Affichage des informations de localisation
- ✅ Envoi HTTP POST vers le serveur PHP
- ✅ Insertion des données dans MySQL
- ✅ Gestion des permissions Android
- ✅ Utilisation de Volley pour les requêtes réseau

---

## 🗄️ Base de Données MySQL

```sql
CREATE DATABASE IF NOT EXISTS localisation
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE localisation;

CREATE TABLE position (
    id INT AUTO_INCREMENT PRIMARY KEY,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    date_position DATETIME NOT NULL,
    imei VARCHAR(50) NOT NULL
);
```

---

## 🖥️ Backend PHP

```text
localisation/
│
├── classe/
│   └── Position.php          → Classe métier représentant une position GPS
│
├── connexion/
│   └── Connexion.php         → Gestion de la connexion PDO vers MySQL
│
├── dao/
│   └── IDao.php              → Interface contenant les opérations CRUD
│
├── service/
│   └── PositionService.php   → Insertion des positions en base de données
│
└── createPosition.php        → Point d'entrée HTTP pour les données Android
```

---

## 📲 Partie Android

### Permissions — `AndroidManifest.xml`

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.READ_PHONE_STATE"/>
```

### Dépendance Volley — `build.gradle`

```gradle
implementation 'com.android.volley:volley:1.2.1'
```

---

## 🧠 Fonctionnement

1. Le smartphone récupère une nouvelle position GPS
2. Les coordonnées sont affichées à l'écran
3. Une requête HTTP POST est envoyée au serveur
4. Le serveur PHP reçoit les données
5. Les informations sont enregistrées dans MySQL

### Données envoyées au serveur

```java
params.put("latitude", String.valueOf(lat));
params.put("longitude", String.valueOf(lon));
params.put("date_position", sdf.format(new Date()));
params.put("imei", telephonyManager.getDeviceId());
```

---

## 🧪 Étapes de Test

### 1. Démarrer le serveur
Lancer **Apache** et **MySQL** depuis XAMPP.

### 2. Vérifier la base de données
S'assurer que la base `localisation` et la table `position` existent.

### 3. Modifier l'adresse IP dans `MainActivity.java`

```java
private String insertUrl = "http://192.168.1.10/localisation/createPosition.php";
```

Remplacer `192.168.1.10` par l'adresse IP locale de votre serveur.

### 4. Exécuter l'application
- Autoriser les permissions
- Activer le GPS
- Déplacer le téléphone ou simuler une position

### 5. Vérifier les insertions dans phpMyAdmin

```sql
SELECT * FROM position;
```

---

## 📚 Concepts Utilisés

- Android GPS & Permissions
- Volley HTTP
- PHP Orienté Objet
- PDO & MySQL
- Architecture Client/Serveur

---

## 👩‍💻 Auteure

**Chaimaa ELGADAOUI**