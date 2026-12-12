package ro.orliko.viewbinding;

import androidx.lifecycle.ViewModel;

/**
 * Esantion minim pentru ce supravietuieste recrearii Activity.
 * Lectia completa ViewModel este concept #10.
 */
public class BindingDemoViewModel extends ViewModel {

    private int recreationCount;
    private String persistentNote = "";

    /** Apelat la fiecare onCreate — numarul creste si dupa rotire. */
    public void recordOnCreate() {
        recreationCount++;
    }

    public int getRecreationCount() {
        return recreationCount;
    }

    public String getPersistentNote() {
        return persistentNote;
    }

    public void setPersistentNote(String persistentNote) {
        this.persistentNote = persistentNote != null ? persistentNote : "";
    }
}