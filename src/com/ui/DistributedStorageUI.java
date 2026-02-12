package com.distributedstorage.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Interface principale du système de stockage distribué
 * @author Dylan
 */
public class DistributedStorageUI extends JFrame {
    
    // Composants principaux
    private JPanel mainPanel;
    private JTabbedPane tabbedPane;
    
    // Panels pour chaque onglet
    private DashboardPanel dashboardPanel;
    private FileManagerPanel fileManagerPanel;
    private TransferPanel transferPanel;
    private SettingsPanel settingsPanel;
    
    // Barre de statut
    private JLabel statusLabel;
    private JProgressBar globalProgressBar;
    
    // Références vers les composants du système (à connecter avec Jonathan et Giovan)
    private MasterController masterController;
    
    public DistributedStorageUI() {
        initializeUI();
        initializeControllers();
    }
    
    private void initializeUI() {
        setTitle("Distributed Storage System - LocalSend Style");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Look and Feel moderne
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Panel principal
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 250));
        
        // Création du menu
        createMenuBar();
        
        // Création du header
        createHeader();
        
        // Création des onglets
        createTabbedPane();
        
        // Création de la barre de statut
        createStatusBar();
        
        add(mainPanel);
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // Menu Fichier
        JMenu fileMenu = new JMenu("Fichier");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        
        JMenuItem uploadItem = new JMenuItem("Envoyer un fichier...", KeyEvent.VK_U);
        uploadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        uploadItem.addActionListener(e -> openFileChooser());
        
        JMenuItem downloadItem = new JMenuItem("Récupérer un fichier...", KeyEvent.VK_D);
        downloadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK));
        downloadItem.addActionListener(e -> downloadFile());
        
        JMenuItem exitItem = new JMenuItem("Quitter", KeyEvent.VK_Q);
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(uploadItem);
        fileMenu.add(downloadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Menu Réseau
        JMenu networkMenu = new JMenu("Réseau");
        networkMenu.setMnemonic(KeyEvent.VK_R);
        
        JMenuItem refreshSlavesItem = new JMenuItem("Actualiser les Slaves", KeyEvent.VK_A);
        refreshSlavesItem.addActionListener(e -> refreshSlaves());
        
        JMenuItem showNetworkItem = new JMenuItem("Topologie du réseau", KeyEvent.VK_T);
        showNetworkItem.addActionListener(e -> showNetworkTopology());
        
        networkMenu.add(refreshSlavesItem);
        networkMenu.add(showNetworkItem);
        
        // Menu Aide
        JMenu helpMenu = new JMenu("Aide");
        helpMenu.setMnemonic(KeyEvent.VK_A);
        
        JMenuItem aboutItem = new JMenuItem("À propos", KeyEvent.VK_P);
        aboutItem.addActionListener(e -> showAboutDialog());
        
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(networkMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(66, 133, 244));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Distributed Storage System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        // Indicateur de statut Master
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setOpaque(false);
        
        JLabel masterStatusLabel = new JLabel("● Master Active");
        masterStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        masterStatusLabel.setForeground(new Color(144, 238, 144));
        
        statusPanel.add(masterStatusLabel);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(statusPanel, BorderLayout.EAST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
    }
    
    private void createTabbedPane() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Onglet Dashboard
        dashboardPanel = new DashboardPanel(this);
        tabbedPane.addTab("📊 Dashboard", null, dashboardPanel, "Vue d'ensemble du système");
        
        // Onglet Gestionnaire de fichiers
        fileManagerPanel = new FileManagerPanel(this);
        tabbedPane.addTab("📁 Fichiers", null, fileManagerPanel, "Gestion des fichiers distribués");
        
        // Onglet Transferts
        transferPanel = new TransferPanel(this);
        tabbedPane.addTab("⬆️ Transferts", null, transferPanel, "Suivi des transferts en cours");
        
        // Onglet Paramètres
        settingsPanel = new SettingsPanel(this);
        tabbedPane.addTab("⚙️ Paramètres", null, settingsPanel, "Configuration du système");
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout(10, 0));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            new EmptyBorder(5, 10, 5, 10)
        ));
        statusBar.setBackground(Color.WHITE);
        
        statusLabel = new JLabel("Prêt");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        globalProgressBar = new JProgressBar(0, 100);
        globalProgressBar.setPreferredSize(new Dimension(200, 20));
        globalProgressBar.setStringPainted(true);
        globalProgressBar.setVisible(false);
        
        statusBar.add(statusLabel, BorderLayout.CENTER);
        statusBar.add(globalProgressBar, BorderLayout.EAST);
        
        mainPanel.add(statusBar, BorderLayout.SOUTH);
    }
    
    private void initializeControllers() {
        // TODO: À connecter avec le travail de Jonathan
        // masterController = new MasterController();
        // masterController.addObserver(this);
    }
    
    // ========== Méthodes publiques pour interaction avec les autres composants ==========
    
    /**
     * Met à jour le statut global de l'application
     */
    public void updateStatus(String message) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(message));
    }
    
    /**
     * Affiche/cache la barre de progression globale
     */
    public void setGlobalProgress(int value, boolean visible) {
        SwingUtilities.invokeLater(() -> {
            globalProgressBar.setValue(value);
            globalProgressBar.setVisible(visible);
        });
    }
    
    /**
     * Connecte le MasterController (travail de Jonathan)
     */
    public void setMasterController(MasterController controller) {
        this.masterController = controller;
        dashboardPanel.setMasterController(controller);
        fileManagerPanel.setMasterController(controller);
        transferPanel.setMasterController(controller);
    }
    
    /**
     * Récupère le DashboardPanel pour mise à jour externe
     */
    public DashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }
    
    /**
     * Récupère le FileManagerPanel pour mise à jour externe
     */
    public FileManagerPanel getFileManagerPanel() {
        return fileManagerPanel;
    }
    
    /**
     * Récupère le TransferPanel pour mise à jour externe
     */
    public TransferPanel getTransferPanel() {
        return transferPanel;
    }
    
    // ========== Actions du menu ==========
    
    private void openFileChooser() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Sélectionner un fichier à distribuer");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = fileChooser.getSelectedFile();
            // TODO: Appeler la méthode de Jonathan pour distribuer le fichier
            uploadFile(selectedFile);
        }
    }
    
    private void downloadFile() {
        // Afficher un dialogue pour sélectionner le fichier à récupérer
        fileManagerPanel.showDownloadDialog();
    }
    
    private void refreshSlaves() {
        updateStatus("Actualisation des Slaves...");
        // TODO: Appeler la méthode de Jonathan pour rafraîchir la liste des Slaves
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // masterController.refreshSlaves();
                Thread.sleep(1000); // Simulation
                return null;
            }
            
            @Override
            protected void done() {
                dashboardPanel.refreshSlavesList();
                updateStatus("Slaves actualisés");
            }
        }.execute();
    }
    
    private void showNetworkTopology() {
        // Afficher un dialogue avec la topologie du réseau
        JDialog dialog = new JDialog(this, "Topologie du Réseau", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        
        // TODO: Créer une visualisation de la topologie
        JLabel label = new JLabel("Visualisation de la topologie - À implémenter", SwingConstants.CENTER);
        dialog.add(label);
        
        dialog.setVisible(true);
    }
    
    private void showAboutDialog() {
        String message = "Distributed Storage System v1.0\n\n" +
                        "Développé par:\n" +
                        "• Jonathan - Master & Logic\n" +
                        "• Giovan - Slaves & Stockage\n" +
                        "• Dylan - Interface Utilisateur\n\n" +
                        "© 2024 - Tous droits réservés";
        
        JOptionPane.showMessageDialog(this, message, "À propos", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Méthode pour uploader un fichier (à connecter avec Jonathan)
     */
    private void uploadFile(java.io.File file) {
        updateStatus("Envoi de " + file.getName() + "...");
        
        // Utiliser SwingWorker pour ne pas bloquer l'interface
        new SwingWorker<Void, Integer>() {
            @Override
            protected Void doInBackground() throws Exception {
                // TODO: Appeler masterController.distributeFile(file)
                // Simulation de progression
                for (int i = 0; i <= 100; i += 10) {
                    Thread.sleep(200);
                    publish(i);
                }
                return null;
            }
            
            @Override
            protected void process(java.util.List<Integer> chunks) {
                int progress = chunks.get(chunks.size() - 1);
                setGlobalProgress(progress, true);
            }
            
            @Override
            protected void done() {
                setGlobalProgress(0, false);
                updateStatus("Fichier " + file.getName() + " distribué avec succès");
                fileManagerPanel.refreshFileList();
                transferPanel.addCompletedTransfer(file.getName(), file.length());
            }
        }.execute();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DistributedStorageUI ui = new DistributedStorageUI();
            ui.setVisible(true);
        });
    }
}
