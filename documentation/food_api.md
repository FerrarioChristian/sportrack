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

- **Free Tier:** Developer plan allows for ~10 requests/min. Too restrictive for scaling and testing.
- **Scaling:** Commercial tiers start at **$149/month**.
- **ROI:** Low for early-stage development due to high entry costs and restrictive free tier limits.

### **TheMealDB**

- **Free Tier:** Fully open for development.
- **Scaling:** Production access for a flat **$3/month** (via Patreon).
- **ROI:** High. Despite the lack of built-in macros, its accessibility and low cost make it the most viable option for bootstrapping the MVP.

### **Open Food Facts**

- **Free Tier:** 100% Free (Open Database License).
- **Scaling:** No cost, but requires adherence to "fair use" policies.
- **ROI:** High for barcode scanning features, but low for meal planning (doesn't handle "recipes" well).

## 4. Technical Recommendation

### **Primary Choice: TheMealDB**

For this stage of the project, **TheMealDB is the primary choice**.

- **Cost-Effectiveness:** Its free tier allows for unrestricted development without the immediate overhead of expensive commercial plans.
- **Simplicity:** Provides a straightforward way to fetch recipes, which is sufficient for the initial MVP.
- **Scalability:** The low-cost production tier ($3/month) offers a sustainable path for growth compared to Edamam's $149/month starting price.

### **Secondary Integration: Open Food Facts**

Possible candidate as a **secondary source** specifically for a "Barcode Scanner" feature. If a user buys a packaged protein bar, Open Food Facts is better than recipe-focused APIs for that specific branded item.
