package model;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import util.IdGenerator;


//the manager of all books
//this is where all the added,updated, deleting or finding book is managed
//to make sure all the collected book are stocked correctly


public class BookManager {
    private static final String FILE_NAME = "library_checkout.ser"; //this will be te name of the file where all books are saved. .ser mean java serialization
    private HashMap<String, Book> books; // porpuse is to easily find or delete the book by using the barcode(string) as the key

    public BookManager() {
        books = new HashMap<>(); 
        loadBooks(); 
    }

    public void addBook(Book book) { // to make unique barcode to add on collection
        if (book == null) {
            return;
        }

       
        String dateString = book.getDateBorrowed();
        int year = LocalDate.now().getYear(); 

        try {
            String[] parts = dateString.split("/");
            if (parts.length == 3) {
                year = Integer.parseInt(parts[2]);
            }
        } catch (Exception e) {
            Logger.getLogger(BookManager.class.getName()).log(Level.WARNING, "Could not parse year from dateBorrowed, using current year.", e);
        }

        String barcode = IdGenerator.generateNewBarcode(year);
        while (books.containsKey(barcode)) {
            barcode = IdGenerator.generateNewBarcode(year);
        }
        
        book.setBarcode(barcode);
        books.put(barcode, book);
    }
    
    public Book deleteTask(String barcode){  // delete a book using the barcode
        return books.remove(barcode); 
    }

    public Book findBook(String barcode) { //find the book using barcode
        return books.get(barcode);
    }
    
    public HashMap<String, Book> findAll(){  
        return books;
    }
    
 
    public boolean updateBook(Book updatedBook) {
        if (books.containsKey(updatedBook.getBarcode())) {
            books.put(updatedBook.getBarcode(), updatedBook);
            return true;
        }
        return false;
    }

    public void setBook(Book book){
        books.replace(book.getBarcode(), book);
    }
    
    
    
    
    //savebooks is important because they make sure that the books are save in the file if error occured 
    //loadbook is important because this is the reader of the file 
    
    
    
    public void loadBooks(){
        try(FileInputStream fis = new FileInputStream(this.FILE_NAME);
            ObjectInputStream ois = new ObjectInputStream(fis)){
            
            Object readObj = ois.readObject();
            this.books = (HashMap<String, Book>) readObj;
            
        } catch (IOException | ClassNotFoundException e) {
            if (!e.getMessage().contains("No such file")) {
                Logger.getLogger(BookManager.class.getName()).log(Level.SEVERE, "Error loading books.", e);
            }
        }
    }
    
    public int saveBooks(){
        int errorCode = 0;
        try(FileOutputStream fos = new FileOutputStream(this.FILE_NAME);
            ObjectOutputStream oos = new ObjectOutputStream(fos)){
            
            oos.writeObject(books);  
            
        }catch(IOException e){
            errorCode = 1;
            Logger.getLogger(BookManager.class.getName()).log(Level.SEVERE, "Error saving books.", e);
        }
        return errorCode;
    }
}