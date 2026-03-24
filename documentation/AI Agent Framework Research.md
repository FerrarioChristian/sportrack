# AI Agent Framework Research

## Context
The primary challenge in generating a seven-day personalized plan lies in the model's ability to maintain strict adherence to multi-layered constraints, such as caloric targets and specific dietary restrictions like veganism or gluten-free requirements.

## Evaluation Scope
* **Models Evaluated:** Gemini, GPT-4o, Claude 3.5
* **Frameworks Evaluated:** LangChain, CrewAI, Gemini API
* **Key Metrics:** Reasoning Capabilities, RAG Integration ,Performance Analysis, Cost Projection, Framework Integration

---

## Analysis & Findings

### Core Performance
During our evaluation of reasoning capabilities, RAG integration, and overall performance, we found **no significant differences** among the three frontier LLM models. All of them successfully handled the complex logic and context retrieval required for accurate meal and workout planning.

### The Decision: Gemini 1.5 Pro
The true differentiator emerged during the cost projection and architectural analysis. We have selected **Gemini 1.5 Pro** as our primary engine for the following reasons:

* **Cost Efficiency:** Since we have access to a free Pro plan for Gemini as university students, it decisively won the cost metric. This allows us to leverage top-tier reasoning capabilities with zero financial overhead for the project.
* **Architectural Simplicity:** Choosing Gemini allows us to use the **native Gemini API framework**, which is much more efficient than integrating heavier third-party options like LangChain or CrewAI. This significantly reduces architectural complexity and accelerates implementation.
* **Reliable Persistence:** Relying on this direct API approach streamlines our persistence layer. It provides a cleaner way to track the user's long-term fitness and diet progress directly in the database, ensuring historical data is permanently stored and not affected by any short-term memory buffers.

---