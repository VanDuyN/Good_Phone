# Good Phone

[![Android](https://github.com/VanDuyN/Good_Phone/actions/workflows/android.yml/badge.svg)](https://github.com/VanDuyN/Good_Phone/actions)

Android app for a phone shop: customers browse and order, staff run the shop from the same app. Written in Java with XML views, on top of a REST server that lives in its own repository, [goodphone-backend](https://github.com/VanDuyN/goodphone-backend).

The project began in 2023 as a team exercise in which the app read and wrote Firebase directly. In December 2026 it was rebuilt around the server, which now decides prices, stock, totals and who is staff. [CHANGELOG.md](CHANGELOG.md) tells what changed.

## What it does

**Customers**

- Register, sign in, edit the profile, change or reset the password, change the email, delete the account
- Browse by brand, search by name, filter by brand, price and sale, sort, keep favourites
- Switch between the versions of a phone, such as 128 and 256 GB, and see similar phones
- Compare the specifications of two phones side by side, with the differences marked
- Ask to be told when a sold-out phone is back; the mail is sent by the server, if it has a mail account set up
- See several photos of a phone, its rating, and reviews that can be filtered by stars
- See the price before a sale, struck through
- Use a discount code at checkout
- Write to the shop and read its answers as they arrive, in a chat that also brings back what was written before
- Keep a cart, order from it or with "buy now", with an account or as a guest
- Follow an order, correct its recipient or address or cancel it while it is pending, confirm that it arrived, review the phone, and ask to send it back

**Staff**

- Add, edit, hide and delete products and their photos, group them as versions of one phone, and put a product on sale
- See who added or changed a product, and what it was before
- Create discount codes, change their limits, see how often they were used, and turn them off
  and on
- Move orders to the next step, correct where they go, or cancel them with a reason
- Answer reviews, starting with those that still wait for a reply
- Filter orders by day and by kind of customer, sort them by age or total
- See the sales of a month, 90 days or a year, and the best sellers, and save the orders placed in
  that time as a CSV file
- Answer requests to send an order back and note the refund, which is paid outside the app
- See who took each step of an order, and when
- Look up customers, open one to see how to reach them, what they spent and their orders, block an account
- Answer customers in a chat, with a list of who still waits for an answer
- See revenue, orders per status and products that are running out

The app speaks Vietnamese and English and follows the language of the phone. Since Android 13 the system settings can also give it a language of its own.

**Not included:** payment is cash on delivery only, there are no push notifications, and nothing works offline.

## Screenshots

**TODO:** to be taken on a real device.

## Run it

You need JDK 17, the Android SDK (platform 36) and, for the server, Node.js 22.

1. Start the [server](https://github.com/VanDuyN/goodphone-backend#run-it). It listens on port 4000 and creates one staff account and one customer account for local use; they are named in its `.env.example`.
2. Install the app on an emulator:

   ```bash
   ./gradlew installDevDebug
   ```

The `dev` build looks for the server at `http://10.0.2.2:4000/`, the address of your computer as the emulator sees it. For a phone on USB and for anything that does not work, see [docs/SETUP.md](docs/SETUP.md).

| Flavour | Server address | Purpose |
|---|---|---|
| `dev` | The emulator's address, or the one you give; `http` is allowed | Daily work. Installs beside the real app |
| `prod` | Must be given, must be `https` and end in `/` | Release |

```bash
./gradlew assembleProdRelease -Pgoodphone.apiBaseUrl=https://your-server/
```

The release APK is shrunk with R8 and unsigned: no signing key is part of this repository.

## How it is built

MVVM with ViewModel and LiveData, Hilt, Retrofit and OkHttp, ViewBinding, Material Components, Glide. Android 7.0 (API 24) or newer.

```
app/src/main/java/com/example/goodphone/
  ui/<feature>/   screens, adapters and ViewModels
  domain/         rules without Android: validation, formatting
  data/           repositories, REST calls, session, models
  di/             Hilt modules
  diagnostics/    log and crash note
```

- Screens hold no rules and call no repository; a ViewModel does. A test fails the build when a class breaks this or another [architecture rule](docs/ARCHITECTURE.md).
- Session tokens are encrypted with a key in the Android Keystore and left out of backups. An expired token is renewed without the customer noticing.
- An order carries a key, so sending it again after a lost connection does not place it twice.
- Every list has a loading, an empty and an error state with a retry button.

## Tests

```bash
./gradlew testDevDebugUnitTest lintDevDebug
```

The tests need no device and no server. They cover the rules, the repositories against a local HTTP server, the ViewModels, and every screen under Robolectric: normal, empty, with a failing server, and in English with large text. Robolectric runs on the computer; there are no tests on a real device yet.

`BackendContractTest` compares the app with a running, freshly seeded server and is skipped otherwise:

```bash
./gradlew testDevDebugUnitTest --tests '*BackendContractTest' -Pgoodphone.testServer=http://127.0.0.1:4000/
```

It writes test accounts, products and orders, so use a local server only. GitHub Actions runs the build, the tests, lint and a release build on every push to `master`.

## Documentation

- [Architecture](docs/ARCHITECTURE.md): layers, rules, and the alternatives that were considered
- [The app and the server](docs/BACKEND.md): sign-in, errors, paging, placing an order
- [Setup and troubleshooting](docs/SETUP.md)
- [Roadmap](docs/ROADMAP.md) (in Vietnamese): what is done and what is missing
- [Changelog](CHANGELOG.md)
