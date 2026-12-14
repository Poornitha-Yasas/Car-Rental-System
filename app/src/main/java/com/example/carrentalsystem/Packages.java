package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.carrentalsystem.Models.PackageDetails;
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

public class Packages extends AppCompatActivity {

    private ArrayList<PackageDetails> packages;
    private PackageAdapter adapter;
    private DatabaseReference ref;
    private ValueEventListener listListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_packages);
        UiHelper.bindBackButton(this);

        ListView listView = findViewById(R.id.listview);
        View emptyView = findViewById(R.id.emptyView);
        if (emptyView != null) {
            listView.setEmptyView(emptyView);
        }

        packages = new ArrayList<>();
        adapter = new PackageAdapter(Packages.this, R.layout.custom_package_details, packages);
        listView.setAdapter(adapter);
        ref = FirebaseDatabase.getInstance().getReference("Packages");

        listListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                packages.clear();

                for (DataSnapshot itemSnapshot : dataSnapshot.getChildren()) {
                    PackageDetails details = itemSnapshot.getValue(PackageDetails.class);
                    if (details != null) {
                        if (details.getId() == null) {
                            details.setId(itemSnapshot.getKey());
                        }
                        packages.add(details);
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Packages.this, "Failed to load packages: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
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
        TextView destinationText;
        TextView daysText;
        TextView priceText;
        Button editButton;
        Button deleteButton;
        ImageView imageView;
    }

    private class PackageAdapter extends ArrayAdapter<PackageDetails> {
        private final LayoutInflater inflater;
        private final Context appContext;
        private final List<PackageDetails> items;

        PackageAdapter(Context context, int resource, ArrayList<PackageDetails> objects) {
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
                view = inflater.inflate(R.layout.custom_package_details, parent, false);

                holder.nameText = view.findViewById(R.id.name);
                holder.destinationText = view.findViewById(R.id.destination);
                holder.daysText = view.findViewById(R.id.days);
                holder.priceText = view.findViewById(R.id.price);
                holder.editButton = view.findViewById(R.id.edit);
                holder.deleteButton = view.findViewById(R.id.delete);
                holder.imageView = view.findViewById(R.id.imageView2);

                view.setTag(holder);
            } else {
                holder = (ViewHolder) view.getTag();
            }

            final PackageDetails item = items.get(position);
            holder.nameText.setText(UiHelper.safe(item.getName(), "Rental Package"));
            holder.destinationText.setText("Destination: " + UiHelper.safe(item.getDestination(), "-"));
            holder.daysText.setText(UiHelper.safe(item.getDays(), "-") + " Days");
            holder.priceText.setText(UiHelper.formatPrice(item.getPrice()));
            ImageLoader.load(item.getImage(), holder.imageView);

            holder.deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    new AlertDialog.Builder(getContext())
                            .setTitle("Delete this package?")
                            .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    final String id = item.getId();
                                    if (id == null || id.isEmpty()) {
                                        Toast.makeText(appContext, "Missing package ID", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    FirebaseDatabase.getInstance().getReference("Packages").child(id).removeValue()
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void unused) {
                                                    Toast.makeText(appContext, "Package deleted", Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(appContext, "Missing package ID", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(getContext());
                    View dialogView = inflater.inflate(R.layout.custom_update_package_details, null);
                    dialogBuilder.setView(dialogView);

                    final EditText nameInput = dialogView.findViewById(R.id.name);
                    final EditText destinationInput = dialogView.findViewById(R.id.destination);
                    final EditText daysInput = dialogView.findViewById(R.id.days);
                    final EditText priceInput = dialogView.findViewById(R.id.price);
                    final Button updateButton = dialogView.findViewById(R.id.update);

                    final AlertDialog alertDialog = dialogBuilder.create();
                    alertDialog.show();

                    final DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Packages").child(id);
                    reference.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (isFinishing() || isDestroyed() || !alertDialog.isShowing()) {
                                return;
                            }
                            nameInput.setText(snapshot.child("name").getValue(String.class));
                            destinationInput.setText(snapshot.child("destination").getValue(String.class));
                            daysInput.setText(snapshot.child("days").getValue(String.class));
                            priceInput.setText(snapshot.child("price").getValue(String.class));
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(Packages.this, "Failed to load package: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });

                    updateButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String name = nameInput.getText().toString().trim();
                            String destination = destinationInput.getText().toString().trim();
                            String days = daysInput.getText().toString().trim();
                            String price = priceInput.getText().toString().trim();

                            if (name.isEmpty()) {
                                nameInput.setError("Package name is required");
                            } else if (destination.isEmpty()) {
                                destinationInput.setError("Destination name is required");
                            } else if (!UiHelper.isPositiveNumber(days)) {
                                daysInput.setError("Enter a valid number of days");
                            } else if (!UiHelper.isPositiveNumber(price)) {
                                priceInput.setError("Enter a valid package price");
                            } else {
                                Map<String, Object> updates = new HashMap<>();
                                updates.put("name", name);
                                updates.put("destination", destination);
                                updates.put("days", days);
                                updates.put("price", price);
                                reference.updateChildren(updates)
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {
                                                Toast.makeText(Packages.this, "Updated successfully", Toast.LENGTH_SHORT).show();
                                                alertDialog.dismiss();
                                            }
                                        })
                                        .addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Toast.makeText(Packages.this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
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
