import React, { useState } from "react";
import "./App.css";
import ProductList from "./ProductList";

export default function App() {
  const [showProductList, setShowProductList] = useState(false);

  const handleGetStartedClick = () => {
    setShowProductList(true);
  };

  const handleHomeClick = () => {
    setShowProductList(false);
  };

  if (showProductList) {
    return <ProductList onHome={handleHomeClick} />;
  }

  return (
    <main className="landing-page" id="welcome">
      <div className="landing-page__content">
        <p className="landing-page__eyebrow">Bring nature home</p>
        <h1>Welcome to Paradise Nursery</h1>
        <p>
          Discover beautiful plants and bring a little more calm, color, and
          life into your home. Find the perfect green companion for every space.
        </p>
        <button
          className="landing-page__button"
          type="button"
          onClick={handleGetStartedClick}
        >
          Get Started
        </button>
      </div>
    </main>
  );
}
