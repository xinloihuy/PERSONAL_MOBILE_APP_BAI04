package com.example.baitap04;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    // khai báo biến toàn cục
    DatabaseHandler databaseHandler;
    ListView listview1;
    ArrayList<NotesModel> noteList;
    NotesAdapter adapter;
    Button buttonAddNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);

        listview1 = findViewById(R.id.Listview1);
        buttonAddNote = findViewById(R.id.buttonAddNote);
        noteList = new ArrayList<>();

        // khởi tạo và tạo CSDL
        InitDatabaseSQLite();

        // thêm dữ liệu vào bảng
        createDatabaseSQLite();

        // gọi hàm đọc dữ liệu
        databaseSQLite();

        buttonAddNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogThem();
            }
        });
    }

    private void createDatabaseSQLite() {
        // Kiểm tra xem bảng đã có dữ liệu chưa
        Cursor cursor = databaseHandler.GetData("SELECT * FROM " + DatabaseHandler.TABLE_NOTES);
        if (cursor.getCount() == 0) {
            // SỬ DỤNG addNote() an toàn
            databaseHandler.addNote("Ví dụ SQLite 1");
            databaseHandler.addNote("Ví dụ SQLite 2");
            databaseHandler.addNote("Ví dụ SQLite 3");
            databaseHandler.addNote("Ví dụ SQLite 4");
        }
        cursor.close();
    }

    private void InitDatabaseSQLite() {
        // khởi tạo database helper
        databaseHandler = new DatabaseHandler(this);
    }

    private void databaseSQLite() {
        noteList.clear();
        // lấy dữ liệu
        // Dùng GetData(sql) để lấy Cursor
        Cursor cursor = databaseHandler.GetData("SELECT * FROM Notes");

        // Lặp qua dữ liệu từ Cursor
        while (cursor.moveToNext()) {
            // Cột 0: IdNote (INTEGER), Cột 1: NameNote (TEXT)
            int id = cursor.getInt(0);
            String noteName = cursor.getString(1);

            noteList.add(new NotesModel(id, noteName));
        }
        cursor.close();

        // Gắn Adapter vào ListView
        if (adapter == null) {
            adapter = new NotesAdapter(this, R.layout.list_item_note, noteList);
            listview1.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    public void showDialogSuaCongViec(String currentName, int id) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_edit_note);

        EditText editTextNoteName = dialog.findViewById(R.id.editTextNoteName);
        Button buttonUpdate = dialog.findViewById(R.id.buttonUpdate);
        Button buttonCancel = dialog.findViewById(R.id.buttonCancel);

        editTextNoteName.setText(currentName);

        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newName = editTextNoteName.getText().toString().trim();
                if (!newName.isEmpty()) {
                    databaseHandler.updateNote(id, newName);
                    Toast.makeText(MainActivity.this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    databaseSQLite(); // Refresh list
                } else {
                    Toast.makeText(MainActivity.this, "Nội dung không được để trống", Toast.LENGTH_SHORT).show();
                }
            }
        });

        buttonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    public void xacNhanXoa(final String name, final int id) {
        AlertDialog.Builder dialogXoa = new AlertDialog.Builder(this);
        dialogXoa.setMessage("Bạn có chắc chắn muốn xóa '" + name + "' không?");
        dialogXoa.setPositiveButton("Có", (dialog, which) -> {
            databaseHandler.deleteNote(id);
            Toast.makeText(MainActivity.this, "Đã xóa: " + name, Toast.LENGTH_SHORT).show();
            databaseSQLite(); // Refresh list
        });
        dialogXoa.setNegativeButton("Không", null);
        dialogXoa.show();
    }

    private void showDialogThem() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_note);

        EditText editTextNoteName = dialog.findViewById(R.id.editTextNoteName);
        Button buttonAdd = dialog.findViewById(R.id.buttonAdd);
        Button buttonCancel = dialog.findViewById(R.id.buttonCancel);

        buttonAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String noteName = editTextNoteName.getText().toString().trim();
                if (!noteName.isEmpty()) {
                    databaseHandler.addNote(noteName);
                    Toast.makeText(MainActivity.this, "Đã thêm", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    databaseSQLite(); // Refresh list
                } else {
                    Toast.makeText(MainActivity.this, "Nội dung không được để trống", Toast.LENGTH_SHORT).show();
                }
            }
        });

        buttonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }
}
