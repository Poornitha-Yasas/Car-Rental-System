package com.example.carrentalsystem;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.carrentalsystem.Models.VehiclesDetails;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.IOException;

public class AddVehicles extends AppCompatActivity {

    EditText editText1;
    EditText editText2;
    EditText editText3;
    EditText editText4;
    EditText editText5;
    EditText editText6;
    EditText editText7;
    ImageView imageView;
    Button button;
    DatabaseReference ref;
    String Storage_Path = "All_Image_Uploads/";
    Uri FilePathUri;
    Bitmap selectedBitmap;
    StorageReference storageReference;
    ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_vehicles);
        UiHelper.bindBackButton(this);

        imageView = findViewById(R.id.imageView);
        editText1 = findViewById(R.id.number);
        editText2 = findViewById(R.id.model);
        editText3 = findViewById(R.id.price);
        editText4 = findViewById(R.id.brand);
        editText5 = findViewById(R.id.passenger);
        editText6 = findViewById(R.id.category);
        editText7 = findViewById(R.id.driver);
        button = findViewById(R.id.addbtn);

        ref = FirebaseDatabase.getInstance().getReference("Vehicles");
        storageReference = FirebaseStorage.getInstance().getReference();

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                new ActivityResultCallback<Uri>() {
                    @Override
                    public void onActivityResult(Uri uri) {
                        if (uri == null) {
                            return;
                        }
                        FilePathUri = uri;
                        try {
                            Bitmap bitmap = ImageLoader.decodeSampledBitmapFromUri(AddVehicles.this, uri, 800);
                            if (bitmap != null) {
                                selectedBitmap = bitmap;
                                imageView.setPadding(0, 0, 0, 0);
                                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                                imageView.setImageBitmap(bitmap);
                            }
                        } catch (IOException e) {
                            Toast.makeText(AddVehicles.this, "Could not read selected image", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pickImageLauncher.launch("image/*");
            }
        });

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UploadImageFileToFirebaseStorage();
            }
        });
    }

    public String GetFileExtension(Uri uri) {
        ContentResolver contentResolver = getContentResolver();
        MimeTypeMap mimeTypeMap = MimeTypeMap.getSingleton();
        String ext = mimeTypeMap.getExtensionFromMimeType(contentResolver.getType(uri));
        return (ext == null || ext.isEmpty()) ? "jpg" : ext;
    }

    public void UploadImageFileToFirebaseStorage() {
        final String number = editText1.getText().toString().trim();
        final String model = editText2.getText().toString().trim();
        final String price = editText3.getText().toString().trim();
        final String brand = editText4.getText().toString().trim();
        final String passenger = editText5.getText().toString().trim();
        final String category = editText6.getText().toString().trim();
        final String driver = editText7.getText().toString().trim();

        if (number.isEmpty()) {
            editText1.setError("Vehicle number is required");
            return;
        } else if (model.isEmpty()) {
            editText2.setError("Vehicle model is required");
            return;
        } else if (!UiHelper.isPositiveNumber(price)) {
            editText3.setError("Enter a valid positive price");
            return;
        } else if (brand.isEmpty()) {
            editText4.setError("Vehicle Brand is required");
            return;
        } else if (!UiHelper.isPositiveNumber(passenger)) {
            editText5.setError("Enter a valid passenger count");
            return;
        } else if (category.isEmpty()) {
            editText6.setError("Vehicle Category is required");
            return;
        } else if (driver.isEmpty()) {
            editText7.setError("Vehicle Driver is required");
            return;
        }

        button.setEnabled(false);

        if (FilePathUri == null) {
            saveVehicleRecord("", number, model, price, brand, passenger, category, driver);
            return;
        }

        StorageReference storageReference2nd = storageReference.child(
                Storage_Path + System.currentTimeMillis() + "." + GetFileExtension(FilePathUri));

        storageReference2nd.putFile(FilePathUri)
                .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                        taskSnapshot.getStorage().getDownloadUrl().addOnCompleteListener(
                                new OnCompleteListener<Uri>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Uri> task) {
                                        if (task.isSuccessful() && task.getResult() != null) {
                                            saveVehicleRecord(task.getResult().toString(), number, model, price, brand, passenger, category, driver);
                                        } else {
                                            String fallback = ImageLoader.encodeBitmapToDataUri(selectedBitmap);
                                            saveVehicleRecord(fallback, number, model, price, brand, passenger, category, driver);
                                        }
                                    }
                                });
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception exception) {
                        String fallback = ImageLoader.encodeBitmapToDataUri(selectedBitmap);
                        saveVehicleRecord(fallback, number, model, price, brand, passenger, category, driver);
                    }
                });
    }

    private void saveVehicleRecord(String fileLink, String number, String model, String price,
                                   String brand, String passenger, String category, String driver) {
        String key = ref.push().getKey();
        if (key == null) {
            button.setEnabled(true);
            Toast.makeText(getApplicationContext(), "Failed to create vehicle ID", Toast.LENGTH_LONG).show();
            return;
        }

        VehiclesDetails vehicles = new VehiclesDetails(key, fileLink, number, model, price, brand, passenger, category, driver);
        ref.child(key).setValue(vehicles)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        button.setEnabled(true);
                        Toast.makeText(getApplicationContext(), "Vehicle saved successfully", Toast.LENGTH_LONG).show();
                        if (!isFinishing()) {
                            finish();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        button.setEnabled(true);
                        Toast.makeText(AddVehicles.this, "Failed to save vehicle: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
