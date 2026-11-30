package ru.bsuedu.cad.mobile;

import android.content.Context;
import com.google.gson.JsonParseException;
import java.io.IOException;

final class RequestMessages {
    private RequestMessages() { }

    static String forStatus(Context context, int code) {
        return switch (code) {
            case 401 -> context.getString(R.string.error_unauthorized);
            case 403 -> context.getString(R.string.error_forbidden);
            default -> context.getString(R.string.error_server, code);
        };
    }

    static int forFailure(Throwable error) {
        return error instanceof IOException && !(error instanceof com.google.gson.stream.MalformedJsonException)
                && !(error.getCause() instanceof JsonParseException) ? R.string.error_offline : R.string.error_unexpected;
    }
}
