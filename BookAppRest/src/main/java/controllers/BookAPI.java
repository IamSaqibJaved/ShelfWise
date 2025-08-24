package controllers;

import com.google.gson.Gson;
import dao.BookDAO;
import models.Book;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.util.*;

public class BookAPI extends HttpServlet {
    private BookDAO bookDAO;
    private Gson gson;

    @Override
    public void init() {
        bookDAO = new BookDAO();
        gson = new Gson();
    }

    private String getFormat(HttpServletRequest request) {
        String format = request.getParameter("format");
        return format != null ? format.toLowerCase() : "json";
    }

    private void writeResponse(HttpServletResponse response, String format, List<Book> books) throws IOException {
        PrintWriter out = response.getWriter();

        switch (format) {
            case "json":
                response.setContentType("application/json");
                out.print(gson.toJson(books));
                break;

            case "text":
                response.setContentType("text/plain");
                for (Book b : books) {
                    out.println(toCSV(b.getId(), b.getTitle(), b.getAuthor(), b.getDate(),
                            b.getGenres(), b.getCharacters(), b.getSynopsis()));
                }
                break;

            case "xml":
                response.setContentType("application/xml");
                out.println("<books>");
                for (Book b : books) {
                    out.println("  <book>");
                    out.println("    <id>" + b.getId() + "</id>");
                    out.println("    <title>" + escapeXml(b.getTitle()) + "</title>");
                    out.println("    <author>" + escapeXml(b.getAuthor()) + "</author>");
                    out.println("    <date>" + escapeXml(b.getDate()) + "</date>");
                    out.println("    <genres>" + escapeXml(b.getGenres()) + "</genres>");
                    out.println("    <characters>" + escapeXml(b.getCharacters()) + "</characters>");
                    out.println("    <synopsis>" + escapeXml(b.getSynopsis()) + "</synopsis>");
                    out.println("  </book>");
                }
                out.println("</books>");
                break;
        }

        out.flush();
    }

    private void writeSingleBookResponse(HttpServletResponse response, String format, Book b) throws IOException {
        PrintWriter out = response.getWriter();

        switch (format) {
            case "json":
                response.setContentType("application/json");
                out.print(gson.toJson(b));
                break;

            case "text":
                response.setContentType("text/plain");
                if (b != null) {
                    out.println(toCSV(b.getId(), b.getTitle(), b.getAuthor(), b.getDate(),
                            b.getGenres(), b.getCharacters(), b.getSynopsis()));
                } else {
                    out.print("Book not found");
                }
                break;

            case "xml":
                response.setContentType("application/xml");
                if (b != null) {
                    out.println("<book>");
                    out.println("  <id>" + b.getId() + "</id>");
                    out.println("  <title>" + escapeXml(b.getTitle()) + "</title>");
                    out.println("  <author>" + escapeXml(b.getAuthor()) + "</author>");
                    out.println("  <date>" + escapeXml(b.getDate()) + "</date>");
                    out.println("  <genres>" + escapeXml(b.getGenres()) + "</genres>");
                    out.println("  <characters>" + escapeXml(b.getCharacters()) + "</characters>");
                    out.println("  <synopsis>" + escapeXml(b.getSynopsis()) + "</synopsis>");
                    out.println("</book>");
                } else {
                    out.println("<message>Book not found</message>");
                }
                break;
        }

        out.flush();
    }

