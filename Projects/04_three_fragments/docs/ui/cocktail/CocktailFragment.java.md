# CocktailFragment.java — documentație linie cu linie

## Prezentare

`CocktailFragment` observă `LiveData<CocktailData>` și actualizează numele, instrucțiunile, ingredientele și imaginea. Imaginea se încarcă din URL prin Picasso.

## Codul sursă

```java
package ro.makore.akrilki_04.ui.cocktail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.squareup.picasso.Picasso;

import ro.makore.akrilki_04.databinding.FragmentCocktailBinding;

public class CocktailFragment extends Fragment {

    private FragmentCocktailBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        CocktailViewModel cocktailViewModel =
                new ViewModelProvider(this).get(CocktailViewModel.class);

        binding = FragmentCocktailBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        TextView cocktailTextView = binding.cocktailName;
        TextView cocktailInstructions = binding.instructions;
        TextView cocktailIngredients = binding.ingredients;
        ImageView cocktailImageView = binding.cocktailImage;

        cocktailViewModel.getCocktailLiveData().observe(getViewLifecycleOwner(), cocktailData -> {
            if (cocktailData != null) {
                cocktailTextView.setText(cocktailData.getName());
                cocktailInstructions.setText(cocktailData.getInstructions());
                cocktailIngredients.setText(cocktailData.getIngredients());

                if (cocktailData.getImageUrl() != null && !cocktailData.getImageUrl().isEmpty()) {
                    Picasso.get().load(cocktailData.getImageUrl()).into(cocktailImageView);
                }
            } else {
                cocktailTextView.setText("No data available");
            }
        });

        Button refreshButton = binding.refreshButton;
        refreshButton.setOnClickListener(v -> cocktailViewModel.fetchCocktailData());

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
```

## Puncte esențiale

1. **Observer pe `CocktailData`.** Când valoarea nu este `null`, se completează cele trei `TextView`-uri și, dacă există URL, se apelează `Picasso.get().load(...).into(...)`.
2. **Refresh.** Butonul apelează `fetchCocktailData()` pe ViewModel.
3. **`onDestroyView`.** Eliberează binding-ul pentru a evita memory leaks după distrugerea view-ului.
