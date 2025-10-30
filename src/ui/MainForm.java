package ui;

import controller.TaskController;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableColumnModel; 
import model.Book;

public class MainForm extends javax.swing.JFrame {
    
    private final TaskController controller;
    private BookTableModel tableModel;
    
    private String selectedBookBarcode;
    private String saveMode; 
    
  
    public MainForm(TaskController controller) {
        this.controller = controller;
        this.tableModel = new BookTableModel();
        
        initComponents();  //auto-generated code para sa GUI drawing
        
        setUpDefaultDisplay(); //para ihanda ang for
        setupBookListTable();
        setUpRowSelectionListener();
                
        refreshBookList(); // to show all the saved books
    }
    
  
    private void setUpDefaultDisplay(){ //Linisin ang form at itakda ang default state nito (Add Mode).
       
        this.jcbStatus.setVisible(false);
        this.jlblDateBorrowed.setVisible(false);
        this.jTextField2.setVisible(false);
        
     
        this.jTextField2.setText("");
        this.jtfDescription.setText("");
        this.jTextField3.setText("");
        
       
        this.btnDelete.setEnabled(false);
        this.btnSave.setLabel("Save");
        this.saveMode = "ADD";
        this.jtBookList.clearSelection();
    }
    
    private void setupBookListTable() { 
        jtBookList.setModel(tableModel);
        
        jtBookList.getTableHeader().setReorderingAllowed(false);
        jtBookList.setAutoCreateColumnsFromModel(true);
        
        setupTableColumnWidths();
    }
    
