package kz.smart.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.speech.RecognizerIntent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.*;
import android.view.Gravity;
import android.view.MenuItem;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final int VOICE_REQUEST = 100;

    private EditText amount, note;
    private Spinner job, kind;
    private TextView history;
    private TextView incomeView, expenseView, debtView, balanceView;
    private TextView customerCountView, orderCountView;
    private TextView chartIncomeView, chartExpenseView;
    private View incomeBar, expenseBar;
    private SharedPreferences prefs;
    private LinearLayout root;

    private double income = 0, expense = 0, debt = 0;
    private String records = "";
    private String customers = "";
    private String orders = "";

    private final int navy = Color.rgb(16,42,80);
    private final int blue = Color.rgb(23,59,112);
    private final int gold = Color.rgb(214,173,85);
    private final int background = Color.rgb(244,246,250);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        prefs = getSharedPreferences("smart_kz", MODE_PRIVATE);
        income = Double.longBitsToDouble(prefs.getLong("income", Double.doubleToLongBits(0)));
        expense = Double.longBitsToDouble(prefs.getLong("expense", Double.doubleToLongBits(0)));
        debt = Double.longBitsToDouble(prefs.getLong("debt", Double.doubleToLongBits(0)));
        records = prefs.getString("records", "");
customers = prefs.getString("customers", "");
        orders = prefs.getString("orders", "");

        buildScreen();
        refresh();
    }

    private int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int border) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(18));
        if (border != 0) d.setStroke(dp(1), border);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }


    private void buildScreen() {
        String lang = prefs.getString("language", "uz");
        boolean ru = lang.equals("ru");
        boolean kk = lang.equals("kk");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(7, 19, 43));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(30));
        scroll.addView(root);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(22), dp(20), dp(22));
        header.setBackground(shape(Color.rgb(12, 31, 66), gold));
        header.setElevation(dp(5));

        TextView menu = text("☰", 29, gold, true);
        menu.setPadding(0, 0, dp(18), 0);
        menu.setOnClickListener(v -> showMenu(v));
        header.addView(menu);

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.addView(text("SMART.KZ", 28, Color.WHITE, true));
        brand.addView(text(ru ? "Все ваши дела — в одном месте!" : kk ? "Барлық ісіңіз — бір жерде!" : "Barcha ishlaringiz — bitta joyda!", 11, gold, false));
        header.addView(brand);
        root.addView(header);

        addSpace(22);

        root.addView(text(ru ? "Добро пожаловать! 👋" : kk ? "Қош келдіңіз! 👋" : "Xush kelibsiz! 👋", 23, Color.WHITE, true));
        addSpace(5);
        root.addView(text(ru ? "Состояние вашего бизнеса в одном месте" : kk ? "Бизнесіңіздің жағдайы бір жерде" : "Biznesingiz holati bir joyda", 14,
            Color.rgb(183, 196, 218), false));

        addSpace(20);

        LinearLayout balanceCard = new LinearLayout(this);
        balanceCard.setOrientation(LinearLayout.VERTICAL);
        balanceCard.setPadding(dp(22), dp(25), dp(22), dp(25));
        balanceCard.setBackground(shape(Color.rgb(25, 62, 119), gold));
        balanceCard.setElevation(dp(9));
        root.addView(balanceCard);

        balanceCard.addView(text(ru ? "⭐  ОБЩИЙ ОСТАТОК" : kk ? "⭐  ЖАЛПЫ ҚАЛДЫҚ" : "⭐  UMUMIY QOLDIQ", 13, gold, true));
        balanceView = text("0 ₸", 35, Color.WHITE, true);
        balanceView.setPadding(0, dp(12), 0, dp(8));
        balanceCard.addView(balanceView);
        balanceCard.addView(text(ru ? "Доход минус расходы" : kk ? "Кіріс минус шығыс" : "Daromad minus xarajat", 12,
            Color.rgb(202, 214, 233), false));

        addSpace(22);
        root.addView(text(ru ? "Финансовые показатели" : kk ? "Қаржылық көрсеткіштер" : "Moliyaviy ko‘rsatkichlar", 19, gold, true));
        addSpace(12);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row1);

        incomeView = addMetricCard(row1, ru ? "💰 ДОХОД" : kk ? "💰 КІРІС" : "💰 DAROMAD", "0 ₸",
            Color.rgb(83, 211, 160));
        expenseView = addMetricCard(row1, ru ? "💸 РАСХОД" : kk ? "💸 ШЫҒЫН" : "💸 XARAJAT", "0 ₸",
            Color.rgb(255, 130, 120));

        addSpace(10);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row2);

        debtView = addMetricCard(row2, ru ? "📒 ДОЛГ" : kk ? "📒 ҚАРЫЗ" : "📒 QARZ", "0 ₸", gold);

        addSpace(20);
        root.addView(text(ru ? "📊 Бизнес статистикасы" : kk ? "📊 Бизнес статистикасы" : "📊 Biznes statistikasi", 19, gold, true));
        addSpace(10);

        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(statsRow);

        customerCountView = addMetricCard(statsRow,
            ru ? "👥 КЛИЕНТЫ" : kk ? "👥 КЛИЕНТТЕР" : "👥 MIJOZLAR",
            "0", Color.rgb(83, 211, 160));
        orderCountView = addMetricCard(statsRow,
            ru ? "📦 ЗАКАЗЫ" : kk ? "📦 ТАПСЫРЫСТАР" : "📦 BUYURTMALAR",
            "0", gold);

        addSpace(14);
        LinearLayout chartCard = new LinearLayout(this);
        chartCard.setOrientation(LinearLayout.VERTICAL);
        chartCard.setPadding(dp(19), dp(19), dp(19), dp(19));
        chartCard.setBackground(shape(Color.rgb(16, 39, 79), gold));
        chartCard.setElevation(dp(5));
        root.addView(chartCard);

        chartCard.addView(text(
            ru ? "Доходы и расходы" : kk ? "Кірістер мен шығыстар" : "Daromad va xarajat grafigi",
            16, Color.WHITE, true));

        addSpaceInside(chartCard, 12);
        chartIncomeView = text("", 12, Color.rgb(83, 211, 160), true);
        chartCard.addView(chartIncomeView);
        incomeBar = new View(this);
        incomeBar.setBackground(shape(Color.rgb(83, 211, 160), 0));
        chartCard.addView(incomeBar, new LinearLayout.LayoutParams(-1, dp(9)));

        addSpaceInside(chartCard, 12);
        chartExpenseView = text("", 12, Color.rgb(255, 130, 120), true);
        chartCard.addView(chartExpenseView);
        expenseBar = new View(this);
        expenseBar.setBackground(shape(Color.rgb(255, 130, 120), 0));
        chartCard.addView(expenseBar, new LinearLayout.LayoutParams(-1, dp(9)));

        addSpace(14);
        root.addView(text(
            ru ? "Быстрые действия" : kk ? "Жылдам әрекеттер" : "Tezkor amallar",
            17, gold, true));
        addSpace(8);

        LinearLayout quickRow = new LinearLayout(this);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(quickRow);

        addQuickButton(quickRow,
            ru ? "＋ Клиент" : kk ? "＋ Клиент" : "＋ Mijoz",
            v -> showAddCustomer());
        addQuickButton(quickRow,
            ru ? "＋ Заказ" : kk ? "＋ Тапсырыс" : "＋ Buyurtma",
            v -> addOrder());

        LinearLayout quickRow2 = new LinearLayout(this);
        quickRow2.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(quickRow2);

        addQuickButton(quickRow2,
            ru ? "📒 Долги" : kk ? "📒 Қарыз" : "📒 Qarzlar",
            v -> handleMenuSelection("Qarz daftari"));
        addQuickButton(quickRow2,
            ru ? "📈 Отчёты" : kk ? "📈 Есептер" : "📈 Hisobotlar",
            v -> handleMenuSelection("Hisobotlar"));

        addSpace(22);

        LinearLayout jobCard = new LinearLayout(this);
        jobCard.setOrientation(LinearLayout.VERTICAL);
        jobCard.setPadding(dp(19), dp(19), dp(19), dp(19));
        jobCard.setBackground(shape(Color.rgb(16, 39, 79), gold));
        jobCard.setElevation(dp(5));
        root.addView(jobCard);

        jobCard.addView(text(ru ? "🏢  Направление бизнеса" : kk ? "🏢  Бизнес бағыты" : "🏢  Biznes yo‘nalishi", 18, gold, true));

        job = new Spinner(this);
        String[] jobs = {
            ru ? "Выберите профессию" : kk ? "Мамандықты таңдаңыз" : "Kasbni tanlang", ru ? "Магазин" : kk ? "Дүкен" : "Do‘kon", ru ? "Строительство" : kk ? "Құрылыс" : "Qurilish", ru ? "Такси" : kk ? "Такси" : "Taksi",
            ru ? "Парикмахер" : kk ? "Шаштараз" : "Sartarosh", ru ? "Кафе" : kk ? "Дәмхана" : "Kafe", ru ? "Автосервис" : kk ? "Автосервис" : "Avtoservis", ru ? "Швейное дело" : kk ? "Тігіншілік" : "Tikuvchilik"
        };
        job.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, jobs
        ));
        jobCard.addView(job);

        addSpace(16);

        LinearLayout entryCard = new LinearLayout(this);
        entryCard.setOrientation(LinearLayout.VERTICAL);
        entryCard.setPadding(dp(19), dp(20), dp(19), dp(20));
        entryCard.setBackground(shape(Color.rgb(16, 39, 79), gold));
        entryCard.setElevation(dp(4));
        root.addView(entryCard);

        entryCard.addView(text(ru ? "＋  Новая финансовая запись" : kk ? "＋  Жаңа қаржылық жазба" : "＋  Yangi moliyaviy yozuv", 19, gold, true));
        addSpace(12);

        kind = new Spinner(this);
        kind.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item,
            new String[]{ru ? "Доход" : kk ? "Кіріс" : "Daromad", ru ? "Расход" : kk ? "Шығыс" : "Xarajat", ru ? "Долг" : kk ? "Қарыз" : "Qarz"}
        ));
        entryCard.addView(kind);

        addSpace(8);
        amount = new EditText(this);
        amount.setHint(ru ? "Сумма (тенге)" : kk ? "Сома (теңге)" : "Summa (tenge)");
        amount.setTextSize(16);
        amount.setTextColor(Color.WHITE);
        amount.setHintTextColor(Color.rgb(174, 188, 210));
        amount.setInputType(8194);
        amount.setSingleLine(true);
        amount.setPadding(dp(14), dp(13), dp(14), dp(13));
        amount.setBackground(shape(Color.rgb(27, 52, 91), gold));
        entryCard.addView(amount);

        addSpace(8);
        note = new EditText(this);
        note.setHint(ru ? "Комментарий или имя клиента" : kk ? "Түсініктеме немесе клиент аты" : "Izoh yoki mijoz ismi");
        note.setTextSize(16);
        note.setTextColor(Color.WHITE);
        note.setHintTextColor(Color.rgb(174, 188, 210));
        note.setSingleLine(true);
        note.setPadding(dp(14), dp(13), dp(14), dp(13));
        note.setBackground(shape(Color.rgb(27, 52, 91), gold));
        entryCard.addView(note);

        addSpace(12);
        Button save = new Button(this);
        save.setText(ru ? "＋  Добавить в учёт" : kk ? "＋  Есепке қосу" : "＋  Hisobga qo‘shish");
        save.setAllCaps(false);
        save.setTextSize(15);
        save.setTextColor(Color.rgb(7, 19, 43));
        save.setBackground(shape(gold, 0));
        entryCard.addView(save);
        save.setOnClickListener(v -> saveRecord());

        Button voice = new Button(this);
        voice.setText(ru ? "🎙  Голосовой ввод" : kk ? "🎙  Дауыспен енгізу" : "🎙  Ovoz orqali kiritish");
        voice.setAllCaps(false);
        voice.setTextColor(Color.WHITE);
        voice.setBackground(shape(Color.rgb(27, 52, 91), gold));
        entryCard.addView(voice);
        voice.setOnClickListener(v -> startVoice());

        addSpace(22);
        root.addView(text(ru ? "📋  Последние записи" : kk ? "📋  Соңғы жазбалар" : "📋  Oxirgi yozuvlar", 19, gold, true));
        addSpace(10);

        history = text("", 15, Color.WHITE, false);
        history.setPadding(dp(19), dp(19), dp(19), dp(19));
        history.setBackground(shape(Color.rgb(16, 39, 79), gold));
        history.setElevation(dp(5));
        root.addView(history);

        setContentView(scroll);
    }

    private TextView addMetricCard(LinearLayout row, String label,
                                   String value, int accent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(18), dp(10), dp(18));
        card.setBackground(shape(Color.rgb(20, 47, 91), gold));
        card.setElevation(dp(6));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0, dp(94), 1
        );
        params.setMargins(dp(4), dp(3), dp(4), dp(3));
        row.addView(card, params);

        TextView title = text(label, 11, accent, true);
        card.addView(title);

        TextView amountText = text(value, 19, Color.WHITE, true);
        amountText.setPadding(0, dp(10), 0, 0);
        card.addView(amountText);

        return amountText;
    }

    private void addSpaceInside(LinearLayout parent, int height) {
        View space = new View(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private void addQuickButton(LinearLayout row, String label,
                                View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTypeface(null, Typeface.BOLD);
        button.setTextColor(gold);
        button.setPadding(dp(5), dp(5), dp(5), dp(5));
        button.setBackground(shape(Color.rgb(20, 47, 91), gold));
        button.setElevation(dp(4));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0, dp(60), 1
        );
        params.setMargins(dp(4), dp(4), dp(4), dp(4));
        row.addView(button, params);
        button.setOnClickListener(listener);
    }

    private int countEntries(String data) {
        if (data == null || data.trim().isEmpty()) return 0;
        int count = 0;
        for (String line : data.split("\\n")) {
            if (!line.trim().isEmpty()) count++;
        }
        return count;
    }

    private void addSpace(int height) {
        View space = new View(this);
        root.addView(space, new LinearLayout.LayoutParams(1, dp(height)));
    }


    private void showMenu(View anchor) {
        android.app.Dialog drawer = new android.app.Dialog(this);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18), dp(24), dp(12), dp(20));
        panel.setBackground(shape(Color.WHITE, 0));

        TextView title = text("SMART.KZ", 25, navy, true);
        panel.addView(title);

        TextView subtitle = text("Barcha ishlaringiz — bitta joyda!", 11, gold, true);
        panel.addView(subtitle);
        addDrawerSpace(panel, 18);

        String lang = prefs.getString("language", "uz");

        String[] uz = {"Bosh sahifa", "Profil", "Mijozlar", "Buyurtmalar",
            "Daromad va xarajat", "Qarz daftari", "Eslatmalar", "Zametkalar",
            "Hisobotlar", "Xodimlar", "Ovozli yordamchi", "Sozlamalar", "Ilova haqida"};

        String[] ru = {"Главная", "Профиль", "Клиенты", "Заказы",
            "Доходы и расходы", "Долги", "Напоминания", "Заметки",
            "Отчёты", "Сотрудники", "Голосовой помощник", "Настройки", "О приложении"};

        String[] kk = {"Басты бет", "Профиль", "Клиенттер", "Тапсырыстар",
            "Кірістер мен шығыстар", "Қарыз дәптері", "Еске салғыштар", "Жазбалар",
            "Есептер", "Қызметкерлер", "Дауыстық көмекші", "Баптаулар", "Қолданба туралы"};

        String[] icons = {"🏠", "👤", "👥", "📦", "💰", "📒", "🔔",
            "📝", "📊", "👨‍💼", "🎙", "⚙️", "ℹ️"};

        String[] translated = lang.equals("ru") ? ru : lang.equals("kk") ? kk : uz;
        String[][] sections = new String[translated.length][2];

        for (int i = 0; i < translated.length; i++) {
            sections[i][0] = icons[i] + "  " + translated[i];
            sections[i][1] = uz[i];
        }

        for (String[] section : sections) {
            TextView item = text(section[0], 15, navy, true);
            item.setPadding(dp(12), dp(13), dp(5), dp(13));
            item.setBackground(shape(background, 0));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                -1, -2
            );
            lp.setMargins(0, dp(3), 0, dp(3));
            panel.addView(item, lp);

            item.setOnClickListener(v -> {
                drawer.dismiss();
                handleMenuSelection(section[1]);
            });
        }

        TextView footer = text("SMART.KZ • Premium", 11, gold, true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(20), 0, dp(5));
        panel.addView(footer);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(panel);
        drawer.setContentView(scroll);

        android.view.Window window = drawer.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setGravity(Gravity.START);
            window.setLayout(dp(300), -1);
        }
        drawer.show();
        if (drawer.getWindow() != null) {
            drawer.getWindow().setLayout(dp(300), -1);
            drawer.getWindow().setGravity(Gravity.START);
        }
    }

    private void addDrawerSpace(LinearLayout panel, int height) {
        View space = new View(this);
        panel.addView(space, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private void handleMenuSelection(String selected) {
        if (selected.equals("Bosh sahifa")) {
            buildScreen();
            refresh();

        } else if (selected.equals("Profil")) {
            showProfile();

        } else if (selected.equals("Sozlamalar")) {
            showLanguageSettings();

        } else if (selected.equals("Mijozlar")) {
            showCustomers();

        } else if (selected.equals("Buyurtmalar")) {
            showOrders();

        } else if (selected.equals("Ovozli yordamchi")) {
            startVoice();

        } else if (selected.equals("Daromad va xarajat")) {
            showFinance();

        } else if (selected.equals("Qarz daftari")) {
            String debts = "";
            for (String line : records.split("\\n")) {
                if (line.startsWith("Qarz:")) {
                    debts += line + "\n";
                }
            }
            if (debts.isEmpty()) {
                debts = "Hozircha qarz yozuvlari yo‘q.";
            }
            new android.app.AlertDialog.Builder(this)
                .setTitle("Qarz daftari")
                .setMessage(debts + "\nJami qarz: " + debt + " ₸")
                .setPositiveButton("Yopish", null)
                .show();

        } else {
            new android.app.AlertDialog.Builder(this)
                .setTitle(selected)
                .setMessage("Bu bo‘lim keyingi bosqichda qo‘shiladi.")
                .setPositiveButton("Yopish", null)
                .show();
        }
    }



    private void showLanguageSettings() {
        String[] languages = {
            "🇺🇿 O‘zbekcha",
            "🇷🇺 Русский",
            "🇰🇿 Қазақша"
        };

        String[] codes = {"uz", "ru", "kk"};
        String current = prefs.getString("language", "uz");

        int selected = 0;
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(current)) {
                selected = i;
                break;
            }
        }

        new android.app.AlertDialog.Builder(this)
            .setTitle("Tilni tanlang")
            .setSingleChoiceItems(languages, selected, (dialog, which) -> {
                prefs.edit().putString("language", codes[which]).apply();
                android.widget.Toast.makeText(
                    this,
                    "Til saqlandi!",
                    android.widget.Toast.LENGTH_SHORT
                ).show();
                dialog.dismiss();
            })
            .setNegativeButton("Bekor qilish", null)
            .show();
    }

    private void showProfile() {
        String lang = prefs.getString("language", "uz");
        boolean ru = lang.equals("ru");
        boolean kk = lang.equals("kk");

        String nameHint = ru ? "Имя и фамилия" : kk ? "Аты-жөні" : "Ism va familiya";
        String phoneHint = ru ? "Номер телефона" : kk ? "Телефон нөмірі" : "Telefon raqami";
        String businessHint = ru ? "Название бизнеса" : kk ? "Бизнес атауы" : "Biznes nomi";
        String professionHint = ru ? "Профессия" : kk ? "Мамандық" : "Kasb turi";
        String save = ru ? "Сохранить" : kk ? "Сақтау" : "Saqlash";
        String cancel = ru ? "Отмена" : kk ? "Болдырмау" : "Bekor qilish";
        String saved = ru ? "Профиль сохранён!" : kk ? "Профиль сақталды!" : "Profil saqlandi!";

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18), dp(8), dp(18), dp(8));

        EditText name = new EditText(this);
        name.setHint(nameHint);
        name.setText(prefs.getString("profile_name", ""));
        form.addView(name);

        EditText phone = new EditText(this);
        phone.setHint(phoneHint);
        phone.setInputType(3);
        phone.setText(prefs.getString("profile_phone", ""));
        form.addView(phone);

        EditText business = new EditText(this);
        business.setHint(businessHint);
        business.setText(prefs.getString("profile_business", ""));
        form.addView(business);

        EditText profession = new EditText(this);
        profession.setHint(professionHint);
        profession.setText(prefs.getString("profile_profession", ""));
        form.addView(profession);

        new android.app.AlertDialog.Builder(this)
            .setTitle("👤 SMART.KZ")
            .setView(form)
            .setPositiveButton(save, (dialog, which) -> {
                prefs.edit()
                    .putString("profile_name", name.getText().toString().trim())
                    .putString("profile_phone", phone.getText().toString().trim())
                    .putString("profile_business", business.getText().toString().trim())
                    .putString("profile_profession", profession.getText().toString().trim())
                    .apply();
                Toast.makeText(this, saved, Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(cancel, null)
            .show();
    }

    private void showCustomers() {
        String lang = prefs.getString("language", "uz");
        boolean ru = lang.equals("ru");
        boolean kk = lang.equals("kk");

        String title = ru ? "Мои клиенты" :
            kk ? "Менің клиенттерім" : "Mening mijozlarim";
        String add = ru ? "＋ Добавить клиента" :
            kk ? "＋ Клиент қосу" : "＋ Mijoz qo‘shish";
        String close = ru ? "Закрыть" :
            kk ? "Жабу" : "Yopish";
        String empty = ru ? "Пока нет клиентов" :
            kk ? "Әзірге клиенттер жоқ" : "Hozircha mijozlar yo‘q";

        String[] list = (customers == null || customers.trim().isEmpty())
            ? new String[0] : customers.split("\\n");

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(12), dp(18), dp(12));
        content.setBackgroundColor(Color.rgb(7, 19, 43));

        TextView heading = text(title, 23, Color.WHITE, true);
        content.addView(heading);

        TextView subtitle = text(
            ru ? "Всего клиентов: " + list.length :
            kk ? "Барлық клиенттер: " + list.length :
            "Jami mijozlar: " + list.length,
            13, gold, false
        );
        subtitle.setPadding(0, dp(6), 0, dp(16));
        content.addView(subtitle);

        ScrollView scroll = new ScrollView(this);
        LinearLayout items = new LinearLayout(this);
        items.setOrientation(LinearLayout.VERTICAL);

        if (list.length == 0) {
            TextView emptyText = text(empty, 15,
                Color.rgb(190, 202, 222), false);
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(dp(12), dp(30), dp(12), dp(30));
            emptyText.setBackground(shape(Color.rgb(16, 39, 79), gold));
            items.addView(emptyText);
        }

        for (int i = 0; i < list.length; i++) {
            final int index = i;
            String[] parts = list[i].split(" \\| ", -1);
            String name = parts.length > 0 ? parts[0].trim() : list[i];

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(15), dp(15), dp(12), dp(15));
            card.setBackground(shape(Color.rgb(16, 39, 79), gold));
            card.setElevation(dp(3));

            LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);
            cardParams.setMargins(0, 0, 0, dp(10));
            items.addView(card, cardParams);

            TextView avatar = text("👤", 25, gold, true);
            avatar.setPadding(0, 0, dp(13), 0);
            card.addView(avatar);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));

            info.addView(text(name, 16, Color.WHITE, true));

            if (parts.length > 1) {
                TextView detail = text(list[i].substring(
                    list[i].indexOf(" | ") + 3),
                    11, Color.rgb(185, 199, 220), false);
                detail.setPadding(0, dp(5), 0, 0);
                info.addView(detail);
            }

            card.addView(info);
            card.addView(text("›", 28, gold, true));

            card.setOnClickListener(v -> {
                showCustomerActions(index, list);
            });
        }

        scroll.addView(items);
        content.addView(scroll, new LinearLayout.LayoutParams(
            -1, dp(350)
        ));

        Button addButton = new Button(this);
        addButton.setText(add);
        addButton.setAllCaps(false);
        addButton.setTextSize(15);
        addButton.setTypeface(null, Typeface.BOLD);
        addButton.setTextColor(Color.rgb(7, 19, 43));
        addButton.setBackground(shape(gold, 0));

        LinearLayout.LayoutParams addParams =
            new LinearLayout.LayoutParams(-1, dp(54));
        addParams.setMargins(0, dp(14), 0, 0);
        content.addView(addButton, addParams);

        android.app.AlertDialog dialog =
            new android.app.AlertDialog.Builder(this)
                .setView(content)
                .setNegativeButton(close, null)
                .create();

        addButton.setOnClickListener(v -> {
            dialog.dismiss();
            showAddCustomer();
        });

        dialog.show();
    }

    private void showCustomerActions(int index, String[] list) {
        String lang = prefs.getString("language", "uz");
        boolean ru = lang.equals("ru");
        boolean kk = lang.equals("kk");

        String customerName = list[index].split(" \\\\| ", 2)[0].trim();

        String finance = ru ? "💰 Финансовая история" : kk ? "💰 Қаржылық тарих" : "💰 Moliyaviy tarix";
        String edit = ru ? "✏️ Изменить" : kk ? "✏️ Өңдеу" : "✏️ Tahrirlash";
        String delete = ru ? "🗑 Удалить" : kk ? "🗑 Өшіру" : "🗑 O‘chirish";
        String deleteTitle = ru ? "Удалить клиента" : kk ? "Клиентті өшіру" : "Mijozni o‘chirish";
        String confirm = ru ? "Вы действительно хотите удалить?" : kk ? "Шынымен өшіргіңіз келе ме?" : "Haqiqatan ham o‘chirmoqchimisiz?";
        String deleted = ru ? "Клиент удалён" : kk ? "Клиент өшірілді" : "Mijoz o‘chirildi";
        String cancel = ru ? "Отмена" : kk ? "Болдырмау" : "Bekor qilish";
        String back = ru ? "Назад" : kk ? "Артқа" : "Orqaga";

        new android.app.AlertDialog.Builder(this)
            .setTitle(customerName)
            .setItems(new String[]{finance, edit, delete}, (dialog, which) -> {
                if (which == 0) {
                    showCustomerFinance(customerName);
                } else if (which == 1) {
                    editCustomer(index, list);
                } else {
                    new android.app.AlertDialog.Builder(this)
                        .setTitle(deleteTitle)
                        .setMessage(confirm)
                        .setPositiveButton(delete, (d, w) -> {
                            int relatedOrders = 0;
                            if (orders != null && !orders.trim().isEmpty()) {
                                for (String line : orders.split("\\n")) {
                                    String[] parts = line.split(" \\| ", -1);
                                    if (parts.length > 0 &&
                                        parts[0].trim().equalsIgnoreCase(customerName)) {
                                        relatedOrders++;
                                    }
                                }
                            }

                            if (relatedOrders > 0) {
                                String warning = ru
                                    ? "У клиента есть " + relatedOrders + " заказ(ов). Сначала сохраните или перенесите историю."
                                    : kk
                                    ? "Клиентте " + relatedOrders + " тапсырыс бар. Алдымен тарихты сақтаңыз немесе көшіріңіз."
                                    : "Bu mijozda " + relatedOrders + " ta buyurtma bor. Avval tarixni saqlang yoki boshqa mijozga ko‘chiring.";

                                new android.app.AlertDialog.Builder(this)
                                    .setTitle(deleteTitle)
                                    .setMessage(warning)
                                    .setPositiveButton("OK", null)
                                    .show();
                                return;
                            }

                            java.util.ArrayList<String> updated =
                                new java.util.ArrayList<>(java.util.Arrays.asList(list));
                            updated.remove(index);
                            customers = String.join("\n", updated);
                            prefs.edit().putString("customers", customers).apply();
                            Toast.makeText(this, deleted, Toast.LENGTH_SHORT).show();
                            showCustomers();
                        })
                        .setNegativeButton(cancel, null)
                        .show();
                }
            })
            .setNegativeButton(back, (dialog, which) -> showCustomers())
            .show();
    }

    private void showCustomerFinance(String customerName) {
        double totalSum = 0;
        double paidSum = 0;
        int count = 0;
        StringBuilder details = new StringBuilder();

        if (orders != null && !orders.trim().isEmpty()) {
            for (String line : orders.split("\n")) {
                String[] parts = line.split(" \\| ", -1);

                if (parts.length < 4 ||
                    !parts[0].trim().equalsIgnoreCase(customerName)) {
                    continue;
                }

                try {
                    double total = Double.parseDouble(
                        parts[2].replace(" ₸", "").trim().replace(",", "."));

                    double paid = parts.length >= 5
                        ? Double.parseDouble(
                            parts[3].replace(" ₸", "").trim().replace(",", "."))
                        : 0;

                    totalSum += total;
                    paidSum += paid;
                    count++;

                    details.append("\n\n").append(count).append(". ")
                        .append(parts[1])
                        .append("\nBuyurtma: ").append(total).append(" ₸")
                        .append("\nTo‘langan: ").append(paid).append(" ₸")
                        .append("\nQolgan: ").append(total - paid).append(" ₸");

                    if (parts.length >= 6 && !parts[5].equals("-")) {
                        details.append("\nTo‘lovlar tarixi:\n")
                            .append(parts[5]);
                    }
                } catch (Exception ignored) {
                }
            }
        }

        String message;
        if (count == 0) {
            message = "Bu mijoz uchun buyurtmalar topilmadi.";
        } else {
            message = "Buyurtmalar soni: " + count
                + "\nJami buyurtmalar: " + totalSum + " ₸"
                + "\nJami to‘langan: " + paidSum + " ₸"
                + "\nUmumiy qarz: " + (totalSum - paidSum) + " ₸"
                + details;
        }

        new android.app.AlertDialog.Builder(this)
            .setTitle("💰 " + customerName + " — Moliyaviy tarix")
            .setMessage(message)
            .setPositiveButton("Yopish", null)
            .show();
    }

    private void editCustomer(int index, String[] list) {
        String[] parts = list[index].split(" \\| ", 2);

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(10), dp(20), dp(5));

        EditText name = new EditText(this);
        name.setHint("Mijoz ismi");
        name.setSingleLine(true);
        name.setText(parts[0]);
        form.addView(name);

        EditText phone = new EditText(this);
        phone.setHint("Telefon raqami");
        phone.setInputType(3);
        phone.setSingleLine(true);
        if (parts.length > 1) phone.setText(parts[1]);
        form.addView(phone);

        new android.app.AlertDialog.Builder(this)
            .setTitle("Mijozni tahrirlash")
            .setView(form)
            .setPositiveButton("Saqlash", (dialog, which) -> {
                String newName = name.getText().toString().trim();
                String newPhone = phone.getText().toString().trim();

                if (newName.isEmpty()) {
                    Toast.makeText(this,
                        "Mijoz ismini kiriting",
                        Toast.LENGTH_SHORT).show();
                    return;
                }

                String oldName = parts[0].trim();

                list[index] = newName +
                    (newPhone.isEmpty() ? "" : " | " + newPhone);

                customers = String.join("\n",
                    java.util.Arrays.asList(list));

                if (orders != null && !orders.trim().isEmpty()) {
                    String[] orderList = orders.split("\n");
                    for (int i = 0; i < orderList.length; i++) {
                        String[] orderParts = orderList[i].split(" \\| ", -1);
                        if (orderParts.length >= 4 &&
                            orderParts[0].trim().equalsIgnoreCase(oldName)) {
                            orderParts[0] = newName;
                            orderList[i] = String.join(" | ", orderParts);
                        }
                    }
                    orders = String.join("\n",
                        java.util.Arrays.asList(orderList));
                }

                prefs.edit()
                    .putString("customers", customers)
                    .putString("orders", orders)
                    .apply();

                Toast.makeText(this,
                    "Mijoz ma’lumotlari yangilandi",
                    Toast.LENGTH_SHORT).show();

                showCustomers();
            })
            .setNegativeButton("Bekor qilish", null)
            .show();
    }

    private void showAddCustomer() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(10), dp(20), dp(5));

        EditText customerName = new EditText(this);
        customerName.setHint("Mijoz ismi");
        customerName.setSingleLine(true);
        form.addView(customerName);

        EditText customerPhone = new EditText(this);
        customerPhone.setHint("Telefon raqami");
        customerPhone.setInputType(3);
        customerPhone.setSingleLine(true);
        form.addView(customerPhone);

        new android.app.AlertDialog.Builder(this)
            .setTitle("Yangi mijoz")
            .setView(form)
            .setPositiveButton("Saqlash", (dialog, which) -> {
                String name = customerName.getText().toString().trim();
                String phone = customerPhone.getText().toString().trim();

                if (name.isEmpty()) {
                    Toast.makeText(this,
                        "Mijoz ismini kiriting",
                        Toast.LENGTH_SHORT).show();
                    return;
                }

                String entry = name +
                    (phone.isEmpty() ? "" : " | " + phone);

                customers = entry +
                    (customers == null || customers.isEmpty()
                        ? "" : "\n" + customers);

                prefs.edit()
                    .putString("customers", customers)
                    .apply();

                Toast.makeText(this,
                    "Mijoz saqlandi",
                    Toast.LENGTH_SHORT).show();

                showCustomers();
            })
            .setNegativeButton("Bekor qilish", null)
            .show();
    }


    private void showOrders() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(18), dp(14), dp(18), dp(14));
        container.setBackgroundColor(Color.rgb(10, 20, 42));

        TextView heading = text("📦  BUYURTMALAR", 21,
            Color.WHITE, true);
        container.addView(heading);

        String[] list = orders == null || orders.trim().isEmpty()
            ? new String[0] : orders.split("\n");

        TextView count = text("Jami buyurtmalar: " + list.length,
            14, Color.rgb(220, 180, 90), true);
        count.setPadding(0, dp(8), 0, dp(14));
        container.addView(count);

        ScrollView scroll = new ScrollView(this);
        LinearLayout cards = new LinearLayout(this);
        cards.setOrientation(LinearLayout.VERTICAL);

        if (list.length == 0) {
            TextView empty = text("Hozircha buyurtmalar yo‘q.",
                15, Color.LTGRAY, false);
            empty.setPadding(dp(14), dp(20), dp(14), dp(20));
            empty.setBackground(shape(Color.rgb(22, 36, 65),
                Color.rgb(190, 150, 65)));
            cards.addView(empty);
        }

        for (int i = 0; i < list.length; i++) {
            final int index = i;
            String[] parts = list[i].split(" \\| ", -1);

            String customer = parts.length > 0 ? parts[0] : "";
            String title = parts.length > 1 ? parts[1] : "";
            String total = parts.length > 2 ? parts[2] : "0 ₸";
            String paid = parts.length > 4 ? parts[3] : "0 ₸";
            String status = parts.length > 4 ? parts[4] :
                parts.length > 3 ? parts[3] : "Yangi";

            double remaining = 0;
            try {
                double a = Double.parseDouble(total.replace(" ₸", "")
                    .trim().replace(",", "."));
                double b = Double.parseDouble(paid.replace(" ₸", "")
                    .trim().replace(",", "."));
                remaining = a - b;
            } catch (Exception ignored) { }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(15), dp(13), dp(15), dp(13));
            card.setBackground(shape(Color.rgb(22, 36, 65),
                Color.rgb(205, 165, 75)));

            TextView name = text("👤  " + customer, 16,
                Color.WHITE, true);
            card.addView(name);

            TextView item = text("📦  " + title, 14,
                Color.LTGRAY, false);
            item.setPadding(0, dp(7), 0, dp(7));
            card.addView(item);

            card.addView(text("Jami: " + total +
                "    To‘langan: " + paid, 13,
                Color.rgb(230, 195, 120), true));

            TextView debtView = text("Qolgan: " +
                String.format(java.util.Locale.getDefault(),
                    "%.2f ₸", remaining), 14,
                Color.WHITE, true);
            debtView.setPadding(0, dp(6), 0, dp(6));
            card.addView(debtView);

            card.addView(text("Holati: " + status, 13,
                Color.rgb(220, 180, 90), true));

            card.setOnClickListener(v -> orderActions(index, list));

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                    -1, -2);
            params.bottomMargin = dp(12);
            cards.addView(card, params);
        }

        scroll.addView(cards);
        container.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1));

        android.app.AlertDialog dialog =
            new android.app.AlertDialog.Builder(this)
                .setView(container)
                .setPositiveButton("＋ Yangi buyurtma",
                    (d, w) -> addOrder())
                .setNegativeButton("Yopish", null)
                .create();

        dialog.show();
        dialog.getWindow().setBackgroundDrawableResource(
            android.R.color.transparent);
        dialog.getWindow().setLayout(
            (int)(getResources().getDisplayMetrics().widthPixels * 0.94),
            (int)(getResources().getDisplayMetrics().heightPixels * 0.82));
    }

    private void addOrder() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(16), dp(20), dp(12));
        form.setBackgroundColor(Color.rgb(10, 20, 42));

        TextView heading = text("✦  YANGI BUYURTMA", 19,
            Color.rgb(225, 185, 95), true);
        form.addView(heading);

        TextView subtitle = text("Buyurtma ma’lumotlarini kiriting",
            13, Color.LTGRAY, false);
        subtitle.setPadding(0, dp(6), 0, dp(12));
        form.addView(subtitle);

        android.widget.AutoCompleteTextView customer =
            new android.widget.AutoCompleteTextView(this);
        customer.setHint("Mijozni tanlang yoki ismini yozing");
        customer.setSingleLine(true);

        java.util.ArrayList<String> names = new java.util.ArrayList<>();
        if (customers != null && !customers.trim().isEmpty()) {
            for (String line : customers.split("\n")) {
                String name = line.split(" \\| ", 2)[0].trim();
                if (!name.isEmpty() && !names.contains(name)) {
                    names.add(name);
                }
            }
        }

        android.widget.ArrayAdapter<String> adapter =
            new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, names);
        customer.setAdapter(adapter);
        customer.setThreshold(1);
        customer.setPadding(dp(12), dp(10), dp(12), dp(10));
        customer.setBackground(shape(Color.rgb(22, 36, 65),
            Color.rgb(205, 165, 75)));
        customer.setTextColor(Color.WHITE);
        customer.setHintTextColor(Color.LTGRAY);
        form.addView(customer);

        EditText title = new EditText(this);
        title.setHint("Buyurtma nomi");
        title.setSingleLine(true);
        styleOrderInput(title);
        form.addView(title);

        EditText price = new EditText(this);
        price.setHint("Umumiy narxi (₸)");
        price.setInputType(8194);
        price.setSingleLine(true);
        styleOrderInput(price);
        form.addView(price);

        EditText paid = new EditText(this);
        paid.setHint("Oldindan to‘lov (₸), bo‘lmasa 0");
        paid.setInputType(8194);
        paid.setSingleLine(true);
        paid.setText("0");
        styleOrderInput(paid);
        form.addView(paid);

        android.app.AlertDialog dialog =
            new android.app.AlertDialog.Builder(this)
                .setView(form)
                .setPositiveButton("Saqlash", (d, w) -> {
                    String c = customer.getText().toString().trim();
                    String t = title.getText().toString().trim();
                    String priceText = price.getText().toString().trim();
                    String paidText = paid.getText().toString().trim();

                    if (c.isEmpty() || t.isEmpty() ||
                        priceText.isEmpty() || paidText.isEmpty()) {
                        Toast.makeText(this,
                            "Barcha maydonlarni to‘ldiring",
                            Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double total = Double.parseDouble(
                            priceText.replace(",", "."));
                        double advance = Double.parseDouble(
                            paidText.replace(",", "."));

                        if (total <= 0 || advance < 0 ||
                            advance > total) {
                            throw new NumberFormatException();
                        }

                        String entry = c + " | " + t + " | " +
                            priceText + " ₸ | " + paidText +
                            " ₸ | Yangi | -";

                        orders = entry +
                            (orders == null || orders.isEmpty()
                                ? "" : "\n" + orders);

                        prefs.edit().putString("orders", orders).apply();

                        Toast.makeText(this,
                            "Buyurtma saqlandi. Qolgan to‘lov: " +
                            (total - advance) + " ₸",
                            Toast.LENGTH_LONG).show();

                        showOrders();

                    } catch (NumberFormatException e) {
                        Toast.makeText(this,
                            "Narx va to‘lovni to‘g‘ri kiriting. To‘lov narxdan oshmasin.",
                            Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Bekor qilish", null)
                .create();

        dialog.show();
        dialog.getWindow().setBackgroundDrawableResource(
            android.R.color.transparent);
    }

    private void styleOrderInput(EditText input) {
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.LTGRAY);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        input.setBackground(shape(Color.rgb(22, 36, 65),
            Color.rgb(205, 165, 75)));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(12);
        input.setLayoutParams(params);
    }

    private void orderActions(int index, String[] list) {
        final String[] parts = list[index].split(" \\| ", -1);
        String details = list[index];

        try {
            if (parts.length >= 4) {
                double total = Double.parseDouble(
                    parts[2].replace(" ₸", "").trim().replace(",", "."));
                double paid = parts.length >= 5
                    ? Double.parseDouble(parts[3].replace(" ₸", "").trim().replace(",", "."))
                    : 0;
                details += "\nJami narx: " + total + " ₸";
                details += "\nTo‘langan: " + paid + " ₸";
                details += "\nQolgan qarz: " + (total - paid) + " ₸";
            }
        } catch (Exception ignored) { }

        new android.app.AlertDialog.Builder(this)
            .setTitle("Buyurtma ma’lumotlari")
            .setItems(new String[]{
                "✏️ Buyurtmani tahrirlash",
                "💰 To‘lov qo‘shish",
                "🔄 Holatini o‘zgartirish",
                "🗑 O‘chirish"
            }, (d, which) -> {

                if (which == 0) {
                    editOrder(index, list);
                } else if (which == 1) {
                    try {
                        double total = Double.parseDouble(
                            parts[2].replace(" ₸", "").trim().replace(",", "."));
                        double paid = parts.length >= 5
                            ? Double.parseDouble(parts[3].replace(" ₸", "").trim().replace(",", "."))
                            : 0;

                        final String[] record;
                        if (parts.length == 4) {
                            record = new String[]{
                                parts[0], parts[1], parts[2],
                                "0 ₸", parts[3], "-"
                            };
                        } else if (parts.length == 5) {
                            record = new String[]{
                                parts[0], parts[1], parts[2],
                                parts[3], parts[4], "-"
                            };
                        } else {
                            record = parts.clone();
                        }

                        LinearLayout paymentForm = new LinearLayout(this);
                        paymentForm.setOrientation(LinearLayout.VERTICAL);
                        paymentForm.setPadding(dp(20), dp(16), dp(20), dp(12));
                        paymentForm.setBackgroundColor(Color.rgb(10, 20, 42));

                        TextView paymentHeading = text("💰  TO‘LOV QO‘SHISH",
                            19, Color.rgb(225, 185, 95), true);
                        paymentForm.addView(paymentHeading);

                        TextView remainingView = text(
                            "Qolgan qarz: " + (total - paid) + " ₸",
                            16, Color.WHITE, true);
                        remainingView.setPadding(0, dp(12), 0, dp(12));
                        paymentForm.addView(remainingView);

                        EditText amountInput = new EditText(this);
                        amountInput.setHint("To‘lov summasi (₸)");
                        amountInput.setInputType(8194);
                        amountInput.setSingleLine(true);
                        styleOrderInput(amountInput);
                        paymentForm.addView(amountInput);

                        android.app.AlertDialog paymentDialog =
                            new android.app.AlertDialog.Builder(this)
                            .setView(paymentForm)
                            .setPositiveButton("Saqlash", (dialog, w) -> {
                                try {
                                    double amount = Double.parseDouble(
                                        amountInput.getText().toString()
                                            .trim().replace(",", "."));

                                    if (amount <= 0 || amount > total - paid) {
                                        throw new NumberFormatException();
                                    }

                                    double newPaid = paid + amount;
                                    record[3] = newPaid + " ₸";

                                    String date = new java.text.SimpleDateFormat(
                                        "dd.MM.yyyy HH:mm",
                                        java.util.Locale.getDefault()
                                    ).format(new java.util.Date());

                                    String history = record[5].equals("-")
                                        ? "" : record[5] + "; ";

                                    record[5] = history + date + " — " + amount + " ₸";

                                    list[index] = String.join(" | ", record);
                                    orders = String.join("\n",
                                        java.util.Arrays.asList(list));
                                    prefs.edit().putString("orders", orders).apply();

                                    Toast.makeText(this,
                                        "To‘lov saqlandi. Qolgan qarz: " +
                                        (total - newPaid) + " ₸",
                                        Toast.LENGTH_LONG).show();
                                    showOrders();

                                } catch (Exception e) {
                                    Toast.makeText(this,
                                        "Summani to‘g‘ri kiriting. To‘lov qolgan qarzdan oshmasin.",
                                        Toast.LENGTH_LONG).show();
                                }
                            })
                            .setNegativeButton("Bekor qilish", null)
                            .create();

                        paymentDialog.show();
                        paymentDialog.getWindow().setBackgroundDrawableResource(
                            android.R.color.transparent);

                    } catch (Exception e) {
                        Toast.makeText(this,
                            "Buyurtma ma’lumotini o‘qib bo‘lmadi.",
                            Toast.LENGTH_SHORT).show();
                    }

                } else if (which == 2) {
                    int statusIndex = parts.length >= 5 ? 4 : 3;
                    String[] statuses = {
                        "Yangi", "Bajarilmoqda", "Tayyor", "Topshirildi"
                    };

                    int current = 0;
                    for (int i = 0; i < statuses.length; i++) {
                        if (parts[statusIndex].equals(statuses[i])) {
                            current = i;
                        }
                    }

                    parts[statusIndex] =
                        statuses[(current + 1) % statuses.length];

                    list[index] = String.join(" | ", parts);
                    orders = String.join("\n",
                        java.util.Arrays.asList(list));
                    prefs.edit().putString("orders", orders).apply();

                    Toast.makeText(this,
                        "Holat: " + parts[statusIndex],
                        Toast.LENGTH_SHORT).show();
                    showOrders();

                } else {
                    new android.app.AlertDialog.Builder(this)
                        .setTitle("Buyurtmani o‘chirish")
                        .setMessage("Haqiqatan ham o‘chirmoqchimisiz?")
                        .setPositiveButton("O‘chirish", (dialog, w) -> {
                            java.util.ArrayList<String> updated =
                                new java.util.ArrayList<>(
                                    java.util.Arrays.asList(list));
                            updated.remove(index);
                            orders = String.join("\n", updated);
                            prefs.edit().putString("orders", orders).apply();
                            showOrders();
                        })
                        .setNegativeButton("Bekor qilish", null)
                        .show();
                }
            })
            .setNegativeButton("Orqaga",
                (d, w) -> showOrders())
            .show();
    }

    private void editOrder(int index, String[] list) {
        String[] parts = list[index].split(" \\| ", -1);
        if (parts.length < 4) {
            Toast.makeText(this, "Buyurtma ma’lumoti noto‘g‘ri",
                Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(16), dp(20), dp(12));
        form.setBackgroundColor(Color.rgb(10, 20, 42));

        TextView heading = text("✏️  BUYURTMANI TAHRIRLASH",
            18, Color.rgb(225, 185, 95), true);
        form.addView(heading);

        EditText customer = new EditText(this);
        customer.setHint("Mijoz ismi");
        customer.setSingleLine(true);
        customer.setText(parts[0]);
        styleOrderInput(customer);
        form.addView(customer);

        EditText title = new EditText(this);
        title.setHint("Buyurtma nomi");
        title.setSingleLine(true);
        title.setText(parts[1]);
        styleOrderInput(title);
        form.addView(title);

        EditText price = new EditText(this);
        price.setHint("Umumiy narxi (₸)");
        price.setInputType(8194);
        price.setSingleLine(true);
        price.setText(parts[2].replace(" ₸", "").trim());
        styleOrderInput(price);
        form.addView(price);

        TextView info = text(
            "Eslatma: avvalgi to‘lovlar va to‘lovlar tarixi saqlanadi.",
            12, Color.LTGRAY, false);
        info.setPadding(0, dp(12), 0, 0);
        form.addView(info);

        android.app.AlertDialog dialog =
            new android.app.AlertDialog.Builder(this)
                .setView(form)
                .setPositiveButton("Saqlash", (d, w) -> {
                    String c = customer.getText().toString().trim();
                    String t = title.getText().toString().trim();

                    try {
                        double total = Double.parseDouble(
                            price.getText().toString().trim()
                                .replace(",", "."));
                        double paid = parts.length >= 5
                            ? Double.parseDouble(
                                parts[3].replace(" ₸", "").trim()
                                    .replace(",", "."))
                            : 0;

                        if (c.isEmpty() || t.isEmpty() ||
                            total < paid || total <= 0) {
                            throw new NumberFormatException();
                        }

                        parts[0] = c;
                        parts[1] = t;
                        parts[2] = total + " ₸";

                        list[index] = String.join(" | ", parts);
                        orders = String.join("\n",
                            java.util.Arrays.asList(list));
                        prefs.edit().putString("orders", orders).apply();
                        refresh();

                        Toast.makeText(this, "Buyurtma yangilandi",
                            Toast.LENGTH_SHORT).show();
                        showOrders();

                    } catch (Exception e) {
                        Toast.makeText(this,
                            "Ma’lumotlarni tekshiring. Narx to‘langan summadan kam bo‘lmasin.",
                            Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Bekor qilish", null)
                .create();

        dialog.show();
        dialog.getWindow().setBackgroundDrawableResource(
            android.R.color.transparent);
    }

    private void showFinance() {
        String lang = prefs.getString("language", "uz");
        boolean ru = lang.equals("ru");
        boolean kk = lang.equals("kk");

        String message =
            (ru ? "Доход: " : kk ? "Кіріс: " : "Daromad: ") + income + " ₸\n" +
            (ru ? "Расход: " : kk ? "Шығыс: " : "Xarajat: ") + expense + " ₸\n" +
            (ru ? "Долг: " : kk ? "Қарыз: " : "Qarz: ") + debt + " ₸\n" +
            "--------------------\n" +
            (ru ? "Остаток: " : kk ? "Қалдық: " : "Qoldiq: ") +
            (income - expense) + " ₸";

        new android.app.AlertDialog.Builder(this)
            .setTitle(ru ? "Финансы" : kk ? "Қаржы" : "Moliyaviy hisobot")
            .setMessage(message)
            .setNeutralButton(
                ru ? "История" : kk ? "Тарих" : "Yozuvlar tarixi",
                (dialog, which) -> showFinanceHistory()
            )
            .setPositiveButton(ru ? "Закрыть" : kk ? "Жабу" : "Yopish", null)
            .show();
    }

    private void showFinanceHistory() {
        String lang = prefs.getString("language", "uz");
        boolean ru = lang.equals("ru");
        boolean kk = lang.equals("kk");

        if (records == null || records.trim().isEmpty()) {
            new android.app.AlertDialog.Builder(this)
                .setTitle(ru ? "История" : kk ? "Тарих" : "Yozuvlar tarixi")
                .setMessage(ru ? "Записей пока нет." : kk ? "Әзірге жазбалар жоқ." : "Hozircha yozuvlar yo‘q.")
                .setPositiveButton("OK", null)
                .show();
            return;
        }

        String[] items = records.split("\\n");

        new android.app.AlertDialog.Builder(this)
            .setTitle(ru ? "Финансовая история" : kk ? "Қаржы тарихы" : "Moliyaviy tarix")
            .setItems(items, (dialog, which) -> showFinanceRecordActions(which))
            .setPositiveButton("OK", null)
            .show();
    }

    private void showFinanceRecordActions(int index) {
        String[] items = records.split("\\n");
        if (index < 0 || index >= items.length) return;

        String lang = prefs.getString("language", "uz");
        boolean ru = lang.equals("ru");
        boolean kk = lang.equals("kk");

        new android.app.AlertDialog.Builder(this)
            .setTitle(ru ? "Операция" : kk ? "Әрекет" : "Yozuv amallari")
            .setItems(new String[]{
                ru ? "Изменить" : kk ? "Өзгерту" : "Tahrirlash",
                ru ? "Удалить" : kk ? "Жою" : "O‘chirish"
            }, (dialog, choice) -> {
                if (choice == 0) editFinanceRecord(index);
                else deleteFinanceRecord(index);
            })
            .setNegativeButton(ru ? "Назад" : kk ? "Артқа" : "Orqaga",
                (dialog, which) -> showFinanceHistory())
            .show();
    }

    private double getFinanceRecordAmount(String line) {
        try {
            int start = line.indexOf(": ") + 2;
            int end = line.indexOf(" ₸");
            if (start < 2 || end <= start) return 0;
            return Double.parseDouble(line.substring(start, end).trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void saveFinanceData() {
        prefs.edit()
            .putLong("income", Double.doubleToLongBits(income))
            .putLong("expense", Double.doubleToLongBits(expense))
            .putLong("debt", Double.doubleToLongBits(debt))
            .putString("records", records)
            .apply();
        refresh();
    }

    private void editFinanceRecord(int index) {
        String[] items = records.split("\\n");
        if (index < 0 || index >= items.length) return;

        String line = items[index];
        double oldValue = getFinanceRecordAmount(line);
        if (oldValue <= 0) {
            Toast.makeText(this, "Yozuvni o‘qib bo‘lmadi", Toast.LENGTH_SHORT).show();
            return;
        }

        EditText input = new EditText(this);
        input.setInputType(
            android.text.InputType.TYPE_CLASS_NUMBER |
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        input.setText(String.valueOf(oldValue));

        String lang = prefs.getString("language", "uz");
        boolean ru = lang.equals("ru");
        boolean kk = lang.equals("kk");

        new android.app.AlertDialog.Builder(this)
            .setTitle(ru ? "Изменить сумму" : kk ? "Соманы өзгерту" : "Summani tahrirlash")
            .setView(input)
            .setNegativeButton(ru ? "Отмена" : kk ? "Бас тарту" : "Bekor qilish", null)
            .setPositiveButton(ru ? "Сохранить" : kk ? "Сақтау" : "Saqlash",
                (dialog, which) -> {
                    try {
                        double newValue = Double.parseDouble(
                            input.getText().toString().trim().replace(',', '.')
                        );

                        if (newValue <= 0) throw new Exception();

                        double difference = newValue - oldValue;

                        if (line.startsWith("Daromad:")) income += difference;
                        else if (line.startsWith("Xarajat:")) expense += difference;
                        else if (line.startsWith("Qarz:")) debt += difference;

                        int amountStart = line.indexOf(": ") + 2;
                        int amountEnd = line.indexOf(" ₸");

                        items[index] = line.substring(0, amountStart)
                            + newValue + line.substring(amountEnd);

                        StringBuilder updated = new StringBuilder();
                        for (int i = 0; i < items.length; i++) {
                            if (i > 0) updated.append("\n");
                            updated.append(items[i]);
                        }
                        records = updated.toString();

                        saveFinanceData();
                        Toast.makeText(this, "Saqlandi", Toast.LENGTH_SHORT).show();
                        showFinanceHistory();

                    } catch (Exception e) {
                        Toast.makeText(this, "To‘g‘ri summa kiriting", Toast.LENGTH_SHORT).show();
                    }
                })
            .show();
    }

    private void deleteFinanceRecord(int index) {
        String[] items = records.split("\\n");
        if (index < 0 || index >= items.length) return;

        String line = items[index];
        double value = getFinanceRecordAmount(line);

        String lang = prefs.getString("language", "uz");
        boolean ru = lang.equals("ru");
        boolean kk = lang.equals("kk");

        new android.app.AlertDialog.Builder(this)
            .setTitle(ru ? "Удалить запись?" : kk ? "Жазба жойылсын ба?" : "Yozuv o‘chirilsinmi?")
            .setMessage(ru ? "Это действие нельзя отменить." :
                kk ? "Бұл әрекетті қайтару мүмкін емес." :
                "Bu amalni ortga qaytarib bo‘lmaydi.")
            .setNegativeButton(ru ? "Отмена" : kk ? "Бас тарту" : "Bekor qilish", null)
            .setPositiveButton(ru ? "Удалить" : kk ? "Жою" : "O‘chirish",
                (dialog, which) -> {
                    if (line.startsWith("Daromad:")) income -= value;
                    else if (line.startsWith("Xarajat:")) expense -= value;
                    else if (line.startsWith("Qarz:")) debt -= value;

                    StringBuilder updated = new StringBuilder();
                    for (int i = 0; i < items.length; i++) {
                        if (i == index) continue;
                        if (updated.length() > 0) updated.append("\n");
                        updated.append(items[i]);
                    }
                    records = updated.toString();

                    saveFinanceData();
                    Toast.makeText(this, "O‘chirildi", Toast.LENGTH_SHORT).show();
                    showFinanceHistory();
                })
            .show();
    }

    private void saveRecord() {
        String raw = amount.getText().toString().trim().replace(',', '.');

        if (raw.isEmpty()) {
            amount.setError("Summani kiriting");
            return;
        }

        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (Exception e) {
            amount.setError("Raqam kiriting");
            return;
        }

        if (value <= 0) {
            amount.setError("Summa 0 dan katta bo‘lsin");
            return;
        }

        int typeIndex = kind.getSelectedItemPosition();
        String type = typeIndex == 0 ? "Daromad" :
                      typeIndex == 1 ? "Xarajat" : "Qarz";
        String description = note.getText().toString().trim();

        if (typeIndex == 0) income += value;
        else if (typeIndex == 1) expense += value;
        else debt += value;

        String date = new java.text.SimpleDateFormat(
            "dd.MM.yyyy HH:mm", java.util.Locale.getDefault()
        ).format(new java.util.Date());

        String line = type + ": " + value + " ₸" +
            (description.isEmpty() ? "" : " — " + description) +
            " | " + date;

        records = line + "\n" + records;

        prefs.edit()
            .putLong("income", Double.doubleToLongBits(income))
            .putLong("expense", Double.doubleToLongBits(expense))
            .putLong("debt", Double.doubleToLongBits(debt))
            .putString("records", records)
            .apply();

        amount.setText("");
        note.setText("");
        refresh();

        Toast.makeText(this, "Saqlandi", Toast.LENGTH_SHORT).show();
    }


    private void refresh() {
        if (incomeView != null) {
            incomeView.setText(income + " ₸");
            expenseView.setText(expense + " ₸");
            debtView.setText(debt + " ₸");
            balanceView.setText((income - expense) + " ₸");
        }

        if (customerCountView != null) {
            customerCountView.setText(String.valueOf(countEntries(customers)));
        }
        if (orderCountView != null) {
            orderCountView.setText(String.valueOf(countEntries(orders)));
        }

        if (chartIncomeView != null) {
            String lang = prefs.getString("language", "uz");
            boolean ru = lang.equals("ru");
            boolean kk = lang.equals("kk");
            chartIncomeView.setText(
                (ru ? "Доход: " : kk ? "Кіріс: " : "Daromad: ") + income + " ₸");
            chartExpenseView.setText(
                (ru ? "Расход: " : kk ? "Шығыс: " : "Xarajat: ") + expense + " ₸");

            double max = Math.max(income, expense);
            int incomeWidth = max <= 0 ? 0 : Math.max(2, (int)(income / max * 240));
            int expenseWidth = max <= 0 ? 0 : Math.max(2, (int)(expense / max * 240));
            incomeBar.getLayoutParams().width = dp(incomeWidth);
            expenseBar.getLayoutParams().width = dp(expenseWidth);
            incomeBar.requestLayout();
            expenseBar.requestLayout();
        }

        if (history != null) {
            history.setText(records.isEmpty()
                ? "Hozircha yozuv yo‘q"
                : records);
        }
    }

    private void startVoice() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            );
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ");
            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "SMART.KZ uchun gapiring"
            );
            startActivityForResult(intent, VOICE_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this,
                "Ovozli kiritish bu telefonda mavjud emas",
                Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VOICE_REQUEST &&
            resultCode == RESULT_OK && data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                note.setText(results.get(0));
            }
        }
    }
}
