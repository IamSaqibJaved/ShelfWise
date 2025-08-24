<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.*, models.Book" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Book Manager</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background-color: #f0f2f5;
            margin: 0;
        }

        header {
            background-color: #4a90e2;
            color: #fff;
            text-align: center;
            padding: 30px 0;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
        }

        h1 {
            margin: 0;
            font-size: 2em;
        }

        h2 {
            margin-top: 40px;
            text-align: center;
            color: #333;
        }

        .form1 {
            width: 80%;
            max-width: 800px;
            margin: 30px auto;
            background-color: #fff;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 5px 15px rgba(0,0,0,0.05);
        }

        form p {
            margin-bottom: 20px;
        }

        form label {
            font-weight: bold;
            display: block;
            margin-bottom: 6px;
            color: #555;
        }

        .form-field {
            width: 95%;
            padding: 10px 12px;
            border: 1px solid #ccc;
            border-radius: 6px;
            font-size: 15px;
        }

        .form-field:focus {
            outline: none;
            border-color: #4a90e2;
            box-shadow: 0 0 3px #4a90e2;
        }

        form input[type="submit"] {
            background-color: #4a90e2;
            color: white;
            border: none;
            padding: 12px 20px;
            border-radius: 6px;
            font-size: 16px;
            cursor: pointer;
            transition: background-color 0.3s ease;
        }

        form input[type="submit"]:hover {
            background-color: #357abd;
        }

        table {
            width: 95%;
            margin: 30px auto;
            border-collapse: collapse;
            background-color: #fff;
            box-shadow: 0 5px 15px rgba(0,0,0,0.05);
            border-radius: 8px;
            overflow: hidden;
        }

        th, td {
            padding: 14px 16px;
            text-align: left;
            border-bottom: 1px solid #eee;
        }

        th {
            background-color: #4a90e2;
            color: white;
            font-weight: 600;
        }

        tr:hover {
            background-color: #f1f7fd;
        }

        .no-data {
            text-align: center;
            color: #999;
            padding: 20px;
        }

        .actions form {
            display: inline-block;
            margin-right: 6px;
            padding: 20px;
        }

        .edit-btn, .delete-btn {
            padding: 6px 12px;
            font-size: 14px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            transition: background-color 0.3s ease;
            color: white;
        }

        .edit-btn {
            background-color: #ffc107;
        }

        .edit-btn:hover {
            background-color: #e0a800;
        }

        .delete-btn {
            background-color: #dc3545;
        }

        .delete-btn:hover {
            background-color: #c82333;
        }

        .center {
            text-align: center;
        }
    </style>
</head>
<body>

<header>
    <h1>📚 Book Manager</h1>
</header>

<%
    Book editBook = (Book) request.getAttribute("editBook");
    boolean isEditing = (editBook != null);
%>

<h2><%= isEditing ? "Update Book" : "Add a New Book" %></h2>
<form class="form1" method="post" action="bookManager">
    <% if (isEditing) { %>
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="id" value="<%= editBook.getId() %>">
    <% } %>
    <p>
        <label>Title:</label>
        <input type="text" name="title" class="form-field" required minlength="2" maxlength="100" value="<%= isEditing ? editBook.getTitle() : "" %>">
    </p>
    <p>
        <label>Author:</label>
        <input type="text" name="author" class="form-field" required pattern="[A-Za-z\s]+" title="Only letters and spaces allowed" value="<%= isEditing ? editBook.getAuthor() : "" %>">
    </p>
    <p>
        <label>Date (e.g: 2025):</label>
        <input type="text" name="date" class="form-field" pattern="\d{4}" title="Format: YYYY" value="<%= isEditing ? editBook.getDate() : "" %>">
    </p>
    <p>
        <label>Genres:</label>
        <input type="text" name="genres" class="form-field" value="<%= isEditing ? editBook.getGenres() : "" %>">
    </p>
    <p>
        <label>Characters:</label>
        <textarea name="characters" rows="2" class="form-field" required minlength="5"><%= isEditing ? editBook.getCharacters() : "" %></textarea>
    </p>
    <p>
        <label>Synopsis:</label>
        <textarea name="synopsis" rows="3" class="form-field" required minlength="10"><%= isEditing ? editBook.getSynopsis() : "" %></textarea>
    </p>
    <p class="center">
        <input type="submit"  value="<%= isEditing ? "✏️ Update Book" : "➕ Add Book" %>">
    </p>
</form>

<h2>Book List</h2>
<table>
    <tr>
        <th>ID</th>
        <th>Title</th>
        <th>Author</th>
        <th>Date</th>
        <th>Genres</th>
        <th>Characters</th>
        <th>Synopsis</th>
        <th>Actions</th>
    </tr>
    <%
        ArrayList<Book> books = (ArrayList<Book>) request.getAttribute("books");
        if (books != null && !books.isEmpty()) {
            for (Book b : books) {
    %>
    <tr>
        <td><%= b.getId() %></td>
        <td><%= b.getTitle() %></td>
        <td><%= b.getAuthor() %></td>
        <td><%= b.getDate() %></td>
        <td><%= b.getGenres() %></td>
        <td><%= b.getCharacters() %></td>
        <td><%= b.getSynopsis() %></td>
        <td class="actions">
            <!-- Edit -->
            <form action="bookManager" method="post">
                <input type="hidden" name="action" value="edit">
                <input type="hidden" name="id" value="<%= b.getId() %>">
                <input type="submit" value="✏️ Edit" class="edit-btn">
            </form>

            <!-- Delete -->
            <form action="bookManager" method="post" onsubmit="return confirm('Are you sure you want to delete this book?');">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="<%= b.getId() %>">
                <input type="submit" value="🗑️ Delete" class="delete-btn">
            </form>
        </td>
    </tr>
    <%
            }
        } else {
    %>
    <tr>
        <td colspan="8" class="no-data">No books found.</td>
    </tr>
    <% } %>
</table>

</body>
</html>
