# Guide de Compilation et Exécution
## Distributed Storage System - Interface Swing

---

## 📦 Structure des fichiers

```
com/distributedstorage/
│
├── DistributedStorageMain.java          # Point d'entrée principal
│
└── ui/
    ├── DistributedStorageUI.java        # Fenêtre principale
    ├── DashboardPanel.java              # Panel Dashboard
    ├── FileManagerPanel.java            # Panel Gestionnaire de fichiers
    ├── TransferPanel.java               # Panel Transferts
    └── SettingsPanel.java               # Panel Paramètres
```

---

## 🔧 Compilation

### Méthode 1: Ligne de commande

```bash
# Créer la structure des dossiers
mkdir -p com/distributedstorage/ui

# Copier tous les fichiers dans la bonne structure
# (DistributedStorageMain.java à la racine de com/distributedstorage/)
# (Tous les autres .java dans com/distributedstorage/ui/)

# Compiler tous les fichiers
javac com/distributedstorage/ui/*.java
javac com/distributedstorage/DistributedStorageMain.java

# Créer un JAR (optionnel)
jar cvfe DistributedStorage.jar com.distributedstorage.DistributedStorageMain com/
```

### Méthode 2: Avec un IDE (IntelliJ IDEA, Eclipse, NetBeans)

1. **Créer un nouveau projet Java**
   - File → New → Project
   - Sélectionner "Java" ou "Java Application"
   - JDK 11 ou supérieur

2. **Créer la structure des packages**
   ```
   src/
   └── com/
       └── distributedstorage/
           ├── DistributedStorageMain.java
           └── ui/
               ├── DistributedStorageUI.java
               ├── DashboardPanel.java
               ├── FileManagerPanel.java
               ├── TransferPanel.java
               └── SettingsPanel.java
   ```

3. **Copier les fichiers dans les bons dossiers**

4. **Build le projet**
   - Build → Build Project

---

## ▶️ Exécution

### Méthode 1: Ligne de commande

```bash
# Exécuter directement
java com.distributedstorage.DistributedStorageMain

# Ou exécuter le JAR
java -jar DistributedStorage.jar
```

### Méthode 2: Depuis l'IDE

1. Clic droit sur `DistributedStorageMain.java`
2. Run 'DistributedStorageMain.main()'

---

## 🎨 Aperçu de l'Interface

Au démarrage, vous verrez:

### 📊 Dashboard (Onglet 1)
- 4 cartes de statistiques en haut
- Table des Slaves connectés
- Bouton d'actualisation

### 📁 Gestionnaire de Fichiers (Onglet 2)
- Barre de recherche
- Table des fichiers distribués
- Boutons: Upload, Download, Détails, Supprimer

### ⬆️ Transferts (Onglet 3)
- Transferts actifs avec barres de progression
- Historique des transferts
- Boutons: Pause, Annuler

### ⚙️ Paramètres (Onglet 4)
- Configuration réseau
- Configuration stockage
- Configuration interface
- Paramètres avancés

---

## 🧪 Mode Démonstration

L'application démarre avec:
- **Des données de test** (Slaves simulés, fichiers fictifs)
- **Des Slaves qui se connectent automatiquement** toutes les 2 secondes
- **Des transferts simulés** avec progression réaliste

Pour utiliser avec de vraies données:
1. Jonathan doit implémenter `MasterController`
2. Remplacer `MockMasterController` par `MyMasterController`
3. Démarrer le serveur Master
4. Giovan connecte de vrais Slaves

---

## 🔌 Intégration avec Jonathan et Giovan

### Pour Jonathan:

Remplacer dans `DistributedStorageMain.java`:

```java
// Ligne 23 - Remplacer:
MockMasterController mockController = new MockMasterController(ui);

// Par:
MyMasterController masterController = new MyMasterController(ui);
```

Puis créer `MyMasterController.java` qui implémente `MasterController`.

### Pour Giovan:

Créer votre `SlaveServer.java` qui:
1. Envoie des heartbeats au Master
2. Écoute les commandes du Master
3. Stocke/récupère les fragments

---

## 🐛 Troubleshooting

### Problème: "Cannot find symbol" lors de la compilation
**Solution:** Vérifiez que tous les fichiers sont dans les bons packages:
- `com.distributedstorage` pour `DistributedStorageMain.java`
- `com.distributedstorage.ui` pour tous les autres

### Problème: L'interface ne se lance pas
**Solution:** Vérifiez que vous avez Java 11+:
```bash
java -version
```

### Problème: Les données ne s'affichent pas
**Solution:** Vérifiez que vous appelez `SwingUtilities.invokeLater()` pour toutes les mises à jour UI depuis d'autres threads.

---

## 📝 Prochaines Étapes

1. ✅ Interface complète fonctionnelle
2. ⏳ Jonathan implémente `MasterController`
3. ⏳ Giovan implémente `SlaveServer`
4. ⏳ Intégration et tests
5. ⏳ Déploiement

---

## 📞 Support

Pour toute question:
- **Dylan**: Interface et intégration
- **Jonathan**: Logique Master
- **Giovan**: Slaves et stockage

Bon développement! 🚀
