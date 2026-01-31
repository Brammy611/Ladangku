
import java.awt.Image;
import java.net.URL;
import java.util.Random;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.

/**
 *
 * @author ROG STRIX
 */

/**
 *
 * @author ROG STRIX
 */
public class Tubes extends javax.swing.JFrame {
    private final FarmGame game;
    private final String namaPemain;
    private final String avatarPemain;
    private final JProgressBar progressBar;
    private final JLabel labelCuaca;
    private final Timer timer;


    /**
     * Creates new form Tubes
     * @param nama
     * @param avatar
     */
    public Tubes(String nama, String avatar) {
        initComponents();
        this.namaPemain = nama;
        this.avatarPemain = avatar;
        game = new FarmGame();
        
        namaLabel.setText("Pemain: " + namaPemain);

        // Set avatar dengan ukuran tertentu (misalnya 80x80)
        URL avatarURL = getClass().getResource("/images/" + avatarPemain + ".png");
        if (avatarURL != null) {
            ImageIcon icon = new ImageIcon(avatarURL);
            Image img = icon.getImage(); // ambil gambar asli
            Image scaledImg = img.getScaledInstance(80, 80, Image.SCALE_SMOOTH); // resize ke 80x80
            avatarLabel.setIcon(new ImageIcon(scaledImg));
        } else {
            System.out.println("Gambar avatar tidak ditemukan: " + avatarPemain);
        }
        
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        jPanel1.add(progressBar); // ubah jPanel1 ke nama panel tempat progress bar diletakkan

        // --- Timer waktu permainan
        timer = new Timer(1000, e -> updateTimer());
        timer.start();

        // --- Cuaca acak
        String[] cuaca = {"Cerah", "Hujan", "Berawan"};
        String cuacaHariIni = cuaca[new Random().nextInt(cuaca.length)];
        labelCuaca = new JLabel("Cuaca hari ini: " + cuacaHariIni);
        jPanel1.add(labelCuaca);

        // Setup initial UI state
        initPlantTypeCombo();
        initFieldTable();
        updateFieldTable();
        this.setTitle("Ladang-Ku Farm Game");{
        setTitle("Ladang-Ku - " + nama + " (" + avatar + ")");
        // Tambahan fitur UI seru:
        JOptionPane.showMessageDialog(this, 
            "Halo " + nama + "!\nSelamat datang sebagai " + avatar + " di Ladang-Ku!");

        }
    }
    
    int detik = 0;
    private void updateTimer() {
        detik++;
        waktuLabel.setText("Waktu bermain: " + detik + " detik");
    }
    
    private void initPlantTypeCombo() {
        plantTypeCombo.setModel(new DefaultComboBoxModel<>(new String[]{"🌾", "🌽", "🍅"}));    
    }

