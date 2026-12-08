
import csv
import httpx
from pathlib import Path
from collections import Counter

# Dataset location
DATASET_PATH = (
    Path(__file__).resolve().parent.parent
    / "ai-dataset"
    / "complaints.csv"
)

API_URL = "http://127.0.0.1:8000/triage"

def evaluate():
    # Read development dataset only
    with open(DATASET_PATH, "r", encoding="utf-8-sig") as file:
        non_empty_lines = (line for line in file if line.strip())
        reader = csv.DictReader(non_empty_lines)

        complaints = [
            row for row in reader
            if row["split"].strip().lower() == "test"
    ]

    total = len(complaints)

    if total == 0:
        print("No development complaints found!")
        return

    category_correct = 0
    priority_correct = 0
    both_correct = 0
    failed_count = 0
    review_count = 0

    category_errors = []
    priority_errors = []
    results=[]

    print(f"\nEvaluating {total} development complaints...\n")

    for index, row in enumerate(complaints, start=1):
        text = row["complaint_text"]
        expected_category = row["category"].strip().upper()
        expected_priority = row["priority"].strip().upper()

        try:
            response = httpx.post(
                API_URL,
                json={"complaint_text": text},
                timeout=180.0
            )
            response.raise_for_status()
            result = response.json()

            predicted_category = result["category"]
            predicted_priority = result["priority"]

            results.append({
                "expected_priority": expected_priority,
                "pred_priority": predicted_priority,
                "confidence": result["confidence"]
            })

            if result["failed"]:
                failed_count += 1

            if result["needs_review"]:
                review_count += 1

            category_match = (
                predicted_category == expected_category
            )

            priority_match = (
                predicted_priority == expected_priority
            )

            if category_match:
                category_correct += 1
            else:
                category_errors.append({
                    "text": text,
                    "expected": expected_category,
                    "predicted": predicted_category
                })

            if priority_match:
                priority_correct += 1
            else:
                priority_errors.append({
                    "text": text,
                    "expected": expected_priority,
                    "predicted": predicted_priority
                })

            if category_match and priority_match:
                both_correct += 1

            print(
                f"[{index}/{total}] "
                f"Category: {predicted_category} | "
                f"Priority: {predicted_priority}"
            )

        except Exception as error:
            failed_count += 1
            print(f"[{index}/{total}] ERROR: {error}")

    print("\n========== EVALUATION RESULTS ==========")

    print(
        f"Category accuracy: "
        f"{category_correct}/{total} "
        f"({category_correct / total * 100:.2f}%)"
    )

    print(
        f"Priority accuracy: "
        f"{priority_correct}/{total} "
        f"({priority_correct / total * 100:.2f}%)"
    )

    print(
        f"Both correct: "
        f"{both_correct}/{total} "
        f"({both_correct / total * 100:.2f}%)"
    )

    print(f"AI failures: {failed_count}")
    print(f"Needs human review: {review_count}")

    print("\n========== CATEGORY ERRORS ==========")

    if not category_errors:
        print("No category errors!")
    else:
        for error in category_errors:
            print(f"\nComplaint: {error['text']}")
            print(f"Expected: {error['expected']}")
            print(f"Predicted: {error['predicted']}")

    print("\n======================================")

    print("\n========== PRIORITY ERRORS ==========")

    if not priority_errors:
        print("No priority errors!")
    else:
        for error in priority_errors:
            print(f"\nComplaint: {error['text']}")
            print(f"Expected: {error['expected']}")
            print(f"Predicted: {error['predicted']}")
    print("\n======================================")



    # HIGH priority recall
    high = [
        r for r in results
        if r["expected_priority"] == "HIGH"
    ]

    caught = sum(
        r["pred_priority"] == "HIGH"
        for r in high
    )

    if high:
        print(f"HIGH recall: {caught}/{len(high)} = {caught / len(high):.2%}")
    else:
        print("HIGH recall: No HIGH priority examples")

    # Confidence comparison
    right = [
        r["confidence"]
        for r in results
        if r["pred_priority"] == r["expected_priority"]
    ]

    wrong = [
        r["confidence"]
        for r in results
        if r["pred_priority"] != r["expected_priority"]
    ]

    if right:
        print(f"Average confidence (correct): {sum(right) / len(right):.3f}")

    if wrong:
        print(f"Average confidence (incorrect): {sum(wrong) / len(wrong):.3f}")


if __name__ == "__main__":
    evaluate()
