package kz.smart.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int VOICE_REQUEST = 100;
    private EditText amount, note;
    private Spinner job, kind;
    private TextView totals, history;
    private SharedPreferences prefs;
    private double income = 0, expense = 0, debt = 0;
    private String records = "";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("smart_kz", MODE_PRIVATE);
        income = Double.longBitsToDouble(prefs.getLong("income", Double.doubleToLongBits(0)));
        expense = Double.longBitsToDouble(prefs.getLong("expense", Double.doubleToLongBits(0)));
        debt = Double.longBitsToDouble(prefs.getLong("debt", Double.doubleToLongBits(0)));
        records = prefs.getString("records", "");
        buildScreen();
        refresh();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setPadding(28, 28, 28, 28);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF4F6FA);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("SMART.KZ");
        title.setTextSize(30);
        title.setTextColor(0xFF173B70);
        title.setPadding(0, 8, 0, 18);
        root.addView(title);

        job = new Spinner(this);
        job.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Kasbni tanlang", "Do‘kon", "Qurilish", "Taksi", "Sartarosh", "Kafe", "Avtoservis", "Tikuvchilik"}));
        root.addView(job);

        totals = new TextView(this);
        totals.setTextSize(17);
        totals.setTextColor(0xFF172033);
        totals.setPadding(0, 22, 0, 18);
        root.addView(totals);

        kind = new Spinner(this);
        kind.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Daromad", "Xarajat", "Qarz"}));
        root.addView(kind);

        amount = new EditText(this);
        amount.setHint("Summa (tenge)");
        amount.setInputType(8194);
        root.addView(amount);

        note = new EditText(this);
        note.setHint("Izoh yoki mijoz ismi");
        root.addView(note);

        Button save = new Button(this);
        save.setText("Hisobga qo‘shish");
        root.addView(save);
        save.setOnClickListener(v -> saveRecord());

        Button voice = new Button(this);
        voice.setText("🎙 Ovoz orqali kiritish");
        root.addView(voice);
        voice.setOnClickListener(v -> startVoice());

        Button report = new Button(this);
        report.setText("Hisobotni yangilash");
        root.addView(report);
        report.setOnClickListener(v -> refresh());

        TextView h = new TextView(this);
        h.setText("Oxirgi yozuvlar");
        h.setTextSize(20);
        h.setTextColor(0xFF173B70);
        h.setPadding(0, 24, 0, 8);
        root.addView(h);

        history = new TextView(this);
        history.setTextSize(15);
        history.setTextColor(0xFF263238);
        root.addView(history);
        setContentView(scroll);
    }

    private void saveRecord() {
        String raw = amount.getText().toString().trim().replace(',', '.');
        if (raw.isEmpty()) { amount.setError("Summani kiriting"); return; }
        double value;
        try { value = Double.parseDouble(raw); } catch (Exception e) { amount.setError("Raqam kiriting"); return; }
        if (value <= 0) { amount.setError("Summa 0 dan katta bo‘lsin"); return; }
        String type = String.valueOf(kind.getSelectedItem());
        String description = note.getText().toString().trim();
        if ("Daromad".equals(type)) income += value;
        else if ("Xarajat".equals(type)) expense += value;
        else debt += value;
        String line = type + ": " + value + " ₸" + (description.isEmpty() ? "" : " — " + description);
        records = line + "\n" + records;
        prefs.edit()
            .putLong("income", Double.doubleToLongBits(income))
            .putLong("expense", Double.doubleToLongBits(expense))
            .putLong("debt", Double.doubleToLongBits(debt))
            .putString("records", records).apply();
        amount.setText(""); note.setText("");
        refresh();
        Toast.makeText(this, "Saqlandi", Toast.LENGTH_SHORT).show();
    }

    private void refresh() {
        if (totals != null) totals.setText(
            "Daromad: " + income + " ₸\nXarajat: " + expense + " ₸\nQarz: " + debt +
            " ₸\nQoldiq: " + (income - expense) + " ₸");
        if (history != null) history.setText(records.isEmpty() ? "Hozircha yozuv yo‘q" : records);
    }

    private void startVoice() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "SMART.KZ uchun gapiring");
            startActivityForResult(intent, VOICE_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this, "Ovozli kiritish bu telefonda mavjud emas", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) note.setText(results.get(0));
        }
    }
}
