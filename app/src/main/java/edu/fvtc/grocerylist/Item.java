package edu.fvtc.grocerylist;

public class Item {

    private String Description;
    private boolean IsOnShoppingList;
    private boolean IsInCart;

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

    public Item(String description, boolean isOnShoppingList, boolean isInCart)
    {
        Description = description;
        IsOnShoppingList = isOnShoppingList;
        IsInCart = isInCart;
    }
    public String toString()
    {
        return Description + "|" + IsOnShoppingList + "|" + IsInCart;
    }
}
