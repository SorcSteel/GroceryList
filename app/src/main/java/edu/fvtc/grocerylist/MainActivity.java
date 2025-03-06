package edu.fvtc.grocerylist;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    public static final String TAG = "MainActivity";
    public static final String FILENAME = "items.txt";
    ArrayList<Item> items;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu)
    {
        Log.d(TAG, "onCreateOptionsMenu: ");
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item)
    {
        Log.d(TAG, "onOptionsItemSelected: ");
        int id = item.getItemId();

        if(id == R.id.ShowMasterList)
        {
            Log.d(TAG, "onOptionsItemSelected: ShowMasterList");

        }
        else if (id == R.id.ShowShoppingList)
        {
            Log.d(TAG, "onOptionsItemSelected: ShowShoppingList");

        }
        else if (id == R.id.AddItem)
        {
            Log.d(TAG, "onOptionsItemSelected: AddItem");
            addItemDialog();
            WriteToTextFile();
        }
        else if (id == R.id.ClearAll)
        {
            Log.d(TAG, "onOptionsItemSelected: ClearAll");

        }
        else {
            Log.d(TAG, "onOptionsItemSelected: DeleteChecked");

        }

        return true;
    }

    private void addItemDialog() {
        Log.d(TAG, "addItemDialog: ");

        LayoutInflater layoutInflater = LayoutInflater.from(this);
        final View addView = layoutInflater.inflate(R.layout.add, null);

        new AlertDialog.Builder(this)
                .setTitle(R.string.add_item)
                .setView(addView)
                .setPositiveButton("OK",
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Get the input string
                                EditText txtAddItem = addView.findViewById(R.id.txtAddItem);
                                String item = txtAddItem.getText().toString();
                                setTitle(item);
                                TextView lblItems = findViewById(R.id.txtItems);
                                lblItems.append("\n\n" + item);
                            }
                        })
                .setNegativeButton(("Cancel"),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // dismiss
                                Log.d(TAG, "onClick: Negative");
                            }
                        }
                ).show();
        }
    }

    private void WriteToTextFile() {
        try {
            FileIO fileIO = new FileIO();
            int counter = 0;

            String[] data = new String[items.size()];
            for(Item item : items)
            {
                data[counter++] = actor.toString();
            }
            fileIO.writeFile(FILENAME, this, data);
            Log.d(TAG, "WriteToTextFile: Finished");
        }
        catch (Exception e)
        {
            Log.d(TAG, "WriteToTextFile: " + e.getMessage());
        }
    }

    private void ReadFromTextFile() {
        try {
            FileIO fileIO = new FileIO();
            ArrayList<String> strData = fileIO.readFile(FILENAME, this);

            actors = new ArrayList<>();

            for(String s : strData)
            {
                String[] data = s.split("\\|");
                actors.add(new Actor(Integer.parseInt(data[0]),
                        data[1],
                        data[2],
                        LocalDateTime.parse(data[3])));
                Log.d(TAG, "ReadFromText: " + actors.get(actors.size()-1).getFirstName());
            }
            Log.d(TAG, "ReadFromText: " + actors.size());
        }
        catch (Exception e)
        {
            Log.d(TAG, "ReadFromTextFile: ");
            Log.d(TAG, "ReadFromText: " + e.getMessage());
        }
    }

}
