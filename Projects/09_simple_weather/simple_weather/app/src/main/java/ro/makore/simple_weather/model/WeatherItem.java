package ro.makore.simple_weather.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * One forecast entry (a three-hour interval) returned by the OpenWeather service.
 * The class implements {@link Parcelable} so that it can be passed through an {@code Intent}.
 */
public class WeatherItem implements Parcelable {

    public String cityName;
    public String country;
    public String description;
    public String iconUrl;
    public double temperature;
    public double feelsLike;
    public double humidity;
    public double pressure;
    public double windSpeed;
    /** Visibility expressed in kilometres. */
    public double visibility;
    public String dateTime;

    public WeatherItem() {
    }

    protected WeatherItem(Parcel in) {
        cityName = in.readString();
        country = in.readString();
        description = in.readString();
        iconUrl = in.readString();
        temperature = in.readDouble();
        feelsLike = in.readDouble();
        humidity = in.readDouble();
        pressure = in.readDouble();
        windSpeed = in.readDouble();
        visibility = in.readDouble();
        dateTime = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(cityName);
        dest.writeString(country);
        dest.writeString(description);
        dest.writeString(iconUrl);
        dest.writeDouble(temperature);
        dest.writeDouble(feelsLike);
        dest.writeDouble(humidity);
        dest.writeDouble(pressure);
        dest.writeDouble(windSpeed);
        dest.writeDouble(visibility);
        dest.writeString(dateTime);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<WeatherItem> CREATOR = new Creator<WeatherItem>() {
        @Override
        public WeatherItem createFromParcel(Parcel in) {
            return new WeatherItem(in);
        }

        @Override
        public WeatherItem[] newArray(int size) {
            return new WeatherItem[size];
        }
    };
}
