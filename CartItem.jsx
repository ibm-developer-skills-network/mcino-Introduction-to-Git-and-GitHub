import React, { useMemo, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { removeItem, updateQuantity } from "./CartSlice";

const SHIPPING_RATE = 4.99;
const FREE_SHIPPING_THRESHOLD = 50;

export default function CartItem({ onContinueShopping, onCheckout }) {
  const dispatch = useDispatch();
  const cart = useSelector((state) => state.cart?.items ?? []);
  const [checkoutMessage, setCheckoutMessage] = useState("");

  // Calculate the merchandise total directly from the current Redux cart.
  const calculateTotalAmount = () =>
    cart.reduce(
      (sum, item) =>
        sum + Number(item.quantity || 0) * Number(item.price ?? item.cost ?? 0),
      0
    );

  // Calculate the extended price for one cart line.
  const calculateTotalCost = (item) =>
    Number(item.quantity || 0) * Number(item.price ?? item.cost ?? 0);

  const subtotal = useMemo(() => calculateTotalAmount(), [cart]);
  const shipping =
    cart.length === 0 || subtotal >= FREE_SHIPPING_THRESHOLD
      ? 0
      : SHIPPING_RATE;
  const total = subtotal + shipping;
  const totalItems = cart.reduce(
    (sum, item) => sum + Number(item.quantity || 0),
    0
  );

  const handleIncrement = (item) => {
    dispatch(updateQuantity({ id: item.id, quantity: Number(item.quantity) + 1 }));
  };

  const handleDecrement = (item) => {
    if (Number(item.quantity) > 1) {
      dispatch(
        updateQuantity({ id: item.id, quantity: Number(item.quantity) - 1 })
      );
    } else {
      dispatch(removeItem(item.id));
    }
  };

  const handleRemove = (item) => {
    dispatch(removeItem(item.id));
  };

  const handleCheckout = () => {
    setCheckoutMessage(
      "Thank you! Checkout is a demonstration and no payment has been processed."
    );
    if (onCheckout) onCheckout(cart);
  };

  if (cart.length === 0) {
    return (
      <main className="shopping-cart-page">
        <header className="shopping-cart-header">
          <p className="product-list-eyebrow">PARADISE NURSERY</p>
          <h1>Your Shopping Cart</h1>
        </header>
        <section className="cart-empty" aria-live="polite">
          <div className="cart-empty-icon" aria-hidden="true">🪴</div>
          <h2>Your cart is looking a little empty</h2>
          <p>Explore our plant collection and find something green for your space.</p>
          <button
            type="button"
            className="cart-primary-button"
            onClick={onContinueShopping}
          >
            Continue Shopping
          </button>
        </section>
      </main>
    );
  }

  return (
    <main className="shopping-cart-page">
      <header className="shopping-cart-header">
        <p className="product-list-eyebrow">PARADISE NURSERY</p>
        <h1>Your Shopping Cart</h1>
        <p>{totalItems} {totalItems === 1 ? "item" : "items"} in your cart</p>
      </header>

      <div className="cart-layout">
        <section className="cart-items" aria-label="Items in your shopping cart">
          {cart.map((item) => (
            <article className="cart-line-item" key={item.id}>
              <img
                className="cart-item-image"
                src={item.image}
                alt={item.name}
              />
              <div className="cart-item-details">
                <p className="product-card-category">{item.category || "Plant"}</p>
                <h2 className="cart-item-name">{item.name}</h2>
                <p className="cart-item-cost">
                  Unit price: ${Number(item.price ?? item.cost ?? 0).toFixed(2)}
                </p>
                <button
                  type="button"
                  className="cart-remove-button cart-item-delete"
                  onClick={() => handleRemove(item)}
                  aria-label={`Delete ${item.name} from cart`}
                >
                  Delete
                </button>
              </div>

              <div className="cart-item-controls">
                <div className="quantity-control" aria-label={`Quantity for ${item.name}`}>
                  <button
                    type="button"
                    onClick={() => handleDecrement(item)}
                    aria-label={`Decrease ${item.name} quantity`}
                  >
                    −
                  </button>
                  <span aria-live="polite">{item.quantity}</span>
                  <button
                    type="button"
                    onClick={() => handleIncrement(item)}
                    aria-label={`Increase ${item.name} quantity`}
                  >
                    +
                  </button>
                </div>
                <strong className="cart-item-total">
                  ${calculateTotalCost(item).toFixed(2)}
                </strong>
              </div>
            </article>
          ))}

          <button
            type="button"
            className="cart-continue-button"
            onClick={onContinueShopping}
          >
            ← Continue Shopping
          </button>
        </section>

        <aside className="cart-summary" aria-label="Order summary">
          <h2>Order Summary</h2>
          <div className="cart-summary-row">
            <span>Total Cart Amount ({totalItems} items)</span>
            <span>${calculateTotalAmount().toFixed(2)}</span>
          </div>
          <div className="cart-summary-row">
            <span>Shipping</span>
            <span>{shipping === 0 ? "FREE" : `$${shipping.toFixed(2)}`}</span>
          </div>
          {subtotal > 0 && subtotal < FREE_SHIPPING_THRESHOLD && (
            <p className="cart-shipping-note">
              Add ${(FREE_SHIPPING_THRESHOLD - subtotal).toFixed(2)} more for free shipping.
            </p>
          )}
          <div className="cart-summary-row cart-grand-total">
            <strong>Order Total</strong>
            <strong>${total.toFixed(2)}</strong>
          </div>
          <button
            type="button"
            className="cart-primary-button cart-checkout-button get-started-button1"
            onClick={handleCheckout}
          >
            Checkout
          </button>
          {checkoutMessage && (
            <p className="cart-checkout-message" role="status">{checkoutMessage}</p>
          )}
          <p className="cart-secure-note">Secure checkout demonstration · No payment is collected</p>
        </aside>
      </div>
    </main>
  );
}
