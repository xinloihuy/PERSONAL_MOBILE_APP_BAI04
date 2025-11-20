package com.example.baitap04;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Window;
import android.view.WindowManager;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);

        listview1 = findViewById(R.id.Listview1);
        noteList = new ArrayList<>();

        // khởi tạo và tạo CSDL
        InitDatabaseSQLite();

        // thêm dữ liệu vào bảng
        createDatabaseSQLite();

        // gọi hàm đọc dữ liệu
        databaseSQLite();

        // 1. Ánh xạ Toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);

        // 2. Gán nó làm Action Bar chính thức
        setSupportActionBar(toolbar);
    }

    private void createDatabaseSQLite() {
        // Kiểm tra xem bảng đã có dữ liệu chưa
        Cursor cursor = databaseHandler.GetData("SELECT * FROM " + DatabaseHandler.TABLE_NOTES);
        if (cursor.getCount() == 0) {
            // 🌟 SỬ DỤNG addNote() an toàn 🌟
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

            // Hiển thị Toast khi lấy từng hàng (chỉ để kiểm tra)
//            Toast.makeText(this, noteName, Toast.LENGTH_SHORT).show();
        }
        cursor.close();

        // Gắn Adapter vào ListView
        // custom layout cho item row
        if (adapter == null) {
            adapter = new NotesAdapter(this, R.layout.list_item_note, noteList);
            listview1.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    public void showDialogSuaCongViec(String currentName, int id) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Sửa ghi chú");

        final EditText input = new EditText(this);
        input.setText(currentName);
        builder.setView(input);

        builder.setPositiveButton("Lưu", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String newName = input.getText().toString().trim();
                if (!newName.isEmpty()) {
                    databaseHandler.updateNote(id, newName);
                    Toast.makeText(MainActivity.this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                    databaseSQLite(); // Refresh list
                } else {
                    Toast.makeText(MainActivity.this, "Nội dung không được để trống", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }


    public void xacNhanXoa(final String name, final int id) {
        AlertDialog.Builder dialogXoa = new AlertDialog.Builder(this);
        dialogXoa.setMessage("Bạn có chắc chắn muốn xóa '" + name + "' không?");
        dialogXoa.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                databaseHandler.deleteNote(id);
                Toast.makeText(MainActivity.this, "Đã xóa: " + name, Toast.LENGTH_SHORT).show();
                databaseSQLite(); // Refresh list
            }
        });
        dialogXoa.setNegativeButton("Không", null);
        dialogXoa.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_add, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.add_note) {
            showDialogThem();
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDialogThem() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm ghi chú");

        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("Thêm", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String noteName = input.getText().toString().trim();
                if (!noteName.isEmpty()) {
                    databaseHandler.addNote(noteName);
                    Toast.makeText(MainActivity.this, "Đã thêm", Toast.LENGTH_SHORT).show();
                    databaseSQLite(); // Refresh list
                } else {
                    Toast.makeText(MainActivity.this, "Nội dung không được để trống", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }
}