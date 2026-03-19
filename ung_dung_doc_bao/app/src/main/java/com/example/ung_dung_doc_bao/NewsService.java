package com.example.ung_dung_doc_bao;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;

public interface NewsService {
    @GET("rss/tin-moi-nhat.rss")
    Call<ResponseBody> getLatestNews();
}