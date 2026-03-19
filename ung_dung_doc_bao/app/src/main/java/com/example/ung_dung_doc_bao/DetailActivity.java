package com.example.ung_dung_doc_bao;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        // Lấy link bài báo được gửi từ MainActivity
        String url = getIntent().getStringExtra("url");

        // Cấu hình WebView chuyên sâu
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true); // Cho phép chạy JS để hiển thị menu, video trên báo
        webSettings.setDomStorageEnabled(true); // Quan trọng để tải các trang báo hiện đại
        webSettings.setBuiltInZoomControls(true); // Cho phép phóng to/thu nhỏ
        webSettings.setDisplayZoomControls(false); // Ẩn nút zoom xấu xí của hệ thống

        webView.setWebViewClient(new WebViewClient());

        if (url != null) {
            webView.loadUrl(url);
        }
    }

    // Xử lý khi người dùng nhấn nút Back trên điện thoại
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack(); // Quay lại trang trước đó trong báo
        } else {
            super.onBackPressed(); // Thoát về danh sách tin tức
        }
    }
}