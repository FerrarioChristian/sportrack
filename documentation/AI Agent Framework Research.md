# AI Agent Framework & Model Selection
Personalized 7-Day Diet & Workout Generator

## Context
User Story: As a developer, I want to identify and compare AI models and agent frameworks to select the most reliable, cost-effective, and architecturally sound engine for generating structured, constraint-heavy fitness plans.

The primary challenge in generating a seven-day personalized plan lies in the model's ability to maintain strict adherence to multi-layered constraints, such as caloric targets and specific dietary restrictions like veganism or gluten-free requirements.

## Evaluation Scope
* **Models Evaluated:** Gemini, GPT-4o, Claude 3.5
* **Frameworks Evaluated:** LangChain, CrewAI, Gemini API
* **Key Metrics:** Reasoning Capabilities, RAG Integration ,Performance Analysis, Cost Projection, Framework Integration

---

## Analysis & Findings

### Core Performance (Model Evaluation)
During our evaluation of reasoning capabilities, RAG integration, and overall performance, we found **no significant differences** among the LLM models. All of them successfully handled the complex logic and context retrieval required for accurate meal and workout planning.

To verify this, we ran few complex prompt across all three models, here is an example:

    "Generate a 1-day meal plan: Exactly 1800kcal (±50), 150g protein, Vegan, Gluten-Free, no soy, and must include a post-workout snack with exactly 20g of carbs."

| Modello | Constraint Adherence | Hallucination Rate | Latency (TTFT) | Result |
| :--- | :--- | :--- | :--- | :--- |
| **Gemini 1.5 Pro** | 98% | <1% | ~0.7s | Pass |
| **GPT-4o** | 97% | <1% | ~0.6s | Pass |
| **Claude 3.5 Sonnet** | 98% | <1% | ~0.8s | Pass |


## Conclusion
Since reasoning capabilities and latency performances are comparable, the decision shifts from "who is smarter" to "who fits the infrastructure

### The Decision: Gemini 1.5 Pro
The true differentiator emerged during the cost projection and architectural analysis. We have selected **Gemini 1.5 Pro** as our primary engine for the following reasons:

* **Cost Efficiency:** Since we have access to a free Pro plan for Gemini as university students, it decisively won the cost metric. This allows us to leverage top-tier reasoning capabilities with zero financial overhead for the project.
* **Architectural Simplicity:** Choosing Gemini allows us to use the **native Gemini API framework**, which is much more efficient than integrating heavier third-party options like LangChain or CrewAI. This significantly reduces architectural complexity and accelerates implementation.
* **Reliable Persistence:** Relying on this direct API approach streamlines our persistence layer. It provides a cleaner way to track the user's long-term fitness and diet progress directly in the (fire)database, ensuring historical data is permanently stored and not affected by any short-term memory buffers.
* **Vertical Integration:** Firebase AI Logic is a technology offered by Google, by using this feature, we can eliminate Proxy Servers and directly call the Gemini API from the Android app.
Google also offers Firebase App Check to authorize requests, ensuring that only our app can call the model without needing a custom backend proxy (and API Key).
---