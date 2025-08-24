package Controllers;

import java.io.IOException;
import java.util.ArrayList;
import javax.servlet.*;
import javax.servlet.http.*;
import models.Book;
import dao.BookDAO;

public class BookManagerServlet extends HttpServlet {

    private BookDAO dao;

    @Override
    public void init() {
        dao = new BookDAO();
    }
    private boolean isValid(Book book) {
        return book.getTitle() != null && !book.getTitle().trim().isEmpty()
            && book.getAuthor() != null && !book.getAuthor().trim().isEmpty()
            && book.getDate() != null && book.getDate().matches("\\d{4}")
            && book.getGenres() != null && !book.getGenres().trim().isEmpty()
            && book.getCharacters() != null && book.getCharacters().length() >= 5
            && book.getSynopsis() != null && book.getSynopsis().length() >= 10;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
    	
    	 String action = request.getParameter("action");
    	
    	if ("edit".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            BookDAO dao = new BookDAO();
            Book book = dao.getBookById(id);  // You must implement this method in BookDAO
            request.setAttribute("editBook", book);
        }

        ArrayList<Book> books = dao.getAllBooks(); // fetch all books
        request.setAttribute("books", books); // set to request
        RequestDispatcher dispatcher = request.getRequestDispatcher("bookManager.jsp");
        dispatcher.forward(request, response); // forward to JSP
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("delete".equals(action)) {
            int bookId = Integer.parseInt(request.getParameter("id"));
            new BookDAO().deleteBook(bookId);
            response.sendRedirect("bookManager");
        } else if ("edit".equals(action)) {
            int bookId = Integer.parseInt(request.getParameter("id"));
            BookDAO dao = new BookDAO();
            Book book = dao.getBookById(bookId);
            request.setAttribute("editBook", book);

            ArrayList<Book> books = dao.getAllBooks();
            request.setAttribute("books", books);

            RequestDispatcher rd = request.getRequestDispatcher("/bookManager.jsp");
            rd.forward(request, response);
        } else if ("update".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Book book = new Book(
                id,
                request.getParameter("title"),
                request.getParameter("author"),
                request.getParameter("date"),
                request.getParameter("genres"),
                request.getParameter("characters"),
                request.getParameter("synopsis")
            );
            if (!isValid(book)) {
                request.setAttribute("error", "Please fill out the form correctly.");
                request.setAttribute("editBook", book);
                request.getRequestDispatcher("/bookManager.jsp").forward(request, response);
                return;
            }
            new BookDAO().updateBook(book);
            response.sendRedirect("bookManager");
        } else {
            // Add book
            Book book = new Book(
                0,
                request.getParameter("title"),
                request.getParameter("author"),
                request.getParameter("date"),
                request.getParameter("genres"),
                request.getParameter("characters"),
                request.getParameter("synopsis")
            );
            if (!isValid(book)) {
                request.setAttribute("error", "Please fill out the form correctly.");
                request.setAttribute("editBook", book);
                request.getRequestDispatcher("/bookManager.jsp").forward(request, response);
                return;
            }
            new BookDAO().insertBook(book);
            response.sendRedirect("bookManager");
        }
    }




}
