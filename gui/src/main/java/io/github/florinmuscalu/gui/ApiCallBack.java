package io.github.florinmuscalu.gui;

import androidx.annotation.Nullable;

import org.json.JSONObject;

/** Receives the HTTP status code and parsed JSON body (null unless the code is 200) of an {@link ApiClient} call. */
public interface ApiCallBack {
    void callBack(int code, @Nullable JSONObject result);
}
