package ro.orliko.observabledata;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * ViewModel doar ca suport pentru LiveData; lectia #10 este alt proiect.
 */
public class ObservableLessonViewModel extends ViewModel {

    private final MutableLiveData<Integer> score = new MutableLiveData<>(0);
    private final MutableLiveData<String> statusMessage = new MutableLiveData<>("Pregatit");

    public LiveData<Integer> getScore() {
        return score;
    }

    public LiveData<String> getStatusMessage() {
        return statusMessage;
    }

    public void incrementScore() {
        Integer current = score.getValue();
        int next = (current != null ? current : 0) + 1;
        score.setValue(next);
        statusMessage.setValue("incrementScore() -> " + next);
    }
}