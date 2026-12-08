
from knowledge_loader import load_documents, split_into_chunks
from embedding_service import generate_embedding
from similarity import cosine_similarity
from ollama import AsyncClient

async def create_knowledge_embeddings():

    documents = load_documents()
    chunks = split_into_chunks(documents)

    knowledge_vectors = []

    for chunk in chunks:

        embedding = await generate_embedding(chunk["content"])

        knowledge_vectors.append({
            "source": chunk["source"],
            "content": chunk["content"],
            "embedding": embedding
        })

    return knowledge_vectors

async def retrieve_relevant_chunks(query, knowledge_vectors, top_k=3):

    query_embedding = await generate_embedding(query)

    results = []

    for item in knowledge_vectors:

        score = cosine_similarity(
            query_embedding,
            item["embedding"]
        )

        results.append({
            "source": item["source"],
            "content": item["content"],
            "similarity": score
        })

    results.sort(
        key=lambda item: item["similarity"],
        reverse=True
    )
    for item in results:
        print(
            f"Source: {item['source']} | "
            f"Similarity: {item['similarity']:.4f}"
        )

    # Keep only chunks with sufficient relevance
    filtered_results = [
       item for item in results
       if item["similarity"] >= 0.60
    ]

    return filtered_results[:top_k]

async def generate_rag_answer(query, relevant_chunks):

    if not relevant_chunks:
        return (
            "I don't have enough information to answer this question. "
            "Please contact the appropriate college department."
        )
    context = "\n\n".join(
        chunk["content"] for chunk in relevant_chunks
    )

    prompt = f"""
You are a helpful college support assistant.

Answer the student's question using ONLY the information
provided in the context below.

If the answer is not available in the context,
clearly say that you do not have enough information.

Context:
{context}

Student Question:
{query}

Answer:
"""

    client = AsyncClient()

    response = await client.generate(
        model="qwen3:4b",
        prompt=prompt
    )

    return response["response"]
if __name__ == "__main__":
    import asyncio

    async def test_rag():

        vectors = await create_knowledge_embeddings()

        query = "Students cannot connect to hostel internet. What should they do?"
        results = await retrieve_relevant_chunks(
            query,
            vectors,
            top_k=5
        )
        answer = await generate_rag_answer(
            query,
            results
        )

        print("\nGenerated Answer:\n")
        print(answer)

        print("\nUser Query:", query)
        print("\nTop 3 Relevant Knowledge Chunks:\n")

        for index, result in enumerate(results, start=1):

            print(f"Result {index}")
            print("Source:", result["source"])
            print("Similarity:", round(result["similarity"], 4))
            print("Content:", result["content"])
            print("-" * 50)

    asyncio.run(test_rag())

