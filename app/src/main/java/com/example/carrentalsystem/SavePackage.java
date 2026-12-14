package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.carrentalsystem.Models.PackageDetails;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SavePackage extends AppCompatActivity {

    EditText editText1;
    EditText editText2;
    EditText editText3;
    EditText editText4;
    TextView textView1;
    TextView textView2;
    TextView textView3;
    Button button;
    DatabaseReference ref;
    ImageView imageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_save_package);
        UiHelper.bindBackButton(this);

        textView1 = findViewById(R.id.number);
        textView2 = findViewById(R.id.model);
        textView3 = findViewById(R.id.brand);
        editText1 = findViewById(R.id.name);
        editText2 = findViewById(R.id.destination);
        editText3 = findViewById(R.id.days);
        editText4 = findViewById(R.id.price);
        button = findViewById(R.id.addbtn);
        imageView = findViewById(R.id.imageView2);

        ref = FirebaseDatabase.getInstance().getReference("Packages");

        final String number = getIntent().getStringExtra("number");
        final String model = getIntent().getStringExtra("model");
        final String brand = getIntent().getStringExtra("brand");
        final String image = getIntent().getStringExtra("image");

        textView1.setText(number != null ? number : "");
        textView2.setText(model != null ? model : "");
        textView3.setText(brand != null ? brand : "");
        ImageLoader.load(image, imageView);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editText1.getText().toString().trim();
                String destination = editText2.getText().toString().trim();
                String days = editText3.getText().toString().trim();
                String price = editText4.getText().toString().trim();

                if (name.isEmpty()) {
                    editText1.setError("Package name is required");
                } else if (destination.isEmpty()) {
                    editText2.setError("Destination name is required");
                } else if (!UiHelper.isPositiveNumber(days)) {
                    editText3.setError("Enter a valid number of days");
                } else if (!UiHelper.isPositiveNumber(price)) {
                    editText4.setError("Enter a valid package price");
                } else {
                    String key = ref.push().getKey();
                    if (key == null) {
                        Toast.makeText(getApplicationContext(), "Failed to create package ID", Toast.LENGTH_LONG).show();
                        return;
                    }
                    PackageDetails packageDetails = new PackageDetails(
                            key,
                            image != null ? image : "",
                            number != null ? number : "",
                            model != null ? model : "",
                            brand != null ? brand : "",
                            name,
                            destination,
                            days,
                            price
                    );

                    button.setEnabled(false);
                    ref.child(key).setValue(packageDetails)
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void unused) {
                                    button.setEnabled(true);
                                    Toast.makeText(getApplicationContext(), "Package saved successfully", Toast.LENGTH_LONG).show();
                                    finish();
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    button.setEnabled(true);
                                    Toast.makeText(getApplicationContext(), "Failed to save package: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                }
            }
        });
    }
}
