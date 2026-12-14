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

import com.example.carrentalsystem.Models.PackageDetails;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class BookVehicle extends AppCompatActivity {

    private ArrayList<PackageDetails> packages;
    private BookingPackageAdapter adapter;
    private DatabaseReference ref;
    private ValueEventListener listListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_vehicle);
        UiHelper.bindBackButton(this);

        ListView listView = findViewById(R.id.listview);
        View emptyView = findViewById(R.id.emptyView);
        if (emptyView != null) {
            listView.setEmptyView(emptyView);
        }

        packages = new ArrayList<>();
        adapter = new BookingPackageAdapter(BookVehicle.this, R.layout.custom_book_vehicle_details, packages);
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
                Toast.makeText(BookVehicle.this, "Failed to load packages: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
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
        Button bookButton;
        ImageView imageView;
    }

    private class BookingPackageAdapter extends ArrayAdapter<PackageDetails> {
        private final LayoutInflater inflater;
        private final List<PackageDetails> items;

        BookingPackageAdapter(Context context, int resource, ArrayList<PackageDetails> objects) {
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
                view = inflater.inflate(R.layout.custom_book_vehicle_details, parent, false);

                holder.nameText = view.findViewById(R.id.name);
                holder.destinationText = view.findViewById(R.id.destination);
                holder.daysText = view.findViewById(R.id.days);
                holder.priceText = view.findViewById(R.id.price);
                holder.bookButton = view.findViewById(R.id.book);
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

            holder.bookButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(BookVehicle.this, SaveBooking.class);
                    intent.putExtra("id", item.getId());
                    intent.putExtra("number", item.getNumber());
                    intent.putExtra("image", item.getImage());
                    intent.putExtra("price", item.getPrice());
                    startActivity(intent);
                }
            });

            return view;
        }
    }
}
