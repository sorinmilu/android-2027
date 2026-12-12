package ro.makore.akrilki_06.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import ro.makore.akrilki_06.NewsDetailActivity;
import ro.makore.akrilki_06.R;
import ro.makore.akrilki_06.model.NewsItem;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

    private final Context context;
    private final List<NewsItem> newsItemList;

    public NewsAdapter(Context context, List<NewsItem> newsItemList) {
        this.context = context;
        this.newsItemList = newsItemList;
    }

    public void updateData(List<NewsItem> newsItemList) {
        this.newsItemList.clear();
        this.newsItemList.addAll(newsItemList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_news, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        NewsItem newsItem = newsItemList.get(position);

        Glide.with(context)
                .load(newsItem.getThumbnailUrl())
                .into(holder.thumbnailImageView);

        holder.titleTextView.setText(newsItem.getTitle());
        String body = newsItem.getBody() != null ? newsItem.getBody() : "";
        holder.bodyTextView.setText(body.length() > 300
                ? body.substring(0, 300) + "..."
                : body);
        holder.dateTimeTextView.setText(newsItem.getDateTime());

        List<String> concepts = newsItem.getConcepts();
        if (concepts == null || concepts.isEmpty()) {
            holder.tagsTextView.setText("");
        } else {
            List<String> limitedTags = concepts.subList(0, Math.min(concepts.size(), 5));
            holder.tagsTextView.setText(String.join(", ", limitedTags));
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, NewsDetailActivity.class);
            intent.putExtra("news_item", newsItem);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return newsItemList.size();
    }

    public static class NewsViewHolder extends RecyclerView.ViewHolder {

        private final ImageView thumbnailImageView;
        private final TextView titleTextView;
        private final TextView bodyTextView;
        private final TextView tagsTextView;
        private final TextView dateTimeTextView;

        public NewsViewHolder(View itemView) {
            super(itemView);
            thumbnailImageView = itemView.findViewById(R.id.thumbnail);
            titleTextView = itemView.findViewById(R.id.title);
            bodyTextView = itemView.findViewById(R.id.body);
            tagsTextView = itemView.findViewById(R.id.tags);
            dateTimeTextView = itemView.findViewById(R.id.datetime);
        }
    }
}
