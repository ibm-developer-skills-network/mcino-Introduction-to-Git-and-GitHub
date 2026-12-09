import React from "react";

const company = {
  name: "InspireTech Solutions",
  tagline: "Turning ideas into practical digital solutions.",
  description:
    "InspireTech Solutions is a fictional technology company focused on helping people and businesses work smarter through reliable, user-friendly digital products and services.",
  mission:
    "Our mission is to make technology accessible, useful, and impactful for businesses of every size.",
  vision:
    "We envision a future where thoughtful technology helps everyone achieve more.",
  founded: "2020",
  location: "Multan, Pakistan",
  email: "hello@inspiretech.example",
  services: [
    "Web design and development",
    "Software consulting",
    "Digital transformation",
    "Technical support"
  ]
};

export default function AboutUs() {
  return (
    <main className="about-us">
      <header>
        <h1>About {company.name}</h1>
        <p>{company.tagline}</p>
      </header>

      <section>
        <h2>Who We Are</h2>
        <p>{company.description}</p>
      </section>

      <section>
        <h2>Our Mission</h2>
        <p>{company.mission}</p>
      </section>

      <section>
        <h2>Our Vision</h2>
        <p>{company.vision}</p>
      </section>

      <section>
        <h2>What We Do</h2>
        <ul>
          {company.services.map((service) => (
            <li key={service}>{service}</li>
          ))}
        </ul>
      </section>

      <section>
        <h2>Company Details</h2>
        <p><strong>Founded:</strong> {company.founded}</p>
        <p><strong>Location:</strong> {company.location}</p>
        <p><strong>Email:</strong> {company.email}</p>
      </section>

      <p><em>Note: This page uses fictional sample company information for demonstration purposes.</em></p>
    </main>
  );
}
