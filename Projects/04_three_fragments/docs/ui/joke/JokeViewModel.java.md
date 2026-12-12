# JokeViewModel.java — documentație linie cu linie

## Prezentare

`JokeViewModel` gestionează solicitarea HTTP către JokeAPI, parsează câmpurile `"setup"` și `"delivery"` și expune textul glumei prin `LiveData`. Pattern-ul este același ca la `ChuckViewModel`, cu un client OkHttp creat o singură dată în constructor și cu `try-with-resources` pe `ResponseBody`.

## Codul sursă

```java
package ro.makore.akrilki_04.ui.joke;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class JokeViewModel extends ViewModel {

    private final MutableLiveData<String> mText;
    private final OkHttpClient client;

    public JokeViewModel() {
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
                Log.e("JokeViewModel", "Failed to fetch joke", e);
                mText.postValue("Failed to load joke.");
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
                    Log.e("JokeViewModel", "Failed to parse joke JSON", e);
                    mText.postValue("Failed to parse joke.");
                }
            }
        });
    }

    public LiveData<String> getText() {
        return mText;
    }
}
```

## Puncte esențiale

1. **Constructor.** Inițializează `MutableLiveData`, creează `OkHttpClient` și apelează `fetchJoke()` pentru încărcarea inițială.
2. **URL.** Endpoint-ul `type=twopart&safe-mode` garantează un obiect cu `setup` și `delivery`, fără conținut marcat unsafe.
3. **`onFailure`.** Publică un mesaj de eroare pe `mText` prin `postValue`, astfel încât observer-ul din fragment actualizează UI pe thread-ul principal.
4. **`onResponse`.** Verifică succesul HTTP și existența corpului, citește JSON-ul, concatenează `setup` și `delivery` cu două linii noi între ele, apoi publică rezultatul.
5. **`getText()`.** Expune `LiveData` read-only către `JokeFragment`.
