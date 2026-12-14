package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class CustomerHome extends AppCompatActivity {

    Button button1;
    Button button2;
    Button button3;
    Button button4;
    Button button5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home);

        button1 = findViewById(R.id.book);
        button2 = findViewById(R.id.pack);
        button3 = findViewById(R.id.packages);
        button4 = findViewById(R.id.addpackages);
        button5 = findViewById(R.id.drivers);

        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(CustomerHome.this, RequestedBookings.class));
            }
        });

        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(CustomerHome.this, BookVehicle.class));
            }
        });

        button3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(CustomerHome.this, RequestedBookings.class));
            }
        });

        button4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(CustomerHome.this, RequestedBookings.class));
            }
        });

        button5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showProfileDialog();
            }
        });
    }

    private void showProfileDialog() {
        final FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Not signed in", Toast.LENGTH_SHORT).show();
            return;
        }
        FirebaseDatabase.getInstance().getReference("User").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String name = snapshot.child("name").getValue(String.class);
                        String email = snapshot.child("email").getValue(String.class);
                        String age = snapshot.child("age").getValue(String.class);
                        String phone = snapshot.child("phone").getValue(String.class);

                        String displayEmail = (email != null && !email.isEmpty()) ? email : currentUser.getEmail();
                        StringBuilder info = new StringBuilder();
                        info.append("Name: ").append(UiHelper.safe(name, "-")).append("\n");
                        info.append("Email: ").append(UiHelper.safe(displayEmail, "-")).append("\n");
                        info.append("Age: ").append(UiHelper.safe(age, "-")).append("\n");
                        info.append("Phone: ").append(UiHelper.safe(phone, "-"));
                        presentProfileDialog(info.toString());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        String fallback = "Email: " + UiHelper.safe(currentUser.getEmail(), "-")
                                + "\n\n(Could not sync full profile: " + error.getMessage() + ")";
                        presentProfileDialog(fallback);
                    }
                });
    }

    private void presentProfileDialog(String message) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        new AlertDialog.Builder(CustomerHome.this)
                .setTitle("Customer Profile")
                .setMessage(message)
                .setPositiveButton("Close", null)
                .setNegativeButton("Sign Out", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        FirebaseAuth.getInstance().signOut();
                        Intent intent = new Intent(CustomerHome.this, ChooseActor.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                })
                .show();
    }
}
