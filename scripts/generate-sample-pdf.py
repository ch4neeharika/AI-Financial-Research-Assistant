#!/usr/bin/env python3
"""Generate the bundled demo PDF (no third-party libraries)."""

from pathlib import Path


def escape(text: str) -> str:
    return text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")


def page_stream(lines: list[tuple[int, int, int, str]]) -> bytes:
    commands = ["BT"]
    for size, x, y, text in lines:
        commands.append(f"/F1 {size} Tf")
        commands.append(f"1 0 0 1 {x} {y} Tm")
        commands.append(f"({escape(text)}) Tj")
    commands.append("ET")
    return "\n".join(commands).encode("latin-1")


def wrap_stream(content: bytes) -> bytes:
    return f"<< /Length {len(content)} >>\nstream\n".encode("ascii") + content + b"\nendstream"


def build_pdf() -> bytes:
    page1 = page_stream(
        [
            (20, 72, 720, "ACME CORPORATION"),
            (14, 72, 696, "FY2024 Financial Highlights  |  Demo sample  |  Not a real filing"),
            (12, 72, 650, "Acme designs industrial sensors and analytics software for mid-market"),
            (12, 72, 634, "manufacturers. This two-page memo is a synthetic document used to preview"),
            (12, 72, 618, "the research assistant document viewer."),
            (14, 72, 574, "Key results"),
            (12, 72, 546, "Revenue                          $428.6 million   (+11% YoY)"),
            (12, 72, 528, "Gross margin                     41.2%"),
            (12, 72, 510, "Operating income                 $61.4 million"),
            (12, 72, 492, "Net income                       $44.8 million"),
            (12, 72, 474, "Free cash flow                   $52.1 million"),
            (14, 72, 430, "Segment mix"),
            (12, 72, 402, "Hardware sensors                 63% of revenue"),
            (12, 72, 384, "Software and analytics           27% of revenue"),
            (12, 72, 366, "Services                         10% of revenue"),
            (11, 72, 72, "Acme Corp  |  Confidential sample  |  Page 1 of 2"),
        ]
    )
    page2 = page_stream(
        [
            (20, 72, 720, "Consolidated income statement"),
            (14, 72, 696, "Year ended December 31, 2024  (USD millions)"),
            (12, 72, 650, "Net sales                                               428.6"),
            (12, 72, 632, "Cost of sales                                           252.0"),
            (12, 72, 614, "Gross profit                                            176.6"),
            (12, 72, 580, "Research and development                                 48.2"),
            (12, 72, 562, "Selling, general and administrative                      67.0"),
            (12, 72, 544, "Operating income                                         61.4"),
            (12, 72, 510, "Interest expense, net                                     4.1"),
            (12, 72, 492, "Income before taxes                                      57.3"),
            (12, 72, 474, "Income tax expense                                       12.5"),
            (12, 72, 456, "Net income                                               44.8"),
            (14, 72, 412, "Notes"),
            (12, 72, 384, "1. North America contributed 71% of net sales."),
            (12, 72, 366, "2. Recurring software revenue grew 19% year over year."),
            (12, 72, 348, "3. Figures are illustrative and are not audited financials."),
            (11, 72, 72, "Acme Corp  |  Confidential sample  |  Page 2 of 2"),
        ]
    )

    objects: list[bytes] = [
        b"<< /Type /Catalog /Pages 2 0 R >>",
        b"<< /Type /Pages /Kids [3 0 R 4 0 R] /Count 2 >>",
        b"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 7 0 R >> >> /Contents 5 0 R >>",
        b"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 7 0 R >> >> /Contents 6 0 R >>",
        wrap_stream(page1),
        wrap_stream(page2),
        b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
    ]

    out = bytearray(b"%PDF-1.4\n")
    offsets = [0]
    for index, body in enumerate(objects, start=1):
        offsets.append(len(out))
        out.extend(f"{index} 0 obj\n".encode("ascii"))
        out.extend(body)
        out.extend(b"\nendobj\n")

    xref_start = len(out)
    out.extend(f"xref\n0 {len(objects) + 1}\n".encode("ascii"))
    out.extend(b"0000000000 65535 f \n")
    for offset in offsets[1:]:
        out.extend(f"{offset:010d} 00000 n \n".encode("ascii"))
    out.extend(
        f"trailer\n<< /Size {len(objects) + 1} /Root 1 0 R >>\nstartxref\n{xref_start}\n%%EOF\n".encode("ascii")
    )
    return bytes(out)


def main() -> None:
    repo = Path(__file__).resolve().parents[1]
    target = repo / "frontend" / "public" / "samples" / "acme-fy2024-highlights.pdf"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(build_pdf())
    print(f"Wrote {target}")


if __name__ == "__main__":
    main()
