
import httpx

from config import (
    OLLAMA_BASE_URL,
    OLLAMA_EMBEDDING_MODEL
)


async def generate_embedding(text: str) -> list[float]:
    """
    Convert complaint text into a numerical embedding
    using the Ollama embedding model.
    """

    url = f"{OLLAMA_BASE_URL}/api/embed"

    payload = {
        "model": OLLAMA_EMBEDDING_MODEL,
        "input": text
    }

    async with httpx.AsyncClient(timeout=60.0) as client:
        response = await client.post(url, json=payload)
        response.raise_for_status()

        data = response.json()

    embeddings = data.get("embeddings")

    if not embeddings or not embeddings[0]:
        raise ValueError("Ollama returned an empty embedding.")

    return embeddings[0]
