package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiError;

/** The one place that turns an API error code into words for the user. */
public final class ErrorMessages {
    private ErrorMessages() {
    }

    @StringRes
    public static int of(@NonNull ApiError error) {
        switch (error.code) {
            case ApiError.NETWORK:
                return R.string.error_network;
            case ApiError.INVALID_CREDENTIALS:
                return R.string.error_invalid_credentials;
            case ApiError.EMAIL_TAKEN:
                return R.string.error_email_taken;
            case ApiError.UNAUTHORIZED:
            case ApiError.TOKEN_EXPIRED:
            case ApiError.INVALID_REFRESH_TOKEN:
                return R.string.error_session_expired;
            case ApiError.FORBIDDEN:
                return R.string.error_forbidden;
            case ApiError.NOT_FOUND:
                return R.string.error_not_found;
            case ApiError.VALIDATION_ERROR:
                return R.string.error_validation;
            case ApiError.INSUFFICIENT_STOCK:
                return R.string.error_insufficient_stock;
            case ApiError.QUANTITY_LIMIT:
                return R.string.error_quantity_limit;
            case ApiError.PRODUCT_UNAVAILABLE:
                return R.string.error_product_unavailable;
            case ApiError.CART_ITEM_MISSING:
                return R.string.error_cart_item_missing;
            case ApiError.TOTAL_CHANGED:
                return R.string.error_total_changed;
            case ApiError.INVALID_STATUS_CHANGE:
                return R.string.error_invalid_status_change;
            case ApiError.STOCK_CHANGED:
                return R.string.error_stock_changed;
            case ApiError.NOT_PURCHASED:
                return R.string.error_not_purchased;
            case ApiError.TOO_MANY_REQUESTS:
                return R.string.error_too_many_requests;
            case ApiError.INVALID_UPLOAD:
                return R.string.error_invalid_upload;
            case ApiError.FILE_TOO_LARGE:
                return R.string.error_file_too_large;
            default:
                return R.string.error_unexpected;
        }
    }
}
