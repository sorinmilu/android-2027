package ro.orliko.viewmodel;

import androidx.lifecycle.ViewModel;

/**
 * Stare legata de UI care supravietuieste recrearii Activity (acelasi obiect ViewModel).
 * Se distruge cand owner-ul (Activity) este terminat definitiv sau procesul moare.
 */
public class CounterLessonViewModel extends ViewModel {

    private int score;
    private String note = "";
    private int activityOnCreateCount;

    public void recordActivityOnCreate() {
        activityOnCreateCount++;
    }

    public int getActivityOnCreateCount() {
        return activityOnCreateCount;
    }

    public void incrementScore() {
        score++;
    }

    public int getScore() {
        return score;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note != null ? note : "";
    }
}