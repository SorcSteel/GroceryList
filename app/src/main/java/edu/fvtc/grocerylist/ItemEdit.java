package edu.fvtc.grocerylist;

import static edu.fvtc.grocerylist.MainActivity.API;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class ItemEdit extends AppCompatActivity {
    public static final String TAG = "ItemEditActivity";
    final int PERMISSION_REQUEST_CAMERA = 103;
    final int PERMISSION_REQUEST_PHONE = 102;
    final int PERMISSION_REQUEST_LOCATION = 101;
    final int CAMERA_REQUEST = 1888;
    Item item;
    //ArrayList<Item> items;
    int itemId;
    boolean loading = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_item_edit);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        Bundle extras = getIntent().getExtras();
        this.setTitle("Item Id: " + extras.getInt("itemid"));
        itemId = extras.getInt("itemid");

        initSaveButton();
        initTextChanged(R.id.etName);
        initImageButton();

        initToggleButton();


        // temp
        //items = ItemListActivity.readFromTextFile(this);

        if(itemId == -1)
        {
            // New Item
            item = new Item();
        }
        else {
            // Edit an existing item.
            //item = items.get(itemId - 1);
            initItem(itemId);
        }

        //RebindScreen();
        setForEditing(false);
        loading = false;
    }

    private void initImageButton() {
        ImageButton ib = findViewById(R.id.imgItemPhoto);
        ib.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= 23) {
                    if (ContextCompat.checkSelfPermission(ItemEdit.this, android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(ItemEdit.this, android.Manifest.permission.CAMERA)) {
                            Snackbar.make(findViewById(R.id.main), "The app needs permission to take pictures.", Snackbar.LENGTH_INDEFINITE).setAction("Ok", new View.OnClickListener() {
                                        @Override
                                        public void onClick(View view) {

                                            ActivityCompat.requestPermissions(ItemEdit.this, new String[]{ android.Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
                                        }
                                    })
                                    .show();
                        } else {
                            ActivityCompat.requestPermissions(ItemEdit.this, new String[]{android.Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
                        }
                    }
                    else {
                        takePhoto();
                    }
                } else {
                    takePhoto();
                }
            }
        });
    }
    public void takePhoto() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        someActivityResultLauncher.launch(cameraIntent);
    }
    ActivityResultLauncher<Intent> someActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    Log.d(TAG, "onActivityResult: ");
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // There are no request codes
                        Log.d(TAG, "onActivityResult: set bitmap");
                        Bitmap photo = (Bitmap) result.getData().getExtras().get("data");
                        Bitmap scaledPhoto = Bitmap.createScaledBitmap(photo,144,144,true);
                        ImageButton imageContact = (ImageButton) findViewById(R.id.imgItemPhoto);
                        imageContact.setImageBitmap(scaledPhoto);
                        item.setPhoto(scaledPhoto);
                        Log.d(TAG, "onActivityResult: Set Bitmap");

                    }
                }
            });

    private void initItem(int itemId) {

        try{
            Log.d(TAG, "initItem: Start" + itemId);

            RestClient.execGetOneRequest(API + "/" + itemId,
                    this,
                    new VolleyCallback() {
                        @Override
                        public <T> void onSuccess(ArrayList<T> result) {
                            item = (Item)result.get(0);
                            Log.d(TAG, "onSuccess: " + item.getItem());
                            ItemEdit.this.setTitle(item.getItem());
                            RebindScreen();
                        }
                    }, Item.class);

            Log.d(TAG, "initItem: End");
        }
        catch(Exception e)
        {
            Log.d(TAG, "initItem: " + e.getMessage());
        }
    }

    private void initToggleButton() {
        ToggleButton toggleButton = findViewById(R.id.toggleButtonEdit);
        toggleButton.setChecked(false);
        toggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setForEditing(toggleButton.isChecked());
            }
        });
    }

    private void setForEditing(boolean checked) {
        EditText editName = findViewById(R.id.etName);

        editName.setEnabled(checked);
        ImageButton picture = findViewById(R.id.imgItemPhoto);
        picture.setEnabled(checked);

        if(checked)
            editName.requestFocus();
        else {
            ScrollView scrollView = findViewById(R.id.scrollView);
            scrollView.fullScroll(ScrollView.FOCUS_UP);
        }

    }

    private void initSaveButton() {
        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                    // Update Item
                    //items.set(itemId-1, item);
                    Log.d(TAG, "onClick: Update" + item.toString());
                    RestClient.execPutRequest(item,
                            API + "/" + itemId,
                            ItemEdit.this,
                            new VolleyCallback() {
                                @Override
                                public <T> void onSuccess(ArrayList<T> result) {
                                    item.setId(((Item)result.get(0)).getId());
                                    Log.d(TAG, "onSuccess: ");
                                }
                            }, Item.class);
                    Log.d(TAG, "onClick: End with Update");
                }

                //FileIO.writeFile(ItemListActivity.FILENAME,
                //                 ItemEditActivity.this,
                //                ItemListActivity.createItemArray(items));
        });
    }

    private void initTextChanged(int controlId)
    {
        EditText editText = findViewById(controlId);

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                Log.d(TAG, "afterTextChanged: ");
                if(!loading)
                    item.setControlText(s.toString());

            }
        });
    }

    private void RebindScreen() {
        EditText editName = findViewById(R.id.etName);

        editName.setText(item.getItem());
        ImageButton itemPhoto = findViewById(R.id.imgItemPhoto);

        if(item.getPhoto() != null)
        {
            itemPhoto.setImageBitmap(item.getPhoto());
        }


    }
}