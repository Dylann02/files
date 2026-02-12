package com.distributedstorage.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel Dashboard - Vue d'ensemble du système
 * Affiche les Slaves connectés et les statistiques
 * @author Dylan
 */
public class DashboardPanel extends JPanel {
    
    private DistributedStorageUI parentFrame;
    private MasterController masterController;
    
    // Composants UI
    private JTable slavesTable;
    private DefaultTableModel slavesTableModel;
    private JLabel totalSlavesLabel;
    private JLabel activeSlavesLabel;
    private JLabel totalStorageLabel;
    private JLabel usedStorageLabel;
    private JPanel statsPanel;
    private JButton refreshButton;
    
    public DashboardPanel(DistributedStorageUI parent) {
        this.parentFrame = parent;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panel supérieur avec les statistiques
        createStatsPanel();
        add(statsPanel, BorderLayout.NORTH);
        
        // Panel central avec la table des Slaves
        createSlavesPanel();
    }
    
    private void createStatsPanel() {
        statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);
        
        // Carte: Total Slaves
        JPanel totalSlavesCard = createStatCard("Total Slaves", "0", 
            new Color(66, 133, 244), "👥");
        totalSlavesLabel = (JLabel) ((JPanel) totalSlavesCard.getComponent(1)).getComponent(0);
        
        // Carte: Slaves Actifs
        JPanel activeSlavesCard = createStatCard("Slaves Actifs", "0", 
            new Color(52, 168, 83), "✓");
        activeSlavesLabel = (JLabel) ((JPanel) activeSlavesCard.getComponent(1)).getComponent(0);
        
        // Carte: Stockage Total
        JPanel storageCard = createStatCard("Stockage Total", "0 GB", 
            new Color(251, 188, 5), "💾");
        totalStorageLabel = (JLabel) ((JPanel) storageCard.getComponent(1)).getComponent(0);
        
        // Carte: Stockage Utilisé
        JPanel usedCard = createStatCard("Utilisé", "0 GB", 
            new Color(234, 67, 53), "📊");
        usedStorageLabel = (JLabel) ((JPanel) usedCard.getComponent(1)).getComponent(0);
        
        statsPanel.add(totalSlavesCard);
        statsPanel.add(activeSlavesCard);
        statsPanel.add(storageCard);
        statsPanel.add(usedCard);
        
