# Changelog

Newest first. The app has not been released under a version number since the rebuild.

## Unreleased: rebuilt on a REST server (December 2026)

### Changed

- Product lists that did not change since the last look are not downloaded again
- The app talks to [goodphone-backend](https://github.com/VanDuyN/goodphone-backend) instead of Firebase. Prices, totals, stock and the staff role are decided by the server.
- Structure: MVVM with ViewModel and LiveData, repositories, Hilt, one `Navigator`, ViewBinding, `ListAdapter`. Tests check the rules between the layers.
- Gradle 8.11, Android Gradle Plugin 8.10, target SDK 36, a version catalog, Material Components.
- Two flavours: `dev` for a local server, `prod` for release. Release builds are shrunk with R8.
- All texts, text sizes and distances live in resources.

### Added

- Filters for brand, price range and phones on sale
- Clearing the whole cart, after a question
- A screen for one customer, for staff
- Comparing the specifications of two phones side by side
- A support chat between customers and staff
- Similar phones below a product, and a choice between the versions of one phone
- Password reset by mail, change of password and email, deletion of the account
- A button on sold-out phones that asks the shop for a mail when they are back
- Favourites, reviews with stars, several photos per product, sorting
- The price before a sale, set by staff and shown struck through
- Discount codes at checkout and on the order, made and turned off by staff
- Orders without an account: looking one up by code and phone number, and cancelling it
- Changing the limits of a discount code, and codes that each account can use once
- Change history of a product for staff
- Saving the orders of a period as a CSV file, for staff
- Pulling a list down loads it again
- The language of the app can be chosen in the settings of Android 13 and later
- Sorting phones by their reviews, and a list of blocked customers only
- Sales report per month, 90 days or year, with the best sellers
- Returns: a customer asks, the shop accepts or refuses and notes the refund
- Correcting the recipient, address and note of an order that is not on its way yet
- Answers of the shop below reviews, and a staff list of reviews that wait for one
- For staff: customers and their orders, order lists by day, kind of buyer and total, the steps of an order with who took them, blocking of accounts, hidden products, sales figures, product photos, sign-out
- English, next to Vietnamese
- Loading, empty and error states with a retry button on every list
- Descriptions for screen readers and text that follows the size set on the phone
- A note of the last crash in the app's private files
- Unit tests, tests that open every screen under Robolectric, a contract test against a real server, lint without new warnings, and GitHub Actions
- README and documentation

### Fixed

- The order code can be copied from the message after an order; a guest needs it to find the order again
- Phone numbers that begin with 055 are accepted
- The reviews of a hidden product open for staff instead of ending in an error
- A late answer for one account no longer changes the sign-in of another, and lists no longer
  show an item twice when the page boundary moves
- Passwords were stored readable in the database, and the staff role was only checked on the phone.
- Stock was changed by each phone on its own, so two customers could buy the last item.
- The stored total of an order left out the shipping fee, and the note to the shop was lost.
- Tapping twice could place an order twice.
- In lists of orders, an action could reach the wrong order after scrolling.
- The Samsung row on the home page showed every brand, and OPPO phones were missing because of a typing mistake.
- Editing a product set its rating and number sold back to zero.
- The start screen waited forever without a connection.
- An empty quantity crashed the quantity dialog.
- Product pages showed invented comments and a voucher that did nothing.
- On narrow phones, parts of the staff menu, the cart buttons, the sign-out button and the second column of products lay outside the screen.

### Removed

- The Firebase libraries and `google-services.json`. The file is still in the git history; its key belongs to the old project and is no longer used.

### Security

- Session tokens are encrypted with a key in the Android Keystore and left out of backups.
- Release builds only accept `https`.

## 2023: first version

A team project with Firebase Authentication, Firestore and Storage: sign-in, product catalogue, cart, orders and a staff area.
