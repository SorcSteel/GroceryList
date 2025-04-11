package edu.fvtc.grocerylist;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;

public class GroceryListDBHelper extends SQLiteOpenHelper {
    public static final String TAG = "GroceryListDBHelper";
    public static final String DATABASE_NAME = "groceryList.db";
    public static final int DATABASE_VERSION = 1;

    public static final String CREATE_GLIST_SQL =
            "create table tblGroceryList (_id integer primary key autoincrement, "
                    + "description text not null, "
                    + "isOnShoppingCart integer not null, "
                    + "isInCart integer not null)";

    public GroceryListDBHelper(@Nullable Context context,
                        @Nullable String name,
                        @Nullable SQLiteDatabase.CursorFactory factory,
                        int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        Log.d(TAG, "onCreate: start");
        Log.d(TAG, "onCreate: " + CREATE_GLIST_SQL);
        sqLiteDatabase.execSQL(CREATE_GLIST_SQL);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldversion, int newversion) {
        Log.d(TAG, "onUpgrade: from version " + oldversion + " to " + newversion);
        //sqLiteDatabase.execSQL("DROP TABLE IF EXISTS tblGroceryList;");
        //onCreate(sqLiteDatabase);
    }
}
