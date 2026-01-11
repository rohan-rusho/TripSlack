package com.playonit.pleyworld;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTravelTime, editTextBuffer;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTripSlackResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTravelTime = findViewById(R.id.editTextTravelTime);
        editTextBuffer = findViewById(R.id.editTextBuffer);
        btnCalculate = findViewById(R.id.btnCalculateTripSlack);
        btnCopy = findViewById(R.id.btnCopyTripSlack);
        btnShare = findViewById(R.id.btnShareTripSlack);
        btnReset = findViewById(R.id.btnResetTripSlack);
        resultCard = findViewById(R.id.resultCardTripSlack);
        textTripSlackResult = findViewById(R.id.textTripSlackResult);

        resultCard.setVisibility(View.VISIBLE);
        textTripSlackResult.setText("Safe departure time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateDepartureTime());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDepartureTime() {
        String travelStr = editTextTravelTime.getText().toString().trim();
        String bufferStr = editTextBuffer.getText().toString().trim();

        if (travelStr.isEmpty() || bufferStr.isEmpty()) {
            Toast.makeText(this, "Enter travel time and buffer.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int travel = Integer.parseInt(travelStr);
            int buffer = Integer.parseInt(bufferStr);

            if (travel < 0 || buffer < 0) {
                resultText = "Travel and buffer ≥ 0.";
            } else {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.MINUTE, - (travel + buffer));
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
                String departTime = sdf.format(cal.getTime());
                resultText = "Safe Departure Time: " + departTime;
            }

            textTripSlackResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Safe Departure Time:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Safe Departure Time:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textTripSlackResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Safe Departure Time:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TripSlack Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Safe Departure Time:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextTravelTime.setText("");
        editTextBuffer.setText("");
        resultText = "";
        textTripSlackResult.setText("Safe departure time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}