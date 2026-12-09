# BUG-PAYMENT-001: Payment accepts invalid card numbers

| Field | Value |
|---|---|
| ID | BUG-PAYMENT-001 |
| Area | Checkout / Payment |
| Status | Open |
| Severity | Major (proposed by the tester) |
| Test plan reference | FND-03 (FT-08) |
| Related | BUG-CHECKOUT-001 |
| Environment | https://automationexercise.com, Chrome 158, Windows 10, incognito window, logged in with a fake account |
| First observed | 2026-12-09 |

## Summary

The Payment page accepts card numbers that are not valid card numbers (letters, 4 digits, 25 digits). The site shows a success message and confirms the order.

## Steps to reproduce

1. Open a new incognito window, log in with a fake account that has an empty cart, and close the ad popup if it appears.
2. Open https://automationexercise.com/product_details/1 (Blue Top, Rs. 500), keep Quantity 1 and click Add to cart.
3. Click View Cart, then click Proceed To Checkout, then click Place Order.
4. On the Payment page enter Name on Card Test, CVC 311, Expiration 03 / 2030, and one of these card numbers:
    - abcdefgh (letters)
    - 1234 (4 digits)
    - 1111111111111111111111111 (25 digits)
5. Click Pay and Confirm Order.

## Expected result

The site rejects a card number that is not a valid card number (for example, it shows a validation message and does not place the order).

## Actual result

For each of the three card numbers:

- The Payment page shows "Your order has been placed successfully!".
- The final page is /payment_done/500 and shows "ORDER PLACED! Congratulations! Your order has been confirmed!".

## Reproduction

Each card number was tried once on 2026-12-09 in a fresh incognito window, with Blue Top (Quantity 1, total Rs. 500) in the cart.

## Evidence

- Video (all three card numbers): <https://youtu.be/cUS4UOUtSms>

![Letters, Payment page](img/BUG-PAYMENT-001-letters-payment.png)

![Letters, order placed](img/BUG-PAYMENT-001-letters-order-placed.png)

![4 digits, Payment page](img/BUG-PAYMENT-001-short-payment.png)

![4 digits, order placed](img/BUG-PAYMENT-001-short-order-placed.png)

![25 digits, Payment page](img/BUG-PAYMENT-001-long-payment.png)

![25 digits, order placed](img/BUG-PAYMENT-001-long-order-placed.png)