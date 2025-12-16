package com.app.doseguide;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextAge, editTextWeight;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textDoseGuideResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextAge = findViewById(R.id.editTextAge);
        editTextWeight = findViewById(R.id.editTextWeight);
        btnCalculate = findViewById(R.id.btnCalculateDose);
        btnCopy = findViewById(R.id.btnCopyDose);
        btnShare = findViewById(R.id.btnShareDose);
        btnReset = findViewById(R.id.btnResetDose);
        resultCard = findViewById(R.id.resultCardDose);
        textDoseGuideResult = findViewById(R.id.textDoseGuideResult);

        resultCard.setVisibility(View.VISIBLE);
        textDoseGuideResult.setText("Dose range will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDose();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateDose() {
        String ageStr = editTextAge.getText().toString().trim();
        String weightStr = editTextWeight.getText().toString().trim();

        if (ageStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Enter age and weight.", Toast.LENGTH_SHORT).show();
            return;
        }

        int age;
        double weight;
        try {
            age = Integer.parseInt(ageStr.replaceAll("[^0-9]", ""));
            weight = Double.parseDouble(weightStr.replaceAll("[^0-9.]", ""));
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Simplified, non-patient-specific logic:
        // - <12yr: 10-15mg/kg/day, 12-17yr: 8-12mg/kg/day, adults: 5-10mg/kg/day
        double minDose, maxDose;
        if (age < 12) {
            minDose = weight * 10;
            maxDose = weight * 15;
        } else if (age <= 17) {
            minDose = weight * 8;
            maxDose = weight * 12;
        } else {
            minDose = weight * 5;
            maxDose = weight * 10;
        }

        resultText = String.format("General dose range: %.2f – %.2f mg/day", minDose, maxDose)
                + "\n(For demo only: consult a doctor before dosing!)";

        textDoseGuideResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DoseGuide Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextAge.setText("");
        editTextWeight.setText("");
        resultText = "";
        textDoseGuideResult.setText("Dose range will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}