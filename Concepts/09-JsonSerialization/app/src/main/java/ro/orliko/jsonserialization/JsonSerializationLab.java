package ro.orliko.jsonserialization;

import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Laborator JSON pe același text: parsare manuală cu {@link JSONObject} și mapare
 * declarativă cu Gson. Fără rețea; sursa este {@code res/raw} (HTTP apare în #8).
 */
public final class JsonSerializationLab {

    private static final int SOURCE_SNIPPET_MAX = 220;

    private JsonSerializationLab() {
    }

    /** Construiește raportul didactic: sursă, secțiunea org.json, apoi Gson. */
    public static String runLab(String jsonText) {
        StringBuilder report = new StringBuilder();
        appendSourceSection(report, jsonText);
        try {
            appendOrgJsonSection(report, jsonText);
        } catch (JSONException e) {
            report.append("\n--- JSONObject ---\n");
            report.append("JSONException: ").append(e.getMessage()).append('\n');
            return report.toString();
        }
        appendGsonSection(report, jsonText);
        return report.toString();
    }

    /** Afișează fragmentul din fișierul raw (trunchiat dacă e lung). */
    private static void appendSourceSection(StringBuilder report, String jsonText) {
        report.append("=== Sursa JSON (res/raw/sample.json) ===\n");
        String trimmed = jsonText.trim();
        if (trimmed.length() <= SOURCE_SNIPPET_MAX) {
            report.append(trimmed).append('\n');
        } else {
            report.append(trimmed, 0, SOURCE_SNIPPET_MAX).append("…\n");
        }
    }

    /**
     * Citește câmpuri cu {@link JSONObject}/{@link JSONArray} și construiește un obiect nou în cod.
     */
    private static void appendOrgJsonSection(StringBuilder report, String jsonText)
            throws JSONException {
        report.append("\n=== org.json.JSONObject ===\n");
        JSONObject root = new JSONObject(jsonText);

        String course = root.getString("course");
        int year = root.getInt("year");
        int session = root.getInt("session");
        report.append("course = ").append(course).append('\n');
        report.append("year = ").append(year).append('\n');
        report.append("session = ").append(session).append('\n');

        JSONArray topics = root.getJSONArray("topics");
        report.append("topics (").append(topics.length()).append("):\n");
        for (int i = 0; i < topics.length(); i++) {
            report.append("  [").append(i).append("] ").append(topics.getString(i)).append('\n');
        }

        // Obiect JSON creat programatic, nu din textul sursă.
        JSONObject built = new JSONObject();
        built.put("source", "JsonSerializationLab");
        built.put("topicCount", topics.length());
        report.append("JSONObject construit în cod → toString():\n");
        report.append(built.toString()).append('\n');
    }

    /**
     * Deserializare {@code JSON → SampleCourse} și serializare inversă cu Gson.
     */
    private static void appendGsonSection(StringBuilder report, String jsonText) {
        report.append("\n=== Gson (SampleCourse) ===\n");
        Gson gson = new Gson();
        SampleCourse course = gson.fromJson(jsonText, SampleCourse.class);

        report.append("course = ").append(course.course).append('\n');
        report.append("year = ").append(course.year).append('\n');
        report.append("session = ").append(course.session).append('\n');
        if (course.topics != null) {
            report.append("topics = ").append(course.topics).append('\n');
        }

        String roundTrip = gson.toJson(course);
        report.append("\n=== Round-trip gson.toJson(SampleCourse) ===\n");
        if (roundTrip.length() > 400) {
            report.append(roundTrip, 0, 400).append("…\n");
        } else {
            report.append(roundTrip).append('\n');
        }
    }
}
