package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Context;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AddPackages extends AppCompatActivity {

    private ArrayList<VehiclesDetails> vehicles;
    private VehiclePickerAdapter adapter;
    private DatabaseReference ref;
    private ValueEventListener listListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_packages);
        UiHelper.bindBackButton(this);

        ListView listView = findViewById(R.id.listview);
        View emptyView = findViewById(R.id.emptyView);
        if (emptyView != null) {
            listView.setEmptyView(emptyView);
        }

        vehicles = new ArrayList<>();
        adapter = new VehiclePickerAdapter(AddPackages.this, R.layout.custom_add_package, vehicles);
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
                Toast.makeText(AddPackages.this, "Failed to load vehicles: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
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
        Button createButton;
    }

    private class VehiclePickerAdapter extends ArrayAdapter<VehiclesDetails> {
        private final LayoutInflater inflater;
        private final List<VehiclesDetails> items;

        VehiclePickerAdapter(Context context, int resource, ArrayList<VehiclesDetails> objects) {
            super(context, resource, objects);
            items = objects;
            inflater = LayoutInflater.from(context);
        }

        @SuppressLint("SetTextI18n")
        @Override
        public View getView(int position, View view, ViewGroup parent) {
            final ViewHolder holder;
            if (view == null) {
                holder = new ViewHolder();
                view = inflater.inflate(R.layout.custom_add_package, parent, false);

                holder.priceText = view.findViewById(R.id.price);
                holder.seatsText = view.findViewById(R.id.passenger);
                holder.modelText = view.findViewById(R.id.model);
                holder.brandText = view.findViewById(R.id.brand);
                holder.vehicleNoText = view.findViewById(R.id.vehicleno);
                holder.imageView = view.findViewById(R.id.imageView2);
                holder.createButton = view.findViewById(R.id.add);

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

            holder.createButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(AddPackages.this, SavePackage.class);
                    intent.putExtra("id", item.getId());
                    intent.putExtra("number", item.getVehicleNo());
                    intent.putExtra("model", item.getModel());
                    intent.putExtra("brand", item.getBrand());
                    intent.putExtra("image", item.getImage());
                    startActivity(intent);
                }
            });

            return view;
        }
    }
}
