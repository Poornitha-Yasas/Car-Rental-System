package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class UpdateVehicleDetails extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_vehicle_details);
        UiHelper.bindBackButton(this);

        final EditText editText1 = findViewById(R.id.unumber);
        final EditText editText2 = findViewById(R.id.umodel);
        final EditText editText3 = findViewById(R.id.uprice);
        final EditText editText4 = findViewById(R.id.ubrand);
        final EditText editText5 = findViewById(R.id.upassenger);
        final EditText editText6 = findViewById(R.id.ucategory);
        final EditText editText7 = findViewById(R.id.udriver);
        final Button buttonupdate = findViewById(R.id.updatebtn);
        final ImageView imageView = findViewById(R.id.uimageView3);

        String idd = getIntent().getStringExtra("id");
        if (idd == null || idd.isEmpty()) {
            Toast.makeText(this, "Missing vehicle ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        final DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Vehicles").child(idd);
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                String image = snapshot.child("image").getValue(String.class);
                String vehicleNo = snapshot.child("vehicleNo").getValue(String.class);
                String model = snapshot.child("model").getValue(String.class);
                String price = snapshot.child("price").getValue(String.class);
                String brand = snapshot.child("brand").getValue(String.class);
                String passenger = snapshot.child("passenger").getValue(String.class);
                String category = snapshot.child("category").getValue(String.class);
                String driver = snapshot.child("driver").getValue(String.class);

                editText1.setText(vehicleNo);
                editText2.setText(model);
                editText3.setText(price);
                editText4.setText(brand);
                editText5.setText(passenger);
                editText6.setText(category);
                editText7.setText(driver);
                ImageLoader.load(image, imageView);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UpdateVehicleDetails.this, "Failed to load vehicle: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        buttonupdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String number = editText1.getText().toString().trim();
                final String model = editText2.getText().toString().trim();
                final String price = editText3.getText().toString().trim();
                final String brand = editText4.getText().toString().trim();
                final String passenger = editText5.getText().toString().trim();
                final String category = editText6.getText().toString().trim();
                final String driver = editText7.getText().toString().trim();

                if (number.isEmpty()) {
                    editText1.setError("Vehicle number is required");
                } else if (model.isEmpty()) {
                    editText2.setError("Vehicle model is required");
                } else if (!UiHelper.isPositiveNumber(price)) {
                    editText3.setError("Enter a valid positive price");
                } else if (brand.isEmpty()) {
                    editText4.setError("Vehicle Brand is required");
                } else if (!UiHelper.isPositiveNumber(passenger)) {
                    editText5.setError("Enter a valid passenger count");
                } else if (category.isEmpty()) {
                    editText6.setError("Vehicle Category is required");
                } else if (driver.isEmpty()) {
                    editText7.setError("Vehicle Driver is required");
                } else {
                    Map<String, Object> map = new HashMap<>();
                    map.put("vehicleNo", number);
                    map.put("model", model);
                    map.put("price", price);
                    map.put("brand", brand);
                    map.put("passenger", passenger);
                    map.put("category", category);
                    map.put("driver", driver);

                    buttonupdate.setEnabled(false);
                    reference.updateChildren(map)
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void unused) {
                                    buttonupdate.setEnabled(true);
                                    Toast.makeText(UpdateVehicleDetails.this, "Updated successfully", Toast.LENGTH_SHORT).show();
                                    finish();
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    buttonupdate.setEnabled(true);
                                    Toast.makeText(UpdateVehicleDetails.this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                }
            }
        });
    }
}
