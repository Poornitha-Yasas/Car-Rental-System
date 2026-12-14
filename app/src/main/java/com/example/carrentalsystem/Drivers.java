package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.carrentalsystem.Models.DriverDetails;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Drivers extends AppCompatActivity {

    private ArrayList<DriverDetails> drivers;
    private DriverAdapter adapter;
    private DatabaseReference ref;
    private ValueEventListener listListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drivers);
        UiHelper.bindBackButton(this);

        ListView listView = findViewById(R.id.listview);
        View emptyView = findViewById(R.id.emptyView);
        if (emptyView != null) {
            listView.setEmptyView(emptyView);
        }

        drivers = new ArrayList<>();
        adapter = new DriverAdapter(Drivers.this, R.layout.custom_driver_details, drivers);
        listView.setAdapter(adapter);
        ref = FirebaseDatabase.getInstance().getReference("Drivers");

        listListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                drivers.clear();

                for (DataSnapshot itemSnapshot : dataSnapshot.getChildren()) {
                    DriverDetails details = itemSnapshot.getValue(DriverDetails.class);
                    if (details != null) {
                        if (details.getId() == null) {
                            details.setId(itemSnapshot.getKey());
                        }
                        drivers.add(details);
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Drivers.this, "Failed to load drivers: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        ref.addValueEventListener(listListener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ref != null && listListener != null) {
            ref.removeEventListener(listListener);
        }
    }

    private static class ViewHolder {
        TextView nameText;
        TextView nicText;
        TextView licenseText;
        TextView contactText;
        TextView emailText;
        Button editButton;
        Button deleteButton;
    }

    private class DriverAdapter extends ArrayAdapter<DriverDetails> {
        private final LayoutInflater inflater;
        private final Context appContext;
        private final List<DriverDetails> items;

        DriverAdapter(Context context, int resource, ArrayList<DriverDetails> objects) {
            super(context, resource, objects);
            appContext = context;
            items = objects;
            inflater = LayoutInflater.from(context);
        }

        @SuppressLint("SetTextI18n")
        @Override
        public View getView(int position, View view, ViewGroup parent) {
            final ViewHolder holder;
            if (view == null) {
                holder = new ViewHolder();
                view = inflater.inflate(R.layout.custom_driver_details, parent, false);

                holder.nameText = view.findViewById(R.id.name);
                holder.nicText = view.findViewById(R.id.nic);
                holder.licenseText = view.findViewById(R.id.licen);
                holder.contactText = view.findViewById(R.id.contact);
                holder.emailText = view.findViewById(R.id.email);
                holder.editButton = view.findViewById(R.id.edit);
                holder.deleteButton = view.findViewById(R.id.delete);

                view.setTag(holder);
            } else {
                holder = (ViewHolder) view.getTag();
            }

            final DriverDetails item = items.get(position);
            holder.nameText.setText(UiHelper.safe(item.getName(), "Driver"));
            holder.nicText.setText("NIC: " + UiHelper.safe(item.getNic(), "-"));
            holder.licenseText.setText("License: " + UiHelper.safe(item.getLicen(), "-"));
            holder.contactText.setText(UiHelper.safe(item.getContact(), "-"));
            holder.emailText.setText("Email: " + UiHelper.safe(item.getEmail(), "-"));

            holder.deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    new AlertDialog.Builder(getContext())
                            .setTitle("Delete this driver?")
                            .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    final String id = item.getId();
                                    if (id == null || id.isEmpty()) {
                                        Toast.makeText(appContext, "Missing driver ID", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    FirebaseDatabase.getInstance().getReference("Drivers").child(id).removeValue()
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void unused) {
                                                    Toast.makeText(appContext, "Driver deleted", Toast.LENGTH_SHORT).show();
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Toast.makeText(appContext, "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                                }
                                            });
                                }
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                }
            });

            holder.editButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    final String id = item.getId();
                    if (id == null || id.isEmpty()) {
                        Toast.makeText(appContext, "Missing driver ID", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(getContext());
                    View dialogView = inflater.inflate(R.layout.custom_update_driver, null);
                    dialogBuilder.setView(dialogView);

                    final EditText nameInput = dialogView.findViewById(R.id.name);
                    final EditText nicInput = dialogView.findViewById(R.id.nic);
                    final EditText licenseInput = dialogView.findViewById(R.id.licen);
                    final EditText contactInput = dialogView.findViewById(R.id.contact);
                    final EditText emailInput = dialogView.findViewById(R.id.email);
                    final Button updateButton = dialogView.findViewById(R.id.updatebtn);

                    final AlertDialog alertDialog = dialogBuilder.create();
                    alertDialog.show();

                    final DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Drivers").child(id);
                    reference.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (isFinishing() || isDestroyed() || !alertDialog.isShowing()) {
                                return;
                            }
                            nameInput.setText(snapshot.child("name").getValue(String.class));
                            nicInput.setText(snapshot.child("nic").getValue(String.class));
                            licenseInput.setText(snapshot.child("licen").getValue(String.class));
                            contactInput.setText(snapshot.child("contact").getValue(String.class));
                            emailInput.setText(snapshot.child("email").getValue(String.class));
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(Drivers.this, "Failed to load driver: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });

                    updateButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String name = nameInput.getText().toString().trim();
                            String nic = nicInput.getText().toString().trim();
                            String licen = licenseInput.getText().toString().trim();
                            String contact = contactInput.getText().toString().trim();
                            String email = emailInput.getText().toString().trim();

                            if (name.isEmpty()) {
                                nameInput.setError("Driver name is required");
                            } else if (nic.isEmpty()) {
                                nicInput.setError("Driver NIC Number is required");
                            } else if (licen.isEmpty()) {
                                licenseInput.setError("Driver license number is required");
                            } else if (contact.isEmpty()) {
                                contactInput.setError("Contact number is required");
                            } else if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                                emailInput.setError("Valid email is required");
                            } else {
                                Map<String, Object> updates = new HashMap<>();
                                updates.put("name", name);
                                updates.put("nic", nic);
                                updates.put("licen", licen);
                                updates.put("contact", contact);
                                updates.put("email", email);
                                reference.updateChildren(updates)
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {
                                                Toast.makeText(Drivers.this, "Updated successfully", Toast.LENGTH_SHORT).show();
                                                alertDialog.dismiss();
                                            }
                                        })
                                        .addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Toast.makeText(Drivers.this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                            }
                                        });
                            }
                        }
                    });
                }
            });

            return view;
        }
    }
}
