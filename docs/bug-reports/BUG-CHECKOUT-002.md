# BUG-CHECKOUT-002: Order can be placed with a cart item of Quantity 0

| Field | Value |
|---|---|
| ID | BUG-CHECKOUT-002 |
| Area | Checkout / Payment |
| Status | Open |
| Severity | Major (proposed by the tester) |
| Test plan reference | FT-08, follows from FND-01 |
| Related | BUG-CART-001, BUG-CHECKOUT-001 |
| Environment | https://automationexercise.com, Chrome 158, Windows 10, incognito window, logged in with a fake account |
| First observed | 2026-12-09 |

## Summary

When the cart contains a product with Quantity 0 (see BUG-CART-001), the checkout page and the payment step accept it, and the site confirms an order with a total of Rs. 0.

## Steps to reproduce

1. Open a new incognito window, log in with a fake account that has an empty cart, and close the ad popup if it appears.
2. Open https://automationexercise.com/product_details/1 (Blue Top, Rs. 500), type 0 in the Quantity field and click Add to cart.
3. Click View Cart in the popup, then click Proceed To Checkout.
4. Click Place Order.
5. On the Payment page enter Name on Card Test, Card Number 4111111111111111, CVC 311, Expiration 03 / 2030, and click Pay and Confirm Order.

## Expected result

The site does not allow checkout when the order total is Rs. 0 (for example, it shows a message or returns to the cart), and no order is created.

## Actual result

- The checkout page shows Blue Top with Quantity 0 and Total Amount Rs. 0.
- Place Order and Pay and Confirm Order are accepted, and the Payment page shows "Your order has been placed successfully!".
- The final page is /payment_done/0 and shows "ORDER PLACED! Congratulations! Your order has been confirmed!".

## Reproduction

Observed 2 times on 2026-12-09 in a fresh incognito window. The first run used two products with Quantity 0 (Blue Top and Sleeveless Dress) and the card number Test. The second run is the one in the video and the screenshots.

## Evidence

- Video: <https://youtu.be/XOWz3Povr7I>

![Quantity 0, Added popup](img/BUG-CHECKOUT-002-qty-0-popup.png)

![Checkout page with Quantity 0 and Total Amount Rs. 0](img/BUG-CHECKOUT-002-qty-0-checkout-total-0.png)

![Order placed, /payment_done/0](img/BUG-CHECKOUT-002-qty-0-order-placed.png)