package com.kelompok7.lastremnant.cloud;

public interface CloudCallback<T> {

    void onSuccess(T result);

    void onError(String message);
}
