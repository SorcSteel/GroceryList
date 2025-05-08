package edu.fvtc.grocerylist;


import java.util.ArrayList;

public interface VolleyCallback {
    <T> void onSuccess(ArrayList<T> result);
}
