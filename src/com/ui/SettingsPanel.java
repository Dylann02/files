package com.distributedstorage.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Panel de configuration et paramètres
 * @author Dylan
 */
public class SettingsPanel extends JPanel {
    
    private DistributedStorageUI parentFrame;
    private MasterController masterController;
    
    // Composants de configuration réseau
    private JTextField masterPortField;
    private JTextField maxSlavesField;
    private JCheckBox autoDiscoveryCheckBox;
    private JSpinner heartbeatIntervalSpinner;
    
    // Composants de configuration stockage
    private JTextField defaultFragmentsField;
    private JCheckBox compressionCheckBox;
    private JCheckBox encryptionCheckBox;
    private JComboBox<String> redundancyComboBox;
    
    // Composants de configuration interface
    private JCheckBox notificationsCheckBox;
    private JCheckBox soundsCheckBox;
    private JComboBox<String> themeComboBox;
    private JCheckBox autoRefreshCheckBox;
    
    public SettingsPanel(DistributedStorageUI parent) {
        this.parentFrame = parent;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panel principal avec scroll
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setOpaque(false);
        
        // Section Réseau
        mainPanel.add(createNetworkSettingsPanel());
        mainPanel.add(Box.createVerticalStrut(15));
        
        // Section Stockage
        mainPanel.add(createStorageSettingsPanel());
        mainPanel.add(Box.createVerticalStrut(15));
        
        // Section Interface
        mainPanel.add(createInterfaceSettingsPanel());
        mainPanel.add(Box.createVerticalStrut(15));
        
        // Section Avancé
        mainPanel.add(createAdvancedSettingsPanel());
        
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
        
        // Panel de boutons
        add(createButtonPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createNetworkSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "🌐 Configuration Réseau",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Port du Master
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.3;
        panel.add(createLabel("Port du Master:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        masterPortField = new JTextField("8080");
        masterPortField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(createStyledTextField(masterPortField), gbc);
        
        // Nombre maximum de Slaves
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        panel.add(createLabel("Nombre max de Slaves:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        maxSlavesField = new JTextField("10");
        maxSlavesField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(createStyledTextField(maxSlavesField), gbc);
        
        // Découverte automatique
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        panel.add(createLabel("Découverte automatique:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        autoDiscoveryCheckBox = new JCheckBox("Activer la découverte automatique des Slaves");
        autoDiscoveryCheckBox.setSelected(true);
        autoDiscoveryCheckBox.setOpaque(false);
        autoDiscoveryCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(autoDiscoveryCheckBox, gbc);
        
        // Intervalle heartbeat
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        panel.add(createLabel("Intervalle heartbeat (sec):"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        SpinnerNumberModel heartbeatModel = new SpinnerNumberModel(30, 5, 300, 5);
        heartbeatIntervalSpinner = new JSpinner(heartbeatModel);
        heartbeatIntervalSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(heartbeatIntervalSpinner, gbc);
        
        return panel;
    }
    
    private JPanel createStorageSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "💾 Configuration Stockage",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Nombre de fragments par défaut
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        panel.add(createLabel("Fragments par défaut:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        defaultFragmentsField = new JTextField("4");
        defaultFragmentsField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JPanel fragmentPanel = createStyledTextField(defaultFragmentsField);
        JLabel fragmentInfo = new JLabel("(recommandé: nombre de Slaves actifs)");
        fragmentInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        fragmentInfo.setForeground(Color.GRAY);
        fragmentPanel.add(fragmentInfo, BorderLayout.SOUTH);
        panel.add(fragmentPanel, gbc);
        
        // Compression
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        panel.add(createLabel("Compression:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        compressionCheckBox = new JCheckBox("Compresser les fichiers avant distribution");
        compressionCheckBox.setSelected(true);
        compressionCheckBox.setOpaque(false);
        compressionCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(compressionCheckBox, gbc);
        
        // Chiffrement
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        panel.add(createLabel("Chiffrement:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        encryptionCheckBox = new JCheckBox("Chiffrer les fragments (AES-256)");
        encryptionCheckBox.setSelected(false);
        encryptionCheckBox.setOpaque(false);
        encryptionCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(encryptionCheckBox, gbc);
        
        // Redondance
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        panel.add(createLabel("Niveau de redondance:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        String[] redundancyOptions = {"Aucune", "Faible (1 copie)", "Moyenne (2 copies)", "Élevée (3 copies)"};
        redundancyComboBox = new JComboBox<>(redundancyOptions);
        redundancyComboBox.setSelectedIndex(1);
        redundancyComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(redundancyComboBox, gbc);
        
        return panel;
    }
    
    private JPanel createInterfaceSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "🎨 Configuration Interface",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Notifications
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        panel.add(createLabel("Notifications:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        notificationsCheckBox = new JCheckBox("Afficher les notifications de transfert");
        notificationsCheckBox.setSelected(true);
        notificationsCheckBox.setOpaque(false);
        notificationsCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(notificationsCheckBox, gbc);
        
        // Sons
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        panel.add(createLabel("Sons:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        soundsCheckBox = new JCheckBox("Activer les sons système");
        soundsCheckBox.setSelected(true);
        soundsCheckBox.setOpaque(false);
        soundsCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(soundsCheckBox, gbc);
        
        // Thème
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        panel.add(createLabel("Thème:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        String[] themes = {"Clair", "Sombre", "Système"};
        themeComboBox = new JComboBox<>(themes);
        themeComboBox.setSelectedIndex(0);
        themeComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(themeComboBox, gbc);
        
        // Auto-refresh
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        panel.add(createLabel("Actualisation auto:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        autoRefreshCheckBox = new JCheckBox("Actualiser automatiquement la liste des Slaves");
        autoRefreshCheckBox.setSelected(true);
        autoRefreshCheckBox.setOpaque(false);
        autoRefreshCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(autoRefreshCheckBox, gbc);
        
        return panel;
    }
    
    private JPanel createAdvancedSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "⚙️ Paramètres Avancés",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Bouton pour exporter les logs
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0;
        JButton exportLogsButton = createStyledButton("📋 Exporter les logs système", new Color(66, 133, 244));
        exportLogsButton.addActionListener(e -> exportLogs());
        panel.add(exportLogsButton, gbc);
        
        // Bouton pour nettoyer le cache
        gbc.gridy = 1;
        JButton clearCacheButton = createStyledButton("🗑️ Nettoyer le cache", new Color(251, 188, 5));
        clearCacheButton.addActionListener(e -> clearCache());
        panel.add(clearCacheButton, gbc);
        
        // Bouton pour réinitialiser les paramètres
        gbc.gridy = 2;
        JButton resetButton = createStyledButton("🔄 Réinitialiser aux valeurs par défaut", new Color(234, 67, 53));
        resetButton.addActionListener(e -> resetSettings());
        panel.add(resetButton, gbc);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setOpaque(false);
        
        JButton cancelButton = new JButton("Annuler");
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cancelButton.setPreferredSize(new Dimension(120, 35));
        cancelButton.addActionListener(e -> cancelChanges());
        
        JButton saveButton = new JButton("Enregistrer");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveButton.setBackground(new Color(52, 168, 83));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setPreferredSize(new Dimension(120, 35));
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.addActionListener(e -> saveSettings());
        
        panel.add(cancelButton);
        panel.add(saveButton);
        
        return panel;
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return label;
    }
    
    private JPanel createStyledTextField(JTextField textField) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));
        textField.setPreferredSize(new Dimension(200, 35));
        
        panel.add(textField, BorderLayout.CENTER);
        return panel;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }
            
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    // ========== Actions ==========
    
    private void saveSettings() {
        // TODO: Sauvegarder les paramètres et les appliquer au MasterController
        
        try {
            int port = Integer.parseInt(masterPortField.getText());
            int maxSlaves = Integer.parseInt(maxSlavesField.getText());
            int fragments = Integer.parseInt(defaultFragmentsField.getText());
            
            if (port < 1024 || port > 65535) {
                JOptionPane.showMessageDialog(this,
                    "Le port doit être entre 1024 et 65535",
                    "Erreur de validation",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (maxSlaves < 1 || maxSlaves > 100) {
                JOptionPane.showMessageDialog(this,
                    "Le nombre de Slaves doit être entre 1 et 100",
                    "Erreur de validation",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (fragments < 2 || fragments > 20) {
                JOptionPane.showMessageDialog(this,
                    "Le nombre de fragments doit être entre 2 et 20",
                    "Erreur de validation",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // TODO: Appliquer les paramètres
            // masterController.setPort(port);
            // masterController.setMaxSlaves(maxSlaves);
            // masterController.setDefaultFragments(fragments);
            // etc...
            
            parentFrame.updateStatus("Paramètres enregistrés avec succès");
            JOptionPane.showMessageDialog(this,
                "Les paramètres ont été enregistrés.\nCertains changements nécessitent un redémarrage.",
                "Paramètres enregistrés",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Veuillez entrer des valeurs numériques valides",
                "Erreur de validation",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cancelChanges() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Annuler les modifications ?",
            "Confirmer",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Recharger les valeurs par défaut
            loadDefaultSettings();
            parentFrame.updateStatus("Modifications annulées");
        }
    }
    
    private void resetSettings() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Réinitialiser tous les paramètres aux valeurs par défaut ?",
            "Confirmer la réinitialisation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            loadDefaultSettings();
            parentFrame.updateStatus("Paramètres réinitialisés");
        }
    }
    
    private void loadDefaultSettings() {
        masterPortField.setText("8080");
        maxSlavesField.setText("10");
        defaultFragmentsField.setText("4");
        autoDiscoveryCheckBox.setSelected(true);
        heartbeatIntervalSpinner.setValue(30);
        compressionCheckBox.setSelected(true);
        encryptionCheckBox.setSelected(false);
        redundancyComboBox.setSelectedIndex(1);
        notificationsCheckBox.setSelected(true);
        soundsCheckBox.setSelected(true);
        themeComboBox.setSelectedIndex(0);
        autoRefreshCheckBox.setSelected(true);
    }
    
    private void exportLogs() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Enregistrer les logs");
        fileChooser.setSelectedFile(new java.io.File("distributed_storage_logs.txt"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            // TODO: Exporter les vrais logs
            parentFrame.updateStatus("Logs exportés: " + fileChooser.getSelectedFile().getName());
            JOptionPane.showMessageDialog(this,
                "Logs exportés avec succès",
                "Export terminé",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void clearCache() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Nettoyer le cache du système ?",
            "Confirmer",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // TODO: Nettoyer le cache réel
            parentFrame.updateStatus("Cache nettoyé");
            JOptionPane.showMessageDialog(this,
                "Cache nettoyé avec succès",
                "Nettoyage terminé",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    public void setMasterController(MasterController controller) {
        this.masterController = controller;
        // TODO: Charger les paramètres actuels depuis le controller
    }
}
