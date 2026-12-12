package ro.makore.akrilki_06;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.jakewharton.threetenabp.AndroidThreeTen;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ro.makore.akrilki_06.adapter.NewsAdapter;
import ro.makore.akrilki_06.api.NewsAPI;
import ro.makore.akrilki_06.databinding.ActivityMainBinding;
import ro.makore.akrilki_06.model.NewsItem;
import ro.makore.akrilki_06.parser.NewsParser;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NewsAdapter newsAdapter;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidThreeTen.init(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        executorService = Executors.newSingleThreadExecutor();

        FloatingActionButton fabQuit = binding.fabQuit;
        fabQuit.setOnClickListener(v -> finishAffinity());

        FloatingActionButton fabRefresh = binding.fabRefresh;
        fabRefresh.setOnClickListener(v -> refreshNewsData());

        binding.newsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        refreshNewsData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return false;
        }
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) {
            return false;
        }
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        return capabilities != null
                && (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    private void refreshNewsData() {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection available.", Toast.LENGTH_LONG).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.loadingText.setVisibility(View.VISIBLE);
        binding.newsRecyclerView.setVisibility(View.GONE);

        executorService.execute(() -> {
            try {
                String jsonResponse = NewsAPI.fetchNews(this);
                List<NewsItem> newsItems = NewsParser.parseNews(jsonResponse);

                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.loadingText.setVisibility(View.GONE);
                    binding.newsRecyclerView.setVisibility(View.VISIBLE);
                    binding.newsRecyclerView.scrollToPosition(0);
                    if (newsAdapter == null) {
                        newsAdapter = new NewsAdapter(MainActivity.this, newsItems);
                        binding.newsRecyclerView.setAdapter(newsAdapter);
                    } else {
                        newsAdapter.updateData(newsItems);
                    }
                });
            } catch (IOException e) {
                Log.e("NEWS06", "Error fetching news " + e.getMessage(), e);
                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.loadingText.setVisibility(View.GONE);
                    binding.newsRecyclerView.setVisibility(View.VISIBLE);
                    Toast.makeText(MainActivity.this,
                            "Error fetching news. Please check your internet connection.",
                            Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                Log.e("NEWS06", "Unexpected error", e);
                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.loadingText.setVisibility(View.GONE);
                    binding.newsRecyclerView.setVisibility(View.VISIBLE);
                    Toast.makeText(MainActivity.this, "Unexpected error occurred.", Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
