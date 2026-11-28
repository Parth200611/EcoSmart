
package com.example.ecosmart.Admin.AddStaff;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class MultipartRequest extends Request<String> {

    private final String boundary = "EcoSmartBoundary-" +
            System.currentTimeMillis();

    private final Response.Listener<String> listener;
    private final Map<String, String> params;
    private final byte[] imageData;
    private final String imageFileName;

    public MultipartRequest(
            String url,
            Map<String, String> params,
            byte[] imageData,
            String imageFileName,
            Response.Listener<String> listener,
            Response.ErrorListener errorListener) {

        super(Method.POST, url, errorListener);

        this.params = params;
        this.imageData = imageData;
        this.imageFileName = imageFileName;
        this.listener = listener;
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data; boundary=" + boundary;
    }

    @Override
    public byte[] getBody() throws AuthFailureError {

        ByteArrayOutputStream bos = new ByteArrayOutputStream();

        try {
            DataOutputStream dos = new DataOutputStream(bos);

            // Normal text parameters
            for (Map.Entry<String, String> entry : params.entrySet()) {

                dos.writeBytes("--" + boundary + "\r\n");

                dos.writeBytes(
                        "Content-Disposition: form-data; name=\"" +
                                entry.getKey() + "\"\r\n"
                );

                dos.writeBytes(
                        "Content-Type: text/plain; charset=UTF-8\r\n\r\n"
                );

                dos.write(entry.getValue().getBytes("UTF-8"));
                dos.writeBytes("\r\n");
            }

            // Image parameter
            if (imageData != null && imageData.length > 0) {

                dos.writeBytes("--" + boundary + "\r\n");

                dos.writeBytes(
                        "Content-Disposition: form-data; name=\"profile_photo\"; filename=\"" +
                                imageFileName + "\"\r\n"
                );

                dos.writeBytes(
                        "Content-Type: image/jpeg\r\n\r\n"
                );

                dos.write(imageData);
                dos.writeBytes("\r\n");
            }

            dos.writeBytes("--" + boundary + "--\r\n");
            dos.flush();

            return bos.toByteArray();

        } catch (IOException e) {
            throw new AuthFailureError("Unable to create multipart request");
        }
    }

    @Override
    protected Response<String> parseNetworkResponse(NetworkResponse response) {

        try {
            String result = new String(
                    response.data,
                    HttpHeaderParser.parseCharset(
                            response.headers,
                            "UTF-8"
                    )
            );

            return Response.success(
                    result,
                    HttpHeaderParser.parseCacheHeaders(response)
            );

        } catch (Exception e) {
            return Response.error(new ParseError(e));
        }
    }

    @Override
    protected void deliverResponse(String response) {
        listener.onResponse(response);
    }
}
