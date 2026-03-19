package com.example.ung_dung_doc_bao;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NewsAdapter adapter;
    private List<News> newsList; // Danh sách hiển thị
    private List<News> fullNewsList; // Danh sách gốc để tìm kiếm
    private SwipeRefreshLayout swipeRefreshLayout;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ánh xạ SearchView
        searchView = findViewById(R.id.searchView);
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        newsList = new ArrayList<>();
        fullNewsList = new ArrayList<>();
        adapter = new NewsAdapter(newsList, this);
        recyclerView.setAdapter(adapter);

        // Cấu hình tìm kiếm
        setupSearchView();

        fetchRss();

        swipeRefreshLayout.setOnRefreshListener(this::fetchRss);
    }

    private void setupSearchView() {
        searchView.setQueryHint("Tìm kiếm tin tức...");
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Kích hoạt lọc khi nhấn nút Enter/Tìm kiếm trên bàn phím
                filterNews(query);
                searchView.clearFocus(); // Ẩn bàn phím sau khi tìm
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Nếu xóa trắng ô tìm kiếm thì hiện lại toàn bộ tin
                if (newText.isEmpty()) {
                    filterNews("");
                }
                return true;
            }
        });
    }

    private void filterNews(String text) {
        List<News> filteredList = new ArrayList<>();
        for (News item : fullNewsList) {
            if (item.getTitle().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }

        if (filteredList.isEmpty() && !text.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy kết quả", Toast.LENGTH_SHORT).show();
        }

        // Cập nhật vào adapter bằng hàm bạn đã viết
        adapter.setFilteredList(filteredList);
    }

    private void fetchRss() {
        swipeRefreshLayout.setRefreshing(true);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://vnexpress.net/")
                .build();

        NewsService service = retrofit.create(NewsService.class);
        service.getLatestNews().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    if (response.body() != null) {
                        String xml = response.body().string();
                        parseRss(xml);
                    }
                } catch (Exception e) {
                    Log.e("RSS_ERROR", "Error: " + e.getMessage());
                }
                swipeRefreshLayout.setRefreshing(false);
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(MainActivity.this, "Lỗi kết nối mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void parseRss(String xml) {
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(new StringReader(xml));

            int eventType = parser.getEventType();
            News currentNews = null;
            List<News> tempNewsList = new ArrayList<>();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tagName = parser.getName();

                if (eventType == XmlPullParser.START_TAG) {
                    if (tagName.equalsIgnoreCase("item")) {
                        currentNews = new News();
                    } else if (currentNews != null) {
                        if (tagName.equalsIgnoreCase("title")) {
                            currentNews.setTitle(parser.nextText());
                        } else if (tagName.equalsIgnoreCase("description")) {
                            String desc = parser.nextText();
                            String imgUrl = "";
                            if (desc.contains("src=\"")) {
                                int start = desc.indexOf("src=\"") + 5;
                                int end = desc.indexOf("\"", start);
                                if (end > start) {
                                    imgUrl = desc.substring(start, end);
                                }
                            }
                            currentNews.setUrlToImage(imgUrl);
                            String cleanDesc = desc.replaceAll("<[^>]*>", "").trim();
                            currentNews.setDescription(cleanDesc);
                        } else if (tagName.equalsIgnoreCase("link")) {
                            currentNews.setUrl(parser.nextText());
                        }
                    }
                } else if (eventType == XmlPullParser.END_TAG && tagName.equalsIgnoreCase("item")) {
                    if (currentNews != null) tempNewsList.add(currentNews);
                }
                eventType = parser.next();
            }

            runOnUiThread(() -> {
                // Cập nhật cả 2 danh sách để phục vụ tìm kiếm
                fullNewsList.clear();
                fullNewsList.addAll(tempNewsList);

                newsList.clear();
                newsList.addAll(tempNewsList);
                adapter.notifyDataSetChanged();
            });

        } catch (Exception e) {
            Log.e("PARSE_ERROR", "Lỗi phân tích XML: " + e.getMessage());
        }
    }
}