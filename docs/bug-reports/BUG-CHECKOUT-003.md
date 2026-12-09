# BUG-CHECKOUT-003: Checkout accepts a negative total (Quantity -1) and ends on a 404 page

| Field | Value |
|---|---|
| ID | BUG-CHECKOUT-003 |
| Area | Checkout / Payment |
| Status | Open |
| Severity | Major (proposed by the tester) |
| Test plan reference | FT-08, follows from FND-01 |
| Related | BUG-CART-001, BUG-CHECKOUT-002 |
| Environment | https://automationexercise.com, Chrome 158, Windows 10, incognito window, logged in with a fake account |
| First observed | 2026-12-09 |

## Summary

When the cart contains a product with Quantity -1 (see BUG-CART-001), the checkout page shows a negative total and the payment step accepts it, but the final page /payment_done/-500 is a 404 "Page not found" page.

## Steps to reproduce

1. Open a new incognito window, log in with a fake account that has an empty cart, and close the ad popup if it appears.
2. Open https://automationexercise.com/product_details/1 (Blue Top, Rs. 500), type -1 in the Quantity field and click Add to cart.
3. Click View Cart in the popup, then click Proceed To Checkout.
4. Click Place Order.
5. On the Payment page enter Name on Card Test, Card Number 4111111111111111, CVC 311, Expiration 03 / 2030, and click Pay and Confirm Order.
6. On the 404 page, go back to the Payment page and click Pay and Confirm Order again.

## Expected result

The site does not accept a cart with a negative total (for example, it shows a message or returns to the cart), no order is created, and no error page is shown.

## Actual result

- The checkout page shows Blue Top with Quantity -1, Total Rs. -500 and Total Amount Rs. -500.
- The Payment page shows "Your order has been placed successfully!", then the browser goes to /payment_done/-500, which shows a "Page not found (404)" page.
- The 404 page says "You're seeing this error because you have DEBUG = True" and lists the URL patterns of the site.
- Going back to the Payment page and clicking Pay and Confirm Order again leads to /payment_done/0 with "ORDER PLACED! Congratulations! Your order has been confirmed!" and an invoice that says the total purchase amount is 0.
- It is not known whether the site recorded an order for Rs. -500.

## Reproduction

Observed 1 time on 2026-12-09 in a fresh incognito window (the run in the video and the screenshots).

## Evidence

- Video: <https://youtu.be/eAHRVeaaJ_A>

![Checkout page with Quantity -1 and Total Amount Rs. -500](img/BUG-CHECKOUT-003-qty-minus1-checkout-total-minus500.png)

![404 page at /payment_done/-500](img/BUG-CHECKOUT-003-qty-minus1-404.png)

![Second Pay and Confirm Order, /payment_done/0](img/BUG-CHECKOUT-003-qty-minus1-second-pay-order-placed.png)