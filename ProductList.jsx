import React, { useMemo, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { addItem } from "./CartSlice";
import CartItem from "./CartItem";

const plantsArray = [
  {
    category: "Indoor Plants",
    plants: [
      { id: "monstera", name: "Monstera Deliciosa", price: 24.99, image: "https://images.unsplash.com/photo-1614594975525-e45190c55d0b?auto=format&fit=crop&w=900&q=85", description: "A tropical statement plant with iconic split leaves." },
      { id: "snake", name: "Snake Plant", price: 18.50, image: "https://images.unsplash.com/photo-1593691509543-c55fb32e5cee?auto=format&fit=crop&w=900&q=85", description: "A hardy, low-maintenance plant for modern spaces." },
      { id: "peace-lily", name: "Peace Lily", price: 21.00, image: "https://images.unsplash.com/photo-1593482892290-f54927ae2b7a?auto=format&fit=crop&w=900&q=85", description: "Elegant foliage with graceful white blooms." },
      { id: "fiddle-leaf", name: "Fiddle Leaf Fig", price: 34.99, image: "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=900&q=85", description: "Large glossy leaves make a beautiful focal point." },
      { id: "pothos", name: "Golden Pothos", price: 15.99, image: "https://images.unsplash.com/photo-1600411832986-5a447a9e4a3c?auto=format&fit=crop&w=900&q=85", description: "Trailing heart-shaped leaves that are easy to grow." },
      { id: "rubber", name: "Rubber Plant", price: 27.50, image: "https://images.unsplash.com/photo-1509423350716-97f9360b4e09?auto=format&fit=crop&w=900&q=85", description: "Bold, glossy foliage for a bright indoor corner." }
    ]
  },
  {
    category: "Succulents",
    plants: [
      { id: "aloe", name: "Aloe Vera", price: 12.99, image: "https://images.unsplash.com/photo-1509423350716-97f9360b4e09?auto=format&fit=crop&w=900&q=85", description: "A sun-loving succulent with sculptural leaves." },
      { id: "echeveria", name: "Echeveria", price: 9.50, image: "https://images.unsplash.com/photo-1459411552884-841db9b3cc2a?auto=format&fit=crop&w=900&q=85", description: "A compact rosette that brightens desks and shelves." },
      { id: "jade", name: "Jade Plant", price: 14.25, image: "https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?auto=format&fit=crop&w=900&q=85", description: "An easy-care succulent with rounded green leaves." },
      { id: "haworthia", name: "Haworthia", price: 11.75, image: "https://images.unsplash.com/photo-1501004318641-b39e6451bec6?auto=format&fit=crop&w=900&q=85", description: "A compact architectural succulent for small spaces." },
      { id: "string-pearls", name: "String of Pearls", price: 16.50, image: "https://images.unsplash.com/photo-1497250681960-ef046c08a56e?auto=format&fit=crop&w=900&q=85", description: "Trailing bead-like foliage for hanging planters." },
      { id: "cactus", name: "Moon Cactus", price: 10.99, image: "https://images.unsplash.com/photo-1509587584298-0f3b3a3a1797?auto=format&fit=crop&w=900&q=85", description: "A colorful, low-water desk companion." }
    ]
  },
  {
    category: "Outdoor Plants",
    plants: [
      { id: "lavender", name: "Lavender", price: 16.75, image: "https://images.unsplash.com/photo-1499002238440-d264edd596ec?auto=format&fit=crop&w=900&q=85", description: "Fragrant purple blooms for sunny patios." },
      { id: "hibiscus", name: "Hibiscus", price: 22.00, image: "https://images.unsplash.com/photo-1501004318641-b39e6451bec6?auto=format&fit=crop&w=900&q=85", description: "A vibrant flowering plant for outdoor spaces." },
      { id: "rose", name: "Garden Rose", price: 19.99, image: "https://images.unsplash.com/photo-1494972308805-463bc619d34e?auto=format&fit=crop&w=900&q=85", description: "Classic colorful blooms for garden beds." },
      { id: "jasmine", name: "Star Jasmine", price: 17.50, image: "https://images.unsplash.com/photo-1490750967868-88aa4486c946?auto=format&fit=crop&w=900&q=85", description: "A climbing plant with delicate fragrant flowers." },
      { id: "bougainvillea", name: "Bougainvillea", price: 23.50, image: "https://images.unsplash.com/photo-1466692476868-aef1dfb1e735?auto=format&fit=crop&w=900&q=85", description: "Bright colorful bracts for sunny garden walls." },
      { id: "marigold", name: "Marigold", price: 8.99, image: "https://images.unsplash.com/photo-1508610048659-a06b669e3321?auto=format&fit=crop&w=900&q=85", description: "Cheerful golden flowers for borders and pots." }
    ]
  }
];

const allPlants = plantsArray.flatMap((group) =>
  group.plants.map((plant) => ({ ...plant, category: group.category }))
);

export default function ProductList({ onHome }) {
  const dispatch = useDispatch();
  const cartItems = useSelector((state) => state.cart?.items ?? []);
  const [showCart, setShowCart] = useState(false);
  const [activeCategory, setActiveCategory] = useState("All Plants");

  const totalQuantity = useMemo(
    () => cartItems.reduce((total, item) => total + Number(item.quantity || 0), 0),
    [cartItems]
  );

  const visibleGroups = activeCategory === "All Plants"
    ? plantsArray
    : plantsArray.filter((group) => group.category === activeCategory);

  const handleAddToCart = (plant, category) => {
    dispatch(addItem({ ...plant, category, quantity: 1 }));
  };

  const handleHomeClick = () => {
    if (onHome) onHome();
    else setShowCart(false);
  };

  const handlePlantsClick = () => setShowCart(false);
  const handleCartClick = () => setShowCart(true);
  const handleContinueShopping = () => setShowCart(false);

  return (
    <>
      <nav className="navbar" aria-label="Main navigation">
        <button type="button" className="navbar-brand" onClick={handleHomeClick}>Paradise Nursery</button>
        <div className="navbar-links">
          <button type="button" onClick={handleHomeClick}>Home</button>
          <button type="button" onClick={handlePlantsClick}>Plants</button>
          <button type="button" className="navbar-cart-button" onClick={handleCartClick}>
            <span aria-hidden="true">🛒</span> Cart
            <span className="cart-quantity-count" id="cart_quantity_count" aria-label={`${totalQuantity} items in cart`}>{totalQuantity}</span>
          </button>
        </div>
      </nav>

      {showCart ? (
        <CartItem onContinueShopping={handleContinueShopping} />
      ) : (
        <main className="product-list-page">
          <header className="product-list-header">
            <p className="product-list-eyebrow">GROW SOMETHING BEAUTIFUL</p>
            <h1>Our Plants</h1>
            <p>Find the perfect plants to bring your home and garden to life.</p>
          </header>

          <nav className="product-category-filter" aria-label="Filter plants by category">
            <button type="button" className={activeCategory === "All Plants" ? "category-button active" : "category-button"} onClick={() => setActiveCategory("All Plants")}>All Plants</button>
            {plantsArray.map((group) => (
              <button key={group.category} type="button" className={activeCategory === group.category ? "category-button active" : "category-button"} onClick={() => setActiveCategory(group.category)}>{group.category}</button>
            ))}
          </nav>

          {visibleGroups.map((group) => (
            <section className="plant-category-section" key={group.category}>
              <h2 className="plant-category-heading">{group.category}</h2>
              <div className="product-list">
                {group.plants.map((plant) => {
                  const inCart = cartItems.some((item) => item.id === plant.id && item.quantity > 0);
                  return (
                    <article className="product-card" key={plant.id}>
                      <img className="product-card-image" src={plant.image} alt={plant.name} loading="lazy" />
                      <div className="product-card-content">
                        <p className="product-card-category">{group.category}</p>
                        <h3>{plant.name}</h3>
                        <p className="product-card-description">{plant.description}</p>
                        <div className="product-card-footer">
                          <strong>${plant.price.toFixed(2)}</strong>
                          <button
                            type="button"
                            className="add-to-cart-button"
                            onClick={() => handleAddToCart(plant, group.category)}
                            disabled={inCart}
                            aria-label={inCart ? `${plant.name} added to cart` : `Add ${plant.name} to cart`}
                          >
                            {inCart ? "Added to Cart" : "Add to Cart"}
                          </button>
                        </div>
                      </div>
                    </article>
                  );
                })}
              </div>
            </section>
          ))}
        </main>
      )}
    </>
  );
}
