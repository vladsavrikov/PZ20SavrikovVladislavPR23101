package com.example.pz20valovmaximpr23101;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private EditText editName, editRace, editFurColor, editCutieMark, editAge, editHobby;
    private Button btnSave, btnRead;

    // Переменная для ссылки на базу данных
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Находим наши элементы по id
        editName = findViewById(R.id.editName);
        editRace = findViewById(R.id.editRace);
        editFurColor = findViewById(R.id.editFurColor);
        editCutieMark = findViewById(R.id.editCutieMark);
        editAge = findViewById(R.id.editAge);
        editHobby = findViewById(R.id.editHobby);
        btnSave = findViewById(R.id.btnSave);
        btnRead = findViewById(R.id.btnRead);

        // Инициализируем ссылку на корень базы данных
        // Примечание: База данных в Firebase — это JSON-дерево, и мы получаем ссылку на его корень.
        databaseReference = FirebaseDatabase.getInstance().getReference("ponies");

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePonyToFirebase();
            }
        });

        btnRead.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                readLastPonyFromFirebase();
            }
        });
    }

    private void savePonyToFirebase() {
        // Сначала получим данные из полей ввода
        String name = editName.getText().toString().trim();
        String race = editRace.getText().toString().trim();
        String furColor = editFurColor.getText().toString().trim();
        String cutieMark = editCutieMark.getText().toString().trim();
        String age = editAge.getText().toString().trim();
        String hobby = editHobby.getText().toString().trim();

        // Простая проверка, чтобы не отправлять пустые записи
        if (name.isEmpty()) {
            editName.setError("Пожалуйста, введите имя пони");
            return;
        }

        // Создаем объект пони
        Pony pony = new Pony(name, race, furColor, cutieMark, age, hobby);

        // Метод push() создает уникальный ID для каждой записи, чтобы ничего не перезаписывать.
        // Если вы хотите использовать имя в качестве ключа, используйте: databaseReference.child(name).setValue(pony)
        databaseReference.push().setValue(pony)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this, "Пони успешно добавлен(а)!", Toast.LENGTH_SHORT).show();
                    // Очищаем поля после успешного сохранения
                    editName.setText("");
                    editRace.setText("");
                    editFurColor.setText("");
                    editCutieMark.setText("");
                    editAge.setText("");
                    editHobby.setText("");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    private void readLastPonyFromFirebase() {
        // Запрашиваем данные из Firebase. ValueEventListener сработает один раз и получит текущие данные.
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // DataSnapshot содержит все данные из нашей ветки "ponies".
                if (dataSnapshot.exists()) {
                    Pony lastPony = null;
                    // Пройдем по всем записям, чтобы найти последнюю
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        lastPony = snapshot.getValue(Pony.class);
                    }
                    if (lastPony != null) {
                        editName.setText(lastPony.name);
                        editRace.setText(lastPony.race);
                        editFurColor.setText(lastPony.furColor);
                        editCutieMark.setText(lastPony.cutieMark);
                        editAge.setText(lastPony.age);
                        editHobby.setText(lastPony.hobby);
                        Toast.makeText(MainActivity.this, "Последний пони загружен!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "В базе нет ни одного пони.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "В базе нет ни одного пони.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(MainActivity.this, "Ошибка чтения: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}