package id.serpul.sp1810;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.SharedPreferences;
import android.app.AlertDialog;

public class MainActivity extends AppCompatActivity {

    private EditText inputText;
    private AppCompatButton btnSave, btnReset;
    private RecyclerView entriesList;
    private DiaryAdapter adapter;
    private ArrayList<String> entries;
    private SharedPreferences prefs;
    private static final String PREFS_KEY = "OneLineEntries";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputText = findViewById(R.id.inputText);
        btnSave = findViewById(R.id.btnSave);
        btnReset = findViewById(R.id.btnReset);
        entriesList = findViewById(R.id.entriesList);

        prefs = getSharedPreferences("OneLineDiary", MODE_PRIVATE);
        entries = loadEntries();

        adapter = new DiaryAdapter(entries);
        entriesList.setLayoutManager(new LinearLayoutManager(this));
        entriesList.setAdapter(adapter);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String entry = inputText.getText().toString().trim();
                if (entry.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Write something!", Toast.LENGTH_SHORT).show();
                    return;
                }
                String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                String fullEntry = date + " — " + entry;
                entries.add(0, fullEntry); // newest on top
                adapter.notifyItemInserted(0);
                entriesList.scrollToPosition(0);
                inputText.setText("");
                saveEntries();
                Toast.makeText(MainActivity.this, "Saved!", Toast.LENGTH_SHORT).show();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Reset Diary")
                        .setMessage("Are you sure you want to delete all diary entries?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            entries.clear();
                            adapter.notifyDataSetChanged();
                            saveEntries();
                            Toast.makeText(MainActivity.this, "All entries deleted!", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
    }

    private ArrayList<String> loadEntries() {
        ArrayList<String> list = new ArrayList<>();
        String joined = prefs.getString(PREFS_KEY, "");
        if (!joined.isEmpty()) {
            String[] arr = joined.split("\n__\n");
            for (String s : arr) {
                list.add(s);
            }
        }
        return list;
    }

    private void saveEntries() {
        StringBuilder sb = new StringBuilder();
        for (String entry : entries) {
            if (sb.length() != 0) sb.append("\n__\n");
            sb.append(entry);
        }
        prefs.edit().putString(PREFS_KEY, sb.toString()).apply();
    }
}