package com.distributedstorage.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Panel de gestion des fichiers distribués
 * Affiche la liste des fichiers stockés sur le réseau
 * @author Dylan
 */
public class FileManagerPanel extends JPanel {
    
    private DistributedStorageUI parentFrame;
    private MasterController masterController;
    
    // Composants UI
    private JTable filesTable;
    private DefaultTableModel filesTableModel;
    private JTextField searchField;
    private JButton uploadButton;
    private JButton downloadButton;
    private JButton deleteButton;
    private JButton detailsButton;
    private JLabel totalFilesLabel;
    private JLabel totalSizeLabel;
    
    public FileManagerPanel(DistributedStorageUI parent) {
        this.parentFrame = parent;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panel supérieur avec recherche et statistiques
        createTopPanel();
        
        // Panel central avec la table des fichiers
        createFilesTablePanel();
        
        // Panel inférieur avec les boutons d'action
        createBottomPanel();
    }
    
    private void createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        // Barre de recherche
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);
        
        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));
        searchField.setPreferredSize(new Dimension(300, 35));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterFiles(searchField.getText());
            }
        });
        
        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        
        // Panel de statistiques
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setOpaque(false);
        
        totalFilesLabel = new JLabel("Fichiers: 0");
        totalFilesLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        totalFilesLabel.setForeground(new Color(66, 133, 244));
        
        totalSizeLabel = new JLabel("Taille totale: 0 MB");
        totalSizeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        totalSizeLabel.setForeground(new Color(52, 168, 83));
        
        statsPanel.add(totalFilesLabel);
        statsPanel.add(new JLabel("|"));
        statsPanel.add(totalSizeLabel);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(statsPanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);
    }
    
    private void createFilesTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Fichiers Distribués sur le Réseau",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14)
        ));
        
        // Table des fichiers
        String[] columnNames = {"Nom du fichier", "Taille", "Type", "Fragments", "Date d'ajout", "Répartition"};
        filesTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        filesTable = new JTable(filesTableModel);
        filesTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filesTable.setRowHeight(40);
        filesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        filesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        filesTable.getTableHeader().setBackground(new Color(240, 240, 240));
        filesTable.setGridColor(new Color(230, 230, 230));
        
        // Personnalisation des colonnes
        filesTable.getColumnModel().getColumn(0).setPreferredWidth(250);
        filesTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        filesTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        filesTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        filesTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        filesTable.getColumnModel().getColumn(5).setPreferredWidth(200);
        
        // Custom renderer pour les icônes de type
        filesTable.getColumnModel().getColumn(2).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel();
            label.setOpaque(true);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
                label.setForeground(table.getSelectionForeground());
            } else {
                label.setBackground(Color.WHITE);
                label.setForeground(Color.BLACK);
            }
            
            String type = value.toString();
            String icon = getFileIcon(type);
            label.setText(icon + " " + type);
            
            return label;
        });
        
        // Double-clic pour voir les détails
        filesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showFileDetails();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(filesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        add(tablePanel, BorderLayout.CENTER);
        
        // Charger les données de test
        loadDummyFiles();
    }
    
    private String getFileIcon(String type) {
        switch (type.toLowerCase()) {
            case "pdf": return "📄";
            case "image": return "🖼️";
            case "video": return "🎥";
            case "audio": return "🎵";
            case "archive": return "📦";
            case "document": return "📝";
            default: return "📁";
        }
    }
    
    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bottomPanel.setOpaque(false);
        
        // Bouton Upload
        uploadButton = createStyledButton("📤 Envoyer un fichier", new Color(66, 133, 244));
        uploadButton.addActionListener(e -> uploadFile());
        
        // Bouton Download
        downloadButton = createStyledButton("📥 Récupérer", new Color(52, 168, 83));
        downloadButton.addActionListener(e -> downloadFile());
        downloadButton.setEnabled(false);
        
        // Bouton Détails
        detailsButton = createStyledButton("ℹ️ Détails", new Color(251, 188, 5));
        detailsButton.addActionListener(e -> showFileDetails());
        detailsButton.setEnabled(false);
        
        // Bouton Supprimer
        deleteButton = createStyledButton("🗑️ Supprimer", new Color(234, 67, 53));
        deleteButton.addActionListener(e -> deleteFile());
        deleteButton.setEnabled(false);
        
        // Activer/désactiver les boutons selon la sélection
        filesTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = filesTable.getSelectedRow() >= 0;
            downloadButton.setEnabled(hasSelection);
            detailsButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });
        
        bottomPanel.add(uploadButton);
        bottomPanel.add(downloadButton);
        bottomPanel.add(detailsButton);
        bottomPanel.add(deleteButton);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Effet hover
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    // ========== Actions ==========
    
    private void uploadFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Sélectionner un fichier à distribuer");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        
        int result = fileChooser.showOpenDialog(parentFrame);
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = fileChooser.getSelectedFile();
            
            parentFrame.updateStatus("Distribution de " + selectedFile.getName() + " en cours...");
            
            // Utiliser SwingWorker pour ne pas bloquer l'UI
            new SwingWorker<Void, Integer>() {
                @Override
                protected Void doInBackground() throws Exception {
                    // TODO: Appeler masterController.distributeFile(selectedFile)
                    for (int i = 0; i <= 100; i += 10) {
                        Thread.sleep(200);
                        publish(i);
                    }
                    return null;
                }
                
                @Override
                protected void process(java.util.List<Integer> chunks) {
                    int progress = chunks.get(chunks.size() - 1);
                    parentFrame.setGlobalProgress(progress, true);
                }
                
                @Override
                protected void done() {
                    parentFrame.setGlobalProgress(0, false);
                    parentFrame.updateStatus("Fichier distribué avec succès");
                    
                    // Ajouter à la table
                    addFileToTable(selectedFile);
                }
            }.execute();
        }
    }
    
    private void downloadFile() {
        int selectedRow = filesTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String fileName = filesTable.getValueAt(selectedRow, 0).toString();
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Enregistrer le fichier");
        fileChooser.setSelectedFile(new java.io.File(fileName));
        
        int result = fileChooser.showSaveDialog(parentFrame);
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File destFile = fileChooser.getSelectedFile();
            
            parentFrame.updateStatus("Récupération de " + fileName + "...");
            
            new SwingWorker<Void, Integer>() {
                @Override
                protected Void doInBackground() throws Exception {
                    // TODO: Appeler masterController.reconstructFile(fileName, destFile)
                    for (int i = 0; i <= 100; i += 10) {
                        Thread.sleep(200);
                        publish(i);
                    }
                    return null;
                }
                
                @Override
                protected void process(java.util.List<Integer> chunks) {
                    int progress = chunks.get(chunks.size() - 1);
                    parentFrame.setGlobalProgress(progress, true);
                }
                
                @Override
                protected void done() {
                    parentFrame.setGlobalProgress(0, false);
                    parentFrame.updateStatus("Fichier récupéré: " + destFile.getAbsolutePath());
                    JOptionPane.showMessageDialog(parentFrame, 
                        "Fichier téléchargé avec succès:\n" + destFile.getAbsolutePath(),
                        "Téléchargement terminé", JOptionPane.INFORMATION_MESSAGE);
                }
            }.execute();
        }
    }
    
    public void showDownloadDialog() {
        if (filesTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parentFrame,
                "Aucun fichier disponible sur le réseau.",
                "Pas de fichiers", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String[] fileNames = new String[filesTableModel.getRowCount()];
        for (int i = 0; i < fileNames.length; i++) {
            fileNames[i] = filesTableModel.getValueAt(i, 0).toString();
        }
        
        String selected = (String) JOptionPane.showInputDialog(
            parentFrame,
            "Sélectionnez le fichier à récupérer:",
            "Récupérer un fichier",
            JOptionPane.QUESTION_MESSAGE,
            null,
            fileNames,
            fileNames[0]
        );
        
        if (selected != null) {
            for (int i = 0; i < filesTable.getRowCount(); i++) {
                if (filesTable.getValueAt(i, 0).equals(selected)) {
                    filesTable.setRowSelectionInterval(i, i);
                    downloadFile();
                    break;
                }
            }
        }
    }
    
    private void showFileDetails() {
        int selectedRow = filesTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String fileName = filesTable.getValueAt(selectedRow, 0).toString();
        String size = filesTable.getValueAt(selectedRow, 1).toString();
        String type = filesTable.getValueAt(selectedRow, 2).toString();
        String fragments = filesTable.getValueAt(selectedRow, 3).toString();
        String date = filesTable.getValueAt(selectedRow, 4).toString();
        String distribution = filesTable.getValueAt(selectedRow, 5).toString();
        
        // TODO: Récupérer les détails complets depuis masterController.getFileDetails(fileName)
        
        JDialog dialog = new JDialog(parentFrame, "Détails du fichier", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(parentFrame);
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailsArea.setText(String.format(
            "📁 INFORMATIONS DU FICHIER\n\n" +
            "Nom: %s\n" +
            "Taille: %s\n" +
            "Type: %s\n" +
            "Nombre de fragments: %s\n" +
            "Date d'ajout: %s\n\n" +
            "📊 RÉPARTITION SUR LE RÉSEAU\n\n" +
            "%s\n\n" +
            "💡 Pour récupérer ce fichier, utilisez le bouton 'Récupérer'.",
            fileName, size, type, fragments, date, distribution
        ));
        
        panel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        
        JButton closeButton = new JButton("Fermer");
        closeButton.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void deleteFile() {
        int selectedRow = filesTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String fileName = filesTable.getValueAt(selectedRow, 0).toString();
        
        int confirm = JOptionPane.showConfirmDialog(
            parentFrame,
            "Êtes-vous sûr de vouloir supprimer le fichier '" + fileName + "' ?\n" +
            "Tous les fragments seront supprimés du réseau.",
            "Confirmer la suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // TODO: Appeler masterController.deleteFile(fileName)
            filesTableModel.removeRow(selectedRow);
            updateStatistics();
            parentFrame.updateStatus("Fichier '" + fileName + "' supprimé");
        }
    }
    
    private void filterFiles(String searchText) {
        // TODO: Implémenter le filtrage
        // Pour l'instant, simple affichage
    }
    
    public void refreshFileList() {
        // TODO: Recharger depuis masterController.getAllFiles()
        loadDummyFiles();
    }
    
    private void loadDummyFiles() {
        filesTableModel.setRowCount(0);
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        
        Object[][] dummyFiles = {
            {"rapport_projet.pdf", "2.5 MB", "PDF", "3", sdf.format(new Date()), "Slave1(30%), Slave2(40%), Slave4(30%)"},
            {"presentation.pptx", "5.8 MB", "Document", "4", sdf.format(new Date()), "Slave1(25%), Slave2(25%), Slave3(25%), Slave4(25%)"},
            {"video_demo.mp4", "125 MB", "Video", "10", sdf.format(new Date()), "Slave1-4(25% chacun)"},
            {"backup.zip", "450 MB", "Archive", "15", sdf.format(new Date()), "Réparti sur tous les Slaves"},
            {"image.png", "1.2 MB", "Image", "2", sdf.format(new Date()), "Slave1(50%), Slave2(50%)"}
        };
        
        for (Object[] row : dummyFiles) {
            filesTableModel.addRow(row);
        }
        
        updateStatistics();
    }
    
    private void updateStatistics() {
        int totalFiles = filesTableModel.getRowCount();
        double totalSize = 0;
        
        for (int i = 0; i < totalFiles; i++) {
            String sizeStr = filesTable.getValueAt(i, 1).toString();
            sizeStr = sizeStr.replace(" MB", "").replace(" GB", "");
            double size = Double.parseDouble(sizeStr);
            if (filesTable.getValueAt(i, 1).toString().contains("GB")) {
                size *= 1024;
            }
            totalSize += size;
        }
        
        totalFilesLabel.setText("Fichiers: " + totalFiles);
        totalSizeLabel.setText(String.format("Taille totale: %.1f MB", totalSize));
    }
    
    private void addFileToTable(java.io.File file) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        double sizeMB = file.length() / (1024.0 * 1024.0);
        String type = getFileType(file.getName());
        
        filesTableModel.addRow(new Object[] {
            file.getName(),
            String.format("%.2f MB", sizeMB),
            type,
            "3", // TODO: Nombre réel de fragments
            sdf.format(new Date()),
            "Distribution en cours..." // TODO: Distribution réelle
        });
        
        updateStatistics();
    }
    
    private String getFileType(String fileName) {
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        switch (ext) {
            case "pdf": return "PDF";
            case "jpg": case "jpeg": case "png": case "gif": return "Image";
            case "mp4": case "avi": case "mkv": return "Video";
            case "mp3": case "wav": case "flac": return "Audio";
            case "zip": case "rar": case "7z": return "Archive";
            case "doc": case "docx": case "ppt": case "pptx": return "Document";
            default: return "Fichier";
        }
    }
    
    public void setMasterController(MasterController controller) {
        this.masterController = controller;
    }
}
