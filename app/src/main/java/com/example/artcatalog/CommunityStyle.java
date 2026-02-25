package com.example.artcatalog;

public class CommunityStyle {
    public String styleName;      // название стиля
    public String author;         // автор
    public String description;    // короткое описание
    public String imageName;      // имя картинки из drawable

    public CommunityStyle(String styleName, String author, String description, String imageName) {
        this.styleName = styleName;
        this.author = author;
        this.description = description;
        this.imageName = imageName;
    }
}