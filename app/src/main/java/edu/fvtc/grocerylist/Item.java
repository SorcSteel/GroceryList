package edu.fvtc.grocerylist;


import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;

public class Item {
public static final String TAG = "Item";
    private int id;
    private String item;
    private int isOnShoppingList;
    private int isInCart;
    private String owner;
    private Double longitude;
    private Double latitude;
    private String photoJson;
    private Bitmap photo;
    public Bitmap getPhoto(){
        return photo;
    }


    public void setPhoto(Bitmap photo) {
        this.photo = photo;

        if (photo != null)
        {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Bitmap bitmap = Bitmap.createScaledBitmap(photo, photo.getWidth(), photo.getHeight(), false);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            byte[] imageBytes = baos.toByteArray();
            photoJson = Base64.encodeToString(imageBytes, Base64.NO_WRAP);
        }
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public int isOnShoppingList() {
        return isOnShoppingList;
    }

    public void setOnShoppingList(int onShoppingList) {
        isOnShoppingList = onShoppingList;
    }

    public int isInCart() {
        return isInCart;
    }

    public void setInCart(int inCart) {
        isInCart = inCart;
    }

    public Item(int id,
                String item,
                int isOnShoppingList,
                int isInCart,
                String owner,
                Double latitude,
                Double longitude)
    {
        this.id = id;
        this.item = item;
        this.isOnShoppingList = isOnShoppingList;
        this.isInCart = isInCart;
        this.owner = owner;
        this.latitude = latitude;
        this.longitude = longitude;
    }public Item(int id,
                 String item,
                 int isOnShoppingList,
                 int isInCart,
                 String owner,
                 Double latitude,
                 Double longitude,
                 String photoJson)
    {
        this.id = id;
        this.item = item;
        this.isOnShoppingList = isOnShoppingList;
        this.isInCart = isInCart;
        this.owner = owner;
        this.latitude = latitude;
        this.longitude = longitude;
        this.photoJson = photoJson;
    }
    public Item(JSONObject item) {
        try {
            this.setId(item.getInt("id"));
            this.setItem(item.getString("item"));
            this.setOnShoppingList(item.getInt("isOnShoppingList"));
            this.setInCart(item.getInt("isInCart"));
            this.setOwner(item.getString("owner"));
            this.setLatitude(item.getDouble("latitude"));
            this.setLongitude(item.getDouble("longitude"));

            String jsonPhoto = item.getString("photo");
            if(jsonPhoto != null)
            {
                Log.d(TAG, "Team: process photo");
                byte[] bytePhoto = null;
                bytePhoto = Base64.decode(jsonPhoto, Base64.DEFAULT);
                Bitmap bmp = BitmapFactory.decodeByteArray(bytePhoto, 0, bytePhoto.length);
                setPhoto(bmp);
            }


        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

    }

    public Item(String item, int isOnShoppingList, int isInCart)
    {
        this.item = item;
        this.isOnShoppingList = isOnShoppingList;
        this.isInCart = isInCart;
    }
    public Item(int id, String item, int isOnShoppingList, int isInCart)
    {
        this.id = id;
        this.item = item;
        this.isOnShoppingList = isOnShoppingList;
        this.isInCart = isInCart;
    }
    public Item()
    {   }
    public String toString()
    {
        return  id + "|" + item + "|" + isOnShoppingList + "|" + isInCart;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setControlText(String value)
    {
        this.setItem(value);
        Log.d(TAG, "setControlText: " + value);
    }
}
