package com.example.artcatalog;

public class UserProfile {
    public String name;
    public String photoUri;   // путь к фото пользователя

    public UserProfile(String name, String photoUri) {
        this.name = name;
        this.photoUri = photoUri;
    }
}