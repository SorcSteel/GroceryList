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
    private int Id;
    private String Description;
    private boolean IsOnShoppingList;
    private boolean IsInCart;
    private String Owner;
    private Double Longitude;
    private Double Latitude;
    private String photoJson;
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
    private Bitmap photo;

    public String getDescription() {
        return Description;
    }

    public void setDescription(String description) {
        Description = description;
    }

    public boolean isOnShoppingList() {
        return IsOnShoppingList;
    }

    public void setOnShoppingList(boolean onShoppingList) {
        IsOnShoppingList = onShoppingList;
    }

    public boolean isInCart() {
        return IsInCart;
    }

    public void setInCart(boolean inCart) {
        IsInCart = inCart;
    }

    public Item(int id,
                String description,
                Boolean isOnShoppingList,
                Boolean isInCart,
                String owner,
                Double latitude,
                Double longitude,
                String photoJson)
    {
        this.Id = id;
        this.Description = description;
        this.IsOnShoppingList = isOnShoppingList;
        this.IsInCart = isInCart;
        this.Owner = owner;
        this.Latitude = latitude;
        this.Longitude = longitude;
        this.photoJson = photoJson;
    }
    public Item(JSONObject item) {
        try {
            this.setId(item.getInt("id"));
            this.setDescription(item.getString("description"));
            this.setOnShoppingList(item.getBoolean("isOnShoppingList"));
            this.setInCart(item.getBoolean("isInCart"));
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

    public Item(String description, boolean isOnShoppingList, boolean isInCart)
    {
        Description = description;
        IsOnShoppingList = isOnShoppingList;
        IsInCart = isInCart;
    }
    public Item(int id, String description, boolean isOnShoppingList, boolean isInCart)
    {
        Id = id;
        Description = description;
        IsOnShoppingList = isOnShoppingList;
        IsInCart = isInCart;
    }
    public Item()
    {   }
    public String toString()
    {
        return  Id + "|" + Description + "|" + IsOnShoppingList + "|" + IsInCart;
    }

    public int getId() {
        return Id;
    }

    public void setId(int id) {
        Id = id;
    }

    public String getOwner() {
        return Owner;
    }

    public void setOwner(String owner) {
        Owner = owner;
    }

    public Double getLongitude() {
        return Longitude;
    }

    public void setLongitude(Double longitude) {
        Longitude = longitude;
    }

    public Double getLatitude() {
        return Latitude;
    }

    public void setLatitude(Double latitude) {
        Latitude = latitude;
    }
}
