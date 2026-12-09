import React, { useMemo, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { addItem } from "./CartSlice";

const products = [
  {
    id: "monstera-deliciosa",
    name: "Monstera Deliciosa",
    category: "Indoor Plants",
    price: 24.99,
    description: "A statement-making tropical plant with iconic split leaves.",
    image: "https://images.unsplash.com/photo-1614594975525-e45190c55d0b?auto=format&fit=crop&w=900&q=85"
  },
  {
    id: "snake-plant",
    name: "Snake Plant",
    category: "Indoor Plants",
    price: 18.50,
    description: "A hardy, low-maintenance favorite for modern spaces.",
    image: "https://images.unsplash.com/photo-1593691509543-c55fb32e5cee?auto=format&fit=crop&w=900&q=85"
  },
  {
    id: "peace-lily",
    name: "Peace Lily",
    category: "Indoor Plants",
    price: 21.00,
    description: "Elegant deep-green foliage with graceful white blooms.",
    image: "https://images.unsplash.com/photo-1593691509543-c55fb32e5cee?auto=format&fit=crop&w=900&q=85"
  },
  {
    id: "aloe-vera",
    name: "Aloe Vera",
    category: "Succulents",
    price: 12.99,
    description: "A sun-loving succulent with sculptural, fleshy leaves.",
    image: "https://images.unsplash.com/photo-1509423350716-97f9360b4e09?auto=format&fit=crop&w=900&q=85"
  },
  {
    id: "echeveria",
    name: "Echeveria",
    category: "Succulents",
    price: 9.50,
    description: "A compact rosette succulent that brightens desks and shelves.",
    image: "https://images.unsplash.com/photo-1459411552884-841db9b3cc2a?auto=format&fit=crop&w=900&q=85"
  },
  {
    id: "lavender",
    name: "Lavender",
    category: "Outdoor Plants",
    price: 16.75,
    description: "Fragrant purple blooms for sunny patios and garden borders.",
    image: "https://images.unsplash.com/photo-1499002238440-d264edd596ec?auto=format&fit=crop&w=900&q=85"
  },
  {
    id: "fiddle-leaf-fig",
    name: "Fiddle Leaf Fig",
    category: "Indoor Plants",
    price: 34.99,
    description: "Large glossy leaves make this plant a beautiful focal point.",
    image: "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=900&q=85"
  },
  {
    id: "jade-plant",
    name: "Jade Plant",
    category: "Succulents",
    price: 14.25,
    description: "A cheerful, easy-care succulent with rounded green leaves.",
    image: "https://images.unsplash.com/photo-1509423350716-97f9360b4e09?auto=format&fit=crop&w=900&q=85"
  },
  {
    id: "hibiscus",
    name: "Hibiscus",
    category: "Outdoor Plants",
    price: 22.00,
    description: "A vibrant flowering plant that adds a tropical touch outdoors.",
    image: "https://images.unsplash.com/photo-1501004318641-b39e6451bec6?auto=format&fit=crop&w=900&q=85"
  }
];

const categories = ["All Plants", ...new Set(products.map((plant) => plant.category))];

export default function ProductList() {
  const dispatch = useDispatch();
  const [activeCategory, setActiveCategory] = useState("All Plants");
  const cartItems = useSelector((state) => state.cart?.items ?? []);

  const visibleProducts = useMemo(
    () =>
      activeCategory === "All Plants"
        ? products
        : products.filter((plant) => plant.category === activeCategory),
    [activeCategory]
  );

  const quantityInCart = (productId) =>
    cartItems.find((item) => item.id === productId)?.quantity ?? 0;

  const handleAddToCart = (plant) => {
    dispatch(
      addItem({
        id: plant.id,
        name: plant.name,
        price: plant.price,
        image: plant.image,
        category: plant.category,
        quantity: 1
      })
    );
  };

  return (
    <main className="product-list-page">
      <header className="product-list-header">
        <p className="product-list-eyebrow">GROW SOMETHING BEAUTIFUL</p>
        <h1>Our Plants</h1>
        <p>Find the perfect plants to bring your home and garden to life.</p>
      </header>

      <nav className="product-category-filter" aria-label="Filter plants by category">
        {categories.map((category) => (
          <button
            key={category}
            type="button"
            className={activeCategory === category ? "category-button active" : "category-button"}
            aria-pressed={activeCategory === category}
            onClick={() => setActiveCategory(category)}
          >
            {category}
          </button>
        ))}
      </nav>

      {visibleProducts.length === 0 ? (
        <p role="status">No plants found in this category.</p>
      ) : (
        <section className="product-grid" aria-label="Available plants">
          {visibleProducts.map((plant) => {
            const quantity = quantityInCart(plant.id);
            return (
              <article className="product-card" key={plant.id}>
                <img
                  className="product-card-image"
                  src={plant.image}
                  alt={plant.name}
                  loading="lazy"
                />
                <div className="product-card-content">
                  <p className="product-card-category">{plant.category}</p>
                  <h2>{plant.name}</h2>
                  <p className="product-card-description">{plant.description}</p>
                  <div className="product-card-footer">
                    <strong>${plant.price.toFixed(2)}</strong>
                    <button
                      type="button"
                      className="add-to-cart-button"
                      onClick={() => handleAddToCart(plant)}
                      aria-label={`Add ${plant.name} to cart`}
                    >
                      {quantity > 0 ? `Add More (${quantity} in cart)` : "Add to Cart"}
                    </button>
                  </div>
                </div>
              </article>
            );
          })}
        </section>
      )}
    </main>
  );
}
