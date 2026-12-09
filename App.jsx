import React from "react";
import "./App.css";

export default function App() {
  const handleGetStarted = () => {
    // Replace this with navigation to the nursery shopping experience.
    document.getElementById("welcome")?.scrollIntoView({ behavior: "smooth" });
  };

  return (
    <main className="landing-page" id="welcome">
      <div className="landing-page__content">
        <p className="landing-page__eyebrow">Bring nature home</p>
        <h1>Paradise Nursery</h1>
        <p>
          Discover beautiful plants and bring a little more calm, color, and
          life into your home. Find the perfect green companion for every space.
        </p>
        <button
          className="landing-page__button"
          type="button"
          onClick={handleGetStarted}
        >
          Get Started
        </button>
      </div>
    </main>
  );
}
