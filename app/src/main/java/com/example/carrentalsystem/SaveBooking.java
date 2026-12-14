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

import com.example.carrentalsystem.Models.BookingDetails;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SaveBooking extends AppCompatActivity {

    EditText editText1;
    EditText editText2;
    EditText editText3;
    EditText editText4;
    EditText editText5;
    TextView textView1;
    TextView textView2;
    Button button;
    DatabaseReference ref;
    ImageView imageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_save_booking);
        UiHelper.bindBackButton(this);

        textView1 = findViewById(R.id.number);
        textView2 = findViewById(R.id.price);
        editText1 = findViewById(R.id.rentaldays);
        editText2 = findViewById(R.id.rentdate);
        editText3 = findViewById(R.id.handover);
        editText4 = findViewById(R.id.customername);
        editText5 = findViewById(R.id.customercontact);
        button = findViewById(R.id.addbtn);
        imageView = findViewById(R.id.imageView2);

        ref = FirebaseDatabase.getInstance().getReference("Bookings");

        final String number = getIntent().getStringExtra("number");
        final String price = getIntent().getStringExtra("price");
        final String image = getIntent().getStringExtra("image");

        textView1.setText(number != null ? number : "");
        textView2.setText(price != null ? price : "");
        ImageLoader.load(image, imageView);

        Runnable syncDays = new Runnable() {
            @Override
            public void run() {
                long days = UiHelper.calculateDaysBetween(
                        editText2.getText().toString(),
                        editText3.getText().toString()
                );
                if (days > 0) {
                    editText1.setText(String.valueOf(days));
                    editText1.setError(null);
                }
            }
        };
        UiHelper.attachDatePicker(this, editText2, syncDays);
        UiHelper.attachDatePicker(this, editText3, syncDays);

        prefillCustomerProfile();

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String rentaldays = editText1.getText().toString().trim();
                String rentdate = editText2.getText().toString().trim();
                String handover = editText3.getText().toString().trim();
                String customername = editText4.getText().toString().trim();
                String customercontact = editText5.getText().toString().trim();

                if (!UiHelper.isPositiveNumber(rentaldays)) {
                    editText1.setError("Valid rental days required");
                } else if (rentdate.isEmpty()) {
                    editText2.setError("Rent date is required");
                } else if (handover.isEmpty()) {
                    editText3.setError("Hand over date is required");
                } else if (!UiHelper.isDateRangeValid(rentdate, handover)) {
                    editText3.setError("Hand over date must be on or after rent date");
                } else if (customername.isEmpty()) {
                    editText4.setError("Customer name is required");
                } else if (customercontact.isEmpty()) {
                    editText5.setError("Customer contact is required");
                } else {
                    String key = ref.push().getKey();
                    if (key == null) {
                        Toast.makeText(getApplicationContext(), "Failed to create booking ID", Toast.LENGTH_LONG).show();
                        return;
                    }
                    BookingDetails bookingDetails = new BookingDetails(
                            key,
                            image != null ? image : "",
                            number != null ? number : "",
                            price != null ? price : "",
                            rentaldays,
                            rentdate,
                            handover,
                            customername,
                            customercontact
                    );

                    button.setEnabled(false);
                    ref.child(key).setValue(bookingDetails)
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void unused) {
                                    button.setEnabled(true);
                                    Toast.makeText(getApplicationContext(), "Booking requested successfully", Toast.LENGTH_LONG).show();
                                    if (!isFinishing()) {
                                        finish();
                                    }
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    button.setEnabled(true);
                                    Toast.makeText(getApplicationContext(), "Booking failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                }
            }
        });
    }

    private void prefillCustomerProfile() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            return;
        }
        FirebaseDatabase.getInstance().getReference("User").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        String name = snapshot.child("name").getValue(String.class);
                        String phone = snapshot.child("phone").getValue(String.class);
                        if (name != null && !name.isEmpty() && editText4.getText().toString().trim().isEmpty()) {
                            editText4.setText(name);
                        }
                        if (phone != null && !phone.isEmpty() && editText5.getText().toString().trim().isEmpty()) {
                            editText5.setText(phone);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Optional prefill; ignore quietly
                    }
                });
    }
}
