package com.example.practica17;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    final String LOG_TAG = "myLogs";

    // Элементы интерфейса
    EditText etName, etEmail, etAge, etID;
    Button btnAdd, btnRead, btnClear, btnUpd, btnDel;
    TextView tvOutput;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Создаем главный LinearLayout вертикально
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(50, 50, 50, 50);

        // Создаем поле Имя
        etName = new EditText(this);
        etName.setHint("Имя (Text)");
        mainLayout.addView(etName);

        // Создаем поле Email
        etEmail = new EditText(this);
        etEmail.setHint("Email (Text)");
        mainLayout.addView(etEmail);

        // Создаем поле Возраст
        etAge = new EditText(this);
        etAge.setHint("Возраст (Numeric)");
        etAge.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        mainLayout.addView(etAge);

        // Создаем поле ID
        etID = new EditText(this);
        etID.setHint("ID (для Update/Delete)");
        etID.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        mainLayout.addView(etID);

        // Создаем горизонтальный Layout для первых трех кнопок
        LinearLayout buttonsLayout1 = new LinearLayout(this);
        buttonsLayout1.setOrientation(LinearLayout.HORIZONTAL);

        btnAdd = new Button(this);
        btnAdd.setText("Add");
        btnAdd.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnAdd.setOnClickListener(this);
        buttonsLayout1.addView(btnAdd);

        btnRead = new Button(this);
        btnRead.setText("Read");
        btnRead.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnRead.setOnClickListener(this);
        buttonsLayout1.addView(btnRead);

        btnClear = new Button(this);
        btnClear.setText("Clear");
        btnClear.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnClear.setOnClickListener(this);
        buttonsLayout1.addView(btnClear);

        mainLayout.addView(buttonsLayout1);

        // Создаем горизонтальный Layout для последних двух кнопок
        LinearLayout buttonsLayout2 = new LinearLayout(this);
        buttonsLayout2.setOrientation(LinearLayout.HORIZONTAL);

        btnUpd = new Button(this);
        btnUpd.setText("Update");
        btnUpd.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnUpd.setOnClickListener(this);
        buttonsLayout2.addView(btnUpd);

        btnDel = new Button(this);
        btnDel.setText("Delete");
        btnDel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        btnDel.setOnClickListener(this);
        buttonsLayout2.addView(btnDel);

        mainLayout.addView(buttonsLayout2);

        // Создаем TextView для вывода
        tvOutput = new TextView(this);
        tvOutput.setText("Результаты в LogCat");
        tvOutput.setTextSize(16);
        tvOutput.setPadding(0, 30, 0, 0);
        mainLayout.addView(tvOutput);

        // Устанавливаем созданный layout
        setContentView(mainLayout);

        // Создаем объект DBHelper
        dbHelper = new DBHelper(this);
    }

    @Override
    public void onClick(View v) {
        String name = etName.getText().toString();
        String email = etEmail.getText().toString();
        String ageStr = etAge.getText().toString();
        String idStr = etID.getText().toString();

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();

        if (v == btnAdd) {
            Log.d(LOG_TAG, "--- Insert mytable ---");
            cv.put("name", name);
            cv.put("email", email);
            cv.put("age", ageStr.isEmpty() ? 0 : Integer.parseInt(ageStr));

            long rowID = db.insert("mytable", null, cv);
            Log.d(LOG_TAG, "row inserted, ID = " + rowID);
            tvOutput.setText("Добавлено. ID: " + rowID);

        } else if (v == btnRead) {
            Log.d(LOG_TAG, "--- Rows in mytable ---");
            Cursor c = db.query("mytable", null, null, null, null, null, null);

            if (c.moveToFirst()) {
                int idColIndex = c.getColumnIndex("id");
                int nameColIndex = c.getColumnIndex("name");
                int emailColIndex = c.getColumnIndex("email");
                int ageColIndex = c.getColumnIndex("age");

                StringBuilder sb = new StringBuilder();
                do {
                    String str = "ID = " + c.getInt(idColIndex) +
                            ", name = " + c.getString(nameColIndex) +
                            ", email = " + c.getString(emailColIndex) +
                            ", age = " + c.getInt(ageColIndex);
                    Log.d(LOG_TAG, str);
                    sb.append(str).append("\n");
                } while (c.moveToNext());
                tvOutput.setText(sb.toString());
            } else {
                Log.d(LOG_TAG, "0 rows");
                tvOutput.setText("0 rows");
            }
            c.close();

        } else if (v == btnClear) {
            Log.d(LOG_TAG, "--- Clear mytable ---");
            int clearCount = db.delete("mytable", null, null);
            Log.d(LOG_TAG, "deleted rows count = " + clearCount);
            tvOutput.setText("Удалено записей: " + clearCount);

        } else if (v == btnUpd) {
            if (idStr.isEmpty()) {
                tvOutput.setText("Введите ID для обновления");
                dbHelper.close();
                return;
            }
            Log.d(LOG_TAG, "--- Update mytable ---");
            cv.put("name", name);
            cv.put("email", email);
            cv.put("age", ageStr.isEmpty() ? 0 : Integer.parseInt(ageStr));

            int updCount = db.update("mytable", cv, "id = ?", new String[]{idStr});
            Log.d(LOG_TAG, "updated rows count = " + updCount);
            tvOutput.setText("Обновлено записей: " + updCount);

        } else if (v == btnDel) {
            if (idStr.isEmpty()) {
                tvOutput.setText("Введите ID для удаления");
                dbHelper.close();
                return;
            }
            Log.d(LOG_TAG, "--- Delete from mytable ---");
            int delCount = db.delete("mytable", "id = " + idStr, null);
            Log.d(LOG_TAG, "deleted rows count = " + delCount);
            tvOutput.setText("Удалено записей: " + delCount);
        }

        dbHelper.close();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dbHelper.close();
    }
}