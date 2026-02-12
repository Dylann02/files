package com.distributedstorage.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Panel de suivi des transferts
 * Affiche les transferts en cours et l'historique
 * @author Dylan
 */
public class TransferPanel extends JPanel {
    
    private DistributedStorageUI parentFrame;
    private MasterController masterController;
    
    // Composants UI
    private JTable activeTransfersTable;
    private DefaultTableModel activeTransfersModel;
    private JTable completedTransfersTable;
    private DefaultTableModel completedTransfersModel;
    private JButton pauseButton;
    private JButton cancelButton;
    private JButton clearHistoryButton;
    
    // Map pour stocker les barres de progression par transfert
    private Map<String, JProgressBar> transferProgressBars;
    
    public TransferPanel(DistributedStorageUI parent) {
        this.parentFrame = parent;
        this.transferProgressBars = new HashMap<>();
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panel divisé en deux: transferts actifs en haut, historique en bas
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.6);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        
        // Panel des transferts actifs
        JPanel activePanel = createActiveTransfersPanel();
        splitPane.setTopComponent(activePanel);
        
        // Panel de l'historique
        JPanel historyPanel = createHistoryPanel();
        splitPane.setBottomComponent(historyPanel);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel createActiveTransfersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "⬆️ Transferts en cours",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        // Table des transferts actifs
        String[] columnNames = {"Fichier", "Type", "Taille", "Progression", "Vitesse", "Temps restant", "Statut"};
        activeTransfersModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) return JProgressBar.class;
                return Object.class;
            }
        };
        
        activeTransfersTable = new JTable(activeTransfersModel);
        activeTransfersTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        activeTransfersTable.setRowHeight(50);
        activeTransfersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        activeTransfersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        activeTransfersTable.getTableHeader().setBackground(new Color(240, 240, 240));
        activeTransfersTable.setGridColor(new Color(230, 230, 230));
        
        // Largeur des colonnes
        activeTransfersTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        activeTransfersTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        activeTransfersTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        activeTransfersTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        activeTransfersTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        activeTransfersTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        activeTransfersTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        
        // Renderer personnalisé pour la colonne progression
        activeTransfersTable.getColumnModel().getColumn(3).setCellRenderer(new ProgressBarRenderer());
        
        // Renderer pour le type
        activeTransfersTable.getColumnModel().getColumn(1).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(value.toString());
            label.setOpaque(true);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
            } else {
                label.setBackground(Color.WHITE);
            }
            
            String icon = getTypeIcon(value.toString());
            label.setText(icon + " " + value);
            
            return label;
        });
        
        // Renderer pour le statut
        activeTransfersTable.getColumnModel().getColumn(6).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(value.toString());
            label.setOpaque(true);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));
            
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
            } else {
                label.setBackground(Color.WHITE);
            }
            
            String status = value.toString();
            if (status.contains("En cours")) {
                label.setForeground(new Color(66, 133, 244));
                label.setText("▶ En cours");
            } else if (status.contains("Pause")) {
                label.setForeground(new Color(251, 188, 5));
                label.setText("⏸ Pause");
            } else if (status.contains("En attente")) {
                label.setForeground(Color.GRAY);
                label.setText("⏳ En attente");
            }
            
            return label;
        });
        
        JScrollPane scrollPane = new JScrollPane(activeTransfersTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        // Panel de boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setOpaque(false);
        
        pauseButton = createActionButton("⏸ Pause", new Color(251, 188, 5));
        pauseButton.addActionListener(e -> pauseTransfer());
        pauseButton.setEnabled(false);
        
        cancelButton = createActionButton("✖ Annuler", new Color(234, 67, 53));
        cancelButton.addActionListener(e -> cancelTransfer());
        cancelButton.setEnabled(false);
        
        // Activer/désactiver selon la sélection
        activeTransfersTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = activeTransfersTable.getSelectedRow() >= 0;
            pauseButton.setEnabled(hasSelection);
            cancelButton.setEnabled(hasSelection);
        });
        
        buttonPanel.add(pauseButton);
        buttonPanel.add(cancelButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Ajouter des transferts de démonstration
        addDummyActiveTransfers();
        
        return panel;
    }
    
    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "📜 Historique des transferts",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        // Table de l'historique
        String[] columnNames = {"Fichier", "Type", "Taille", "Date", "Durée", "Vitesse moy.", "Statut"};
        completedTransfersModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        completedTransfersTable = new JTable(completedTransfersModel);
        completedTransfersTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        completedTransfersTable.setRowHeight(35);
        completedTransfersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        completedTransfersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        completedTransfersTable.getTableHeader().setBackground(new Color(240, 240, 240));
        completedTransfersTable.setGridColor(new Color(230, 230, 230));
        
        // Largeur des colonnes
        completedTransfersTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        completedTransfersTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        completedTransfersTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        completedTransfersTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        completedTransfersTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        completedTransfersTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        completedTransfersTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        
        // Renderer pour le statut
        completedTransfersTable.getColumnModel().getColumn(6).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(value.toString());
            label.setOpaque(true);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));
            
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
            } else {
                label.setBackground(Color.WHITE);
            }
            
            String status = value.toString();
            if (status.contains("Terminé")) {
                label.setForeground(new Color(52, 168, 83));
                label.setText("✓ Terminé");
            } else if (status.contains("Échoué")) {
                label.setForeground(new Color(234, 67, 53));
                label.setText("✗ Échoué");
            } else if (status.contains("Annulé")) {
                label.setForeground(new Color(158, 158, 158));
                label.setText("⊘ Annulé");
            }
            
            return label;
        });
        
        JScrollPane scrollPane = new JScrollPane(completedTransfersTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        // Bouton pour nettoyer l'historique
        clearHistoryButton = createActionButton("🗑 Effacer l'historique", new Color(158, 158, 158));
        clearHistoryButton.addActionListener(e -> clearHistory());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(clearHistoryButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Ajouter l'historique de démonstration
        addDummyHistory();
        
        return panel;
    }
    
    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(color.brighter());
                }
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private String getTypeIcon(String type) {
        switch (type.toLowerCase()) {
            case "upload": case "envoi": return "⬆️";
            case "download": case "téléchargement": return "⬇️";
            default: return "↔️";
        }
    }
    
    // ========== Actions ==========
    
    private void pauseTransfer() {
        int row = activeTransfersTable.getSelectedRow();
        if (row < 0) return;
        
        String currentStatus = activeTransfersModel.getValueAt(row, 6).toString();
        if (currentStatus.contains("En cours")) {
            activeTransfersModel.setValueAt("Pause", row, 6);
            pauseButton.setText("▶ Reprendre");
            parentFrame.updateStatus("Transfert mis en pause");
        } else {
            activeTransfersModel.setValueAt("En cours", row, 6);
            pauseButton.setText("⏸ Pause");
            parentFrame.updateStatus("Transfert repris");
        }
    }
    
    private void cancelTransfer() {
        int row = activeTransfersTable.getSelectedRow();
        if (row < 0) return;
        
        String fileName = activeTransfersModel.getValueAt(row, 0).toString();
        
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Êtes-vous sûr de vouloir annuler le transfert de '" + fileName + "' ?",
            "Confirmer l'annulation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Déplacer vers l'historique comme "Annulé"
            Object[] rowData = new Object[activeTransfersModel.getColumnCount()];
            for (int i = 0; i < activeTransfersModel.getColumnCount(); i++) {
                rowData[i] = activeTransfersModel.getValueAt(row, i);
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            completedTransfersModel.insertRow(0, new Object[] {
                fileName,
                rowData[1],
                rowData[2],
                sdf.format(new Date()),
                "-",
                "-",
                "Annulé"
            });
            
            activeTransfersModel.removeRow(row);
            parentFrame.updateStatus("Transfert annulé: " + fileName);
        }
    }
    
    private void clearHistory() {
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Effacer tout l'historique des transferts ?",
            "Confirmer",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            completedTransfersModel.setRowCount(0);
            parentFrame.updateStatus("Historique effacé");
        }
    }
    
    // ========== Méthodes publiques pour interaction externe ==========
    
    /**
     * Ajoute un nouveau transfert actif
     * Appelé depuis le FileManagerPanel ou depuis Jonathan
     */
    public void addActiveTransfer(String fileName, String type, long sizeBytes) {
        SwingUtilities.invokeLater(() -> {
            String size = formatSize(sizeBytes);
            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setStringPainted(true);
            progressBar.setValue(0);
            
            transferProgressBars.put(fileName, progressBar);
            
            activeTransfersModel.addRow(new Object[] {
                fileName,
                type,
                size,
                progressBar,
                "0 MB/s",
                "Calcul...",
                "En cours"
            });
            
            parentFrame.updateStatus("Nouveau transfert: " + fileName);
        });
    }
    
    /**
     * Met à jour la progression d'un transfert
     * Appelé depuis Jonathan pendant le transfert
     */
    public void updateTransferProgress(String fileName, int progress, double speedMBps, int remainingSeconds) {
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < activeTransfersModel.getRowCount(); i++) {
                if (activeTransfersModel.getValueAt(i, 0).equals(fileName)) {
                    JProgressBar progressBar = (JProgressBar) activeTransfersModel.getValueAt(i, 3);
                    progressBar.setValue(progress);
                    
                    activeTransfersModel.setValueAt(String.format("%.2f MB/s", speedMBps), i, 4);
                    activeTransfersModel.setValueAt(formatTime(remainingSeconds), i, 5);
                    
                    if (progress >= 100) {
                        moveToCompleted(i, "Terminé");
                    }
                    break;
                }
            }
        });
    }
    
    /**
     * Ajoute un transfert terminé à l'historique
     */
    public void addCompletedTransfer(String fileName, long sizeBytes) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        
        completedTransfersModel.insertRow(0, new Object[] {
            fileName,
            "Upload",
            formatSize(sizeBytes),
            sdf.format(new Date()),
            "2m 34s",
            "5.2 MB/s",
            "Terminé"
        });
    }
    
    private void moveToCompleted(int row, String status) {
        Object[] rowData = new Object[activeTransfersModel.getColumnCount()];
        for (int i = 0; i < activeTransfersModel.getColumnCount(); i++) {
            rowData[i] = activeTransfersModel.getValueAt(row, i);
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        completedTransfersModel.insertRow(0, new Object[] {
            rowData[0], // fileName
            rowData[1], // type
            rowData[2], // size
            sdf.format(new Date()),
            "2m 15s", // TODO: calculer la durée réelle
            rowData[4], // vitesse moyenne
            status
        });
        
        activeTransfersModel.removeRow(row);
        transferProgressBars.remove(rowData[0]);
    }
    
    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }
    
    private String formatTime(int seconds) {
        if (seconds < 60) return seconds + "s";
        int minutes = seconds / 60;
        int secs = seconds % 60;
        if (minutes < 60) return String.format("%dm %ds", minutes, secs);
        int hours = minutes / 60;
        minutes = minutes % 60;
        return String.format("%dh %dm", hours, minutes);
    }
    
    private void addDummyActiveTransfers() {
        JProgressBar pb1 = new JProgressBar(0, 100);
        pb1.setValue(45);
        pb1.setStringPainted(true);
        
        JProgressBar pb2 = new JProgressBar(0, 100);
        pb2.setValue(78);
        pb2.setStringPainted(true);
        
        activeTransfersModel.addRow(new Object[] {
            "video_conference.mp4", "Upload", "125 MB", pb1, "8.5 MB/s", "1m 23s", "En cours"
        });
        
        activeTransfersModel.addRow(new Object[] {
            "backup_data.zip", "Upload", "450 MB", pb2, "12.3 MB/s", "45s", "En cours"
        });
        
        transferProgressBars.put("video_conference.mp4", pb1);
        transferProgressBars.put("backup_data.zip", pb2);
    }
    
    private void addDummyHistory() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        
        completedTransfersModel.addRow(new Object[] {
            "rapport.pdf", "Upload", "2.5 MB", sdf.format(new Date()), "15s", "5.2 MB/s", "Terminé"
        });
        
        completedTransfersModel.addRow(new Object[] {
            "presentation.pptx", "Download", "5.8 MB", sdf.format(new Date()), "1m 02s", "4.8 MB/s", "Terminé"
        });
        
        completedTransfersModel.addRow(new Object[] {
            "archive.rar", "Upload", "89 MB", sdf.format(new Date()), "-", "-", "Annulé"
        });
    }
    
    public void setMasterController(MasterController controller) {
        this.masterController = controller;
    }
    
    // ========== Renderer personnalisé pour les barres de progression ==========
    
    class ProgressBarRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            if (value instanceof JProgressBar) {
                JProgressBar progressBar = (JProgressBar) value;
                if (isSelected) {
                    progressBar.setBackground(table.getSelectionBackground());
                } else {
                    progressBar.setBackground(Color.WHITE);
                }
                return progressBar;
            }
            
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }
}
