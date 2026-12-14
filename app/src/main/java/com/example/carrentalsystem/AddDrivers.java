package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.carrentalsystem.Models.DriverDetails;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddDrivers extends AppCompatActivity {

    EditText editText1;
    EditText editText2;
    EditText editText3;
    EditText editText4;
    EditText editText5;
    Button button;
    DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_drivers);
        UiHelper.bindBackButton(this);

        editText1 = findViewById(R.id.name);
        editText2 = findViewById(R.id.nic);
        editText3 = findViewById(R.id.licen);
        editText4 = findViewById(R.id.contact);
        editText5 = findViewById(R.id.email);
        button = findViewById(R.id.addbtn);

        ref = FirebaseDatabase.getInstance().getReference("Drivers");

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editText1.getText().toString().trim();
                String nic = editText2.getText().toString().trim();
                String licen = editText3.getText().toString().trim();
                String contact = editText4.getText().toString().trim();
                String email = editText5.getText().toString().trim();

                if (name.isEmpty()) {
                    editText1.setError("Driver name is required");
                } else if (nic.isEmpty()) {
                    editText2.setError("Driver NIC Number is required");
                } else if (licen.isEmpty()) {
                    editText3.setError("Driver license number is required");
                } else if (contact.isEmpty()) {
                    editText4.setError("Contact number is required");
                } else if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    editText5.setError("Valid email is required");
                } else {
                    String key = ref.push().getKey();
                    if (key == null) {
                        Toast.makeText(getApplicationContext(), "Failed to create driver ID", Toast.LENGTH_LONG).show();
                        return;
                    }
                    DriverDetails driverDetails = new DriverDetails(key, name, nic, licen, contact, email);
                    button.setEnabled(false);
                    ref.child(key).setValue(driverDetails)
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void unused) {
                                    button.setEnabled(true);
                                    Toast.makeText(getApplicationContext(), "Driver saved successfully", Toast.LENGTH_LONG).show();
                                    finish();
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    button.setEnabled(true);
                                    Toast.makeText(getApplicationContext(), "Failed to save driver: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                }
            }
        });
    }
}
