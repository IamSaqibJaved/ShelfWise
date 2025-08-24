package models;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "book")
public class Book {
    private int id;
    private String title;
    private String author;
    private String date;
    private String genres;
    private String characters;
    private String synopsis;

    // Default constructor (required for JAXB and GSON)
    public Book() {}

    // Constructor with all fields
    public Book(int id, String title, String author, String date, String genres, String characters, String synopsis) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.date = date;
        this.genres = genres;
        this.characters = characters;
        this.synopsis = synopsis;
    }

    // Getters and setters with @XmlElement for JAXB

    @XmlElement
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @XmlElement
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @XmlElement
    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    @XmlElement
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @XmlElement
    public String getGenres() {
        return genres;
    }

    public void setGenres(String genres) {
        this.genres = genres;
    }

    @XmlElement
    public String getCharacters() {
        return characters;
    }

    public void setCharacters(String characters) {
        this.characters = characters;
    }

    @XmlElement
    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    // Optional: for debugging or text format support
    @Override
    public String toString() {
        return "Book [id=" + id +
               ", title=" + title +
               ", author=" + author +
               ", date=" + date +
               ", genres=" + genres +
               ", characters=" + characters +
               ", synopsis=" + synopsis + "]";
    }
}
