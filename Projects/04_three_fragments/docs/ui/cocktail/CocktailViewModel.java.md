# CocktailViewModel.java — documentație linie cu linie

## Prezentare

`CocktailViewModel` solicită un cocktail aleator de la TheCocktailDB, construiește un obiect `CocktailData` (nume, instrucțiuni, ingrediente, URL imagine) și îl publică prin `LiveData`. Parsarea ingredientelor verifică `isNull` pe cheile opționale `strIngredientN` / `strMeasureN`, pentru a evita șirul literal `"null"` returnat de `optString` în org.json.

## Codul sursă

```java
package ro.makore.akrilki_04.ui.cocktail;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class CocktailViewModel extends ViewModel {

    private final MutableLiveData<CocktailData> cocktailLiveData;
    private final OkHttpClient client;

    public CocktailViewModel() {
        cocktailLiveData = new MutableLiveData<>();
        client = new OkHttpClient();
        fetchCocktailData();
    }

    public LiveData<CocktailData> getCocktailLiveData() {
        return cocktailLiveData;
    }

    public void fetchCocktailData() {
        String url = "https://www.thecocktaildb.com/api/json/v1/1/random.php";

        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("CocktailViewModel", "Failed to fetch cocktail", e);
                cocktailLiveData.postValue(null);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (ResponseBody body = response.body()) {
                    if (!response.isSuccessful() || body == null) {
                        cocktailLiveData.postValue(null);
                        return;
                    }

                    String responseData = body.string();
                    JSONObject json = new JSONObject(responseData);
                    JSONArray drinksArray = json.getJSONArray("drinks");
                    JSONObject cocktail = drinksArray.getJSONObject(0);

                    String cocktailName = cocktail.getString("strDrink");
                    String instructions = cocktail.getString("strInstructions");

                    StringBuilder ingredients = new StringBuilder();
                    for (int i = 1; i <= 15; i++) {
                        if (cocktail.isNull("strIngredient" + i)) {
                            continue;
                        }
                        String ingredient = cocktail.optString("strIngredient" + i, "").trim();
                        if (ingredient.isEmpty() || "null".equals(ingredient)) {
                            continue;
                        }
                        String measure = "";
                        if (!cocktail.isNull("strMeasure" + i)) {
                            measure = cocktail.optString("strMeasure" + i, "").trim();
                            if ("null".equals(measure)) {
                                measure = "";
                            }
                        }
                        if (!measure.isEmpty()) {
                            ingredients.append(measure).append(' ');
                        }
                        ingredients.append(ingredient).append('\n');
                    }

                    String imageUrl = null;
                    if (!cocktail.isNull("strDrinkThumb")) {
                        imageUrl = cocktail.optString("strDrinkThumb", null);
                        if (imageUrl != null && (imageUrl.isEmpty() || "null".equals(imageUrl))) {
                            imageUrl = null;
                        }
                    }

                    CocktailData cocktailData = new CocktailData(
                            cocktailName, instructions, ingredients.toString(), imageUrl);
                    cocktailLiveData.postValue(cocktailData);
                } catch (JSONException e) {
                    Log.e("CocktailViewModel", "Failed to parse cocktail JSON", e);
                    cocktailLiveData.postValue(null);
                }
            }
        });
    }

    public static class CocktailData {
        private final String name;
        private final String instructions;
        private final String ingredients;
        private final String imageUrl;

        public CocktailData(String name, String instructions, String ingredients, String imageUrl) {
            this.name = name;
            this.instructions = instructions;
            this.ingredients = ingredients;
            this.imageUrl = imageUrl;
        }

        public String getName() {
            return name;
        }

        public String getInstructions() {
            return instructions;
        }

        public String getIngredients() {
            return ingredients;
        }

        public String getImageUrl() {
            return imageUrl;
        }
    }
}
```

## Puncte esențiale

1. **`LiveData<CocktailData>`.** Spre deosebire de Chuck/Joke, care expun un `String`, cocktailul necesită mai multe câmpuri, deci se folosește o clasă statică imbricată.
2. **Client OkHttp unic.** Instanța se creează în constructor și se reutilizează la fiecare `fetchCocktailData()`.
3. **`try-with-resources` pe `ResponseBody`.** Corpul răspunsului se închide după citire.
4. **`postValue`.** Actualizează observer-ii pe thread-ul principal fără `Handler` explicit.
5. **Imagine.** URL-ul din `strDrinkThumb` este transmis fragmentului; încărcarea efectivă a bitmap-ului se face în `CocktailFragment` cu Picasso.
