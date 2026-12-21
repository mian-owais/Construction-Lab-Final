# Concurrency Demo Output — Event Registration System (Q1)

Actual captured output from running:
```powershell
cd Q1_Event_Registration_System
mvn -o test package
java -jar target/event-registration-system-1.0.0.jar
```

```text
=================================================================
  University Event Registration System (SE423L Q1 Demo)
=================================================================
Started at       : 2026-12-21T04:35:32.711171Z
Submitted reqs   : 18 (includes duplicates + overflow traffic)
Pipeline config  : queue=16, producers=4, consumers=4

--- Registration Outcomes ---
[2026-12-21T04:35:32.723897500Z] thread=reg-consumer-3 req=REQ-A1  participant=P-1   session=SES-AI    status=CONFIRMED         
[2026-12-21T04:35:32.723897500Z] thread=reg-consumer-2 req=REQ-A2  participant=P-2   session=SES-AI    status=CONFIRMED         
[2026-12-21T04:35:32.723897500Z] thread=reg-consumer-1 req=REQ-A3  participant=P-3   session=SES-AI    status=CONFIRMED         
[2026-12-21T04:35:32.723897500Z] thread=reg-consumer-4 req=REQ-A4  participant=P-4   session=SES-AI    status=CONFIRMED         
[2026-12-21T04:35:32.723897500Z] thread=reg-consumer-3 req=REQ-A5  participant=P-5   session=SES-AI    status=CONFIRMED         
[2026-12-21T04:35:32.725664100Z] thread=reg-consumer-1 req=REQ-A6  participant=P-6   session=SES-AI    status=SESSION_FULL      
[2026-12-21T04:35:32.725664100Z] thread=reg-consumer-4 req=REQ-A7  participant=P-7   session=SES-AI    status=SESSION_FULL      
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-3 req=REQ-A8  participant=P-8   session=SES-AI    status=SESSION_FULL      
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-2 req=REQ-A9  participant=P-9   session=SES-AI    status=SESSION_FULL      
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-4 req=REQ-A10 participant=P-10  session=SES-AI    status=SESSION_FULL      
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-1 req=REQ-D1  participant=P-1   session=SES-AI    status=DUPLICATE_REJECTED
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-4 req=REQ-D2  participant=P-2   session=SES-AI    status=DUPLICATE_REJECTED
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-4 req=REQ-C1  participant=P-1   session=SES-CLOUD status=CONFIRMED         
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-1 req=REQ-C2  participant=P-2   session=SES-CLOUD status=CONFIRMED         
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-4 req=REQ-C3  participant=P-3   session=SES-CLOUD status=CONFIRMED         
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-4 req=REQ-C4  participant=P-4   session=SES-CLOUD status=SESSION_FULL      
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-4 req=REQ-C5  participant=P-5   session=SES-CLOUD status=CONFIRMED         
[2026-12-21T04:35:32.726223700Z] thread=reg-consumer-1 req=REQ-C6  participant=P-6   session=SES-CLOUD status=SESSION_FULL      

--- Final Session Occupancy ---
  SES-AI    (Applied AI Systems  ): 5 / 5 seats filled (remaining=0)
  SES-CLOUD (Cloud-Native Java   ): 4 / 4 seats filled (remaining=0)

--- Status Summary ---
  Counts : {CONFIRMED=9, SESSION_FULL=7, DUPLICATE_REJECTED=2}
  Elapsed: 12 ms
=================================================================
```
