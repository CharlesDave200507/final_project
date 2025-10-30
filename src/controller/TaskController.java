package controller;


import java.util.ArrayList;
import java.util.Collection;
import java.time.LocalDate;
import java.util.List;
import model.Book;
import model.BookManager;
import ui.MainForm;

//this class act as the controkker of MVC(model view controller)
//main purpose is to manage the GUI, data management(bookmanager) and collection of object
//-recieved command from user to add or delete
//implements roles
//commanding bookmanager to get or change data
//commanding mainform to update the display
//this handle CRUD



 
public class TaskController {
    private final BookManager model;                    //link for data storage/bookmanager-----purpose is to read,save,delete or update the data
    private MainForm view;                              //link for user interface------- purpose is to call refreshBookList() if data change 

    public TaskController(BookManager model) {          //started the controller by getting the instance of book manager
        this.model = model;
    }


    public void setView(MainForm view) {                //building connection back to the user interface
        this.view = view;
    }
        
    public void handleAddBook(String description, String dueDate){  //tomake new data and save it
    if (description.trim().isEmpty() || dueDate.trim().isEmpty()){  //1st: make sure that description and duedate are empty
    return;
        }
    Book book = new Book();                                         //2nd:make new data
    book.setDescription(description);
    book.setDueDate(dueDate);
  
    this.model.addBook(book);  //call this two to store data
    this.model.saveBooks();
    
    if (this.view != null){
    this.view.refreshBookList();    //call this to show updated list of data
    }
    }  
    public boolean handleDeleteTask(String barcode){   //will look and delete a data using the barcode
       
        Book book = this.model.deleteTask(barcode);     //1st:call this, if succesful..
        if (book != null){
        this.model.saveBooks();                         //call this to save the change of data 
            System.out.println("Deleted Book: " + book);
            if (view != null) {
                this.view.refreshBookList();            //this, for refrehsing the interface
            }
            return true;
        }else{
            System.out.println("Book not found");
            return  false;                              //return true or false if the book is found and deleted
        }
    }
    public boolean handleUpdateTask(String barcode, String description, String duedate,String status){   //to change the deatails of book using barcode
        if (description.trim().isEmpty()|| duedate.trim().isEmpty()|| status.trim().isEmpty()) {            //1st: make sure no field is empty or else return false
            return false;
        }
        Book book = this.model.findBook(barcode);    //2nd:call this to get current object
        if (book == null) {
            return false;
        }
        book.setDescription(description);           //3rd: update the description, duedate, status of data
        book.setDueDate(duedate);
        book.setStatus(status);
  
        boolean updated = this.model.updateBook(book); //4th: to update and save data
        
        if (updated) {
            this.model.saveBooks();
        
            if (this.view != null) {
                this.view.refreshBookList();
            }
            return true;
        }
        return false;
    }
    public List<Book> getAllBook(){     //to get all books in the model(book class)
    Collection<Book> booksFromMap = this.model.findAll().values();  //1st: to get all book from hashmap of bookmanager
    ArrayList<Book> bookList = new ArrayList<>(booksFromMap);       //2nd: conver data to arraylist to easily show the swings like Jtable from mainform
    return bookList;
    }
    
   public Book getBookDetails(String barcode){ //get one book only by using barcode
   return this.model.findBook(barcode);     //return the object
   } 
}