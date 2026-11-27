
package com.example.ecosmart.User.ProfileFargment;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class VolleyMultipartRequest extends Request<String> {

    private final String boundary;

    private final int userId;
    private final byte[] imageBytes;
    private final String fileName;
    private final String mimeType;

    private final Response.Listener<String> listener;

    // Constructor
    public VolleyMultipartRequest(
            int method,
            String url,
            int userId,
            byte[] imageBytes,
            String fileName,
            String mimeType,
            Response.Listener<String> listener,
            Response.ErrorListener errorListener) {

        super(method, url, errorListener);

        this.userId = userId;
        this.imageBytes = imageBytes;
        this.fileName = fileName;
        this.mimeType = mimeType;
        this.listener = listener;

        this.boundary = "Boundary-" + UUID.randomUUID();
    }

    // Multipart content type
    @Override
    public String getBodyContentType() {

        return "multipart/form-data; boundary=" + boundary;
    }

    // Create multipart request body
    @Override
    public byte[] getBody() throws AuthFailureError {

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        try {

            // --------------------------------
            // USER ID FIELD
            // --------------------------------

            writeText(outputStream, "--" + boundary + "\r\n");

            writeText(
                    outputStream,
                    "Content-Disposition: form-data; name=\"user_id\"\r\n\r\n"
            );

            writeText(outputStream, userId + "\r\n");


            // --------------------------------
            // IMAGE FILE FIELD
            // --------------------------------

            writeText(outputStream, "--" + boundary + "\r\n");

            writeText(
                    outputStream,
                    "Content-Disposition: form-data; name=\"image\"; filename=\"" +
                            fileName + "\"\r\n"
            );

            writeText(
                    outputStream,
                    "Content-Type: " + mimeType + "\r\n\r\n"
            );

            // Write image bytes
            outputStream.write(imageBytes);

            writeText(outputStream, "\r\n");


            // --------------------------------
            // END MULTIPART REQUEST
            // --------------------------------

            writeText(
                    outputStream,
                    "--" + boundary + "--\r\n"
            );

        } catch (IOException e) {

            // Correct constructor for Volley 1.2.1
            throw new AuthFailureError(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Unable to create multipart request"
            );
        }

        return outputStream.toByteArray();
    }

    // Write text data
    private void writeText(
            ByteArrayOutputStream outputStream,
            String value
    ) throws IOException {

        outputStream.write(
                value.getBytes(StandardCharsets.UTF_8)
        );
    }

    // Parse server response
    @Override
    protected Response<String> parseNetworkResponse(
            NetworkResponse response
    ) {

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

            return Response.error(
                    new ParseError(e)
            );
        }
    }

    // Deliver successful response
    @Override
    protected void deliverResponse(String response) {

        listener.onResponse(response);
    }
}
