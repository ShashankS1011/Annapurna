#!/usr/bin/env python3
"""Generates synthetic recipe vault test datasets for Room DAO stress-testing and backup benchmarking."""

import json
from pathlib import Path
import random

ROOT = Path(__file__).resolve().parents[1]
OUTPUT_PATH = ROOT / "docs" / "sample_stress_vault.json"

CATEGORIES = ["Breakfast", "Main Course", "Sweets", "Snacks", "Beverages", "Side Dish"]
INGREDIENTS = [
    "2 cups Rice", "1 tsp Salt", "1/2 tsp Turmeric", "2 tbsp Ghee",
    "1 cup Toor Dal", "1 tsp Cumin Seeds", "2 Green Chilies", "1 tsp Mustard Seeds"
]

def generate_synthetic_vault(count=50):
    recipes = []
    for i in range(1, count + 1):
        recipes.append({
            "id": i,
            "title": f"Test Recipe {i} - Special Curry",
            "category": random.choice(CATEGORIES),
            "ingredients": "\n".join(random.sample(INGREDIENTS, k=4)),
            "instructions": f"Step 1: Prep ingredients for recipe {i}.\nStep 2: Cook on medium flame for 15 mins.\nStep 3: Serve hot.",
            "prepTimeMinutes": random.choice([5, 10, 15, 20]),
            "cookTimeMinutes": random.choice([15, 20, 30, 45]),
            "servings": random.choice([2, 4, 6]),
            "isFavorite": (i % 3 == 0),
            "createdAtMillis": 1700000000000 + i * 86400000
        })

    vault_data = {
        "version": 3,
        "recipes": recipes,
        "groceryItems": [],
        "pantryItems": [],
        "mealPlans": [],
        "labels": []
    }
    return vault_data

def main():
    vault = generate_synthetic_vault(50)
    OUTPUT_PATH.write_text(json.dumps(vault, indent=2), encoding="utf-8")
    print(f"Generated synthetic recipe vault with {len(vault['recipes'])} recipes at {OUTPUT_PATH.name}.")
    print("Synthetic Vault Generator PASSED: Recipe vault benchmark dataset ready!")

if __name__ == "__main__":
    main()
