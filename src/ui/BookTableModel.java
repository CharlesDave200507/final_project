
package ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.Book;


//this important for the jtable
//porpuse is to organize  the data of book to show it on jtable

public class BookTableModel extends AbstractTableModel {
    private List<Book> books;   //list of data----- all the books that is loaded from bookmanager
    private final String[] COLUMN_NAMES = {"Book Barcode", "Description", "Date Borrowed", "Due Date", "Status"};  // the header of jtable
    
    public BookTableModel() {   //making the book into one empty array
        this.books = new ArrayList<>();
    }

    public Book getBookAt(int row) { 
        return books.get(row);
    }

    @Override
    public int getRowCount() {
        return this.books.size();
    }

    @Override
    public int getColumnCount() {
        return this.COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) { //this will state what specific data, will be on the rows
        Book book = books.get(rowIndex);
        return switch (columnIndex) {
            case 0 ->  book.getBarcode();
            case 1 ->  book.getDescription();
            case 2 -> book.getDateBorrowed();
            case 3 -> book.getDueDate();
            case 4 ->  book.getStatus();
            default ->  null;
        };
    }
   
    public void setBooks(List<Book> books){ //use by task controller by using the mainform
        this.books = books;
        fireTableDataChanged();
    }
    
    public String getBarcode(int rowIndex){ // to get the barcode faster in a particular row. important for update and delete
        return books.get(rowIndex).getBarcode();
    }
}