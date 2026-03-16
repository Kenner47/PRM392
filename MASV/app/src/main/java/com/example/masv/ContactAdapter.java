package com.example.masv;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {
    private List<Contact> contacts;
    private OnContactActionListener listener;

    public interface OnContactActionListener {
        void onEdit(Contact contact);
        void onDelete(Contact contact);
    }

    public ContactAdapter(List<Contact> contacts, OnContactActionListener listener) {
        this.contacts = contacts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contact contact = contacts.get(position);
        holder.textViewName.setText(contact.getName());
        holder.textViewPhone.setText(contact.getPhoneNumber());

        holder.itemView.setOnClickListener(v -> {
            if (contact.getIsGroup() == 1) {
                showItemPopupMenu(v, contact);
            }
        });
    }

    private void showItemPopupMenu(View view, Contact contact) {
        PopupMenu popup = new PopupMenu(view.getContext(), view);
        popup.getMenu().add("Sửa nhóm");
        popup.getMenu().add("Xóa nhóm");

        popup.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("Sửa nhóm")) {
                listener.onEdit(contact);
            } else if (item.getTitle().equals("Xóa nhóm")) {
                listener.onDelete(contact);
            }
            return true;
        });
        popup.show();
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName, textViewPhone;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewPhone = itemView.findViewById(R.id.textViewPhone);
        }
    }
}
