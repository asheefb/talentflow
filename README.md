    Java Entity
        |
        v
    Design database changes
        |
        v
    Create Flyway SQL migration
        |
        v
    Flyway updates MySQL
        |
        v
    Hibernate validates mappings

## Auth Module
### 1. Login Flow

        Client
          |
          v
    POST /api/auth/login
          |
          v
    Validate Credentials
          |
          v
    Generate Session ID
          |
          v
    Generate Access Token
       (15 minutes)
          |
          v
    Generate Refresh Token
       (7 days)
          |
          v
    Hash Refresh Token
          |
          v
       Store in Redis
          |
          v
    Return Tokens to Client

### 2. Normal API request
    Client
        |
        v
    Protected API
        |
        v
    JWT Filter
        |
        v
    Validate Signature & Expiration
        |
        v
    Allow Request

### 3. Refresh token flow
    POST /api/auth/refresh

Backend:
1. Receives refresh token.
2. Receives or identifies its session.
3. Calculates the hash of the presented refresh token.
4. Finds the corresponding Redis session.
5. Compares the stored hash with the presented token's hash.
6. If valid, generates a new access token.
7. Generates a new refresh token.
8. Replaces the stored refresh token hash.
9. Resets Redis TTL to 7 days.
10. Returns the new tokens.


    Old Access Token → Expired

    Old Refresh Token
        |
        v
    Validate in Redis
        |
        v
    Generate New Tokens
        |
        v
    Replace Refresh Token Hash
        |
        v
    Reset TTL to 7 Days
        |
        v
    Return New Tokens

### 4. Logout current device
    POST /api/auth/logout
Backend:
- Identifies the current session.
- Deletes its Redis session key.
- Removes its session ID from the user's session Set.

Other devices remain logged in.

### 5. Logout all devices
    POST /api/auth/logout-all

Backend:
- Identifies the user.
- Retrieves all session IDs from the user's Set.
- Deletes all corresponding session keys.
- Deletes the user's session Set.
  All refresh sessions are revoked.


Redis

    talentflow:refresh:{hashedToken}
            |
            | Returns userId:sessionId
            v
    talentflow:session:{userId}:{sessionId}
            |
            | Contains session details
            v
    Validate refreshTokenHash



## Employee Module
            HR LOGIN
                |
                v
         Create Job Draft
                |
                v
       Enter Basic Job Details
                |
                v
          AI Integration
                |
                v
     Generate / Suggest:
       - Job Description
       - Roles & Responsibilities
       - Required Skills
       - Preferred Skills
       - Experience Requirements
                |
                v
          HR Reviews JD
                |
                v
          Save Job Draft
                |
                v
         Publish Job Opening
                |
                v
       Public Job Portal
                |
                v
       Candidates Apply
                |
                v
       Resume Upload (S3)
                |
                v
       Resume Parsing
                |
                v
       AI Candidate Matching
                |
                v
       Candidate Ranking
                |
                v
       HR Shortlisting
                |
                v
       Interview Management
                |
                v
       Candidate Selection
                |
                v
          Offer Management
                |
                v
       Employee Onboarding

## AI Module
                  HR FRONTEND
                       |
                 Generate JD
                       |
                       v
                Spring Security
                       |
                 Authentication
                       |
                 Authorization
                       |
                       v
                Job Controller
                       |
                       v
                Job Service
                       |
               Fetch JD from DB
                       |
              Validate HR Input
                       |
                       v
                 AI Service
                       |
              Create AI Task
                       |
                 Prepare Prompt
                       |
                       v
                 Gemini Client
                       |
                  HTTP POST
                       |
                       v
                   GEMINI
                       |
                 HTTP Response
                       |
              Check HTTP Status
                       |
              Check Finish Reason
                       |
              Extract Generated JSON
                       |
                 Jackson
                       |
                DTO Validation
                       |
              Business Validation
                       |
                       v
               Persist Results
                       |
              Track Token Usage
                       |
              Mark Task SUCCESS
                       |
                       v
              Return Suggestions
                       |
                       v
                  HR FRONTEND
                       |
             Review Each Section
                       |
              Approve Selected Data
                       |
                       v
             Update Job Master Data


###
    GeminiProperties
        |
        v
    GeminiRestClientConfig
        |
        | Creates and configures
        v
    RestClient Bean
        |
        v
    GeminiApiClient
        |
        v
    Gemini API


###
                 HR / React UI
                       |
                       | Job ID + User Message
                       v
                  AiController
                       |
                       v
                    AiService
                       |
              Authenticate HR
                       |
              Authorize Job Access
                       |
                       v
              Fetch Job Information
                       |
             +---------+----------+
             |         |          |
           Role    Department   Experience
             |         |          |
             +---------+----------+
                       |
                  Job Skills
                       |
                       v
                Input Normalizer
                       |
              Validate HR Instructions
                       |
                       v
                 Prompt Builder
                       |
              +--------+--------+
              |                 |
          System Prompt      User Prompt
              |                 |
              +--------+--------+
                       |
                       v
                 Gemini API
                       |
                       v
               Parse AI Response
                       |
               Validate JSON/Data
                       |
                       v
               Map to TalentFlow DTO
                       |
                       v
                  React UI
                       |
                       v
                HR Reviews Results
                       |
                HR Edits / Approves
                       |
                       v
                 Save Approved JD