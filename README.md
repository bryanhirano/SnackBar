# Snack Bar

An Android kiosk app for a self-service snack bar, written in 2021,
A tablet runs the shop: people pick snacks and pay by card (SumUp card reader), cash or their
prepaid balance.

## Features

- **Shop**: products grouped by category, loaded from Firebase, with live stock.
- **Cart and checkout**: pay by card through the SumUp reader (20% card surcharge), cash, or account balance.
- **Accounts**: sign up and log in with an ID and passcode (users marked `Blocked` are logged out); balance, money spent and items bought are shown on the home screen. Top-ups written to `add_balance` by an admin are applied automatically.
- **Transactions**: calendar of every purchase per day, with the details of each one.

## Tech

Java · Firebase Realtime Database · SumUp Merchant SDK · Picasso · Material Components

## Project layout

```
build.gradle          app module build file
AndroidManifest.xml   app manifest
snackbar/             Java sources (package com.hirano.snackbar)
res/                  layouts, drawables and values
```

In an Android Studio project these live in `app/build.gradle`, `app/src/main/AndroidManifest.xml`,
`app/src/main/java/com/hirano/snackbar/` and `app/src/main/res/`.

| Screen | Class |
|---|---|
| Splash and SumUp login | `SplashActivity` |
| Login / sign up | `LoginActivity`, `SignUpActivity` |
| Shop | `MainActivity` |
| Cart and payment | `CartActivity` |
| Receipt | `ReceiptActivity` |
| Transactions history | `TransactionsActivity`, `TransactionDetailActivity` |

## Setup

1. Create a Firebase project with a Realtime Database, add an Android app with the package
   `com.hirano.snackbar`, and put its `google-services.json` in the `app/` folder.
   This file is git-ignored; do not commit it.
2. Get a SumUp affiliate key from the SumUp developer dashboard and add it to `local.properties`
   (also git-ignored):

   ```properties
   sumup.affiliateKey=sup_afk_your_key_here
   ```

3. Add SumUp's Maven repository to `settings.gradle`:

   ```groovy
   dependencyResolutionManagement {
       repositories {
           google()
           mavenCentral()
           maven { url 'https://maven.sumup.com/releases' }
       }
   }
   ```

4. Build and run from Android Studio.

## Database structure

```
users/{id}                    name, pass, shift, balance, money_spent, items_bought, add_balance?
items/{name}                  category, place, price, quantity, img
transactions/{M-d-yyyy}/{id}  customer, time, payment_method, total_paid,
                              items/{name}: bought, total, img
```

## Known limitations

This was a learning project and is published as-is:

- Passcodes are stored in plain text in the database and checked on the device. 
- With no login, the shop opens on a default kiosk account (`DEFAULT_USER` in `MainActivity`). 

## License

MIT, see [LICENSE](LICENSE). Third-party libraries keep their own licenses, listed in
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
