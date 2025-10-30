package ui;

import controller.TaskController;
import model.BookManager;
import java.awt.event.WindowEvent;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.logging.Logger;
import java.util.logging.Level;


// the class that will display you GUI



public class Main {
    public static void main(String[] args) {
        
    
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ex) {
       
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, "Error setting system Look and Feel", ex);
        }

       
        BookManager bookManager = new BookManager();

    
        TaskController controller = new TaskController(bookManager);

    
        java.awt.EventQueue.invokeLater(() -> {
            
          
            MainForm view = new MainForm(controller);
            
       
          
            controller.setView(view); 

      
            view.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    bookManager.saveBooks(); 
                    System.exit(0);
                }
            });

       
            view.setVisible(true);
        });
    }
}