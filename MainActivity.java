package com.example.electricitybill;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.telephony.SmsManager;

public class MainActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 100;
    private EditText etName, etUnits, etMobile;
    private TextView tvResult;
    private Button btnCalculate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etUnits = findViewById(R.id.etUnits);
        etMobile = findViewById(R.id.etMobile);
        tvResult = findViewById(R.id.tvResult);
        btnCalculate = findViewById(R.id.btnCalculate);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPermissionAndProcess();
            }
        });
    }

    private void checkPermissionAndProcess() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
        } else {
            showConfirmationDialog();
        }
    }

    private void showConfirmationDialog() {
        String name = etName.getText().toString().trim();
        String unitsStr = etUnits.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();

        // 1. Validate all fields are not empty
        if (name.isEmpty() || unitsStr.isEmpty() || mobile.isEmpty()) {
            Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int units = Integer.parseInt(unitsStr);

            // 2. Calculate electricity bill using slab system
            double billAmount = calculateBill(units);
            tvResult.setText("Bill Amount: Rs. " + billAmount);

            // 3. Generate a formatted bill message6958
            String message = "Consumer: " + name + "\n" +
                    "Units Consumed: " + units + "\n" +
                    "Total Bill Amount: Rs. " + billAmount;

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Confirm Bill & Send SMS");
            builder.setMessage("Send to: " + mobile + "\n\n" + message);
            builder.setPositiveButton("Send", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    performSmsSend(mobile, message);
                }
            });
            builder.setNegativeButton("Cancel", null);
            builder.show();

        } catch (NumberFormatException e) {
            Toast.makeText(MainActivity.this, "Invalid units entered", Toast.LENGTH_SHORT).show();
        }
    }

    private void performSmsSend(String mobile, String message) {
        try {
            SmsManager smsManager;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                smsManager = getSystemService(SmsManager.class);
            } else {
                //noinspection deprecation
                smsManager = SmsManager.getDefault();
            }

            if (smsManager != null) {
                // 4. Send the bill details as SMS
                smsManager.sendTextMessage(mobile, null, message, null, null);
                Toast.makeText(MainActivity.this, "SMS Sent Successfully!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(MainActivity.this, "Could not initialize SMS Manager", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showConfirmationDialog();
            } else {
                Toast.makeText(this, "Permission denied to send SMS", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private double calculateBill(int units) {
        double amount;
        // Slab system:
        // 0–100 units → Rs. 1.5 per unit
        // 101–200 units → Rs. 2.5 per unit
        // Above 200 units → Rs. 4 per unit
        if (units <= 100) {
            amount = units * 1.5;
        } else if (units <= 200) {
            amount = (100 * 1.5) + (units - 100) * 2.5;
        } else {
            amount = (100 * 1.5) + (100 * 2.5) + (units - 200) * 4;
        }
        return amount;
    }
}