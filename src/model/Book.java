package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

//this class act as the model or data structure for a single book entry in the library system
// to hold all the connected data field of a book and give method to acces and change those field
//serializable is to cover the the book into stream of bytes that is important for saving and load to a file
//











public class Book implements Serializable {
    
    private String barcode;                                 //this are the  data field
    private String description;
    private String dateBorrowed;
    private String dueDate;
    private String status;
    private static final long serialVersionUID = 1L;
    
    public Book() {
        this.status = "Barrowed"; // default the statutus of book by barrowed
        this.dateBorrowed = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); //automatically get the get the current date and 
                                                                                               // convert to string formay day/month/year
    }

    public String getBarcode() {
        return barcode;
    }
    public void setBarcode(String barcode){ 
       this.barcode = barcode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDateBorrowed() {
        return dateBorrowed;
    }

  
    public void setDateBorrowed(String dateBorrowed) {
        this.dateBorrowed = dateBorrowed;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Book{" +
                "barcode='" + barcode + '\'' +
                ", description='" + description + '\'' +
                ", dateBorrowed=" + dateBorrowed +
                ", dueDate=" + dueDate +
                ", status='" + status + '\'' +
                '}';
    }
}