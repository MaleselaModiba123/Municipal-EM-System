# Seven-minute presentation script

Target delivery: 7:00, including short pauses and slide transitions. Rehearse with a timer and use the end-time cues. Research methods are proposed unless independently completed. Demonstration data does not constitute fieldwork.

## 1. Introduction — 0:00–0:20 (20 seconds)

Good day. I am Malesela Modiba, and my project is the development of a real-time electricity usage monitoring system using IoT and AI. I will explain the research proposal, show the software foundation already developed, and outline the next steps towards municipal grid monitoring.

## 2. The problem — 0:20–1:05 (45 seconds)

The problem is unreliable electricity distribution within South African municipalities. The proposal identifies ageing infrastructure, faulty equipment, theft, vandalism and illegal connections as contributing challenges. These disruptions affect residents' daily activities and interrupt business operations. The proposal cites Mabunda and colleagues' study of SMEs in Collins Chabane, reporting an average daily revenue loss of 61 percent during loadshedding. That is a finding from that particular study, rather than a national estimate. My project responds to the need for better visibility of electricity consumption and, ultimately, distribution equipment so municipal staff can investigate problems earlier.

## 3. Aim and objectives — 1:05–1:40 (35 seconds)

The aim is to develop an electricity usage monitoring system using IoT and AI to support more reliable municipal distribution. There are three objectives. First, examine how municipalities currently monitor and manage distribution. Second, explore how existing IoT and AI technologies can support that work. Third, use those findings to guide the prototype. The intended contribution is therefore both an understanding of the municipal context and a software artefact that addresses identified requirements.

## 4. Research questions — 1:40–2:10 (30 seconds)

The questions connect those objectives to the research activities. The first asks how municipalities currently monitor distribution. The second asks how IoT and AI can support electricity monitoring and management. The third asks how the answers can inform a working system. Together, these questions keep the technology linked to municipal needs. The methods shown here are the proposed research plan, rather than completed fieldwork results.

## 5. Research methodology — 2:10–2:45 (35 seconds)

The proposal adopts an abductive approach, moving between observations, explanations and design decisions. Mixed methods combine qualitative understanding with quantitative evidence. The design is an embedded case study of one South African municipality, with households and municipal departments as units of analysis. Selection criteria include buying electricity from Eskom for resale, an existing smart-meter rollout, and households across income groups. This allows the research to examine both operational practices and consumer experiences in context.

## 6. Data collection and analysis — 2:45–3:25 (40 seconds)

The qualitative strand proposes interviews with relevant municipal employees and analysis of documents about IoT and AI. Thematic analysis will identify recurring needs and challenges. The quantitative strand proposes questionnaires and structured observations involving households and municipal staff, analysed through descriptive statistics. Triangulation will compare evidence across these sources. Participation requires appropriate consent and protection of personal information. The current demonstration accounts are synthetic software fixtures. They are separate from the participants and evidence needed to answer the research questions.

## 7. Current prototype — 3:25–4:25 (60 seconds)

The working prototype currently has two portals. Residents can inspect their consumption history, review alerts and manage their meter-link requests. Municipal staff can view area consumption, search meter inventory, approve assignments and review operational alerts and audit history. The application uses React for the interface, Spring Boot for the backend and MySQL for storage. A meter remains inactive until assignment to a resident activates it, and releasing an available meter makes it inactive again. Faulty and retired meters remain blocked. The screenshots show the implemented software using local demonstration data. This establishes the account, measurement and workflow foundation, while IoT streaming and trained AI remain future implementation work.

## 8. Current scope and limitations — 4:25–5:00 (35 seconds)

The current prototype monitors household meters and stored consumption. It does not yet represent the connected municipal grid or automatically diagnose broken cables. Hardware is unavailable, and the backend currently accepts daily cumulative readings. The initial development step is therefore a clearly labelled telemetry simulator with timestamped ingestion. The proposal limits the prototype to consumption patterns, anomalies and demand insights. Equipment health and predictive maintenance extend that scope and need agreement with the supervisor before inclusion as research deliverables.

## 9. Future implementation — 5:00–6:00 (60 seconds)

The future implementation has four stages. First, represent substations, feeders, cables and transformers with their electrical connections. This enables staff to trace affected downstream customers. Second, connect timestamped telemetry, initially through a simulator and later through authorised sensors or municipal systems. Third, evaluate anomaly detection and demand forecasting within the proposal's scope. A further extension would assess transformer condition using loading, temperature, inspections and maintenance history. Fourth, connect warnings to inspection and maintenance work orders, so staff can act on them. A manageable demonstration would use one feeder and a small set of assets. Any simulated fault or deterioration must remain identifiable as simulated, and predictions would support staff review rather than claim an exact equipment failure date.

## 10. Learnings — 6:00–6:40 (40 seconds)

Four lessons have emerged from developing the prototype. First, residents and municipal staff need different workflows and access controls. Second, measurement meaning matters: interval consumption, cumulative counters and missing readings must remain distinct. Third, reliable state changes require database rules as well as interface controls. The assignment lifecycle is one example. Finally, useful AI depends on suitable data and evaluation. A high-usage threshold is a rule, and a stale reading is a freshness warning. Neither establishes a learned prediction or confirms a physical grid fault.

## 11. Contribution and next step — 6:40–7:00 (20 seconds)

The current contribution is a working software foundation for resident and municipal electricity monitoring. The next step is to connect suitable telemetry and evaluate the proposal's AI functions. The longer-term vision is earlier equipment intervention and maintenance planning across the distribution network. Thank you.