        statsPanel.setPreferredSize(new Dimension(0, 120));
    }
    
    private JPanel createStatCard(String title, String value, Color color, String emoji) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
            new EmptyBorder(15, 20, 15, 20)
        ));
        
        // Emoji
        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        
        // Panneau des valeurs
        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setOpaque(false);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);
        
        valuePanel.add(valueLabel, BorderLayout.NORTH);
        valuePanel.add(titleLabel, BorderLayout.SOUTH);
        
        card.add(emojiLabel, BorderLayout.WEST);
        card.add(valuePanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void createSlavesPanel() {
        JPanel slavesPanel = new JPanel(new BorderLayout(10, 10));
        slavesPanel.setOpaque(false);
        slavesPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Nœuds de Stockage (Slaves)",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        // Header avec bouton refresh
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel infoLabel = new JLabel("Liste des machines disponibles pour le stockage distribué");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(Color.GRAY);
        
        refreshButton = new JButton("🔄 Actualiser");
        refreshButton.setFocusPainted(false);
        refreshButton.setBackground(new Color(66, 133, 244));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBorder(new EmptyBorder(8, 15, 8, 15));
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> refreshSlavesList());
        
        headerPanel.add(infoLabel, BorderLayout.WEST);
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        // Table des Slaves
        String[] columnNames = {"#", "Adresse IP", "Port", "Statut", "Capacité", "Utilisé", "Disponible", "Dernière activité"};
        slavesTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        slavesTable = new JTable(slavesTableModel);
        slavesTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        slavesTable.setRowHeight(35);
        slavesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        slavesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        slavesTable.getTableHeader().setBackground(new Color(240, 240, 240));
        slavesTable.setGridColor(new Color(230, 230, 230));
        
        // Personnalisation des colonnes
        slavesTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        slavesTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        slavesTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        slavesTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        slavesTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        slavesTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        slavesTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        slavesTable.getColumnModel().getColumn(7).setPreferredWidth(150);
        
        // Custom renderer pour le statut
        slavesTable.getColumnModel().getColumn(3).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(value.toString());
            label.setOpaque(true);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));
            
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
            } else {
                label.setBackground(Color.WHITE);
            }
            
            if (value.toString().contains("Actif")) {
                label.setForeground(new Color(52, 168, 83));
                label.setText("● Actif");
            } else if (value.toString().contains("Inactif")) {
                label.setForeground(new Color(234, 67, 53));
                label.setText("● Inactif");
            } else {
                label.setForeground(new Color(251, 188, 5));
                label.setText("● En attente");
            }
            
            return label;
        });
        
        JScrollPane scrollPane = new JScrollPane(slavesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        slavesPanel.add(headerPanel, BorderLayout.NORTH);
        slavesPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(slavesPanel, BorderLayout.CENTER);
        
        // Charger les données initiales
        loadDummyData();
    }
    
    /**
     * Rafraîchit la liste des Slaves (à connecter avec Jonathan)
     */
    public void refreshSlavesList() {
        parentFrame.updateStatus("Actualisation des Slaves en cours...");
        
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // TODO: Appeler masterController.getConnectedSlaves()
                Thread.sleep(500); // Simulation
                return null;
            }
            
            @Override
            protected void done() {
                // TODO: Mettre à jour la table avec les vraies données
                loadDummyData();
                updateStatistics();
                parentFrame.updateStatus("Slaves actualisés");
            }
        }.execute();
    }
    
    /**
     * Charge des données de démonstration (à remplacer par les vraies données de Jonathan)
     */
    private void loadDummyData() {
        slavesTableModel.setRowCount(0);
        
        // Données de test
        Object[][] dummyData = {
            {1, "192.168.1.10", "8080", "Actif", "100 GB", "45 GB", "55 GB", "il y a 2 min"},
            {2, "192.168.1.11", "8080", "Actif", "200 GB", "120 GB", "80 GB", "il y a 1 min"},
            {3, "192.168.1.12", "8080", "Inactif", "150 GB", "0 GB", "150 GB", "il y a 15 min"},
            {4, "192.168.1.13", "8080", "Actif", "300 GB", "200 GB", "100 GB", "il y a 30 sec"}
        };
        
        for (Object[] row : dummyData) {
            slavesTableModel.addRow(row);
        }
        
        updateStatistics();
    }
    
    /**
     * Met à jour les statistiques affichées
     */
    private void updateStatistics() {
        int total = slavesTableModel.getRowCount();
        int active = 0;
        double totalStorage = 0;
        double usedStorage = 0;
        
        for (int i = 0; i < total; i++) {
            String status = slavesTableModel.getValueAt(i, 3).toString();
            if (status.contains("Actif")) {
                active++;
            }
            
            String capacity = slavesTableModel.getValueAt(i, 4).toString().replace(" GB", "");
            String used = slavesTableModel.getValueAt(i, 5).toString().replace(" GB", "");
            
            totalStorage += Double.parseDouble(capacity);
            usedStorage += Double.parseDouble(used);
        }
        
        totalSlavesLabel.setText(String.valueOf(total));
        activeSlavesLabel.setText(String.valueOf(active));
        totalStorageLabel.setText(String.format("%.0f GB", totalStorage));
        usedStorageLabel.setText(String.format("%.0f GB", usedStorage));
    }
    
    /**
     * Définit le MasterController (connexion avec Jonathan)
     */
    public void setMasterController(MasterController controller) {
        this.masterController = controller;
        // TODO: S'abonner aux événements du controller
    }
    
    /**
     * Méthode appelée quand un nouveau Slave se connecte (callback depuis Jonathan)
     */
    public void onSlaveConnected(SlaveInfo slaveInfo) {
        SwingUtilities.invokeLater(() -> {
            int newRow = slavesTableModel.getRowCount() + 1;
            slavesTableModel.addRow(new Object[] {
                newRow,
                slaveInfo.getIpAddress(),
                slaveInfo.getPort(),
                "Actif",
                slaveInfo.getCapacity() + " GB",
                "0 GB",
                slaveInfo.getCapacity() + " GB",
                "à l'instant"
            });
            updateStatistics();
            parentFrame.updateStatus("Nouveau Slave connecté: " + slaveInfo.getIpAddress());
        });
    }
    
    /**
     * Méthode appelée quand un Slave se déconnecte (callback depuis Jonathan)
     */
    public void onSlaveDisconnected(String ipAddress) {
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < slavesTableModel.getRowCount(); i++) {
                if (slavesTableModel.getValueAt(i, 1).equals(ipAddress)) {
                    slavesTableModel.setValueAt("Inactif", i, 3);
                    break;
                }
            }
            updateStatistics();
            parentFrame.updateStatus("Slave déconnecté: " + ipAddress);
        });
    }
}

// ========== Classes de données (à déplacer dans des fichiers séparés) ==========

/**
 * Interface pour le MasterController (à implémenter par Jonathan)
 */
interface MasterController {
    List<SlaveInfo> getConnectedSlaves();
    void refreshSlaves();
    void distributeFile(java.io.File file);
    void reconstructFile(String fileName);
}

/**
 * Classe représentant les informations d'un Slave (à adapter selon Giovan)
 */
class SlaveInfo {
    private String ipAddress;
    private int port;
    private long capacity;
    private long usedSpace;
    private boolean active;
    
    public SlaveInfo(String ipAddress, int port, long capacity) {
        this.ipAddress = ipAddress;
        this.port = port;
        this.capacity = capacity;
        this.usedSpace = 0;
        this.active = true;
    }
    
    public String getIpAddress() { return ipAddress; }
    public int getPort() { return port; }
    public long getCapacity() { return capacity; }
    public long getUsedSpace() { return usedSpace; }
    public boolean isActive() { return active; }
    
    public void setUsedSpace(long usedSpace) { this.usedSpace = usedSpace; }
    public void setActive(boolean active) { this.active = active; }
}
