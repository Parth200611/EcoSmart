package com.example.ecosmart.Comman;

import com.android.volley.NetworkResponse;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class MultipartRequest extends Request<JSONObject> {

    private static final String BOUNDARY =
            "----EcoSmartBoundary" + System.currentTimeMillis();

    private final byte[] imageBytes;
    private final String mimeType;
    private final String fileName;

    private final Response.Listener<JSONObject> listener;

    public MultipartRequest(
            String url,
            byte[] imageBytes,
            String mimeType,
            String fileName,
            Response.Listener<JSONObject> listener,
            Response.ErrorListener errorListener
    ) {
        super(Method.POST, url, errorListener);

        this.imageBytes = imageBytes;
        this.mimeType = mimeType;
        this.fileName = fileName;
        this.listener = listener;

        setShouldCache(false);
        setRetryPolicy(new com.android.volley.DefaultRetryPolicy(
                30000,
                1,
                1.0f
        ));
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data; boundary=" + BOUNDARY;
    }

    @Override
    public byte[] getBody() {

        ByteArrayOutputStream bos = new ByteArrayOutputStream();

        try {
            DataOutputStream dos = new DataOutputStream(bos);

            dos.writeBytes("--" + BOUNDARY + "\r\n");

            dos.writeBytes(
                    "Content-Disposition: form-data; name=\"file\"; filename=\"" +
                            fileName + "\"\r\n"
            );

            dos.writeBytes(
                    "Content-Type: " + mimeType + "\r\n\r\n"
            );

            dos.write(imageBytes);

            dos.writeBytes("\r\n");
            dos.writeBytes("--" + BOUNDARY + "--\r\n");

            dos.flush();
            dos.close();

            return bos.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to prepare image upload",
                    e
            );
        }
    }

    @Override
    protected Response<JSONObject> parseNetworkResponse(
            NetworkResponse response
    ) {
        try {

            String json = new String(
                    response.data,
                    HttpHeaderParser.parseCharset(
                            response.headers,
                            StandardCharsets.UTF_8.name()
                    )
            );

            JSONObject jsonObject = new JSONObject(json);

            return Response.success(
                    jsonObject,
                    HttpHeaderParser.parseCacheHeaders(response)
            );

        } catch (JSONException | java.io.UnsupportedEncodingException e) {

            return Response.error(new ParseError(e));
        }
    }

    @Override
    protected void deliverResponse(JSONObject response) {

        if (listener != null) {
            listener.onResponse(response);
        }
    }
}