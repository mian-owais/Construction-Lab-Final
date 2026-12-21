# Demo Output — AI-Based Medical Report Analysis System (Q3)

Actual captured output from running:
```powershell
cd Q3_Medical_Report_Analysis_System
powershell -ExecutionPolicy Bypass -File .\build-and-run.ps1
```

```text
Compiling 20 Java source files...
Running AI-Based Medical Report Analysis System...
=================================================================
  AI-Based Medical Report Analysis System (SE423L Q3 Demo)
=================================================================
Started at   : 2026-12-21T04:30:12.451793Z
Reports dir  : C:\Users\Cyber Lab\Desktop\2023316\Q3_Medical_Report_Analysis_System\sample-reports
Files queued : 9
Thread pool  : 4 worker threads

--- Concurrent Processing Timeline ---
[2026-12-21T04:30:12.690089Z] thread=med-worker-1 report=BLD-101    patient=P-201   category=BLOOD_TEST       severity=NORMAL   (165 ms)
  File    : 01_blood_normal.txt
  Summary : Blood test (TXT) yielded 3 finding(s); highest severity=NORMAL.
    - [NORMAL] Hemoglobin: 14.2 g/dL (within normal range)
    - [NORMAL] WBC Count: 6.8 x10^9/L (within normal range)
    - [NORMAL] Fasting Glucose: 92.0 mg/dL (normal)

[2026-12-21T04:30:12.690089Z] thread=med-worker-2 report=BLD-102    patient=P-202   category=BLOOD_TEST       severity=CRITICAL (165 ms)
  File    : 02_blood_critical.csv
  Summary : Blood test (CSV) yielded 3 finding(s); highest severity=CRITICAL.
    - [CRITICAL] Hemoglobin: 9.1 g/dL (severely low)
    - [CRITICAL] WBC Count: 16.4 x10^9/L (critical deviation)
    - [CRITICAL] Fasting Glucose: 215.0 mg/dL (urgent review)

[2026-12-21T04:30:12.690089Z] thread=med-worker-3 report=BLD-103    patient=P-203   category=BLOOD_TEST       severity=WARNING  (165 ms)
  File    : 03_blood_warning.json
  Summary : Blood test (JSON) yielded 3 finding(s); highest severity=WARNING.
    - [WARNING] Hemoglobin: 11.4 g/dL (outside 12.0-17.5)
    - [NORMAL] WBC Count: 10.2 x10^9/L (within normal range)
    - [WARNING] Fasting Glucose: 138.0 mg/dL (abnormal)

[2026-12-21T04:30:12.690089Z] thread=med-worker-4 report=RAD-201    patient=P-204   category=RADIOLOGY        severity=NORMAL   (165 ms)
  File    : 04_radiology_normal.txt
  Summary : Radiology report (Chest X-Ray, TXT) evaluated; highest severity=NORMAL.
    - [NORMAL] Modality: Chest X-Ray
    - [NORMAL] Impression: Clear lung fields with no pleural effusion or acute abnormality.

[2026-12-21T04:30:12.846507300Z] thread=med-worker-1 report=PTH-301    patient=P-207   category=PATHOLOGY        severity=NORMAL   (150 ms)
  File    : 07_pathology_normal.txt
  Summary : Pathology report (Colon Biopsy, TXT) classified; highest severity=NORMAL.
    - [NORMAL] Specimen: Colon Biopsy
    - [NORMAL] Pathology Classification: Benign hyperplastic polyp; no evidence of dysplasia or malignancy.

[2026-12-21T04:30:12.857689300Z] thread=med-worker-4 report=PTH-302    patient=P-208   category=PATHOLOGY        severity=CRITICAL (161 ms)
  File    : 08_pathology_critical.json
  Summary : Pathology report (Breast Core Biopsy, JSON) classified; highest severity=CRITICAL.
    - [NORMAL] Specimen: Breast Core Biopsy
    - [CRITICAL] Pathology Classification: Invasive ductal carcinoma, high-grade histological features present.

[2026-12-21T04:30:12.857689300Z] thread=med-worker-2 report=RAD-202    patient=P-205   category=RADIOLOGY        severity=CRITICAL (161 ms)
  File    : 05_radiology_critical.json
  Summary : Radiology report (CT Head, JSON) evaluated; highest severity=CRITICAL.
    - [NORMAL] Modality: CT Head
    - [CRITICAL] Acute Finding: Acute intracranial hemorrhage detected; urgent neurosurgical review recommended.

[2026-12-21T04:30:12.857689300Z] thread=med-worker-3 report=RAD-203    patient=P-206   category=RADIOLOGY        severity=WARNING  (160 ms)
  File    : 06_radiology_warning.csv
  Summary : Radiology report (Chest CT, CSV) evaluated; highest severity=WARNING.
    - [NORMAL] Modality: Chest CT
    - [WARNING] Follow-Up Finding: Small 4mm pulmonary nodule observed; schedule follow-up scan in 6 months.

[2026-12-21T04:30:13.010628Z] thread=med-worker-1 report=PTH-303    patient=P-209   category=PATHOLOGY        severity=WARNING  (163 ms)
  File    : 09_pathology_warning.csv
  Summary : Pathology report (Thyroid FNA, CSV) classified; highest severity=WARNING.
    - [NORMAL] Specimen: Thyroid FNA
    - [WARNING] Pathology Classification: Mild cellular atypia with background chronic inflammation.

--- Categorized Result Summary ---
  Blood Test (3): [BLD-101, BLD-102, BLD-103]
  Radiology Report (3): [RAD-201, RAD-202, RAD-203]
  Pathology Report (3): [PTH-301, PTH-302, PTH-303]

-----------------------------------------------------------------
Completed 9 report(s) in 549 ms (parallel speedup vs ~1350 ms sequential).
Severity breakdown: {WARNING=3, CRITICAL=3, NORMAL=3}
=================================================================
```
