package com.example.contactsapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.contactsapp.databinding.ActivityContentProviderBinding;

import android.provider.ContactsContract;

public class ContentProviderActivity extends AppCompatActivity {

    ActivityContentProviderBinding binding;
    public static final int READ_CONTACTS_REQUEST = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityContentProviderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    READ_CONTACTS_REQUEST);

        } else {
            getAllContacts();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,

                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == READ_CONTACTS_REQUEST && grantResults.length > 0) {
            getAllContacts();
        }
    }

    void getAllContacts() {

        Uri uri = ContactsContract.Contacts.CONTENT_URI;

        Cursor cursor = getContentResolver().query(
                uri,
                null,
                null,
                null,
                ContactsContract.Contacts.DISPLAY_NAME + " ASC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {

                long contactId = cursor.getLong(
                        cursor.getColumnIndexOrThrow("_ID"));

                Uri uri1 = ContactsContract.Data.CONTENT_URI;

                Cursor cursor1 = getContentResolver().query(
                        uri1,
                        null,
                        ContactsContract.Data.CONTACT_ID + "=?",
                        new String[]{String.valueOf(contactId)},
                        null
                );

                if (cursor1 != null && cursor1.moveToFirst()) {

                    String contactName = cursor1.getString(
                            cursor1.getColumnIndexOrThrow(
                                    ContactsContract.Data.DISPLAY_NAME));

                    do {

                        if (cursor1.getString(
                                        cursor1.getColumnIndexOrThrow("mimetype"))
                                .equals(ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)) {

                            if (cursor1.getInt(
                                    cursor1.getColumnIndexOrThrow("data2"))
                                    == ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE) {

                                String contactNumber = cursor1.getString(
                                        cursor1.getColumnIndexOrThrow("data1"));

                                binding.text.append("Name: " + contactName +
                                        ", Phone: " + contactNumber + "\n");
                            }
                        }

                    } while (cursor1.moveToNext());

                    cursor1.close();
                }

            } while (cursor.moveToNext());

            cursor.close();
        }
    }
}