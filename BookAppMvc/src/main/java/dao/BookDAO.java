package dao;

import models.Book;

import java.sql.*;
import java.util.ArrayList;

public class BookDAO {

    private Connection conn;
    private Statement stmt;

    // TODO: Update these values with your local DB credentials
    private final String DB_URL = "jdbc:mysql://127.0.0.1:3306/books_db?user=root&password=";


    // JDBC Driver
    private final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    private void openConnection(){
        try {
            Class.forName(JDBC_DRIVER).getDeclaredConstructor().newInstance();
            conn = DriverManager.getConnection(DB_URL);
            stmt = conn.createStatement();
            System.out.println("✅ DB connection successful.");
        } catch (Exception e) {
        	System.out.println("❌ DB connection failed: " + e.getMessage());
        }
    }

    // Close connection
    private void closeConnection() {
        try {
            if (conn != null)
                conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Convert a row from ResultSet into a Book object
    private Book extractBook(ResultSet rs) throws SQLException {
        return new Book(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("date"),
                rs.getString("genres"),
                rs.getString("characters"),
                rs.getString("synopsis")
        );
    }

    // ✅ Get all books from the database
    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> books = new ArrayList<>();
        openConnection();

        String sql = "SELECT * FROM books ORDER BY id DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                books.add(extractBook(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        closeConnection();
        return books;
    }

    // ✅ Insert a new book
    public void insertBook(Book b) {
        openConnection();

        String sql = "INSERT INTO books (title, author, date, genres, characters, synopsis) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getDate());
            ps.setString(4, b.getGenres());
            ps.setString(5, b.getCharacters());
            ps.setString(6, b.getSynopsis());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        closeConnection();
    }

    // 🔍 (Optional) Get a single book by ID
    public Book getBookById(int id) {
        Book book = null;
        openConnection();

        String sql = "SELECT * FROM books WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                book = extractBook(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        closeConnection();
        return book;
    }
    public void deleteBook(int id) {
        try {
            openConnection();
            String sql = "DELETE FROM books WHERE id=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            closeConnection();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void updateBook(Book book) {
        openConnection();
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE books SET title=?, author=?, date=?, genres=?, characters=?, synopsis=? WHERE id=?");
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getDate());
            ps.setString(4, book.getGenres());
            ps.setString(5, book.getCharacters());
            ps.setString(6, book.getSynopsis());
            ps.setInt(7, book.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
    }

}
