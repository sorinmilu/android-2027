package ro.makore.akrilki_06;

import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

import ro.makore.akrilki_06.databinding.ActivityNewsDetailBinding;
import ro.makore.akrilki_06.model.NewsItem;

public class NewsDetailActivity extends AppCompatActivity {

    private ActivityNewsDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNewsDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NewsItem newsItem;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            newsItem = getIntent().getParcelableExtra("news_item", NewsItem.class);
        } else {
            newsItem = getIntent().getParcelableExtra("news_item");
        }

        if (newsItem != null) {
            binding.titleTextView.setText(newsItem.getTitle());
            binding.descriptionTextView.setText(newsItem.getBody());
            binding.tagsTextView.setText(String.join(", ", newsItem.getConcepts()));

            Glide.with(this)
                    .load(newsItem.getThumbnailUrl())
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                    Target<Drawable> target, boolean isFirstResource) {
                            Log.e("Glide", "Image load failed", e);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model,
                                                       Target<Drawable> target, DataSource dataSource,
                                                       boolean isFirstResource) {
                            binding.dimageView.post(() -> {
                                int intrinsicWidth = resource.getIntrinsicWidth();
                                int intrinsicHeight = resource.getIntrinsicHeight();
                                int viewWidth = binding.dimageView.getWidth();
                                if (intrinsicWidth <= 0 || viewWidth <= 0) {
                                    return;
                                }
                                int viewHeight = (int) ((float) intrinsicHeight / intrinsicWidth * viewWidth);
                                LinearLayout.LayoutParams params =
                                        (LinearLayout.LayoutParams) binding.dimageView.getLayoutParams();
                                params.height = viewHeight;
                                binding.dimageView.setLayoutParams(params);
                            });
                            return false;
                        }
                    })
                    .into(binding.dimageView);
        } else {
            binding.titleTextView.setText("No news is good news");
            binding.descriptionTextView.setText("isn't it");
        }

        binding.backButton.setOnClickListener(v -> finish());
    }
}
