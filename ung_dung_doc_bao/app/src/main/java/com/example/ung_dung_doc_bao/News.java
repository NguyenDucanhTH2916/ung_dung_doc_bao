package com.example.ung_dung_doc_bao;

public class News {
    private String title;
    private String description;
    private String url;
    private String urlToImage;

    // Constructor trống (Cần thiết cho quá trình Parse dữ liệu)
    public News() {
    }

    public News(String title, String description, String url, String urlToImage) {
        this.title = title;
        this.description = description;
        this.url = url;
        this.urlToImage = urlToImage;
    }

    // Getter
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getUrl() { return url; }
    public String getUrlToImage() { return urlToImage; }

    // Setter (Bổ sung để đổ dữ liệu từ RSS vào)
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setUrl(String url) { this.url = url; }
    public void setUrlToImage(String urlToImage) { this.urlToImage = urlToImage; }
}