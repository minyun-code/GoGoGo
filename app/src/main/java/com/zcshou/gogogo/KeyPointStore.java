package com.zcshou.gogogo;

import android.content.SharedPreferences;

import androidx.annotation.Nullable;

final class KeyPointStore {
    static final String PREF_KEY_NAME = "key_point_name";
    static final String PREF_KEY_LONGITUDE = "key_point_longitude_bd09";
    static final String PREF_KEY_LATITUDE = "key_point_latitude_bd09";

    private final SharedPreferences sharedPreferences;

    KeyPointStore(SharedPreferences sharedPreferences) {
        this.sharedPreferences = sharedPreferences;
    }

    boolean save(String name, double longitude, double latitude) {
        if (!isValidCoordinate(longitude, latitude)) {
            return false;
        }

        sharedPreferences.edit()
                .putString(PREF_KEY_NAME, name == null ? "" : name.trim())
                .putString(PREF_KEY_LONGITUDE, Double.toString(longitude))
                .putString(PREF_KEY_LATITUDE, Double.toString(latitude))
                .apply();
        return true;
    }

    @Nullable
    KeyPoint load() {
        try {
            String longitudeValue = sharedPreferences.getString(PREF_KEY_LONGITUDE, null);
            String latitudeValue = sharedPreferences.getString(PREF_KEY_LATITUDE, null);
            if (longitudeValue == null || latitudeValue == null) {
                clearInvalidData();
                return null;
            }

            double longitude = Double.parseDouble(longitudeValue);
            double latitude = Double.parseDouble(latitudeValue);
            if (!isValidCoordinate(longitude, latitude)) {
                clearInvalidData();
                return null;
            }

            String name = sharedPreferences.getString(PREF_KEY_NAME, "");
            return new KeyPoint(name == null ? "" : name, longitude, latitude);
        } catch (ClassCastException | NumberFormatException e) {
            clearInvalidData();
            return null;
        }
    }

    private void clearInvalidData() {
        sharedPreferences.edit()
                .remove(PREF_KEY_NAME)
                .remove(PREF_KEY_LONGITUDE)
                .remove(PREF_KEY_LATITUDE)
                .apply();
    }

    private static boolean isValidCoordinate(double longitude, double latitude) {
        return Double.isFinite(longitude)
                && Double.isFinite(latitude)
                && longitude >= -180.0
                && longitude <= 180.0
                && latitude >= -90.0
                && latitude <= 90.0;
    }

    static final class KeyPoint {
        final String name;
        final double longitude;
        final double latitude;

        KeyPoint(String name, double longitude, double latitude) {
            this.name = name;
            this.longitude = longitude;
            this.latitude = latitude;
        }
    }
}
