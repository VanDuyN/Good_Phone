package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.result.AppError;

/** The one place that turns an API error code into words for the user. */
public final class ErrorMessages {
    private ErrorMessages() {
    }

    @StringRes
    public static int of(@NonNull AppError error) {
        switch (error.code) {
            case AppError.NETWORK:
                return R.string.error_network;
            case AppError.INVALID_CREDENTIALS:
                return R.string.error_invalid_credentials;
            case AppError.ACCOUNT_BLOCKED:
                return R.string.error_account_blocked;
            case AppError.EMAIL_TAKEN:
                return R.string.error_email_taken;
            case AppError.UNAUTHORIZED:
            case AppError.TOKEN_EXPIRED:
            case AppError.INVALID_REFRESH_TOKEN:
                return R.string.error_session_expired;
            case AppError.FORBIDDEN:
                return R.string.error_forbidden;
            case AppError.NOT_FOUND:
                return R.string.error_not_found;
            case AppError.VALIDATION_ERROR:
                return R.string.error_validation;
            case AppError.IN_STOCK:
                return R.string.error_in_stock;
            case AppError.INSUFFICIENT_STOCK:
                return R.string.error_insufficient_stock;
            case AppError.QUANTITY_LIMIT:
                return R.string.error_quantity_limit;
            case AppError.PRODUCT_UNAVAILABLE:
                return R.string.error_product_unavailable;
            case AppError.CART_ITEM_MISSING:
                return R.string.error_cart_item_missing;
            case AppError.TOTAL_CHANGED:
                return R.string.error_total_changed;
            case AppError.DISCOUNT_NOT_VALID:
                return R.string.error_discount_not_valid;
            case AppError.DISCOUNT_BELOW_MINIMUM:
                return R.string.error_discount_below_minimum;
            case AppError.DISCOUNT_EXISTS:
                return R.string.error_discount_exists;
            case AppError.INVALID_STATUS_CHANGE:
                return R.string.error_invalid_status_change;
            case AppError.STOCK_CHANGED:
                return R.string.error_stock_changed;
            case AppError.TOO_MANY_PHOTOS:
                return R.string.error_too_many_photos;
            case AppError.NOT_PURCHASED:
                return R.string.error_not_purchased;
            case AppError.MAIL_UNAVAILABLE:
                return R.string.error_mail_unavailable;
            case AppError.INVALID_RESET_CODE:
            case AppError.INVALID_EMAIL_CODE:
                return R.string.error_invalid_reset_code;
            case AppError.EXPORT_TOO_LARGE:
                return R.string.error_export_too_large;
            case AppError.RETURN_NOT_POSSIBLE:
                return R.string.error_return_not_possible;
            case AppError.ORDERS_IN_PROGRESS:
                return R.string.error_orders_in_progress;
            case AppError.TOO_MANY_REQUESTS:
                return R.string.error_too_many_requests;
            case AppError.INVALID_UPLOAD:
                return R.string.error_invalid_upload;
            case AppError.FILE_TOO_LARGE:
                return R.string.error_file_too_large;
            default:
                return R.string.error_unexpected;
        }
    }
}
