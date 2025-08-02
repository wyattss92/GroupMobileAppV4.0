package com.csc443.shelftracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class BookDetailActivity extends AppCompatActivity {
    private EditText editTitle, editAuthor, editExtra;
    private BooksDB dbHelper;
    private int bookId;
    private String tableName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        editTitle = findViewById(R.id.editTextTitle);
        editAuthor = findViewById(R.id.editTextAuthor);
        editExtra = findViewById(R.id.editTextExtra);
        Button saveButton = findViewById(R.id.buttonUpdateBook);

        dbHelper = new BooksDB(this);

        // Get values passed from previous activity
        Intent intent = getIntent();
        bookId = intent.getIntExtra("BOOK_ID", -1);
        tableName = intent.getStringExtra("table");
        String title = intent.getStringExtra("title");
        String author = intent.getStringExtra("author");
        String extra = intent.getStringExtra("extra");

        // Show current values in fields
        editTitle.setText(title);
        editAuthor.setText(author);
        editExtra.setText(extra);

        saveButton.setOnClickListener(v -> {
            String newTitle = editTitle.getText().toString().trim();
            String newAuthor = editAuthor.getText().toString().trim();
            String newExtra = editExtra.getText().toString().trim();

            if (bookId == -1 || tableName == null) {
                Toast.makeText(this, "Invalid book data", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean updated = false;

            // Call the right update method based on table name
            if (tableName.equals("books_read")) {
                updated = dbHelper.updateReadBook(bookId, newTitle, newAuthor, newExtra);
            } else if (tableName.equals("books_owned")) {
                updated = dbHelper.updateOwnedBook(bookId, newTitle, newAuthor, newExtra);
            } else if (tableName.equals("books_to_read")) {
                updated = dbHelper.updateToReadBook(bookId, newTitle, newAuthor, newExtra);
            }

            if (updated) {
                Toast.makeText(this, "Book updated successfully", Toast.LENGTH_SHORT).show();
                finish(); // Close detail view and return to list
            } else {
                Toast.makeText(this, "Failed to update book", Toast.LENGTH_SHORT).show();
            }
        });
    }
}