    private void initFieldTable() {
        Field field = game.getField();
        if (field == null) {
            // Handle error: field not initialized
            JOptionPane.showMessageDialog(this, "Error: Game field not initialized.", "Initialization Error", JOptionPane.ERROR_MESSAGE);
            // Potentially disable UI components or exit
            return;
        }
        // Set table model to dynamic grid size from Field
        DefaultTableModel model = new DefaultTableModel(field.getRows(), field.getCols()) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // disable editing cells directly
            }
        };
        fieldTable.setModel(model);
        fieldTable.setRowHeight(60); // Increased row height for better display
        fieldTable.getTableHeader().setUI(null);
    }

    private void updateFieldTable() {
        Field field = game.getField();
        if (field == null) return; // Guard if field is somehow null

        DefaultTableModel model = (DefaultTableModel) fieldTable.getModel();
        // Ensure table dimensions match field dimensions
        if (model.getRowCount() != field.getRows() || model.getColumnCount() != field.getCols()) {
            initFieldTable(); // Re-initialize if dimensions mismatch (e.g., dynamic field size in future)
            model = (DefaultTableModel) fieldTable.getModel(); 
        }

        for (int i = 0; i < field.getRows(); i++) {
            for (int j = 0; j < field.getCols(); j++) {
                Plot plot = field.getPlot(i, j);
                if (plot != null) {
                    model.setValueAt(plot.getStatus(), i, j);
                } else {
                    model.setValueAt("[Error]", i, j); // Should not happen with current Field constructor
                }
            }
        }
    }

    private void performAction(String action) {
        int row = fieldTable.getSelectedRow();
        int col = fieldTable.getSelectedColumn();
        if (row == -1 || col == -1) {
            JOptionPane.showMessageDialog(this, "Please select a plot in the field table.");
            return;
        }

        Field currentField = game.getField();
        if (currentField == null || row >= currentField.getRows() || col >= currentField.getCols()) {
             JOptionPane.showMessageDialog(this, "Selected plot is out of bounds.", "Error", JOptionPane.ERROR_MESSAGE);
             return;
        }

        String plantType = ""; // Initialize plantType

        switch (action) {
            case "plant":
                Object selectedItem = plantTypeCombo.getSelectedItem();
                if (selectedItem == null) {
                    JOptionPane.showMessageDialog(this, "Please select a plant type.", "No Plant Type", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String selectedEmoji = selectedItem.toString();
                
                // Map emoji back to plant type string for game logic
                switch (selectedEmoji) {
                    case "🌾":
                        plantType = "Wheat";
                        break;
                    case "🌽":
                        plantType = "Corn";
                        break;
                    case "🍅":
                        plantType = "Tomato";
                        break;
                    default:
                        JOptionPane.showMessageDialog(this, "Unknown plant symbol selected.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                }

                if (!game.plantSeed(plantType, row, col)) {
                    Plot plot = game.getField().getPlot(row, col);
                    if (plot != null && !plot.isEmpty()) {
                         JOptionPane.showMessageDialog(this, "Plot ("+row+","+col+") is already occupied.", "Planting Failed", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                         JOptionPane.showMessageDialog(this, "Could not plant "+ plantType +" at ("+row+","+col+").", "Planting Failed", JOptionPane.ERROR_MESSAGE);
                    }
                }
                break;
            case "water":
                game.waterPlant(row, col);
                break;
            case "fertilize":
                game.fertilizePlant(row, col);
                break;
            case "harvest":
                game.harvestPlant(row, col);
                // After harvest, also update storage display if it's visible
                if (storageArea.isVisible() && !storageArea.getText().startsWith("Storage is empty")) { // A bit of a hack to check if it was shown
                    showStorage();
                }
                break;
            default:
                 JOptionPane.showMessageDialog(this, "Unknown action: " + action, "Error", JOptionPane.ERROR_MESSAGE);
                 return;
        }

        updateFieldTable();
    }

    private void showStorage() {
        storageArea.setText(game.getStorageSummary());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        plantTypeCombo = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        fieldTable = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        storageArea = new javax.swing.JTextArea();
        plantBtn = new javax.swing.JButton();
        waterBtn = new javax.swing.JButton();
        harvestBtn = new javax.swing.JButton();
        fertilizeBtn = new javax.swing.JButton();
        showStorageRoom = new javax.swing.JButton();
        Ladangku = new java.awt.Label();
        namaLabel = new javax.swing.JLabel();
        avatarLabel = new javax.swing.JLabel();
        jProgressBar = new javax.swing.JProgressBar();
        jLabel = new javax.swing.JLabel();
        waktuLabel = new javax.swing.JLabel();

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(168, 101, 35));

        plantTypeCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        fieldTable.setBackground(new java.awt.Color(0, 180, 0));
        fieldTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "", "", "", ""
            }
        ));
        fieldTable.setGridColor(new java.awt.Color(0, 0, 120));
        fieldTable.setInheritsPopupMenu(true);
        fieldTable.setRowHeight(30);
        jScrollPane1.setViewportView(fieldTable);

        storageArea.setColumns(20);
        storageArea.setRows(5);
        jScrollPane2.setViewportView(storageArea);

        plantBtn.setText("Tanam");
        plantBtn.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        plantBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                plantBtnActionPerformed(evt);
            }
        });

        waterBtn.setText("Siram");
        waterBtn.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        waterBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                waterBtnActionPerformed(evt);
            }
        });

        harvestBtn.setText("Panen");
        harvestBtn.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED, null, new java.awt.Color(102, 0, 0), null, null));
        harvestBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                harvestBtnActionPerformed(evt);
            }
        });

        fertilizeBtn.setText("Pupuk");
        fertilizeBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fertilizeBtnActionPerformed(evt);
            }
        });

        showStorageRoom.setText("Inventaris");
        showStorageRoom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                showStorageRoomActionPerformed(evt);
            }
        });

        Ladangku.setFont(new java.awt.Font("Dialog", 1, 24)); // NOI18N
        Ladangku.setText("Ladang-Ku");

        jLabel.setText("Cuaca");

        waktuLabel.setText("Timer");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(75, 75, 75)
                        .addComponent(jLabel)
                        .addGap(133, 133, 133)
                        .addComponent(waktuLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 537, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(avatarLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                        .addComponent(namaLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addComponent(plantTypeCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(showStorageRoom, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(plantBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(harvestBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(waterBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(fertilizeBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(51, 51, 51))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(Ladangku, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(Ladangku, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(namaLabel)
                                .addGap(33, 33, 33)
                                .addComponent(avatarLabel)
                                .addGap(36, 36, 36)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(plantTypeCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(showStorageRoom))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(plantBtn)
                                    .addComponent(harvestBtn))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(waterBtn)
                                    .addComponent(fertilizeBtn))
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel)
                            .addComponent(waktuLabel))))
                .addContainerGap(30, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void plantBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_plantBtnActionPerformed
        // TODO add your handling code here:
        performAction("plant");
    }//GEN-LAST:event_plantBtnActionPerformed

    private void harvestBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_harvestBtnActionPerformed
        // TODO add your handling code here:
        performAction("harvest");
    }//GEN-LAST:event_harvestBtnActionPerformed

    private void showStorageRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showStorageRoomActionPerformed
        // TODO add your handling code here:
        showStorage();
    }//GEN-LAST:event_showStorageRoomActionPerformed

    private void fertilizeBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fertilizeBtnActionPerformed
        // TODO add your handling code here:
        performAction("fertilize");
    }//GEN-LAST:event_fertilizeBtnActionPerformed

    private void waterBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_waterBtnActionPerformed
        // TODO add your handling code here:
        performAction("water");
    }//GEN-LAST:event_waterBtnActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Tubes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Tubes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Tubes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Tubes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            Tubes game = new Tubes("Guest", "avatar1"); // nama & avatar default
            game.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private java.awt.Label Ladangku;
    private javax.swing.JLabel avatarLabel;
    private javax.swing.JButton fertilizeBtn;
    private javax.swing.JTable fieldTable;
    private javax.swing.JButton harvestBtn;
    private javax.swing.JLabel jLabel;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JProgressBar jProgressBar;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel namaLabel;
    private javax.swing.JButton plantBtn;
    private javax.swing.JComboBox<String> plantTypeCombo;
    private javax.swing.JButton showStorageRoom;
    private javax.swing.JTextArea storageArea;
    private javax.swing.JLabel waktuLabel;
    private javax.swing.JButton waterBtn;
    // End of variables declaration//GEN-END:variables
}
