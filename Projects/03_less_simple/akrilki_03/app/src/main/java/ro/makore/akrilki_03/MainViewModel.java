package ro.makore.akrilki_03;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class MainViewModel extends ViewModel {

    private final MutableLiveData<String> mText;
    private final OkHttpClient client;

    public MainViewModel() {
        mText = new MutableLiveData<>();
        client = new OkHttpClient();
        fetchJoke();
    }

    public void fetchJoke() {
        String url = "https://v2.jokeapi.dev/joke/Programming,Miscellaneous,Pun?type=twopart&safe-mode";

        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("MainViewModel", "Failed to fetch joke", e);
                mText.postValue("Failed to load joke: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (ResponseBody body = response.body()) {
                    if (!response.isSuccessful() || body == null) {
                        mText.postValue("Failed to load joke.");
                        return;
                    }

                    String responseData = body.string();
                    JSONObject json = new JSONObject(responseData);
                    String setup = json.getString("setup");
                    String delivery = json.getString("delivery");

                    String joke = setup + "\n\n" + delivery;

                    mText.postValue(joke);
                } catch (JSONException e) {
                    Log.e("MainViewModel", "Failed to parse joke JSON", e);
                    mText.postValue("Failed to parse joke: " + e.getMessage());
                }
            }
        });
    }

    public LiveData<String> getText() {
        return mText;
    }
}
