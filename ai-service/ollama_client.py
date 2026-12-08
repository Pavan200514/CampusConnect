
import httpx

from config import OLLAMA_BASE_URL, OLLAMA_MODEL


def check_ollama_connection():
    try:
        response = httpx.get(
            f"{OLLAMA_BASE_URL}/api/tags",
            timeout=10.0
        )

        response.raise_for_status()

        models = response.json().get("models", [])

        available_models = [
            model["name"] for model in models
        ]

        return {
            "connected": True,
            "configured_model": OLLAMA_MODEL,
            "model_available": any(
                model == OLLAMA_MODEL
                or model.startswith(OLLAMA_MODEL + ":")
                for model in available_models
            ),
            "available_models": available_models
        }

    except httpx.HTTPError as error:
        return {
            "connected": False,
            "error": str(error)
        }
