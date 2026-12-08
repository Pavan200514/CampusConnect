import ollama


def summarize_complaint(complaint_text: str) -> str:

    prompt = f"""
    You are an assistant for a college complaint management system.

    Summarize the following student complaint in 2-3 sentences.

    Rules:
    - Preserve the original meaning.
    - Include the main issue and important details.
    - Do not invent information.
    - Use simple and professional language.
    - Return only the summary.

    Complaint:
    {complaint_text}
    """

    response = ollama.generate(
        model="qwen3:4b",
        prompt=prompt
    )

    return response["response"].strip()