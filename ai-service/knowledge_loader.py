
from pathlib import Path


KNOWLEDGE_BASE_DIR = Path(__file__).parent / "knowledge_base"


def load_documents():
    documents = []

    for file_path in KNOWLEDGE_BASE_DIR.glob("*.txt"):
        content = file_path.read_text(encoding="utf-8")

        documents.append({
            "source": file_path.name,
            "content": content
        })

    return documents


def split_into_chunks(documents):
    chunks = []

    for document in documents:
        lines = document["content"].splitlines()

        current_chunk = []
        first_content_line = True

        for line in lines:
            line = line.strip()

            if not line:
                continue

            # Skip the document title
            if first_content_line:
                first_content_line = False
                continue

            # Stop before the sample-document disclaimer
            if line.startswith("NOTE"):
                break

            # Start a new chunk when a numbered heading appears
            if line[0].isdigit() and "." in line[:3]:

                if current_chunk:
                    chunks.append({
                        "source": document["source"],
                        "content": "\n".join(current_chunk)
                    })

                current_chunk = [line]

            else:
                current_chunk.append(line)

        # Save the final section
        if current_chunk:
            chunks.append({
                "source": document["source"],
                "content": "\n".join(current_chunk)
            })

    return chunks

if __name__ == "__main__":
    documents = load_documents()
    chunks = split_into_chunks(documents)

    print("Documents loaded:", len(documents))
    print("Chunks created:", len(chunks))

    for index, chunk in enumerate(chunks, start=1):
        print(f"\nChunk {index}")
        print("Source:", chunk["source"])
        print("Content:", chunk["content"])
