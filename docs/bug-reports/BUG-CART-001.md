# BUG-CART-001: Add to cart accepts Quantity 0 and negative values

| Field | Value |
|---|---|
| ID | BUG-CART-001 |
| Area | Cart / Product details |
| Status | Open |
| Severity | Major (proposed by the tester) |
| Test plan reference | FND-01 (FT-04, FT-05) |
| Environment | https://automationexercise.com, Chrome 158, Windows 10, incognito window, not logged in |
| First observed | 2026-12-09 |

## Summary

The Quantity field on the product details page accepts 0 and -1. Add to cart reports success, and the cart then shows Quantity 0 or -1 with a total of Rs. 0 or a negative amount.

## Steps to reproduce

1. Open a new incognito window and go to https://automationexercise.com/product_details/1 (Blue Top, Rs. 500). Close the ad popup if it appears.
2. Type 0 in the Quantity field.
3. Click Add to cart.
4. Click View Cart in the popup.
5. Repeat steps 1-4 with -1 in the Quantity field.

## Expected result

The site rejects a quantity below 1 (for example with a validation message) and nothing is added to the cart.

## Actual result

- Quantity 0: the popup says "Added! Your product has been added to cart." The cart shows Quantity 0 and Total Rs. 0.
- Quantity -1: the popup says "Added! Your product has been added to cart." The cart shows Quantity -1 and Total Rs. -500.

## Reproduction

| Input | Runs | Notes |
|---|---|---|
| 0 | 2 | Blue Top. Run 1 was recorded on video. Run 2 gave the same result. |
| -1 | 2 | Blue Top (Total Rs. -500) and Men Tshirt (Total Rs. -400), added in the same session. |

All runs were made on 2026-12-09 in a fresh incognito session.

## Evidence

- Video, Quantity 0: https://youtu.be/c4LV7J2-2ew
- Video, Quantity -1: https://youtu.be/gCCwhtEvZUc

![Quantity 0, popup](img/BUG-CART-001-qty-0-popup.png)

![Quantity 0, cart](img/BUG-CART-001-qty-0-cart.png)

![Quantity -1, popup](img/BUG-CART-001-qty-minus1-popup.png)

![Quantity -1, cart](img/BUG-CART-001-qty-minus1-cart.png)
