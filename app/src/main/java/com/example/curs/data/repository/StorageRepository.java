package com.example.curs.data.repository;

import android.content.Context;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

/**
 * Репозиторий загрузки изображений в облачное хранилище ImgBB.
 */
public class StorageRepository {

    /** Тег для логирования. */
    private static final String TAG = "ImgBBUpload";

    /** API-ключ ImgBB. */
    private static final String API_KEY = "8318e6c25e356b1a6f84eb2512c75f0f";

    /**
     * Колбэк результата загрузки изображения.
     */
    public interface UploadCallback {

        /**
         * Вызывается при успешной загрузке.
         *
         * @param downloadUrl ссылка на загруженное изображение
         */
        void onSuccess(String downloadUrl);

        /**
         * Вызывается при ошибке загрузки.
         *
         * @param error текст ошибки
         */
        void onFailure(String error);
    }

    /**
     * Загружает фотографию питомца в ImgBB и возвращает ссылку на изображение.
     *
     * @param context  контекст приложения
     * @param imageUri URI выбранного изображения
     * @param callback колбэк результата загрузки
     */
    public void uploadPetPhoto(Context context, Uri imageUri, UploadCallback callback) {
        if (imageUri == null) {
            callback.onFailure("Фото не выбрано");
            return;
        }

        new Thread(() -> {
            try {
                InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
                ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    byteBuffer.write(buffer, 0, len);
                }
                byte[] imageBytes = byteBuffer.toByteArray();
                String base64Image = Base64.encodeToString(imageBytes, Base64.DEFAULT);

                String data = URLEncoder.encode("key", "UTF-8") + "=" + URLEncoder.encode(API_KEY, "UTF-8");
                data += "&" + URLEncoder.encode("image", "UTF-8") + "=" + URLEncoder.encode(base64Image, "UTF-8");

                URL url = new URL("https://api.imgbb.com/1/upload");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setDoInput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                OutputStream os = conn.getOutputStream();
                os.write(data.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONObject dataObj = jsonResponse.getJSONObject("data");
                    String imageUrl = dataObj.getString("url");

                    Log.d(TAG, "Успех! Ссылка: " + imageUrl);
                    callback.onSuccess(imageUrl);
                } else {
                    Log.e(TAG, "Ошибка сервера: " + responseCode);
                    callback.onFailure("Ошибка сервера: " + responseCode);
                }
            } catch (Exception e) {
                Log.e(TAG, "Ошибка загрузки: " + e.getMessage());
                callback.onFailure("Ошибка: " + e.getMessage());
            }
        }).start();
    }
}