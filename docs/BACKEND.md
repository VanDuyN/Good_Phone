# The app and the server

The server is [goodphone-backend](https://github.com/VanDuyN/goodphone-backend). Its [API.md](https://github.com/VanDuyN/goodphone-backend/blob/main/docs/API.md) is the contract; this page explains how the app uses it.

## Who decides what

| Question | Decided by |
|---|---|
| Prices, totals, shipping fee, stock | Server. The app shows the quote it gets and never adds up amounts itself |
| Who is staff | Server, on every request. The app only uses the role to choose which screens to open |
| Whether an order may change its status | Server |
| Whether a form is filled in properly | Both. The app checks first to save a trip, the server has the last word |

## One request

```
Screen → ViewModel → Repository → ApiService → AuthInterceptor → server
Screen ← LiveData  ← ResultCallback (value or AppError)       ←
```

`ApiCall` turns every outcome into one of two: a value, or an `AppError` with the server's code. No answer at all becomes `NETWORK`, an answer that cannot be read becomes `UNEXPECTED`. `ErrorMessages` is the only class that turns a code into a text for the user, so a new code needs one constant in `AppError` and one line there.

## Signing in

1. Signing in returns an access token that lives for an hour and a refresh token that works once.
2. `SessionManager` keeps both. `KeystoreSessionStore` writes them encrypted, with a key that never leaves the Android Keystore. They are excluded from backups.
3. `AuthInterceptor` adds the access token. On `TOKEN_EXPIRED` it asks for a new pair and repeats the request. Requests that expire together wait for one renewal.
4. When the sign-in cannot be renewed, the session is dropped and `SessionExpiryHandler` opens the sign-in screen. A server that is down or unreachable does not sign anybody out.

Guests have no session. They can browse and buy, and look an order up with its code and the phone number.

## Placing an order

1. Opening the checkout asks for a **quote**: the lines, the shipping fee and the total.
2. **Placing** sends the products, the address and the total the customer saw. If a price changed in between, the server answers `TOTAL_CHANGED` and the app shows the new quote instead of charging another amount.
3. The checkout has one `Idempotency-Key`, which survives the app being stopped by the system. Sending the same order again after a lost connection returns the order that already exists.
4. If the customer changed the form before trying again, the server answers `IDEMPOTENCY_KEY_REUSED` with the code of the earlier order, and the app shows that code.

## Lists

Lists come in numbered pages. `PagedViewModel` loads the next one while the user scrolls and ignores answers to a search that has been replaced by a newer one.

## Pictures

The server sends paths such as `/uploads/abc.png`; `ProductImages` puts the server address in front and shows a placeholder while loading and when a picture is missing. New photos are scaled down on the phone before they are sent.

## Keeping the two in step

`BackendContractTest` drives the app's repositories against a real server. Run it after changing either side; the command is in the [README](../README.md#tests).