    public void refreshBookList(){  //Kunin ang pinakabagong listahan ng aklat mula sa Controller at i-display ito sa JTable.
        String savedSelectedBarcode = this.selectedBookBarcode;
        
        List<Book> books = controller.getAllBook();
        this.tableModel.setBooks(books);
        
      
        if (savedSelectedBarcode != null) {
            int newModelRow = -1;
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (savedSelectedBarcode.equals(tableModel.getBarcode(i))) {
                    newModelRow = i;
                    break;
                }
            }
            if (newModelRow != -1) {
                int newTableRow = jtBookList.convertRowIndexToView(newModelRow);
                jtBookList.setRowSelectionInterval(newTableRow, newTableRow);
            } else {
                this.selectedBookBarcode = null;
                setUpDefaultDisplay();
            }
        }
    }
    
   
    private void setupTableColumnWidths(){
        TableColumnModel columnModel = jtBookList.getColumnModel();
        
        if (columnModel.getColumnCount() < 5) return;

          jtBookList.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
       

        
        columnModel.getColumn(0).setMinWidth(90);
        columnModel.getColumn(0).setPreferredWidth(90);
        columnModel.getColumn(0).setMaxWidth(90); 

        columnModel.getColumn(1).setMinWidth(100);
        columnModel.getColumn(1).setPreferredWidth(300); 
        
        columnModel.getColumn(2).setMinWidth(90);
        columnModel.getColumn(2).setPreferredWidth(90);
        columnModel.getColumn(2).setMaxWidth(90); 

      
        columnModel.getColumn(3).setMinWidth(90);
        columnModel.getColumn(3).setPreferredWidth(90);
        columnModel.getColumn(3).setMaxWidth(90); 

       
        columnModel.getColumn(4).setMinWidth(70);
        columnModel.getColumn(4).setPreferredWidth(70);
        columnModel.getColumn(4).setMaxWidth(70);
       
     
      
      
    }
    
    private void setUpRowSelectionListener(){ //Tiyakin na kapag nag-click ang user sa isang row sa table, lalabas ang detalye ng aklat sa input form.
        jtBookList.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedRow = jtBookList.getSelectedRow();
                    if (selectedRow != -1) {
                        int modelRow = jtBookList.convertRowIndexToModel(selectedRow);
                        String barcode = tableModel.getBarcode(modelRow);
                        Book selectedBook = controller.getBookDetails(barcode);
                        
                        if (selectedBook != null && selectedBook.getBarcode() != null) {
                            displaySelectedBook(selectedBook);
                        } else {
                            jtBookList.clearSelection();
                        }
                    } else {
                        setUpDefaultDisplay();
                    }
                }
            }
        });
    }
    
 
    
    private void displaySelectedBook(Book book){  //Punan ang lahat ng input field ng detalye ng napiling aklat.
        this.jtfDescription.setText(book.getDescription());
        this.jTextField3.setText(book.getDueDate());
        this.selectedBookBarcode = book.getBarcode();
        
        for (int i = 0; i < jcbStatus.getItemCount(); i++) {
            if (jcbStatus.getItemAt(i).equals(book.getStatus())) {
                this.jcbStatus.setSelectedIndex(i);
                break;
            }
        }
        
        this.jTextField2.setText(book.getDateBorrowed());
        
        
        this.jcbStatus.setVisible(true);
        this.jlblDateBorrowed.setVisible(true);
        this.jTextField2.setVisible(true);
        
     
        this.btnDelete.setEnabled(true);
        this.btnSave.setLabel("Update");
        this.saveMode = "UPDATE";
        System.out.println("SaveMode: "+ saveMode);
    }
    

    
    private void addBookOrUpdate(){
        String desc = this.jtfDescription.getText().trim();
        String dueDate = this.jTextField3.getText().trim();
        String status = (String) this.jcbStatus.getSelectedItem();
        boolean success = false;
        
        if (desc.isEmpty() || dueDate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Description and Due Date are required", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (this.saveMode.equalsIgnoreCase("ADD")) {
            controller.handleAddBook(desc, dueDate);
            success = true;
            JOptionPane.showMessageDialog(this, "Book successfully added", "Add Book", JOptionPane.INFORMATION_MESSAGE);
            
        } else if(this.saveMode.equalsIgnoreCase("UPDATE")){
            String barcode = this.selectedBookBarcode;
            
            if (status == null || status.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Status is required for update", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            boolean res = controller.handleUpdateTask(barcode, desc, dueDate, status);
            
            if (res) {
                JOptionPane.showMessageDialog(this, "Book successfully updated", "Update Book", JOptionPane.INFORMATION_MESSAGE);
                success = true;
            } else {
                JOptionPane.showMessageDialog(this, "An error occurred while updating book", "Update Book", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        if (success) {
            this.selectedBookBarcode = null;
            setUpDefaultDisplay();
            refreshBookList();
        }
    }
        
    private void deleteBook(){
        if (this.selectedBookBarcode != null) {
            int confirmDeletion = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this Book (Barcode: " + this.selectedBookBarcode + ")? This cannot be undone.",
                "Confirm Book Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirmDeletion == JOptionPane.YES_OPTION) {
                boolean success = controller.handleDeleteTask(this.selectedBookBarcode);
                
                if (success) {
                    JOptionPane.showMessageDialog(this, "Book successfully deleted", "Book Deletion", JOptionPane.INFORMATION_MESSAGE);
                    this.selectedBookBarcode = null;
                    setUpDefaultDisplay();
                    refreshBookList();
                } else {
                    JOptionPane.showMessageDialog(this, "An error occurred while deleting the book", "Book Deletion", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }    @SuppressWarnings("unchecked")
   
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jtfDateBorrowed = new javax.swing.JLabel();
        jtfDueDate = new javax.swing.JLabel();
        jlblDateBorrowed = new javax.swing.JLabel();
        jtfDescription = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jcbStatus = new javax.swing.JComboBox<>();
        btnSave = new java.awt.Button();
        btnDelete = new java.awt.Button();
        jScrollPane1 = new javax.swing.JScrollPane();
        jtBookList = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Final Project");
        setBackground(new java.awt.Color(153, 153, 153));
        setResizable(false);

        jPanel3.setBackground(new java.awt.Color(0, 153, 0));

        jPanel1.setBackground(new java.awt.Color(204, 204, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true), "Book Info", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Sylfaen", 1, 12), new java.awt.Color(0, 153, 0))); // NOI18N
        jPanel1.setName(""); // NOI18N
        jPanel1.setPreferredSize(new java.awt.Dimension(450, 150));

        jtfDateBorrowed.setBackground(new java.awt.Color(255, 255, 255));
        jtfDateBorrowed.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jtfDateBorrowed.setForeground(new java.awt.Color(33, 47, 61));
        jtfDateBorrowed.setText("Book Title");

        jtfDueDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jtfDueDate.setForeground(new java.awt.Color(33, 47, 61));
        jtfDueDate.setText("Due Date");

        jlblDateBorrowed.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jlblDateBorrowed.setForeground(new java.awt.Color(33, 47, 61));
        jlblDateBorrowed.setText("Date Barrowed");

        jtfDescription.setBackground(new java.awt.Color(229, 232, 232));
        jtfDescription.setPreferredSize(new java.awt.Dimension(100, 150));
        jtfDescription.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jtfDescriptionActionPerformed(evt);
            }
        });

        jTextField2.setEditable(false);
        jTextField2.setBackground(new java.awt.Color(229, 232, 232));
        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });

        jTextField3.setBackground(new java.awt.Color(229, 232, 232));
        jTextField3.setToolTipText("");
        jTextField3.setActionCommand("<Not Set>");
        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jtfDateBorrowed)
                    .addComponent(jtfDueDate)
                    .addComponent(jlblDateBorrowed)
                    .addComponent(jTextField2)
                    .addComponent(jtfDescription, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                    .addComponent(jTextField3))
                .addContainerGap(42, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jtfDateBorrowed)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jtfDescription, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jlblDateBorrowed)
                .addGap(0, 0, 0)
                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addComponent(jtfDueDate)
                .addGap(0, 0, 0)
                .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(7, 7, 7))
        );

        jLabel1.setFont(new java.awt.Font("Sylfaen", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(102, 204, 0));
        jLabel1.setText("Library Checkout System ");

        jcbStatus.setBackground(new java.awt.Color(255, 204, 102));
        jcbStatus.setFont(new java.awt.Font("Sylfaen", 1, 14)); // NOI18N
        jcbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Barrowed", "Returned", "Overdue" }));
        jcbStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbStatusActionPerformed(evt);
            }
        });

        btnSave.setBackground(new java.awt.Color(26, 188, 156));
        btnSave.setFont(new java.awt.Font("Century Schoolbook", 1, 14)); // NOI18N
        btnSave.setLabel("Save");
        btnSave.setName(""); // NOI18N
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });

        btnDelete.setBackground(new java.awt.Color(255, 0, 0));
        btnDelete.setFont(new java.awt.Font("DialogInput", 1, 14)); // NOI18N
        btnDelete.setLabel("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        jtBookList.setBackground(new java.awt.Color(204, 204, 255));
        jtBookList.setFont(new java.awt.Font("Serif", 1, 12)); // NOI18N
        jtBookList.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Barcode", "Description", "Date Barrowed", "Due Date", "Status"
            }
        ));
        jtBookList.setMinimumSize(new java.awt.Dimension(75, 10));
        jtBookList.setPreferredSize(new java.awt.Dimension(360, 130));
        jtBookList.setSelectionBackground(new java.awt.Color(0, 153, 0));
        jScrollPane1.setViewportView(jtBookList);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(476, 476, 476)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jcbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 561, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(144, 144, 144))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jcbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(31, 31, 31)
                        .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(28, 28, 28)
                        .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 209, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jtfDescriptionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jtfDescriptionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jtfDescriptionActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jcbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbStatusActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        addBookOrUpdate();       
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
            deleteBook();      
    }//GEN-LAST:event_btnDeleteActionPerformed



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private java.awt.Button btnDelete;
    private java.awt.Button btnSave;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JComboBox<String> jcbStatus;
    private javax.swing.JLabel jlblDateBorrowed;
    private javax.swing.JTable jtBookList;
    private javax.swing.JLabel jtfDateBorrowed;
    private javax.swing.JTextField jtfDescription;
    private javax.swing.JLabel jtfDueDate;
    // End of variables declaration//GEN-END:variables
}
