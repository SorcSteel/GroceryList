package edu.fvtc.grocerylist;
import android.content.Context;
import android.text.Layout;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ItemAdapter extends RecyclerView.Adapter {
    private ArrayList<Item> itemData;
    private View.OnClickListener onItemClickListener;
    public static final String TAG = "ItemAdapter";

    private Context parentContext;

    public class ItemViewHolder extends RecyclerView.ViewHolder{

        public TextView tvItemName;
        public CheckBox checkBox;

        //private View.OnClickListener onClickListener;
        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            checkBox = itemView.findViewById(R.id.chkbx);

            itemView.setTag(this);
            itemView.setOnClickListener(onItemClickListener);
        }

        public TextView getTvItemName()
        {
            return tvItemName;
        }
        public CheckBox getCheckBox()
        {
            return checkBox;
        }

    }


    public ItemAdapter(ArrayList<Item> data, Context context)
    {
        itemData = data;
        Log.d(TAG, "ItemAdapter: " + data.size());
        parentContext = context;
    }

    public void setOnItemClickListener(View.OnClickListener itemClickListener)
    {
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


        if(MainActivity.LIST == 2)
        {
            // if were showing the shopping list
            Log.d(TAG, "onBindViewHolder: " + itemData.get(position).getDescription());
            itemViewHolder.getTvItemName().setText(itemData.get(position).getDescription());
            itemViewHolder.getCheckBox().setChecked(itemData.get(position).isInCart());

        }
        else {
            itemViewHolder.getTvItemName().setText(itemData.get(position).getDescription());
            itemViewHolder.getCheckBox().setChecked(itemData.get(position).isOnShoppingList());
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
