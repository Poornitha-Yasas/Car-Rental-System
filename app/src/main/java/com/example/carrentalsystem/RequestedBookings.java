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

import com.example.carrentalsystem.Models.BookingDetails;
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

public class RequestedBookings extends AppCompatActivity {

    private ArrayList<BookingDetails> bookings;
    private BookingAdapter adapter;
    private DatabaseReference ref;
    private ValueEventListener listListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_requested_bookings);
        UiHelper.bindBackButton(this);

        ListView listView = findViewById(R.id.listview);
        View emptyView = findViewById(R.id.emptyView);
        if (emptyView != null) {
            listView.setEmptyView(emptyView);
        }

        bookings = new ArrayList<>();
        adapter = new BookingAdapter(RequestedBookings.this, R.layout.custom_booking_details, bookings);
        listView.setAdapter(adapter);
        ref = FirebaseDatabase.getInstance().getReference("Bookings");

        listListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                bookings.clear();

                for (DataSnapshot itemSnapshot : dataSnapshot.getChildren()) {
                    BookingDetails details = itemSnapshot.getValue(BookingDetails.class);
                    if (details != null) {
                        if (details.getId() == null) {
                            details.setId(itemSnapshot.getKey());
                        }
                        bookings.add(details);
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(RequestedBookings.this, "Failed to load bookings: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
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
        TextView numberText;
        TextView priceText;
        TextView rentDateText;
        TextView handoverText;
        Button editButton;
        Button deleteButton;
        ImageView imageView;
    }

    private class BookingAdapter extends ArrayAdapter<BookingDetails> {
        private final LayoutInflater inflater;
        private final Context appContext;
        private final List<BookingDetails> items;

        BookingAdapter(Context context, int resource, ArrayList<BookingDetails> objects) {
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
                view = inflater.inflate(R.layout.custom_booking_details, parent, false);

                holder.numberText = view.findViewById(R.id.number);
                holder.priceText = view.findViewById(R.id.price);
                holder.rentDateText = view.findViewById(R.id.rentdate);
                holder.handoverText = view.findViewById(R.id.handover);
                holder.editButton = view.findViewById(R.id.edit);
                holder.deleteButton = view.findViewById(R.id.delete);
                holder.imageView = view.findViewById(R.id.imageView2);

                view.setTag(holder);
            } else {
                holder = (ViewHolder) view.getTag();
            }

            final BookingDetails item = items.get(position);
            holder.numberText.setText(UiHelper.safe(item.getNumber(), "Vehicle"));
            holder.priceText.setText(UiHelper.formatPrice(item.getPrice()));
            holder.rentDateText.setText("Pickup: " + UiHelper.safe(item.getRentdate(), "-"));
            holder.handoverText.setText("Return: " + UiHelper.safe(item.getHandover(), "-"));
            ImageLoader.load(item.getImage(), holder.imageView);

            holder.deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    new AlertDialog.Builder(getContext())
                            .setTitle("Delete this booking?")
                            .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    final String id = item.getId();
                                    if (id == null || id.isEmpty()) {
                                        Toast.makeText(appContext, "Missing booking ID", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    FirebaseDatabase.getInstance().getReference("Bookings").child(id).removeValue()
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void unused) {
                                                    Toast.makeText(appContext, "Booking deleted", Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(appContext, "Missing booking ID", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(getContext());
                    View dialogView = inflater.inflate(R.layout.custom_update_booking_details, null);
                    dialogBuilder.setView(dialogView);

                    final TextView numberView = dialogView.findViewById(R.id.number);
                    final TextView priceView = dialogView.findViewById(R.id.price);
                    final EditText rentalDaysInput = dialogView.findViewById(R.id.rentaldays);
                    final EditText rentDateInput = dialogView.findViewById(R.id.rentdate);
                    final EditText handoverInput = dialogView.findViewById(R.id.handover);
                    final EditText customerNameInput = dialogView.findViewById(R.id.customername);
                    final EditText customerContactInput = dialogView.findViewById(R.id.customercontact);
                    final Button saveButton = dialogView.findViewById(R.id.addbtn);
                    final ImageView previewImage = dialogView.findViewById(R.id.imageView2);

                    final AlertDialog alertDialog = dialogBuilder.create();
                    alertDialog.show();

                    Runnable syncDays = new Runnable() {
                        @Override
                        public void run() {
                            long days = UiHelper.calculateDaysBetween(
                                    rentDateInput.getText().toString(),
                                    handoverInput.getText().toString()
                            );
                            if (days > 0) {
                                rentalDaysInput.setText(String.valueOf(days));
                                rentalDaysInput.setError(null);
                            }
                        }
                    };
                    UiHelper.attachDatePicker(RequestedBookings.this, rentDateInput, syncDays);
                    UiHelper.attachDatePicker(RequestedBookings.this, handoverInput, syncDays);

                    final DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Bookings").child(id);
                    reference.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (isFinishing() || isDestroyed() || !alertDialog.isShowing()) {
                                return;
                            }
                            rentalDaysInput.setText(snapshot.child("rentaldate").getValue(String.class));
                            rentDateInput.setText(snapshot.child("rentdate").getValue(String.class));
                            handoverInput.setText(snapshot.child("handover").getValue(String.class));
                            customerNameInput.setText(snapshot.child("customername").getValue(String.class));
                            customerContactInput.setText(snapshot.child("customercontact").getValue(String.class));
                            numberView.setText(snapshot.child("number").getValue(String.class));
                            priceView.setText(snapshot.child("price").getValue(String.class));
                            ImageLoader.load(snapshot.child("image").getValue(String.class), previewImage);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(RequestedBookings.this, "Failed to load booking: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });

                    saveButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String rentalDays = rentalDaysInput.getText().toString().trim();
                            String rentDate = rentDateInput.getText().toString().trim();
                            String handover = handoverInput.getText().toString().trim();
                            String customerName = customerNameInput.getText().toString().trim();
                            String customerContact = customerContactInput.getText().toString().trim();

                            if (!UiHelper.isPositiveNumber(rentalDays)) {
                                rentalDaysInput.setError("Valid rental days required");
                            } else if (rentDate.isEmpty()) {
                                rentDateInput.setError("Rent date is required");
                            } else if (handover.isEmpty()) {
                                handoverInput.setError("Hand over date is required");
                            } else if (!UiHelper.isDateRangeValid(rentDate, handover)) {
                                handoverInput.setError("Hand over date must be on or after rent date");
                            } else if (customerName.isEmpty()) {
                                customerNameInput.setError("Customer name is required");
                            } else if (customerContact.isEmpty()) {
                                customerContactInput.setError("Customer contact is required");
                            } else {
                                Map<String, Object> updates = new HashMap<>();
                                updates.put("rentaldate", rentalDays);
                                updates.put("rentdate", rentDate);
                                updates.put("handover", handover);
                                updates.put("customername", customerName);
                                updates.put("customercontact", customerContact);
                                reference.updateChildren(updates)
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {
                                                Toast.makeText(RequestedBookings.this, "Updated successfully", Toast.LENGTH_SHORT).show();
                                                alertDialog.dismiss();
                                            }
                                        })
                                        .addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Toast.makeText(RequestedBookings.this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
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
