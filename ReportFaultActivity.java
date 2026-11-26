package com.example.uollabfaultdesk;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ReportFaultActivity extends AppCompatActivity {

    private EditText etLabRoom, etPcNumber, etProblem;
    private RadioGroup rgPriority;
    private Button btnSubmit;

    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_fault);

        etLabRoom = findViewById(R.id.etLabRoom);
        etPcNumber = findViewById(R.id.etPcNumber);
        etProblem = findViewById(R.id.etProblem);
        rgPriority = findViewById(R.id.rgPriority);
        btnSubmit = findViewById(R.id.btnSubmit);

        databaseReference = FirebaseDatabase.getInstance()
                .getReference("LabFaults");

        btnSubmit.setOnClickListener(v -> submitReport());
    }

    private void submitReport() {

        String labRoom = etLabRoom.getText().toString().trim();
        String pcNumber = etPcNumber.getText().toString().trim();
        String problem = etProblem.getText().toString().trim();

        if (labRoom.isEmpty()) {
            etLabRoom.setError("Enter lab room");
            etLabRoom.requestFocus();
            return;
        }

        if (pcNumber.isEmpty()) {
            etPcNumber.setError("Enter PC number");
            etPcNumber.requestFocus();
            return;
        }

        if (problem.isEmpty()) {
            etProblem.setError("Enter problem description");
            etProblem.requestFocus();
            return;
        }

        int selectedPriority = rgPriority.getCheckedRadioButtonId();

        if (selectedPriority == -1) {
            Toast.makeText(this, "Select priority",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String priority = selectedPriority == R.id.rbHigh
                ? "High" : "Normal";

        String key = databaseReference.push().getKey();

        if (key == null) {
            Toast.makeText(this, "Could not generate report ID",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        FaultReport report = new FaultReport(
                key,
                labRoom,
                pcNumber,
                problem,
                priority,
                "Open"
        );

        btnSubmit.setEnabled(false);

        databaseReference.child(key).setValue(report)
                .addOnCompleteListener(task -> {

                    btnSubmit.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(this,
                                "Fault report submitted successfully!",
                                Toast.LENGTH_LONG).show();

                        finish();

                    } else {
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Unknown error";

                        Toast.makeText(this,
                                "Failed: " + error,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
