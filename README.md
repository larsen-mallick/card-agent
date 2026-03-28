---                                                                                                                                                                      
  Query Processing Flow                                                                                                                                                    
                                                                                                                                                                           
  The application is a Spring Boot + LangGraph4j agent that runs a 3-node pipeline for every request. Here's the complete flow for your call:                              
                                                                                                                                                                           
  POST /agent/query?cardNo=123&userRequest=Explain my credit utilisation...                                                                                              
                                                                                                                                                                           
  1. AgentController — Entry Point                                                                                                                                       
                                                                                                                                                                           
  - Receives cardNo and userRequest as query params                                                                                                                        
  - Initializes graph state with {userMessage, cardNo} and invokes the compiled LangGraph4j graph
                                                                                                                                                                           
  ---                                                                                                                                                                    
  2. IntakeNode — Intent Classification (LLM Call #1)                                                                                                                      
                                                                                                                                                                           
  - Sends the userRequest to GPT-4o (temp=0.0) with a classification prompt
  - Classifies into one of 5 intents: CREDIT_EXPLANATION, BALANCE_QUERY, TRANSACTION_REVIEW, PAYMENT_INFO, GENERAL                                                         
  - Your request → classified as CREDIT_EXPLANATION                                                                                                                        
  - Updates state with intent = "CREDIT_EXPLANATION"                                                                                                                       
                                                                                                                                                                           
  ---                                                                                                                                                                      
  3. AnalystNode — Data Fetching (No LLM)                                                                                                                                
                                                                                                                                                                           
  - Reads the intent from state and makes targeted REST calls to a backend service at http://localhost:8080/card-details
  - Always fetches:                                                                                                                                                        
    - /{cardNo}/health — account health snapshot                                                                                                                         
    - /{cardNo}/next-best-action — recommended action                                                                                                                      
  - For CREDIT_EXPLANATION, additionally fetches:                                                                                                                        
    - /{cardNo}/limits — credit limit data                                                                                                                                 
    - /{cardNo}/balance — current balance                                                                                                                                
  - Stores all results in a facts map in state                                                                                                                             
                                                                                                                                                                         
  ---                                                                                                                                                                      
  4. ResponseNode — Answer Generation (LLM Call #2)                                                                                                                      
                                                                                                                                                                           
  - Passes the userMessage, intent, and all gathered facts to GPT-4o
  - Prompted to respond in 2-5 sentences, plain English, referencing specific numbers from facts, no fabrication                                                           
  - The balance ($18,000), available credit ($32,000), and 36% utilization in your response came directly from the data fetched in step 3                                  
  - Returns finalAnswer to the controller, which sends it as HTTP 200 plain text                                                                                           
                                                                                                                                                                           
  ---                                                                                                                                                                      
  Graph Structure                                                                                                                                                          
                                                                                                                                                                         
  START → [IntakeNode] → [AnalystNode] → [ResponseNode] → END
                                                                                                                                                                           
  All nodes are async and share a single CardSupportState object that accumulates data across the pipeline.

  To visualize the graph:
  
  curl http://localhost:8080/agent/graph

  Then paste the output into https://mermaid.live to render the diagram.
                                                                                                                                                                           




