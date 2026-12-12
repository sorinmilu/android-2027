package ro.orliko.jsonserialization;

import java.util.List;

/**
 * Model simplu pentru Gson: numele câmpurilor coincid cu cheile din {@code sample.json}.
 */
public class SampleCourse {

    public String course;
    public int year;
    public int session;
    public List<String> topics;
}
