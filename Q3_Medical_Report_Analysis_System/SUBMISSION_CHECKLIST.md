# Q3 Submission Checklist — AI-Based Medical Report Analysis System

## Automated Artifacts (Ready)
- [x] Modular Java source code (`src/main/java/com/se423l/medical/`)
- [x] Sample reports in `.txt`, `.csv`, and `.json` covering Blood Test, Radiology, and Pathology (`sample-reports/`)
- [x] Class diagram in PlantUML (`docs/class-diagram.puml`) and Mermaid (`docs/class-diagram.md`)
- [x] Build & run script (`build-and-run.ps1`)
- [x] Captured console output (`docs/DEMO_OUTPUT.md`)

## Manual Screenshots to Capture
1. **Concurrent Execution Terminal Output**
   ```powershell
   cd Q3_Medical_Report_Analysis_System
   powershell -ExecutionPolicy Bypass -File .\build-and-run.ps1
   ```
   Capture the full output showing:
   - Distinct worker thread names (`med-worker-1` .. `med-worker-4`)
   - Timestamps for each report
   - All 3 categories (Blood Test, Radiology, Pathology) and categorized summary
   - Total elapsed time showing parallel speedup vs sequential estimate
2. **Class Diagram Screenshot**
   - Open `docs/class-diagram.md` in VS Code Markdown Preview (with Mermaid) or render `docs/class-diagram.puml` using PlantUML preview / https://www.plantuml.com/plantuml and capture a clean screenshot.
3. **Package Explorer Screenshot (Optional)**
   - Expand `src/main/java/com/se423l/medical/` in VS Code to highlight the modular package separation.
