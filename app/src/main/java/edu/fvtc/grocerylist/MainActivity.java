package edu.fvtc.grocerylist;

import android.app.AlertDialog;
import android.content.Context;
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

    public static final String API = "https://fvtcdp.azurewebsites.net/api/GroceryList";
    public static final String TAG = "MainActivity";
    public static final String FILENAME = "items.txt";
    public static String owner;
    static ArrayList<Item> items;
    ArrayList<Item> inShoppingList;
    ArrayList<Item> holdingList;
    ItemAdapter itemAdapter;
    public static int LIST = 1;
    RecyclerView recyclerView;
    Item newItem;
    //GroceryListDataSource ds;

    private View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            RecyclerView.ViewHolder viewHolder = (RecyclerView.ViewHolder) v.getTag();
            int position = viewHolder.getAdapterPosition();
            //int id = items.get(position).getId();
            // gets the selected tag
            Item item = items.get(position);
            Log.d(TAG, "onClick: " + item.toString());

            Intent intent = new Intent(MainActivity.this, ItemMapActivity.class);
            intent.putExtra("itemid", item.getId());
            startActivity(intent);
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

        //ds = new GroceryListDataSource(this);
        //items = ds.get();
        Log.d(TAG, "onCreate:  Hello");
        owner = getSharedPreferences("owner",
                Context.MODE_PRIVATE)
                .getString("owner", "");

        Log.d(TAG, "onCreate: " + owner);


        if (!owner.isEmpty())
        {
            items = new ArrayList<Item>();
            inShoppingList = new ArrayList<Item>();
            readOneFromAPI();
            Log.d(TAG, "onCreate: hooray");
            //if (items.isEmpty()) {
            //    ds.refreshData();
            //    items = ds.get();
            //    Log.d(TAG, "onCreate: nothing inside already");
            //}

            recyclerView = findViewById(R.id.rvItems);
            RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this);
            recyclerView.setLayoutManager(layoutManager);

            setAdapter(LIST);
        }
        else {
            Log.d(TAG, "onCreate:  owner is empty");
            Intent intent = new Intent(MainActivity.this, SetOwner.class);
            startActivity(intent);
            // start new activity to set it
        }
    }

    private void readOneFromAPI() {
        try {
            Log.d(TAG, "readOneFromAPI: Start");

            RestClient.execGetRequest(API + "/" + owner, this,
                    new VolleyCallback() {
                        @Override
                        public <T> void onSuccess(ArrayList<T> result) {
                            Log.d(TAG, "onSuccess: Successful");
                            items = (ArrayList<Item>) result;
                            setAdapter(LIST);
                        }
                    },
                    Item.class);

            Log.d(TAG, "readOneFromAPI: End");
        }
        catch (Exception e)
        {
            Log.d(TAG, "readOneFromAPI: " + e.getMessage());
        }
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

            //items = ds.get();
            readOneFromAPI();

            setTitle("Master List");

        } else if (id == R.id.ShowShoppingList) {
            Log.d(TAG, "onOptionsItemSelected: ShowShoppingList");
            // create new adapter with checked items
            MainActivity.LIST = 2;

            // reset isInShoppingCart
            inShoppingList.clear();

            for (Item i : items) {
                if (i.isOnShoppingList() == 1) {
                    inShoppingList.add(i);
                }
            }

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
                    i.setOnShoppingList(0);
                    RestClient.execPutRequest(i,
                            API + "/" + i.getId(),
                            MainActivity.this,
                            new VolleyCallback() {
                                @Override
                                public <T> void onSuccess(ArrayList<T> result) {
                                    i.setId(((Item)result.get(0)).getId());
                                    Log.d(TAG, "onSuccess: ");
                                }
                            }, Item.class);
                    //ds.update(i);
                }

                readOneFromAPI();
                //items = ds.get();
            }
            else {
                for (Item i : inShoppingList)
                {
                    i.setInCart(0);
                    RestClient.execPutRequest(i,
                            API + "/" + i.getId(),
                            MainActivity.this,
                            new VolleyCallback() {
                                @Override
                                public <T> void onSuccess(ArrayList<T> result) {
                                    i.setId(((Item)result.get(0)).getId());
                                    Log.d(TAG, "onSuccess: ");
                                }
                            }, Item.class);
                    //ds.update(i);
                }

                readOneFromAPI();
                //items = ds.get();
            }
            //setAdapter(LIST);
        } else {
            Log.d(TAG, "onOptionsItemSelected: DeleteChecked");
            if(LIST == 1)
            {
                // if on master list delete from database
                holdingList = new ArrayList<Item>();

                // For each item checked...
                for (Item i : items)
                {
                    if(i.isOnShoppingList() == 1){
                        holdingList.add(i);
                    }
                }

                // remove them from database
                for (Item i : holdingList)
                {
                    RestClient.execDeleteRequest(i,
                            API + "/" + i.getId(),
                            MainActivity.this,
                            new VolleyCallback() {
                                @Override
                                public <T> void onSuccess(ArrayList<T> result) {
                                    // For API we dont have to do anything, just call the get method
                                }
                            }, Item.class);
                    //ds.delete(i);
                }

                readOneFromAPI();
                //items = ds.get();
            }
            else {
                // if on shopping list, remove from isOnShoppingList (update)

                for (Item i : items)
                {
                    if(i.isInCart() == 1)
                    {
                        i.setOnShoppingList(0);
                        i.setInCart(0);
                        RestClient.execPutRequest(i,
                                API + "/" + i.getId(),
                                MainActivity.this,
                                new VolleyCallback() {
                                    @Override
                                    public <T> void onSuccess(ArrayList<T> result) {
                                        i.setId(((Item)result.get(0)).getId());
                                        Log.d(TAG, "onSuccess: ");
                                    }
                                }, Item.class);
                        //ds.update(i);
                    }
                }
                readOneFromAPI();
                //items = ds.get();
                //WriteToTextFile();

                inShoppingList.clear();

                for (Item i : items) {
                    if (i.isOnShoppingList() == 1) {
                        inShoppingList.add(i);
                    }
                }

                setTitle("Shopping List");
            }
        }
        setAdapter(LIST);
        return true;
    }

    private void setAdapter(int type) {
        if (type == 1)
        {
            Log.d(TAG, "setAdapter: 1");
            itemAdapter = new ItemAdapter(items, this);
            itemAdapter.setOnItemClickListener(onClickListener);
            recyclerView.setAdapter(itemAdapter);
        }
        else
        {
            Log.d(TAG, "setAdapter: 2");
            itemAdapter = new ItemAdapter(inShoppingList, this);
            itemAdapter.setOnItemClickListener(onClickListener);
            recyclerView.setAdapter(itemAdapter);
        }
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
                                    newItem = new Item(0, item,1, 0, owner, 0d, 0d, null);


                                    //newItem.setId(ds.getNewId());

                                    //ds.insert(newItem);
                                    // inShoppingList.add(newItem);
                                } else {
                                    newItem = new Item(0, item, 0, 0, owner, 0d, 0d, null);

                                    //newItem.setId(ds.getNewId());
                                    //ds.insert(newItem);
                                }
                                Log.d(TAG, "onClick: 4");
                                RestClient.execPostRequest(newItem,
                                        API,
                                        MainActivity.this,
                                        new VolleyCallback() {
                                            @Override
                                            public <T> void onSuccess(ArrayList<T> result) {
                                                newItem.setId(((Item)result.get(0)).getId());
                                                Log.d(TAG, "onSuccess: api list 2");
                                            }
                                        }, Item.class);
                                readOneFromAPI();
                                //items = ds.get();
                                //WriteToTextFile();

                                // To add to the list immediately
                                setAdapter(LIST);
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

    //private void ReadFromTextFile() {
    //    try {
    //        FileIO fileIO = new FileIO();
    //        ArrayList<String> strData = fileIO.readFile(FILENAME, this);
//
    //        items = new ArrayList<>();
//
    //        for (String s : strData) {
    //            String[] data = s.split("\\|");
    //            items.add(new Item(
    //                    data[0],
    //                    Boolean.parseBoolean(data[1]),
    //                    Boolean.parseBoolean(data[2])));
    //            Log.d(TAG, "ReadFromText: " + items.get(items.size() - 1).getDescription());
    //        }
    //        Log.d(TAG, "ReadFromText: " + items.size());
    //    } catch (Exception e) {
    //        Log.d(TAG, "ReadFromTextFile: ");
    //        Log.d(TAG, "ReadFromText: " + e.getMessage());
    //    }
    //}

    private void CreateItems() {
        items = new ArrayList<Item>();
        items.add(new Item("Logan", 0, 0));
        items.add(new Item("Matthew", 1, 0));
        items.add(new Item("Matthew", 0, 1));
    }
}

