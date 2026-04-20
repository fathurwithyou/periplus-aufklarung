# Test Documentation - Shopping Cart (Periplus Web)

- Module under test: Shopping Cart
- Application: Periplus Online Store (https://www.periplus.com/)
- Document owner: QA Team
- Version: 1.1
- Last updated: 2026-04-20
- Github link: [https://github.com/fathurwithyou/periplus-aufklarung](https://github.com/fathurwithyou/periplus-aufklarung)

## 1. Scope

Validate end-to-end shopping cart behavior across add, update, remove, persistence, subtotal/total calculation, stock constraints, promo code handling, and transition to checkout. Cases cover authenticated and guest contexts.

## 2. Out of scope

- Payment gateway, order confirmation, and post-purchase flows
- Wishlist, pre-order, and gift-card features
- Non-functional testing (performance, security, accessibility)

## 3. Test environment

| Item | Value |
|---|---|
| URL | https://www.periplus.com/ |
| Browser(s) | Google Chrome (latest stable), Firefox (latest stable) |
| OS | macOS 14+, Windows 11 |
| Resolution | 1920x1080 |
| Accounts | Dedicated QA account + guest session |
| Currency | IDR (Rp) |

## 4. Test case format

| Field | Description |
|---|---|
| Test Case ID | Unique identifier in format `TC_CART_<NNN>` |
| Title | Short, action-oriented summary |
| Priority | `P1` (critical), `P2` (major), `P3` (minor) |
| Type | Functional, UI, Negative, Boundary, Calculation, E2E |
| Preconditions | Required state before execution |
| Test Data | Data/input used in test |
| Test Steps | Numbered user actions |
| Expected Result | Verifiable outcome |
| Actual Result | Filled during execution |
| Status | Pass/Fail/Blocked |

## 5. Test cases matrix

| Test Case ID | Title | Priority | Type | Preconditions | Test Data | Test Steps | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|---|---|---|---|
| TC_CART_001 | Add a single product to cart from PDP (authenticated) | P1 | Functional, E2E | Registered account exists with valid credentials; user starts from home page; target product is in stock | Search keyword: `Atomic Habits`; qty: `1` | 1. Open home page<br>2. Login with valid credentials<br>3. Search product<br>4. Open first result<br>5. Click Add to Cart<br>6. Open cart | Success feedback appears; cart badge = 1; cart contains same product; subtotal equals unit price | Executed via `AddToCartTest.shouldAddProductToCartAfterLogin` (Chrome). Product was found, added to cart, and verified present in cart. | Pass |
| TC_CART_002 | Add product to cart from listing (quick add) | P2 | Functional | User is logged in and is on a listing page where at least one in-stock item has quick add control | Any in-stock product on listing page | 1. Open category/listing page<br>2. Click quick Add to Cart on product card<br>3. Check cart badge | Item added without opening PDP; badge increments by 1 |  |  |
| TC_CART_003 | Add multiple distinct products | P1 | Functional | User is logged in; cart is empty; Product A and Product B are in stock | Product A and Product B (different SKU, both in stock) | 1. Add Product A<br>2. Add Product B<br>3. Open cart | Cart has 2 line items; qty each = 1; subtotal = A + B |  |  |
| TC_CART_004 | Add same product twice increments quantity | P1 | Functional | User is logged in; cart is empty; Product A is in stock | Product A added twice | 1. Add Product A<br>2. Add Product A again<br>3. Open cart | Single line item for Product A with qty = 2; line total = 2 x unit price |  |  |
| TC_CART_005 | Increase quantity from cart page | P1 | Functional | User is logged in; cart contains Product A with qty 1 | Set qty to 3 | 1. Open cart<br>2. Increase qty to 3<br>3. Observe totals | Qty updates to 3; line total and subtotal recalculate correctly; badge reflects qty |  |  |
| TC_CART_006 | Decrease quantity from cart page | P2 | Functional | User is logged in; cart contains Product A with qty 3 | Decrease to qty 1 | 1. Open cart<br>2. Decrease qty twice | Qty becomes 1; totals recalculate correctly |  |  |
| TC_CART_007 | Remove product from cart | P1 | Functional | User is logged in; cart contains Product A | Product A | 1. Open cart<br>2. Click Remove on Product A<br>3. Confirm if prompted | Item removed; subtotal updated; badge decrements; empty state shown if no remaining items |  |  |
| TC_CART_008 | Empty cart state appears correctly | P2 | UI | User is logged in; cart is empty | N/A | 1. Open cart | Empty cart message displayed; shop CTA visible; checkout hidden/disabled |  |  |
| TC_CART_009 | Cart badge reflects total quantity | P2 | UI | User is logged in; cart is empty; Product A and Product B are in stock | Product A qty 2; Product B qty 1 | 1. Add A twice and B once<br>2. Navigate across pages | Header badge consistently shows `3` on all pages |  |  |
| TC_CART_010 | Subtotal calculation is correct | P1 | Functional, Calculation | User is logged in; cart contains Product A qty 2 and Product B qty 1 | Unit price A = Pa; B = Pb | 1. Open cart<br>2. Read subtotal | Subtotal = (2 x Pa) + (1 x Pb), formatted in Rp |  |  |
| TC_CART_011 | Cart persists across page navigation | P1 | Functional | User is logged in; cart contains Product A | Product A | 1. Navigate to home/category pages<br>2. Return to cart | Product A remains with same qty and totals |  |  |
| TC_CART_012 | Cart persists across sessions (logged-in user) | P1 | Functional | User is logged in; cart contains Product A; account credentials remain valid for re-login | Product A | 1. Logout<br>2. Close browser<br>3. Reopen and login again<br>4. Open cart | Product A remains in cart with same qty |  |  |
| TC_CART_013 | Guest cart merges into user cart after login | P2 | Functional | User is logged out; guest cart is empty; existing test account has Product B saved in cart | Guest adds Product A | 1. As guest add Product A<br>2. Login using account with Product B in cart<br>3. Open cart | Both A and B present; no item loss |  |  |
| TC_CART_014 | Out-of-stock product cannot be added | P1 | Negative | Known out-of-stock product is available and its PDP is accessible | Out-of-stock Product X | 1. Open Product X PDP<br>2. Try Add to Cart | Add button disabled/replaced by out-of-stock state; cart unchanged |  |  |
| TC_CART_015 | Quantity cannot go below 1 | P2 | Boundary | User is logged in; cart contains Product A with qty 1 | Product A | 1. Click minus button at qty 1 | Qty stays at 1 or asks removal confirmation; never becomes 0 or negative silently |  |  |
| TC_CART_016 | Quantity cannot exceed available stock | P2 | Boundary, Negative | User is logged in; Product A available stock is N; Product A is already in cart | Attempt qty N+1 | 1. Add Product A<br>2. Set qty N+1 in cart | Qty is clamped to N or error shown; totals based on max stock only |  |  |
| TC_CART_017 | Non-numeric or invalid quantity input is rejected | P3 | Negative | User is logged in; cart contains Product A | `abc`, `-2`, `0`, empty input | 1. Input invalid qty values<br>2. Submit/update | Invalid value rejected or normalized to valid qty >= 1; no crash/server error to user |  |  |
| TC_CART_018 | Valid voucher reduces total | P2 | Functional | User is logged in; cart contains voucher-eligible items; valid voucher is available | Voucher `QA10` | 1. Open cart<br>2. Apply voucher<br>3. Read totals | Discount line appears; grand total = subtotal - discount |  |  |
| TC_CART_019 | Invalid voucher shows error and does not change total | P3 | Negative | User is logged in; cart contains at least one item | Voucher `INVALID123` | 1. Enter invalid voucher<br>2. Apply | Clear error shown; no discount line; total unchanged |  |  |
| TC_CART_020 | Remove applied voucher restores pre-discount total | P3 | Functional | User is logged in; valid voucher is already applied in cart | Applied voucher from TC_CART_018 | 1. Remove voucher | Discount line disappears; total returns to pre-discount value |  |  |
| TC_CART_021 | Proceed to checkout from cart | P1 | Functional | User is logged in; cart contains at least one in-stock item | Any valid cart item | 1. Open cart<br>2. Click Proceed to Checkout | Checkout page loads with correct items, qty, and totals |  |  |
| TC_CART_022 | Checkout blocked when cart is empty | P2 | Negative | User is logged in; cart is empty | N/A | 1. Open cart<br>2. Attempt checkout | Checkout disabled/hidden; direct checkout URL redirects safely |  |  |
| TC_CART_023 | Product metadata renders correctly in cart | P2 | UI | User is logged in; cart contains Product A | Product A | 1. Open cart<br>2. Inspect product row | Product image/title/author/price/qty control/line total are correct; title/image link opens PDP |  |  |
| TC_CART_024 | Guest add-to-cart behavior is consistent with spec | P2 | Functional | User is logged out; selected product is in stock | Any in-stock product | 1. Open PDP as guest<br>2. Click Add to Cart<br>3. Open cart/sign-in flow | Either guest cart persists or redirect to login, consistently as per product behavior |  |  |
| TC_CART_025 | Cart survives browser refresh | P2 | Functional | User is logged in; cart contains Product A | Product A | 1. Open cart<br>2. Refresh browser | Product and qty remain unchanged; totals remain correct |  |  |

## 6. Traceability to automation

| Automated test | Coverage |
|---|---|
| `AddToCartTest#shouldAddProductToCartAfterLogin` | Primary: TC_CART_001; smoke signal for TC_CART_009, TC_CART_010, TC_CART_011 |

## 7. Exit criteria

- 100% P1 cases executed with 0 open P1 defects
- At least 95% P2 cases executed with no blocking P2 defect
- All automated smoke tests pass on target build
