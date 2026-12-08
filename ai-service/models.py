
from pydantic import BaseModel, Field


class TriageRequest(BaseModel):
    complaint_text: str = Field(
        min_length=5,
        max_length=2000,
        description="The complaint submitted by a student"
    )


class TriageResponse(BaseModel):
    category: str
    priority: str
    confidence: float
    reason: str
    needs_review: bool
    failed:bool =False
    model:str
    safety_flag:bool=False
    privacy_flag:bool=False
    safety_reasons:list[str]=Field(default_factory=list)
    privacy_reasons:list[str]=Field(default_factory=list)


class DuplicateCandidate(BaseModel):
    complaint_id: int
    title: str
    description: str


class DuplicateCheckRequest(BaseModel):
    complaint_text: str = Field(
        min_length=5,
        max_length=2000
    )
    candidates: list[DuplicateCandidate] = Field(
        default_factory=list
    )


class DuplicateMatch(BaseModel):
    complaint_id: int
    title: str
    similarity: float


class DuplicateCheckResponse(BaseModel):
    duplicates: list[DuplicateMatch]
    message: str

class KnowledgeAskRequest(BaseModel):
    question: str = Field(
        min_length=5,
        max_length=2000,
        description="Student's question about college services"
    )


class KnowledgeAskResponse(BaseModel):
    answer: str
    sources: list[str]

from pydantic import BaseModel


class SummarizationRequest(BaseModel):
    complaint_text: str


class SummarizationResponse(BaseModel):
    summary: str