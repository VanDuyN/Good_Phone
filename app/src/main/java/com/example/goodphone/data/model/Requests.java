package com.example.goodphone.data.model;

/** Small request bodies that belong to one route each. */
public final class Requests {
    private Requests() {
    }

    public static class Register {
        public String email;
        public String password;
        public String firstName;
        public String lastName;
        public String phone;
    }

    public static class Login {
        public final String email;
        public final String password;

        public Login(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    public static class RefreshToken {
        public final String refreshToken;

        public RefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }

    public static class UpdateProfile {
        public String firstName;
        public String lastName;
        public String phone;
    }

    public static class ChangePassword {
        public final String currentPassword;
        public final String newPassword;

        public ChangePassword(String currentPassword, String newPassword) {
            this.currentPassword = currentPassword;
            this.newPassword = newPassword;
        }
    }

    public static class Email {
        public final String email;

        public Email(String email) {
            this.email = email;
        }
    }

    public static class PasswordReset {
        public final String email;
        public final String code;
        public final String newPassword;

        public PasswordReset(String email, String code, String newPassword) {
            this.email = email;
            this.code = code;
            this.newPassword = newPassword;
        }
    }

    public static class ChangeEmail {
        public final String email;
        public final String password;

        public ChangeEmail(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    public static class Code {
        public final String code;

        public Code(String code) {
            this.code = code;
        }
    }

    public static class Password {
        public final String password;

        public Password(String password) {
            this.password = password;
        }
    }

    public static class CartItem {
        public final String productId;
        public final int quantity;

        public CartItem(String productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }

    public static class Quantity {
        public final int quantity;

        public Quantity(int quantity) {
            this.quantity = quantity;
        }
    }

    public static class Reason {
        public final String reason;

        public Reason(String reason) {
            this.reason = reason;
        }
    }

    public static class Advance {
        /** Status shown on the screen, so that a double tap cannot skip a step. */
        public final String from;

        public Advance(String from) {
            this.from = from;
        }
    }

    public static class Reply {
        public final String text;

        public Reply(String text) {
            this.text = text;
        }
    }

    public static class Active {
        public final boolean isActive;

        public Active(boolean isActive) {
            this.isActive = isActive;
        }
    }

    public static class Refund {
        /** False when the phones cannot be sold again. */
        public final boolean restock;

        public Refund(boolean restock) {
            this.restock = restock;
        }
    }

    public static class Lookup {
        public final String code;
        public final String phone;

        public Lookup(String code, String phone) {
            this.code = code;
            this.phone = phone;
        }
    }

    public static class LookupCancel extends Lookup {
        public final String reason;

        public LookupCancel(String code, String phone, String reason) {
            super(code, phone);
            this.reason = reason;
        }
    }

    public static class ChatText {
        public final String text;
        /** Names this message, so that sending it twice leaves one. */
        public final String clientId;

        public ChatText(String text, String clientId) {
            this.text = text;
            this.clientId = clientId;
        }
    }

    public static class ReadUpTo {
        public final int upTo;

        public ReadUpTo(int upTo) {
            this.upTo = upTo;
        }
    }
}
