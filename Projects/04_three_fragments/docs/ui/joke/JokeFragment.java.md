# JokeFragment.java — documentație linie cu linie

## Prezentare

`JokeFragment` este destinația „Jokes” din graful de navigație. Folosește ViewBinding pentru accesul la `TextView` și butonul de refresh, obține `JokeViewModel` prin `ViewModelProvider` și observă `LiveData` pe `getViewLifecycleOwner()`.

## Codul sursă

```java
package ro.makore.akrilki_04.ui.joke;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import ro.makore.akrilki_04.databinding.FragmentJokeBinding;

public class JokeFragment extends Fragment {

    private FragmentJokeBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        JokeViewModel jokeViewModel =
                new ViewModelProvider(this).get(JokeViewModel.class);

        binding = FragmentJokeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textJoke;
        jokeViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);

        Button refreshButton = binding.refreshButton;
        refreshButton.setOnClickListener(v -> jokeViewModel.fetchJoke());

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

1. **`ViewModelProvider(this)`.** Scope-ul ViewModel-ului este fragmentul curent; rotația ecranului păstrează instanța și textul deja încărcat.
2. **`FragmentJokeBinding.inflate`.** Generează binding-ul pentru `fragment_joke.xml` și oferă `binding.textJoke` / `binding.refreshButton`.
3. **`observe(getViewLifecycleOwner(), textView::setText)`.** Actualizează textul atunci când `LiveData` publică o valoare nouă; observarea se oprește când view-ul fragmentului este distrus.
4. **`onDestroyView`.** Setează `binding = null` pentru a elibera referințele la view-uri.
