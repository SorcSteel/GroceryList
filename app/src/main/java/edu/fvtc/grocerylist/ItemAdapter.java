package edu.fvtc.grocerylist;

import static edu.fvtc.grocerylist.MainActivity.API;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Picture;
import android.text.Layout;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ItemAdapter extends RecyclerView.Adapter {
    private ArrayList<Item> itemData;
    private View.OnClickListener onItemClickListener;
    public static final String TAG = "ItemAdapter";

    private Context parentContext;

    public class ItemViewHolder extends RecyclerView.ViewHolder {

        private TextView tvItemName;
        private CheckBox checkBox;
        private ImageButton imageButtonPhoto;

        //private View.OnClickListener onClickListener;
        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            checkBox = itemView.findViewById(R.id.chkbx);
            imageButtonPhoto = itemView.findViewById(R.id.imageButton);

            itemView.setTag(this);
            itemView.setOnClickListener(onItemClickListener);
        }

        public TextView getTvItemName() {
            return tvItemName;
        }

        public CheckBox getCheckBox() {
            return checkBox;
        }

        public ImageButton getImageButtonPhoto()
        {
            return imageButtonPhoto;
        }

    }


    public ItemAdapter(ArrayList<Item> data, Context context) {
        itemData = data;
        Log.d(TAG, "ItemAdapter: " + data.size());
        parentContext = context;
    }

    public void setOnItemClickListener(View.OnClickListener itemClickListener) {
        Log.d(TAG, "setOnItemClickListener: ");
        onItemClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.complex_item_view, parent, false);
        return new ItemViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Log.d(TAG, "onBindViewHolder: " + itemData.get(position));
        ItemViewHolder itemViewHolder = (ItemViewHolder) holder;

        GroceryListDataSource ds = new GroceryListDataSource(parentContext);


        if (MainActivity.LIST == 2) {
            // if were showing the shopping list
            boolean checked;
            Item item = itemData.get(position);

            for (int i = 0; i < itemData.size(); i++) {
                Log.d(TAG, "onBindViewHolder: " + itemData.get(position).getItem());
                itemViewHolder.getTvItemName().setText(itemData.get(position).getItem());
                if (itemData.get(position).isInCart() == 1) {
                    checked = true;
                }
                else {
                    checked = false;
                }
                itemViewHolder.getCheckBox().setChecked(checked);

                Bitmap itemPhoto = item.getPhoto();
                if(itemPhoto != null) {
                    itemViewHolder.getImageButtonPhoto().setImageBitmap(itemPhoto);
                }
                else {
                    itemViewHolder.getImageButtonPhoto().setImageResource(R.drawable.ic_launcher_foreground);
                }

                itemViewHolder.getCheckBox().setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                        Log.d(TAG, "onCheckedChanged: shopping changed");
                        int isInCart = itemData.get(position).isInCart();
                        //itemViewHolder.getCheckBox().setChecked(!isInCart);
                        if (isInCart == 1) {
                            itemData.get(position).setInCart(0);
                        }
                        else {
                            itemData.get(position).setInCart(1);
                        }
                        ds.update(itemData.get(position));
                        RestClient.execPutRequest(itemData.get(position),
                                API + "/" + itemData.get(position).getId(),
                                parentContext,
                                new VolleyCallback() {
                                    @Override
                                    public <T> void onSuccess(ArrayList<T> result) {
                                        itemData.remove(itemData.get(position));
                                        Log.d(TAG, "onSuccess: ");
                                    }
                                }, Item.class);
                        notifyDataSetChanged();
                    }
                });
            }
        } else {
            // If showing master list
            boolean checked;
            Item item = itemData.get(position);
            itemViewHolder.getTvItemName().setText(itemData.get(position).getItem());

            if (itemData.get(position).isOnShoppingList() == 1) {
                checked = true;
            }
            else {
                checked = false;
            }
            itemViewHolder.getCheckBox().setChecked(checked);

            Bitmap itemPhoto = item.getPhoto();
            if(itemPhoto != null) {
                itemViewHolder.getImageButtonPhoto().setImageBitmap(itemPhoto);
            }
            else {
                itemViewHolder.getImageButtonPhoto().setImageResource(R.drawable.ic_launcher_foreground);
            }

            itemViewHolder.getCheckBox().setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                    Log.d(TAG, "onCheckedChanged: master changed");
                    int isInShoppingList = itemData.get(position).isOnShoppingList();
                    //itemViewHolder.getCheckBox().setChecked(!isInShoppingList);
                    if (isInShoppingList == 1) {
                        itemData.get(position).setOnShoppingList(0);
                    }
                    else {
                        itemData.get(position).setOnShoppingList(1);
                    }
                    ds.update(itemData.get(position));
                    RestClient.execPutRequest(itemData.get(position),
                            API + "/" + itemData.get(position).getId(),
                            parentContext,
                            new VolleyCallback() {
                                @Override
                                public <T> void onSuccess(ArrayList<T> result) {
                                    itemData.remove(itemData.get(position));
                                    Log.d(TAG, "onSuccess: ");
                                }
                            }, Item.class);
                    notifyDataSetChanged();
                }
            });
        }

    }


    private void deleteItem(int position) {
        itemData.remove(position);
    }

    @Override
    public int getItemCount() {
        return itemData.size();
    }
}
