package com.example.masv;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class CreateGroupActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SelectContactAdapter adapter;
    private List<Contact> contactList;
    private Button btnCreate;
    private EditText editTextGroupName;
    private Contact editContact;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        Toolbar toolbar = findViewById(R.id.toolbarCreateGroup);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        editTextGroupName = findViewById(R.id.editTextGroupName);
        btnCreate = findViewById(R.id.buttonCreateGroup);

        editContact = (Contact) getIntent().getSerializableExtra("edit_contact");
        if (editContact != null) {
            String nameOnly = editContact.getName().replace("[NHÓM] ", "");
            editTextGroupName.setText(nameOnly);
            btnCreate.setText("Cập nhật nhóm");
            getSupportActionBar().setTitle("Sửa nhóm");
        }

        contactList = (ArrayList<Contact>) getIntent().getSerializableExtra("contacts");
        if (contactList == null) {
            contactList = new ArrayList<>();
        }

        recyclerView = findViewById(R.id.recyclerViewSelectContacts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SelectContactAdapter(contactList);
        recyclerView.setAdapter(adapter);

        btnCreate.setOnClickListener(v -> {
            String groupName = editTextGroupName.getText().toString().trim();
            if (groupName.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên nhóm", Toast.LENGTH_SHORT).show();
                return;
            }

            StringBuilder selectedNames = new StringBuilder();
            int count = 0;
            for (Contact c : contactList) {
                if (c.isSelected()) {
                    selectedNames.append(c.getName()).append(", ");
                    count++;
                }
            }

            if (count > 0) {
                String members = selectedNames.substring(0, selectedNames.length() - 2);
                
                Intent resultIntent = new Intent();
                resultIntent.putExtra("group_name", groupName);
                resultIntent.putExtra("members", members);
                if (editContact != null) {
                    resultIntent.putExtra("edit_contact", editContact);
                }
                setResult(RESULT_OK, resultIntent);
                finish();
            } else {
                Toast.makeText(this, "Vui lòng chọn ít nhất 1 thành viên", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
