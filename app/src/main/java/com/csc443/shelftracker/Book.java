package com.csc443.shelftracker;

public class Book {
    private int id;
    private String title;
    private String author;
    private String genreOrDate;

    public Book(int id, String title, String author, String genreOrDate) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genreOrDate = genreOrDate;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genreOrDate; } // used for 'To Read'
    public String getDateCompleted() { return genreOrDate; } // used for 'Read'

    @Override
    public String toString() {
        return title + " by " + author;
    }
}