    private void writeMessage(HttpServletResponse response, String format, boolean success, String successMsg, String errorMsg) throws IOException {
        PrintWriter out = response.getWriter();

        switch (format) {
            case "json":
                response.setContentType("application/json");
                Map<String, String> jsonMsg = new HashMap<>();
                jsonMsg.put("message", success ? successMsg : errorMsg);
                out.print(gson.toJson(jsonMsg));
                break;

            case "text":
                response.setContentType("text/plain");
                out.print(success ? successMsg : errorMsg);
                break;

            case "xml":
                response.setContentType("application/xml");
                out.println("<message>" + (success ? successMsg : errorMsg) + "</message>");
                break;
        }

        out.flush();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idParam = request.getParameter("id");
        String titleParam = request.getParameter("title");
        String format = getFormat(request);

        if (idParam != null) {
            Book book = bookDAO.getBookById(Integer.parseInt(idParam));
            writeSingleBookResponse(response, format, book);
        } else if (titleParam != null) {
            writeResponse(response, format, bookDAO.getBooksByTitle(titleParam));
        } else {
            writeResponse(response, format, bookDAO.getAllBooks());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String format = getFormat(request);
        Book book = parseBookFromBody(request);
        boolean success = isValidBook(book) && bookDAO.insertBook(book);
        writeMessage(response, format, success, "Book added", "Error adding book");
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String format = getFormat(request);
        Book book = parseBookFromBody(request);
        boolean success = isValidBook(book) && bookDAO.updateBook(book);
        writeMessage(response, format, success, "Book updated", "Error updating book");
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String format = getFormat(request);
        int id = Integer.parseInt(request.getParameter("id"));
        boolean success = bookDAO.deleteBook(id);
        writeMessage(response, format, success, "Book deleted", "Error deleting book");
    }

    private Book parseBookFromBody(HttpServletRequest request) throws IOException {
        String contentType = request.getContentType();
        BufferedReader reader = request.getReader();
        StringBuilder bodyBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            bodyBuilder.append(line);
        }
        String body = bodyBuilder.toString();

        try {
            if (contentType.contains("application/json")) {
                return gson.fromJson(body, Book.class);
            } else if (contentType.contains("application/xml")) {
                return parseXMLToBook(body);
            } else if (contentType.contains("text/plain")) {
                return parseTextToBook(body);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private Book parseXMLToBook(String xml) {
        try {
            String idText = getValue(xml, "id");
            int id = (idText == null || idText.isEmpty()) ? 0 : Integer.parseInt(idText);

            return new Book(
                    id,
                    getValue(xml, "title"),
                    getValue(xml, "author"),
                    getValue(xml, "date"),
                    getValue(xml, "genres"),
                    getValue(xml, "characters"),
                    getValue(xml, "synopsis")
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    private String getValue(String xml, String tag) {
        int start = xml.indexOf("<" + tag + ">");
        int end = xml.indexOf("</" + tag + ">");
        if (start != -1 && end != -1) {
            return xml.substring(start + tag.length() + 2, end).trim();
        }
        return "";
    }

    private Book parseTextToBook(String body) {
        String[] parts = parseCSVLine(body);
        if (parts.length == 7) {
            try {
                return new Book(
                        Integer.parseInt(parts[0]),
                        parts[1],
                        parts[2],
                        parts[3],
                        parts[4],
                        parts[5],
                        parts[6]
                );
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    private String escapeXml(String value) {
        if (value == null) return "";
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private boolean isValidBook(Book book) {
        if (book == null) return false;
        if (book.getTitle() == null || book.getTitle().length() > 100) return false;
        if (book.getAuthor() != null && book.getAuthor().length() > 100) return false;
        if (book.getDate() != null && !book.getDate().matches("\\d{4}")) {
            System.out.println("Invalid date: " + book.getDate());
            return false;
        }
        if (book.getGenres() != null && book.getGenres().length() > 200) return false;
        if (book.getCharacters() != null && book.getCharacters().length() > 500) return false;
        if (book.getSynopsis() == null || book.getSynopsis().length() > 1000) return false;
        return true;
    }


    private String toCSV(Object... values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            String val = String.valueOf(values[i]);
            if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
                val = "\"" + val.replace("\"", "\"\"") + "\"";
            }
            sb.append(val);
            if (i < values.length - 1) sb.append(",");
        }
        return sb.toString();
    }

    private String[] parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '\"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                        current.append('\"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '\"') {
                    inQuotes = true;
                } else if (c == ',') {
                    result.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        result.add(current.toString());
        return result.toArray(new String[0]);
    }
    
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String methodOverride = request.getParameter("_method");
        if (methodOverride != null) {
            switch (methodOverride.toUpperCase()) {
                case "PUT":
                    doPut(request, response);
                    return;
                case "DELETE":
                    doDelete(request, response);
                    return;
            }
        }
        super.service(request, response);
    }

}