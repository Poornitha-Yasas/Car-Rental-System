package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.carrentalsystem.Models.VehiclesDetails;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Vehicles extends AppCompatActivity {

    private ArrayList<VehiclesDetails> vehicles;
    private VehicleAdapter adapter;
    private DatabaseReference ref;
    private ValueEventListener listListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicles);
        UiHelper.bindBackButton(this);

        ListView listView = findViewById(R.id.listview);
        View emptyView = findViewById(R.id.emptyView);
        if (emptyView != null) {
            listView.setEmptyView(emptyView);
        }

        vehicles = new ArrayList<>();
        adapter = new VehicleAdapter(Vehicles.this, R.layout.custom_vehicle_details, vehicles);
        listView.setAdapter(adapter);
        ref = FirebaseDatabase.getInstance().getReference("Vehicles");

        listListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                vehicles.clear();

                for (DataSnapshot itemSnapshot : dataSnapshot.getChildren()) {
                    VehiclesDetails details = itemSnapshot.getValue(VehiclesDetails.class);
                    if (details != null) {
                        if (details.getId() == null) {
                            details.setId(itemSnapshot.getKey());
                        }
                        vehicles.add(details);
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Vehicles.this, "Failed to load vehicles: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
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
        TextView priceText;
        TextView seatsText;
        TextView modelText;
        TextView brandText;
        TextView vehicleNoText;
        ImageView imageView;
        Button editButton;
        Button deleteButton;
    }

    private class VehicleAdapter extends ArrayAdapter<VehiclesDetails> {
        private final LayoutInflater inflater;
        private final Context appContext;
        private final List<VehiclesDetails> items;

        VehicleAdapter(Context context, int resource, ArrayList<VehiclesDetails> objects) {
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
                view = inflater.inflate(R.layout.custom_vehicle_details, parent, false);

                holder.priceText = view.findViewById(R.id.price);
                holder.seatsText = view.findViewById(R.id.passenger);
                holder.modelText = view.findViewById(R.id.model);
                holder.brandText = view.findViewById(R.id.brand);
                holder.vehicleNoText = view.findViewById(R.id.vehicleno);
                holder.imageView = view.findViewById(R.id.imageView2);
                holder.editButton = view.findViewById(R.id.edit);
                holder.deleteButton = view.findViewById(R.id.delete);

                view.setTag(holder);
            } else {
                holder = (ViewHolder) view.getTag();
            }

            final VehiclesDetails item = items.get(position);
            holder.priceText.setText(UiHelper.formatPrice(item.getPrice()) + " / day");
            holder.seatsText.setText(UiHelper.safe(item.getPassenger(), "-") + " Seats");
            holder.modelText.setText(UiHelper.safe(item.getModel(), "Vehicle"));
            holder.brandText.setText(UiHelper.safe(item.getBrand(), "Fleet"));
            holder.vehicleNoText.setText(UiHelper.safe(item.getVehicleNo(), "-"));
            ImageLoader.load(item.getImage(), holder.imageView);

            holder.deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    new AlertDialog.Builder(getContext())
                            .setTitle("Delete this vehicle?")
                            .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    final String id = item.getId();
                                    if (id == null || id.isEmpty()) {
                                        Toast.makeText(appContext, "Missing vehicle ID", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    FirebaseDatabase.getInstance().getReference("Vehicles").child(id).removeValue()
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void unused) {
                                                    Toast.makeText(appContext, "Vehicle deleted", Toast.LENGTH_SHORT).show();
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
                    Intent intent = new Intent(Vehicles.this, UpdateVehicleDetails.class);
                    intent.putExtra("id", item.getId());
                    startActivity(intent);
                }
            });

            return view;
        }
    }
}
