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

public class BooksReadActivity extends AppCompatActivity {

    private BooksDB dbHelper;
    private ArrayList<Book> bookList = new ArrayList<>();
    private ArrayAdapter<Book> adapter;

    private EditText titleInput, authorInput, dateInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_books_read);

        dbHelper = new BooksDB(this);

        titleInput = findViewById(R.id.editTextBookTitle);
        authorInput = findViewById(R.id.editTextBookAuthor);
        dateInput = findViewById(R.id.editTextBookDate);
        Button saveButton = findViewById(R.id.buttonSaveBook);
        ListView listView = findViewById(R.id.listViewBooks);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, bookList);
        listView.setAdapter(adapter);

        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String author = authorInput.getText().toString().trim();
            String date = dateInput.getText().toString().trim();

            if (title.isEmpty() || author.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.insertReadBook(title, author, date);
            Toast.makeText(this, "Book saved to 'Read'", Toast.LENGTH_SHORT).show();

            titleInput.setText("");
            authorInput.setText("");
            dateInput.setText("");

            loadBooks();
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Book selected = bookList.get(position);
            Intent intent = new Intent(this, BookDetailActivity.class);
            intent.putExtra("BOOK_ID", selected.getId());
            intent.putExtra("title", selected.getTitle());
            intent.putExtra("author", selected.getAuthor());
            intent.putExtra("extra", selected.getDateCompleted());
            intent.putExtra("table", "books_read");
            startActivity(intent);
        });

        findViewById(R.id.buttonBooksOwned).setOnClickListener(v ->
                startActivity(new Intent(this, BooksOwnedActivity.class)));
        findViewById(R.id.buttonBooksToRead).setOnClickListener(v ->
                startActivity(new Intent(this, BooksToReadActivity.class)));
        findViewById(R.id.buttonBooksRead).setEnabled(false);

        loadBooks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }

    private void loadBooks() {
        bookList.clear();
        Cursor cursor = dbHelper.getAllReadBooks();
        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("date_completed"));
            bookList.add(new Book(id, title, author, date));
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }
}


