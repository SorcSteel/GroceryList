package edu.fvtc.grocerylist;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;

public class GroceryListDataSource {
    SQLiteDatabase database;
    GroceryListDBHelper dbHelper;
    public static final String TAG = "GroceryListDataSource";

    public GroceryListDataSource(Context context){
        dbHelper = new GroceryListDBHelper(context, GroceryListDBHelper.DATABASE_NAME, null, GroceryListDBHelper.DATABASE_VERSION);
    }

    public void open() throws SQLException{
        open(false);
    }

    public void open(boolean refresh) throws SQLException{
        Log.d(TAG, "open: start");
        database = dbHelper.getWritableDatabase();
        Log.d(TAG, "open: " + database.isOpen());
        if(refresh) refreshData();
    }

    public void close()
    {
        dbHelper.close();
    }

    public void refreshData() {
        Log.d(TAG, "refreshData: ");
        ArrayList<Item> items = new ArrayList<Item>();
        //items.add(new Item(1,"Eggs", false, false));
        //items.add(new Item(2,"Milk", false, false));
        //items.add(new Item(3,"Bread", true, false));
        //items.add(new Item(4,"Butter", true, true));

        int results = 0;
        for(Item item: items)
        {
            results += insert(item);
        }
        Log.d(TAG, "refreshData: Inserted " + results + " rows...");
    }

    public Item get(int id)
    {
        ArrayList<Item> items = new ArrayList<Item>();
        Item item = null;
        open();
        try{
            String query = "Select * from tblGroceryList where _id = " + id;
            Cursor cursor = database.rawQuery(query, null);

            //Cursor cursor = database.query("tblGroceryList",null, null, null, null, null, null);

            cursor.moveToFirst();
            while(!cursor.isAfterLast())
            {
                item = new Item();
                item.setId(cursor.getInt(0));

                //.setDescription(cursor.getString(1));

                Boolean onList = (cursor.getInt(2) == 1);
                //item.setOnShoppingList(onList);

                Boolean inCart = (cursor.getInt(3) == 1);
                //item.setInCart(inCart);


                Log.d(TAG, "get: " + item.toString());

                cursor.moveToNext();

            }
        }
        catch(Exception e)
        {
            Log.d(TAG, "get: " + e.getMessage());
            e.printStackTrace();
        }
        close();
        return item;
    }
    public ArrayList<Item> get()
    {
        ArrayList<Item> items = new ArrayList<Item>();
        Log.d(TAG, "get: Start");
        open();
        try{
            String query = "Select * from tblGroceryList";
            Cursor cursor = database.rawQuery(query, null);

            Item item;
            cursor.moveToFirst();

            while(!cursor.isAfterLast())
            {
                Log.d(TAG, "get: in cursor");
                item = new Item();
                item.setId(cursor.getInt(0));

                //item.setDescription(cursor.getString(1));

                Boolean onList = (cursor.getInt(2) == 1);
                //item.setOnShoppingList(onList);

                Boolean inCart = (cursor.getInt(3) == 1);
                //item.setInCart(inCart);

                items.add(item);
                Log.d(TAG, "get: " + item.toString());

                cursor.moveToNext();

            }
        }
        catch(Exception e)
        {
            Log.d(TAG, "get: " + e.getMessage());
            e.printStackTrace();
        }
        close();
        Log.d(TAG, "get: " + items.size());
        return items;
    }

    public int deleteAll()
    {
        open();
        int results = 0;
        try{
            results = database.delete("tblGroceryList", null, null);
        }
        catch(Exception e)
        {
            Log.d(TAG, "get: " + e.getMessage());
            e.printStackTrace();
        }
        close();
        return results;
    }

    public int delete(Item item)
    {
        try{
            int id = item.getId();
            if(id < 1)
                return 0;
            return delete(id);
        }
        catch(Exception e)
        {
            Log.d(TAG, "get: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    public int delete(int id)
    {
        open();
        int results = 0;
        try{
            results = database.delete("tblGroceryList", "_id = " + id, null);
        }
        catch(Exception e)
        {
            Log.d(TAG, "get: " + e.getMessage());
            e.printStackTrace();
        }
        close();
        return results;
    }

    public int getNewId()
    {
        int lastId;
        try{
            String query = "SELECT max(_id) from tblGroceryList";
            Cursor cursor = database.rawQuery(query, null);
            cursor.moveToFirst();
            lastId = cursor.getInt(0) + 1;
            cursor.close();
        }
        catch(Exception e)
        {
            lastId = -1;
        }
        return lastId;

    }

    public int update(Item item)
    {
        Log.d(TAG, "update: Start" + item.toString());
        int rowsaffected = 0;
        open();
        if(item.getId() < 1)
            return insert(item);

        try{
            ContentValues values = new ContentValues();
            //values.put("description", item.getDescription());
            //int a = item.isOnShoppingList() ? 1 : 0;
           // values.put("isOnShoppingCart", a);
           // int b = item.isInCart() ? 1 : 0;
           // values.put("isInCart", b);


            String where = "_id = " + item.getId();

            rowsaffected = (int)database.update("tblGroceryList", values, where, null);
        }
        catch(Exception e)
        {
            Log.d(TAG, "get: " + e.getMessage());
            e.printStackTrace();
        }
        close();
        return rowsaffected;
    }
    public int insert(Item item)
    {
        Log.d(TAG, "insert: Start");
        int rowsaffected = 0;
        open();
        try{
            ContentValues values = new ContentValues();
           // values.put("description", item.getDescription());
            //int a = item.isOnShoppingList() ? 1 : 0;
            //values.put("isOnShoppingCart", a);
            //int b = item.isInCart() ? 1 : 0;
            //values.put("isInCart", b);

            rowsaffected = (int)database.insert("tblGroceryList", null, values);
        }
        catch(Exception e)
        {
            Log.d(TAG, "get: " + e.getMessage());
            e.printStackTrace();
        }
        close();
        return rowsaffected;

    }
}
