package edu.fvtc.grocerylist;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    public static final String TAG = "MainActivity";
    public static final String FILENAME = "items.txt";
    static ArrayList<Item> items;
    ArrayList<Item> inShoppingList;
    ArrayList<Item> holdingList;
    ItemAdapter itemAdapter;
    public static int LIST = 1;
    RecyclerView recyclerView;
    GroceryListDataSource ds;

    private View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            RecyclerView.ViewHolder viewHolder = (RecyclerView.ViewHolder) v.getTag();
            int position = viewHolder.getAdapterPosition();
            //int id = items.get(position).getId();
            // gets the selected tag
            Item item = items.get(position);
            Log.d(TAG, "onClick: " + item.toString());
        }
    };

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
        Log.d(TAG, "onCreate: start");
        //ReadFromTextFile();
        //CreateItems();

        ds = new GroceryListDataSource(this);
        items = ds.get();
        inShoppingList = new ArrayList<Item>();

        if (items.isEmpty()) {
            ds.refreshData();
            items = ds.get();
            Log.d(TAG, "onCreate: nothing inside already");
        }

        recyclerView = findViewById(R.id.rvItems);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        itemAdapter = new ItemAdapter(items, this);
        itemAdapter.setOnItemClickListener(onClickListener);

        recyclerView.setAdapter(itemAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        Log.d(TAG, "onCreateOptionsMenu: ");
        getMenuInflater().inflate(R.menu.menu_main, menu);
        setTitle("Master List");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        Log.d(TAG, "onOptionsItemSelected: ");
        int id = item.getItemId();
        if (id == R.id.ShowMasterList) {
            Log.d(TAG, "onOptionsItemSelected: ShowMasterList");
            // create new adapter with all items
            LIST = 1;

            items = ds.get();
            itemAdapter = new ItemAdapter(items, this);
            itemAdapter.setOnItemClickListener(onClickListener);
            recyclerView.setAdapter(itemAdapter);

            setTitle("Master List");

        } else if (id == R.id.ShowShoppingList) {
            Log.d(TAG, "onOptionsItemSelected: ShowShoppingList");
            // create new adapter with checked items
            MainActivity.LIST = 2;

            // reset isInShoppingCart
            inShoppingList.clear();

            for (Item i : items) {
                if (i.isOnShoppingList()) {
                    inShoppingList.add(i);
                }
            }

            itemAdapter = new ItemAdapter(inShoppingList, this);
            itemAdapter.setOnItemClickListener(onClickListener);
            recyclerView.setAdapter(itemAdapter);

            setTitle("Shopping List");

        } else if (id == R.id.AddItem) {
            Log.d(TAG, "onOptionsItemSelected: AddItem");
            // popup dialog to add item
            addItemDialog();

        } else if (id == R.id.ClearAll) {
            Log.d(TAG, "onOptionsItemSelected: ClearAll");
            if (LIST == 1)
            {
                for (Item i : items)
                {
                    i.setOnShoppingList(false);
                    ds.update(i);
                }

                items = ds.get();
                itemAdapter = new ItemAdapter(items, this);
                itemAdapter.setOnItemClickListener(onClickListener);
                recyclerView.setAdapter(itemAdapter);
            }
            else {
                for (Item i : inShoppingList)
                {
                    i.setInCart(false);
                    ds.update(i);
                }

                items = ds.get();
                itemAdapter = new ItemAdapter(inShoppingList, this);
                itemAdapter.setOnItemClickListener(onClickListener);
                recyclerView.setAdapter(itemAdapter);
            }
        } else {
            Log.d(TAG, "onOptionsItemSelected: DeleteChecked");
            if(LIST == 1)
            {
                // if on master list delete from database
                holdingList = new ArrayList<Item>();

                // For each item checked...
                for (Item i : items)
                {
                    if(i.isOnShoppingList()){
                        holdingList.add(i);
                    }
                }

                // remove from database
                for (Item i : holdingList)
                {
                    ds.delete(i.getId());
                }

                items = ds.get();

                itemAdapter = new ItemAdapter(items, this);
                itemAdapter.setOnItemClickListener(onClickListener);
                recyclerView.setAdapter(itemAdapter);

            }
            else {
                // if on shopping list, remove from isOnShoppingList (update)

                for (Item i : items)
                {
                    if(i.isInCart())
                    {
                        i.setOnShoppingList(false);
                        i.setInCart(false);
                        ds.update(i);
                    }
                }
                items = ds.get();
                //WriteToTextFile();

                inShoppingList.clear();

                for (Item i : items) {
                    if (i.isOnShoppingList()) {
                        inShoppingList.add(i);
                    }
                }

                itemAdapter = new ItemAdapter(inShoppingList, this);
                itemAdapter.setOnItemClickListener(onClickListener);
                recyclerView.setAdapter(itemAdapter);
                setTitle("Shopping List");


            }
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
                                if (LIST == 2) {
                                    Item newItem = new Item(item, true, false);
                                    newItem.setId(ds.getNewId());
                                    ds.insert(newItem);
                                    items.add(newItem);
                                    inShoppingList.add(newItem);
                                } else {
                                    Item newItem = new Item(item, false, false);
                                    newItem.setId(ds.getNewId());
                                    items.add(newItem);
                                    ds.insert(newItem);
                                }
                                Log.d(TAG, "onClick: 4");

                                items = ds.get();
                                //WriteToTextFile();
                                itemAdapter.notifyItemInserted(items.size());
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

    private void WriteToTextFile() {
        try {
            FileIO fileIO = new FileIO();
            int counter = 0;

            String[] data = new String[items.size()];
            for (Item item : items) {
                data[counter++] = item.toString();
            }
            fileIO.writeFile(FILENAME, this, data);
            Log.d(TAG, "WriteToTextFile: finished");
        } catch (Exception e) {
            Log.d(TAG, "WriteToTextFile: " + e.getMessage());
        }
    }

    private void ReadFromTextFile() {
        try {
            FileIO fileIO = new FileIO();
            ArrayList<String> strData = fileIO.readFile(FILENAME, this);

            items = new ArrayList<>();

            for (String s : strData) {
                String[] data = s.split("\\|");
                items.add(new Item(
                        data[0],
                        Boolean.parseBoolean(data[1]),
                        Boolean.parseBoolean(data[2])));
                Log.d(TAG, "ReadFromText: " + items.get(items.size() - 1).getDescription());
            }
            Log.d(TAG, "ReadFromText: " + items.size());
        } catch (Exception e) {
            Log.d(TAG, "ReadFromTextFile: ");
            Log.d(TAG, "ReadFromText: " + e.getMessage());
        }
    }

    private void CreateItems() {
        items = new ArrayList<Item>();
        items.add(new Item("Logan", false, false));
        items.add(new Item("Matthew", true, false));
        items.add(new Item("Matthew", false, true));
    }
}

