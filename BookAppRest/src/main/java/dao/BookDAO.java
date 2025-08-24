package dao;

import models.Book;

import java.io.BufferedReader;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    private Connection conn;
    private final String DB_URL = "jdbc:mysql://127.0.0.1:3306/books_db?user=root&password=";
    private final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    private void openConnection() {
        try {
            Class.forName(JDBC_DRIVER).getDeclaredConstructor().newInstance();
            conn = DriverManager.getConnection(DB_URL);
            System.out.println("✅ DB connection successful.");
        } catch (Exception e) {
            System.out.println("❌ DB connection failed: " + e.getMessage());
        }
    }

    private void closeConnection() {
        try {
            if (conn != null)
                conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books";
        openConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                books.add(new Book(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("date"),
                    rs.getString("genres"),
                    rs.getString("characters"),
                    rs.getString("synopsis")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
        return books;
    }

    public Book getBookById(int id) {
        Book book = null;
        String sql = "SELECT * FROM books WHERE id = ?";
        openConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                book = new Book(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("date"),
                    rs.getString("genres"),
                    rs.getString("characters"),
                    rs.getString("synopsis")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
        return book;
    }

    public List<Book> getBooksByTitle(String title) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ?";
        openConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + title + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                books.add(new Book(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("date"),
                    rs.getString("genres"),
                    rs.getString("characters"),
                    rs.getString("synopsis")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
        return books;
    }

    public boolean insertBook(Book book) {
        String sql = "INSERT INTO books (title, author, date, genres, characters, synopsis) VALUES (?, ?, ?, ?, ?, ?)";
        openConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getDate());
            stmt.setString(4, book.getGenres());
            stmt.setString(5, book.getCharacters());
            stmt.setString(6, book.getSynopsis());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
        return false;
    }

    public boolean updateBook(Book book) {
        String sql = "UPDATE books SET title=?, author=?, date=?, genres=?, characters=?, synopsis=? WHERE id=?";
        openConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getDate());
            stmt.setString(4, book.getGenres());
            stmt.setString(5, book.getCharacters());
            stmt.setString(6, book.getSynopsis());
            stmt.setInt(7, book.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
        return false;
    }

    public boolean deleteBook(int id) {
        String sql = "DELETE FROM books WHERE id = ?";
        openConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
        return false;
    }
    
    private Book parseXmlBook(BufferedReader reader) {
        try {
            StringBuilder xml = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                xml.append(line.trim());
            }

            String xmlStr = xml.toString();
            return new Book(
                extractXmlValue(xmlStr, "id"),
                extractXmlText(xmlStr, "title"),
                extractXmlText(xmlStr, "author"),
                extractXmlText(xmlStr, "date"),
                extractXmlText(xmlStr, "genres"),
                extractXmlText(xmlStr, "characters"),
                extractXmlText(xmlStr, "synopsis")
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private Book parseTextBook(BufferedReader reader) {
        try {
            String line = reader.readLine(); // Format: id,title,author,date,genres,characters,synopsis
            String[] parts = line.split(",", -1); // support empty fields
            return new Book(
                parts.length > 0 ? Integer.parseInt(parts[0]) : 0,
                parts.length > 1 ? parts[1] : "",
                parts.length > 2 ? parts[2] : "",
                parts.length > 3 ? parts[3] : "",
                parts.length > 4 ? parts[4] : "",
                parts.length > 5 ? parts[5] : "",
                parts.length > 6 ? parts[6] : ""
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String extractXmlText(String xml, String tag) {
        int start = xml.indexOf("<" + tag + ">") + tag.length() + 2;
        int end = xml.indexOf("</" + tag + ">");
        return (start > 0 && end > start) ? xml.substring(start, end).trim() : "";
    }

    private int extractXmlValue(String xml, String tag) {
        try {
            String value = extractXmlText(xml, tag);
            return value.isEmpty() ? 0 : Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }

}
