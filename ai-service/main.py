
from fastapi import FastAPI, HTTPException
from similarity import cosine_similarity

from models import (
    TriageRequest,
    TriageResponse,
    DuplicateCheckRequest,
    DuplicateCheckResponse,
    SummarizationRequest,
    SummarizationResponse
)
from models import (
    KnowledgeAskRequest,
    KnowledgeAskResponse
)

from rag_service import (
    create_knowledge_embeddings,
    retrieve_relevant_chunks,
    generate_rag_answer
)

from ollama_client import check_ollama_connection
from ai_service import predict_complaint
from safety_privacy import review_complaint
from embedding_service import generate_embedding
from complaint_summarizer import summarize_complaint

app = FastAPI(
    title="CampusConnect AI Service",
    description="AI-powered complaint triage and duplicate detection",
    version="1.0.0"
)


@app.get("/")
def home():
    return {
        "message": "CampusConnect AI Service is running!"
    }


@app.get("/health")
def health_check():
    return {
        "status": "healthy"
    }


@app.get("/health/ollama")
def ollama_health_check():
    return check_ollama_connection()


@app.post("/triage", response_model=TriageResponse)
def triage_complaint(request: TriageRequest):

    try:
        # Step 1: AI category and priority prediction
        result = predict_complaint(request.complaint_text)

        # Step 2: Independent safety and privacy checks
        review = review_complaint(request.complaint_text)

        # Step 3: Combine both results
        result.update(review)

        # Safety or privacy flags require human review
        if review["safety_flag"] or review["privacy_flag"]:
            result["needs_review"] = True

        return result

    except Exception as error:
        raise HTTPException(
            status_code=503,
            detail=f"AI classification failed: {str(error)}"
        )


@app.post(
    "/duplicates/check",
    response_model=DuplicateCheckResponse
)
async def check_duplicate_complaint(
    request: DuplicateCheckRequest
):
    try:
        # Generate embedding for the new complaint
        new_embedding = await generate_embedding(
            request.complaint_text
        )

        matches = []

        # Compare against existing complaints
        for candidate in request.candidates:

            candidate_text = (
                candidate.title + " " + candidate.description
            )

            candidate_embedding = await generate_embedding(
                candidate_text
            )

            score = cosine_similarity(
                new_embedding,
                candidate_embedding
            )

            # Initial similarity threshold
            if score >= 0.75:
                matches.append({
                    "complaint_id": candidate.complaint_id,
                    "title": candidate.title,
                    "similarity": round(score, 4)
                })

        # Highest similarity first
        matches.sort(
            key=lambda item: item["similarity"],
            reverse=True
        )

        return {
            "duplicates": matches[:5],
            "message": "Duplicate comparison completed."
        }

    except Exception as error:
        raise HTTPException(
            status_code=503,
            detail=f"Duplicate check failed: {str(error)}"
        )

# Store knowledge embeddings in memory
knowledge_vectors = None


@app.post(
    "/knowledge/ask",
    response_model=KnowledgeAskResponse
)
async def ask_knowledge_base(request: KnowledgeAskRequest):

    global knowledge_vectors

    try:
        # Generate document embeddings only once
        if knowledge_vectors is None:
            knowledge_vectors = await create_knowledge_embeddings()

        # Retrieve relevant knowledge
        results = await retrieve_relevant_chunks(
            request.question,
            knowledge_vectors,
            top_k=5
        )

        # Generate answer using retrieved knowledge
        answer = await generate_rag_answer(
            request.question,
            results
        )

        # Collect source document names
        sources = list({
            result["source"] for result in results
        })

        return {
            "answer": answer,
            "sources": sources
        }

    except Exception as error:
        raise HTTPException(
            status_code=503,
            detail=f"Knowledge retrieval failed: {str(error)}"
        )

@app.post(
    "/complaints/summarize",
    response_model=SummarizationResponse
)
def summarize_complaint_endpoint(
    request: SummarizationRequest
):
    try:
        summary = summarize_complaint(
            request.complaint_text
        )

        return {
            "summary": summary
        }

    except Exception as error:
        raise HTTPException(
            status_code=503,
            detail=f"Complaint summarization failed: {str(error)}"
        )