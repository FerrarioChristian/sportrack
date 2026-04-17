# Technical Evaluation: Food & Nutrition APIs

## 1. Summary

This document evaluates three third-party Food APIs: (**Edamam**, **TheMealDB**, and **Open Food Facts**) to identify the optimal solution for generating AI-driven personalized meal plans and automated grocery lists.

**Pick: Edamam.** It is the only candidate that satisfies all acceptance criteria, specifically regarding automated macronutrient calculation and structured ingredient parsing for grocery lists.

## 2. Feature Comparison Table

All evaluations are based on JSON response compatibility and data availability for fitness tracking.

| Feature                 | Edamam                    | TheMealDB                   | Open Food Facts           |
| :---------------------- | :------------------------ | :-------------------------- | :------------------------ |
| **Primary Data Type**   | Recipes & Generic Foods   | Simple Crowdsourced Recipes | Branded/Packaged Products |
| **Kcal & Macros**       | **Yes** (Detailed)        | No                          | Yes (User-submitted)      |
| **High-Quality Images** | Yes                       | Yes                         | Yes (Packaging photos)    |
| **Ingredient Analysis** | Structured & Scalable     | Basic String Arrays         | Ingredient lists (text)   |
| **JSON Format**         | Yes                       | Yes                         | Yes                       |
| **Grocery List Ready**  | Yes (Unit/Weight parsing) | Partial (Strings only)      | No (Focus on products)    |

## 3. Pricing Analysis & Scalability

### **Edamam**

- **Free Tier:** Developer plan allows for ~10 requests/min. Good for MVP.
- **Scaling:** Commercial tiers start at **$149/month**. Costs increase with request volume.
- **ROI:** High. The built-in nutrition extractor and recipe search engine reduce backend complexity significantly.

### **TheMealDB**

- **Free Tier:** Fully open for development.
- **Scaling:** Production access for a flat **$3/month** (via Patreon).
- **ROI:** Low for fitness. The lack of macros requires a second API to "calculate" the data, doubling the work.

### **Open Food Facts**

- **Free Tier:** 100% Free (Open Database License).
- **Scaling:** No cost, but requires adherence to "fair use" policies.
- **ROI:** High for barcode scanning features, but low for meal planning (doesn't handle "recipes" well).

## 4. Technical Recommendation

### **Primary Choice: Edamam**

For a fitness app, **Edamam is the mandatory choice**.

- **Macro Accuracy:** Essential for "Personalized Meal Plans."
- **Grocery List Automation:** Its ability to return ingredients with specific quantities and food IDs makes the "Add to Shopping List" feature easy to build.
- **AI Integration:** The structured JSON is perfect for feeding into an LLM (like GPT-4 or Gemini) to refine meal suggestions.

### **Secondary Integration: Open Food Facts**

Possible candidate as a **secondary source** specifically for a "Barcode Scanner" feature. If a user buys a packaged protein bar, Open Food Facts is better than Edamam for that specific branded item.
