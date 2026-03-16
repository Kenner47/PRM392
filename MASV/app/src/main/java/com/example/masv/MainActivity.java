package com.example.masv;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ContactAdapter.OnContactActionListener {

    private static final int REQUEST_CODE_CREATE_GROUP = 1;
    private static final int REQUEST_CODE_EDIT_GROUP = 2;
    private RecyclerView recyclerView;
    private ContactAdapter adapter;
    private List<Contact> contactList;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        dbHelper = new DatabaseHelper(this);
        dbHelper.seedData();

        recyclerView = findViewById(R.id.recyclerViewContacts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadData();
    }

    private void loadData() {
        contactList = dbHelper.getAllContacts();
        adapter = new ContactAdapter(contactList, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_more) {
            View menuItemView = findViewById(R.id.action_more);
            showPopupMenu(menuItemView);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showPopupMenu(View view) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_create_group) {
                Intent intent = new Intent(MainActivity.this, CreateGroupActivity.class);
                ArrayList<Contact> onlyPeople = getOnlyPeople();
                intent.putExtra("contacts", onlyPeople);
                startActivityForResult(intent, REQUEST_CODE_CREATE_GROUP);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private ArrayList<Contact> getOnlyPeople() {
        ArrayList<Contact> onlyPeople = new ArrayList<>();
        for (Contact c : contactList) {
            if (c.getIsGroup() == 0) {
                c.setSelected(false);
                onlyPeople.add(c);
            }
        }
        return onlyPeople;
    }

    @Override
    public void onEdit(Contact contact) {
        Intent intent = new Intent(this, CreateGroupActivity.class);
        intent.putExtra("edit_contact", contact);
        
        ArrayList<Contact> onlyPeople = getOnlyPeople();
        String members = contact.getPhoneNumber();
        for (Contact p : onlyPeople) {
            if (members.contains(p.getName())) {
                p.setSelected(true);
            }
        }
        intent.putExtra("contacts", onlyPeople);
        startActivityForResult(intent, REQUEST_CODE_EDIT_GROUP);
    }

    @Override
    public void onDelete(Contact contact) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa nhóm")
                .setMessage("Bạn có chắc chắn muốn xóa nhóm này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    dbHelper.deleteContact(contact.getId());
                    loadData();
                    Toast.makeText(this, "Đã xóa nhóm", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            String groupName = data.getStringExtra("group_name");
            String members = data.getStringExtra("members");

            if (requestCode == REQUEST_CODE_CREATE_GROUP) {
                Contact newGroup = new Contact("[NHÓM] " + groupName, members, 1);
                dbHelper.addContact(newGroup);
                Toast.makeText(this, "Đã tạo nhóm: " + groupName, Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_CODE_EDIT_GROUP) {
                Contact contactToEdit = (Contact) data.getSerializableExtra("edit_contact");
                contactToEdit.setIsGroup(1);
                contactToEdit.setName("[NHÓM] " + groupName);
                contactToEdit.setPhoneNumber(members);
                dbHelper.updateContact(contactToEdit);
                Toast.makeText(this, "Đã cập nhật nhóm", Toast.LENGTH_SHORT).show();
            }
            loadData();
        }
    }
}
