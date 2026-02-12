# Distributed Storage System - Interface Utilisateur
## Template Swing par Dylan

![Version](https://img.shields.io/badge/version-1.0-blue)
![Java](https://img.shields.io/badge/Java-11+-orange)
![Swing](https://img.shields.io/badge/Swing-UI-green)

---

## 📋 Table des Matières

1. [Vue d'ensemble](#vue-densemble)
2. [Structure du projet](#structure-du-projet)
3. [Composants principaux](#composants-principaux)
4. [Points d'intégration](#points-dintégration)
5. [Guide d'utilisation](#guide-dutilisation)
6. [Documentation pour Jonathan (Master)](#documentation-pour-jonathan-master)
7. [Documentation pour Giovan (Slaves)](#documentation-pour-giovan-slaves)
8. [FAQ et Troubleshooting](#faq-et-troubleshooting)

---

## 🎯 Vue d'ensemble

Cette interface Swing complète a été conçue pour s'intégrer facilement avec:
- **Le travail de Jonathan** (Master & Logic de Distribution)
- **Le travail de Giovan** (Slaves & Nœuds de Stockage)

L'interface est **modulaire**, **professionnelle** et s'inspire du design de LocalSend avec:
- 🎨 Interface moderne et fluide
- 📊 Dashboard en temps réel
- 📁 Gestionnaire de fichiers complet
- ⬆️ Suivi des transferts
- ⚙️ Configuration avancée

---

## 📁 Structure du projet

```
com.distributedstorage.ui/
│
├── DistributedStorageUI.java      # Fenêtre principale et point d'entrée
├── DashboardPanel.java             # Vue d'ensemble avec Slaves actifs
├── FileManagerPanel.java           # Gestion des fichiers distribués
├── TransferPanel.java              # Suivi des transferts en temps réel
├── SettingsPanel.java              # Configuration du système
│
└── Interfaces à implémenter:
    ├── MasterController.java       # Interface pour Jonathan
    └── SlaveInfo.java              # Classe de données pour Giovan
```

---

## 🧩 Composants principaux

### 1. **DistributedStorageUI** (Fenêtre principale)
- Point d'entrée de l'application
- Gère la barre de menu
- Coordonne tous les panels
- Gère la barre de statut globale

**Méthodes clés:**
```java
public void updateStatus(String message)
public void setGlobalProgress(int value, boolean visible)
public void setMasterController(MasterController controller)
```

### 2. **DashboardPanel** (Vue d'ensemble)
- Affiche les statistiques du système
- Liste des Slaves connectés avec leur état
- Rafraîchissement en temps réel

**Callbacks importants:**
```java
public void onSlaveConnected(SlaveInfo slaveInfo)
public void onSlaveDisconnected(String ipAddress)
public void refreshSlavesList()
```

### 3. **FileManagerPanel** (Gestionnaire de fichiers)
- Table des fichiers distribués sur le réseau
- Barre de recherche
- Upload/Download de fichiers
- Détails des fichiers avec répartition

**Méthodes principales:**
```java
public void addFileToTable(File file)
public void showDownloadDialog()
public void refreshFileList()
```

### 4. **TransferPanel** (Suivi des transferts)
- Transferts actifs avec barres de progression
- Historique des transferts
- Pause/Reprise/Annulation

**API pour mises à jour:**
```java
public void addActiveTransfer(String fileName, String type, long sizeBytes)
public void updateTransferProgress(String fileName, int progress, double speedMBps, int remainingSeconds)
public void addCompletedTransfer(String fileName, long sizeBytes)
```

### 5. **SettingsPanel** (Configuration)
- Paramètres réseau (port, max slaves, heartbeat)
- Paramètres de stockage (fragments, compression, chiffrement)
- Paramètres d'interface

---

## 🔌 Points d'intégration

### Pour Jonathan (Master & Logic)

#### 1. Implémenter l'interface `MasterController`

```java
public interface MasterController {
    // Récupérer la liste des Slaves connectés
    List<SlaveInfo> getConnectedSlaves();
    
    // Rafraîchir la liste des Slaves
    void refreshSlaves();
    
    // Distribuer un fichier sur le réseau
    void distributeFile(java.io.File file);
    
    // Reconstruire un fichier depuis les fragments
    void reconstructFile(String fileName);
}
```

#### 2. Créer votre classe MasterController

```java
public class MyMasterController implements MasterController {
    
    private DistributedStorageUI ui;
    private Map<String, SlaveInfo> connectedSlaves;
    
    public MyMasterController(DistributedStorageUI ui) {
        this.ui = ui;
        this.connectedSlaves = new HashMap<>();
    }
    
    @Override
    public List<SlaveInfo> getConnectedSlaves() {
        return new ArrayList<>(connectedSlaves.values());
    }
    
    @Override
    public void distributeFile(java.io.File file) {
        // 1. Votre algorithme de sharding
        // 2. Distribution aux Slaves
        // 3. Mise à jour de la table d'indexation
        
        // Notifier l'UI de la progression
        SwingUtilities.invokeLater(() -> {
            ui.getTransferPanel().addActiveTransfer(
                file.getName(), 
                "Upload", 
                file.length()
            );
        });
        
        // Dans votre thread de transfert:
        for (int progress = 0; progress <= 100; progress += 10) {
            final int p = progress;
            SwingUtilities.invokeLater(() -> {
                ui.getTransferPanel().updateTransferProgress(
                    file.getName(),
                    p,
                    calculateSpeed(), // Votre méthode
                    calculateRemainingTime() // Votre méthode
                );
            });
        }
    }
    
    @Override
    public void reconstructFile(String fileName) {
        // 1. Récupérer les morceaux depuis les Slaves
        // 2. Reconstruire le fichier
        // 3. Sauvegarder
    }
    
    // Méthode appelée quand un Slave se connecte
    public void onSlaveConnected(String ip, int port, long capacity) {
        SlaveInfo slave = new SlaveInfo(ip, port, capacity);
        connectedSlaves.put(ip, slave);
        
        // Notifier l'UI
        SwingUtilities.invokeLater(() -> {
            ui.getDashboardPanel().onSlaveConnected(slave);
        });
    }
    
    // Méthode appelée quand un Slave se déconnecte
    public void onSlaveDisconnected(String ip) {
        connectedSlaves.remove(ip);
        
        // Notifier l'UI
        SwingUtilities.invokeLater(() -> {
            ui.getDashboardPanel().onSlaveDisconnected(ip);
        });
    }
}
```

#### 3. Connecter avec l'UI

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        // Créer l'interface
        DistributedStorageUI ui = new DistributedStorageUI();
        
        // Créer votre controller
        MyMasterController controller = new MyMasterController(ui);
        
        // Connecter
        ui.setMasterController(controller);
        
        // Afficher
        ui.setVisible(true);
        
        // Démarrer votre serveur Master
        controller.startMasterServer();
    });
}
```

---

### Pour Giovan (Slaves)

#### 1. Adapter la classe `SlaveInfo`

```java
public class SlaveInfo {
    private String ipAddress;
    private int port;
    private long capacity;      // Capacité totale en bytes
    private long usedSpace;     // Espace utilisé en bytes
    private boolean active;
    private long lastHeartbeat; // Timestamp du dernier heartbeat
    
    public SlaveInfo(String ipAddress, int port, long capacity) {
        this.ipAddress = ipAddress;
        this.port = port;
        this.capacity = capacity;
        this.usedSpace = 0;
        this.active = true;
        this.lastHeartbeat = System.currentTimeMillis();
    }
    
    // Getters et Setters
    public String getIpAddress() { return ipAddress; }
    public int getPort() { return port; }
    public long getCapacity() { return capacity; }
    public long getUsedSpace() { return usedSpace; }
    public boolean isActive() { return active; }
    
    public void setUsedSpace(long usedSpace) { this.usedSpace = usedSpace; }
    public void setActive(boolean active) { this.active = active; }
    
    // Méthode pour mettre à jour le heartbeat
    public void updateHeartbeat() {
        this.lastHeartbeat = System.currentTimeMillis();
        this.active = true;
    }
}
```

#### 2. Communication Slave → Master

Dans votre ServerSocket du Slave:

```java
public class SlaveServer {
    
    private ServerSocket serverSocket;
    private String masterIP;
    private int masterPort;
    
    public void sendHeartbeat() {
        // Envoyer un signal "I am alive" au Master
        // Le Master appellera ensuite:
        // masterController.onSlaveConnected(this.ip, this.port, this.capacity);
    }
    
    public void receiveFragment(byte[] fragmentData, String fragmentId) {
        // 1. Recevoir le fragment
        // 2. Sauvegarder dans ./storage/
        // 3. Mettre à jour l'espace utilisé
        
        // Notifier le Master
        notifyMaster("FRAGMENT_STORED", fragmentId);
    }
    
    public byte[] sendFragment(String fragmentId) {
        // 1. Lire le fragment depuis ./storage/
        // 2. Retourner les bytes
        return fragmentData;
    }
}
```

---

## 📖 Guide d'utilisation

### Démarrage de l'application

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        DistributedStorageUI ui = new DistributedStorageUI();
        ui.setVisible(true);
    });
}
```

### Workflow typique

1. **Lancement**
   - L'interface démarre et affiche le Dashboard
   - Le Master commence à écouter les connexions Slaves

2. **Connexion des Slaves**
   - Les Slaves envoient un heartbeat
   - Le Dashboard s'actualise automatiquement

3. **Upload d'un fichier**
   - Utilisateur clique sur "Envoyer un fichier"
   - Sélectionne un fichier
   - Le fichier est fragmenté et distribué
   - La progression est affichée en temps réel

4. **Download d'un fichier**
   - Utilisateur sélectionne un fichier dans la liste
   - Clique sur "Récupérer"
   - Les fragments sont récupérés et assemblés
   - Le fichier est sauvegardé localement

---

## 🎓 Exemples d'utilisation avancée

### Exemple 1: Mise à jour de la progression de transfert

```java
// Dans votre thread de transfert (Jonathan)
public void uploadFileWithProgress(File file) {
    String fileName = file.getName();
    long fileSize = file.length();
    
    // Ajouter à la table des transferts actifs
    SwingUtilities.invokeLater(() -> {
        ui.getTransferPanel().addActiveTransfer(fileName, "Upload", fileSize);
    });
    
    // Boucle de transfert
    long bytesSent = 0;
    long startTime = System.currentTimeMillis();
    
    while (bytesSent < fileSize) {
        // Votre logique de transfert...
        bytesSent += chunkSize;
        
        // Calculer la progression
        int progress = (int) ((bytesSent * 100) / fileSize);
        long elapsed = System.currentTimeMillis() - startTime;
        double speedMBps = (bytesSent / 1024.0 / 1024.0) / (elapsed / 1000.0);
        int remainingSeconds = (int) ((fileSize - bytesSent) / (bytesSent / (elapsed / 1000.0)));
        
        // Mettre à jour l'UI (toujours dans EDT!)
        final int p = progress;
        final double s = speedMBps;
        final int r = remainingSeconds;
        
        SwingUtilities.invokeLater(() -> {
            ui.getTransferPanel().updateTransferProgress(fileName, p, s, r);
        });
    }
}
```

### Exemple 2: Notification d'événements réseau

```java
// Dans votre Master (Jonathan)
public class NetworkEventHandler {
    
    private DistributedStorageUI ui;
    
    public void onSlaveConnected(SlaveInfo slave) {
        SwingUtilities.invokeLater(() -> {
            ui.getDashboardPanel().onSlaveConnected(slave);
            ui.updateStatus("Nouveau Slave connecté: " + slave.getIpAddress());
        });
    }
    
    public void onSlaveDisconnected(String ip) {
        SwingUtilities.invokeLater(() -> {
            ui.getDashboardPanel().onSlaveDisconnected(ip);
            ui.updateStatus("Slave déconnecté: " + ip);
        });
    }
    
    public void onTransferCompleted(String fileName) {
        SwingUtilities.invokeLater(() -> {
            ui.getFileManagerPanel().refreshFileList();
            ui.updateStatus("Transfert terminé: " + fileName);
        });
    }
}
```

---

## ⚠️ Points importants

### 1. Thread Safety avec Swing

**⚠️ TRÈS IMPORTANT:** Toutes les mises à jour de l'UI doivent être faites dans l'Event Dispatch Thread (EDT)!

```java
// ✅ CORRECT
SwingUtilities.invokeLater(() -> {
    ui.updateStatus("Message");
});

// ❌ INCORRECT (peut causer des bugs!)
ui.updateStatus("Message"); // depuis un autre thread
```

### 2. Utilisation de SwingWorker

Pour les opérations longues:

```java
new SwingWorker<Void, Integer>() {
    @Override
    protected Void doInBackground() throws Exception {
        // Code long (hors EDT)
        for (int i = 0; i <= 100; i++) {
            // Travail...
            publish(i); // Publier la progression
        }
        return null;
    }
    
    @Override
    protected void process(List<Integer> chunks) {
        // Mise à jour UI (dans EDT)
        int progress = chunks.get(chunks.size() - 1);
        progressBar.setValue(progress);
    }
    
    @Override
    protected void done() {
        // Terminé (dans EDT)
        ui.updateStatus("Terminé!");
    }
}.execute();
```

### 3. Gestion des erreurs

```java
try {
    masterController.distributeFile(file);
} catch (IOException e) {
    SwingUtilities.invokeLater(() -> {
        JOptionPane.showMessageDialog(
            parentFrame,
            "Erreur lors du transfert: " + e.getMessage(),
            "Erreur",
            JOptionPane.ERROR_MESSAGE
        );
        ui.updateStatus("Transfert échoué");
    });
}
```

---

## 🐛 FAQ et Troubleshooting

### Q: L'interface se fige pendant les transferts
**R:** Vous n'utilisez pas SwingWorker ou SwingUtilities.invokeLater. Les opérations longues bloquent l'EDT.

### Q: Les mises à jour ne s'affichent pas
**R:** Vérifiez que vous appelez bien `SwingUtilities.invokeLater()` depuis vos threads.

### Q: Comment afficher les vraies données au lieu des données de test?
**R:** Remplacez les méthodes `loadDummyData()` par vos appels au MasterController:

```java
// Au lieu de:
loadDummyFiles();

// Utilisez:
List<FileInfo> files = masterController.getAllFiles();
for (FileInfo file : files) {
    filesTableModel.addRow(file.toTableRow());
}
```

### Q: Comment personnaliser les couleurs/thème?
**R:** Modifiez les constantes de couleur dans chaque panel:

```java
private static final Color PRIMARY_COLOR = new Color(66, 133, 244);
private static final Color SUCCESS_COLOR = new Color(52, 168, 83);
// etc...
```

---

## 📞 Contact et Support

Pour toute question:
- **Dylan** (Interface): Responsible de l'UI et intégration
- **Jonathan** (Master): Questions sur MasterController
- **Giovan** (Slaves): Questions sur SlaveInfo et communication

---

## 🚀 Checklist d'intégration

### Pour Jonathan:
- [ ] Implémenter l'interface `MasterController`
- [ ] Appeler `ui.getDashboardPanel().onSlaveConnected()` quand un Slave se connecte
- [ ] Appeler `ui.getTransferPanel().updateTransferProgress()` pendant les transferts
- [ ] Gérer les callbacks de distribution/reconstruction de fichiers

### Pour Giovan:
- [ ] Adapter la classe `SlaveInfo` à votre implémentation
- [ ] Envoyer des heartbeats réguliers au Master
- [ ] Implémenter la réception/envoi de fragments
- [ ] Gérer le stockage local dans `./storage/`

### Pour Dylan:
- [x] Créer l'interface complète
- [x] Documenter les points d'intégration
- [ ] Tester avec des données réelles de Jonathan et Giovan
- [ ] Ajuster les UI selon les retours

---

## 📝 Licence

Projet éducatif - Distributed Storage System © 2024

Développé par: Jonathan, Giovan & Dylan
