package edu.fvtc.grocerylist;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SetOwner extends AppCompatActivity {
public static final String TAG = "SetOwner";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_set_owner);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Log.d(TAG, "onCreate: Start");
        initSaveOwnerButton();
    }

    private void initSaveOwnerButton() {
        Button btnSaveOwner = findViewById(R.id.btnSave);

        btnSaveOwner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EditText etOwner = findViewById(R.id.etOwner);
                String owner = etOwner.getText().toString();
                getSharedPreferences("owner",
                        Context.MODE_PRIVATE)
                        .edit()
                        .putString("owner", owner)
                        .apply();
            }
        });
    }
}