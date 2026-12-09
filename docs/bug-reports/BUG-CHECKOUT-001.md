# BUG-CHECKOUT-001: Order can be placed with an empty cart

| Field | Value |
|---|---|
| ID | BUG-CHECKOUT-001 |
| Area | Checkout / Payment |
| Status | Open |
| Severity | Major (proposed by the tester) |
| Test plan reference | FND-02 (FT-08) |
| Environment | https://automationexercise.com, Chrome 158, Windows 10, incognito window, logged in with a fake account |
| First observed | 2026-12-09 |

## Summary

With an empty cart, the checkout page can be opened by its URL and an order can be placed. The site confirms the order with a total of Rs. 0.

## Steps to reproduce

1. Open a new incognito window, log in with a fake account, and close the ad popup if it appears.
2. Open https://automationexercise.com/view_cart and check that the cart is empty ("Cart is empty!").
3. Open https://automationexercise.com/checkout in the address bar.
4. Click Place Order.
5. On the Payment page, enter fake card data and click Pay and Confirm Order.

## Expected result

The site does not allow checkout with an empty cart (for example, it redirects to the cart page or shows a message), and no order is created.

## Actual result

- The cart page shows "Cart is empty!".
- The checkout page opens. Review Your Order has no product rows and Total Amount is Rs. 0.
- Place Order opens the Payment page, and Pay and Confirm Order shows "Your order has been placed successfully!".
- The final page is /payment_done/0 and shows "ORDER PLACED! Congratulations! Your order has been confirmed!".

## Reproduction

Reproduced 3 times on 2026-12-09 in a fresh incognito window with an empty cart, with different card data each time (longer than 16 digits, 12 digits, 16 digits). The order was confirmed every time. The video and the screenshots show the run with a 16-digit card (4111111111111111, CVC 311).

## Evidence

- Video (run 3): https://youtu.be/2mzqpnfAEWQ

![Empty cart](img/BUG-CHECKOUT-001-empty-cart.png)

![Checkout page with Total Amount Rs. 0](img/BUG-CHECKOUT-001-checkout-total-0.png)

![Order placed, /payment_done/0](img/BUG-CHECKOUT-001-order-placed.png)