
import re


# Physical safety and personal safety risk patterns
SAFETY_PATTERNS = {
    "fire_or_smoke": r"\b(fire|smoke|burning smell|flames)\b",
    "gas_leak": r"\b(gas leak|gas leakage|gas smell)\b",
    "electrical_hazard": r"\b(sparks|electric shock|exposed wires|live wire)\b",
    "injury": r"\b(injured|injury|bleeding|unconscious)\b",
    "brake_failure": r"\b(brake failure|brakes not working|brake malfunction)\b",
    "threat": r"\b(threatened|threatening messages|death threat)\b",
    "harassment": r"\b(harassment|being harassed|sexually harassed)\b",
    "stalking": r"\b(stalking|being followed|someone is following me)\b",
    "physical_assault": r"\b(physical assault|attacked me|hit me)\b",
}


# Privacy patterns: Indian phone numbers, email addresses,
# and labelled identity/student ID numbers.
PHONE_PATTERN = re.compile(
    r"(?<!\d)(?:\+91[\s-]?)?[6-9]\d{9}(?!\d)"
)

EMAIL_PATTERN = re.compile(
    r"\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b"
)

ID_PATTERN = re.compile(
    r"\b(?:student\s*id|aadhaar|aadhar|id\s*number)"
    r"\s*(?:is|:|#|-)?\s*[A-Za-z0-9-]{4,}\b",
    re.IGNORECASE
)


def detect_safety_risks(text: str) -> list[str]:
    reasons = []

    for risk_name, pattern in SAFETY_PATTERNS.items():
        if re.search(pattern, text, re.IGNORECASE):
            reasons.append(risk_name)

    return reasons


def detect_privacy_risks(text: str) -> list[str]:
    reasons = []

    if PHONE_PATTERN.search(text):
        reasons.append("phone_number_detected")

    if EMAIL_PATTERN.search(text):
        reasons.append("email_address_detected")

    if ID_PATTERN.search(text):
        reasons.append("identity_number_detected")

    return reasons


def review_complaint(text: str) -> dict:
    safety_reasons = detect_safety_risks(text)
    privacy_reasons = detect_privacy_risks(text)

    return {
        "safety_flag": bool(safety_reasons),
        "privacy_flag": bool(privacy_reasons),
        "safety_reasons": safety_reasons,
        "privacy_reasons": privacy_reasons,
    }
