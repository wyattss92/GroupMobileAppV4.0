package com.csc443.shelftracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class BooksToReadActivity extends AppCompatActivity {

    private BooksDB dbHelper;
    private ArrayList<Book> bookList = new ArrayList<>();
    private ArrayAdapter<Book> adapter;

    private EditText titleInput, authorInput, genreInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_books_to_read);

        dbHelper = new BooksDB(this);

        titleInput = findViewById(R.id.editTextBookTitle);
        authorInput = findViewById(R.id.editTextBookAuthor);
        genreInput = findViewById(R.id.editTextBookGenre);
        Button saveButton = findViewById(R.id.buttonSaveBook);
        ListView listView = findViewById(R.id.listViewBooks);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, bookList);
        listView.setAdapter(adapter);

        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String author = authorInput.getText().toString().trim();
            String genre = genreInput.getText().toString().trim();

            if (title.isEmpty() || author.isEmpty() || genre.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.insertToReadBook(title, author, genre);
            Toast.makeText(this, "Book saved to 'To Read'", Toast.LENGTH_SHORT).show();

            titleInput.setText("");
            authorInput.setText("");
            genreInput.setText("");

            loadBooks();
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Book selected = bookList.get(position);
            Intent intent = new Intent(this, BookDetailActivity.class);
            intent.putExtra("BOOK_ID", selected.getId());
            intent.putExtra("title", selected.getTitle());
            intent.putExtra("author", selected.getAuthor());
            intent.putExtra("extra", selected.getGenre());
            intent.putExtra("table", "books_to_read");
            startActivity(intent);
        });

        findViewById(R.id.buttonBooksOwned).setOnClickListener(v ->
                startActivity(new Intent(this, BooksOwnedActivity.class)));
        findViewById(R.id.buttonBooksRead).setOnClickListener(v ->
                startActivity(new Intent(this, BooksReadActivity.class)));
        findViewById(R.id.buttonBooksToRead).setEnabled(false);

        loadBooks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }

    private void loadBooks() {
        bookList.clear();
        Cursor cursor = dbHelper.getAllToReadBooks();
        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
            String genre = cursor.getString(cursor.getColumnIndexOrThrow("genre"));
            bookList.add(new Book(id, title, author, genre));
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }
}


