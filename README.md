# VISO TRUST MCP Server

A Model Context Protocol (MCP) server for integrating VISO TRUST API capabilities with AI assistants.

## Hosted Remote Server

VISO TRUST hosts a managed instance of this MCP server, so you don't need to build, run, or self-host anything to get started:

```
https://mcp.visotrust.com/mcp
```

Connect any MCP client to this endpoint using the **Streamable HTTP** transport and authenticate with your VISO TRUST API token. For information on how to generate an API token, see the [VISO TRUST support documentation](https://support.visotrust.com/article/olo26aapun-generateaccesstoken).

Example client configuration:
```json
{
    "mcpServers": {
        "viso-mcp": {
            "type": "streamable-http",
            "url": "https://mcp.visotrust.com/mcp",
            "headers": {
                "Authorization": "Bearer <your-api-token>"
            }
        }
    }
}
```

To test the hosted endpoint with MCP Inspector, run `npx @modelcontextprotocol/inspector`, set **Transport Type** to **Streamable HTTP**, and use the URL above.

The remainder of this document covers running the server yourself (locally or in your own infrastructure).

## Requirements

- Java 21+
- Gradle
- Docker (optional for containerized deployment)
- MCP Inspector (optional for testing)

## Configuration

### VISO TRUST API Configuration

The following properties can be configured for the VISO TRUST API:

- `visotrust.api.base-url`: The base URL for the VISO TRUST API (default: http://localhost:8080)
- `visotrust.api.token`: Your API token from the VISO TRUST platform (required)
- `visotrust.api.timeout`: API request timeout in milliseconds (default: 30000)
- `visotrust.api.connect-timeout`: API connection timeout in milliseconds (default: 5000)

For information on how to generate an API token for the `visotrust.api.token` environment variable, see the [VISO TRUST support documentation](https://support.visotrust.com/article/olo26aapun-generateaccesstoken).

### Application Profiles

This application supports Spring Boot profiles to enable different configurations for different deployment scenarios.

#### Remote Profile

The `remote` profile is designed for **remote MCP support over the Streamable HTTP transport**. This profile runs the server as a web application so it can communicate with remote clients over HTTP. (Streamable HTTP replaces the deprecated SSE transport; here it is configured in stateless mode.)

**Key differences in the remote profile:**
- Runs as a servlet web application (Tomcat) on port `3001` instead of standard I/O
- Exposes the MCP endpoint at `POST /mcp` (Streamable HTTP)
- Runs in **stateless** mode — no per-session server state, so it scales horizontally behind a load balancer with no session affinity required
- Optimized server settings for remote client connections
- Enhanced logging for distributed debugging

> **Note:** Clients connect to the single Streamable HTTP endpoint `…/mcp`. The legacy SSE endpoints (`/sse` + `/mcp/message`) are no longer served.

**How to activate the remote profile:**

When running with Java directly:
```bash
java -jar viso-mcp-server-<version>.jar --spring.profiles.active=remote
```

When running with Gradle:
```bash
./gradlew bootRun --args="--spring.profiles.active=remote"
```

When using Docker:
```bash
docker run -i --rm \
  -e VISOTRUST_API_TOKEN=<your-api-token> \
  -e SPRING_PROFILES_ACTIVE=remote \
  viso-mcp-server
```

**When to use the remote profile:**
- When deploying the MCP server to a remote server or cloud environment
- When clients will connect via Streamable HTTP rather than direct stdio
- When you need enhanced logging and monitoring for distributed deployments
- When integrating with web-based AI assistants that connect over Streamable HTTP

For local development and direct stdio communication, use the default profile (no profile specification needed).

## Installation

### Quick Install
Click one of the buttons below to install the VISO MCP Server in VS Code:

<a href="https://insiders.vscode.dev/redirect/mcp/install?name=viso-mcp&inputs=%5B%7B%22id%22%3A%22viso_baseurl%22%2C%22type%22%3A%22promptString%22%2C%22description%22%3A%22VISO%20TRUST%20API%20Base%20URL%22%2C%22default%22%3A%22https%3A%2F%2Fapp.visotrust.com%22%7D%2C%7B%22id%22%3A%22viso_token%22%2C%22type%22%3A%22promptString%22%2C%22description%22%3A%22VISO%20TRUST%20API%20Token%22%2C%22password%22%3Atrue%7D%5D&config=%7B%22command%22%3A%22docker%22%2C%22args%22%3A%5B%22run%22%2C%22-i%22%2C%22--rm%22%2C%22-e%22%2C%22VISOTRUST_API_TOKEN%22%2C%22-e%22%2C%22VISOTRUST_API_BASEURL%22%2C%22viso-mcp-server%22%5D%2C%22env%22%3A%7B%22VISOTRUST_API_BASEURL%22%3A%22%24%7Binput%3Aviso_baseurl%7D%22%2C%22VISOTRUST_API_TOKEN%22%3A%22%24%7Binput%3Aviso_token%7D%22%7D%7D" rel="nofollow"><img src="https://img.shields.io/badge/VS_Code-Install_Server-0098FF?style=flat-square&logo=visualstudiocode&logoColor=white" alt="Install with Docker in VS Code" style="max-width: 100%;"></a>
<a href="https://insiders.vscode.dev/redirect/mcp/install?name=viso-mcp&inputs=%5B%7B%22id%22%3A%22viso_baseurl%22%2C%22type%22%3A%22promptString%22%2C%22description%22%3A%22VISO%20TRUST%20API%20Base%20URL%22%2C%22default%22%3A%22https%3A%2F%2Fapp.visotrust.com%22%7D%2C%7B%22id%22%3A%22viso_token%22%2C%22type%22%3A%22promptString%22%2C%22description%22%3A%22VISO%20TRUST%20API%20Token%22%2C%22password%22%3Atrue%7D%5D&config=%7B%22command%22%3A%22docker%22%2C%22args%22%3A%5B%22run%22%2C%22-i%22%2C%22--rm%22%2C%22-e%22%2C%22VISOTRUST_API_TOKEN%22%2C%22-e%22%2C%22VISOTRUST_API_BASEURL%22%2C%22viso-mcp-server%22%5D%2C%22env%22%3A%7B%22VISOTRUST_API_BASEURL%22%3A%22%24%7Binput%3Aviso_baseurl%7D%22%2C%22VISOTRUST_API_TOKEN%22%3A%22%24%7Binput%3Aviso_token%7D%22%7D%7D&quality=insiders" rel="nofollow"><img src="https://img.shields.io/badge/VS_Code_Insiders-Install_Server-24bfa5?style=flat-square&logo=visualstudiocode&logoColor=white" alt="Install with Docker in VS Code Insiders" style="max-width: 100%;"></a>

### Manual Setup with VS Code
Add the following JSON block to your User Settings (JSON) file in VS Code. You can do this by pressing Ctrl + Shift + P and typing Preferences: Open User Settings (JSON).
```json
{
  "mcp": {
    "inputs": [
      {
        "type": "promptString",
        "id": "viso_baseurl",
        "description": "VISO TRUST API Base URL",
        "default": "https://app.visotrust.com"
      },
      {
        "type": "promptString",
        "id": "viso_token",
        "description": "VISO TRUST API Token",
        "password": true
      }
    ],
    "servers": {
      "viso-mcp": {
        "command": "docker",
        "args": [
          "run",
          "-i",
          "--rm",
          "-e",
          "VISOTRUST_API_TOKEN",
          "-e",
          "VISOTRUST_API_BASEURL",
          "visotrustai/viso-mcp-server:latest"
        ],
        "env": {
          "VISOTRUST_API_BASEURL": "${input:viso_baseurl}",
          "VISOTRUST_API_TOKEN": "${input:viso_token}"
        }
      }
    }
  }
}
```

Optionally, you can add a similar example (i.e. without the mcp key) to a file called .vscode/mcp.json in your workspace. This will allow you to share the configuration with others.
```json
{
  "inputs": [
    {
      "type": "promptString",
      "id": "viso_baseurl",
      "description": "VISO TRUST API Base URL",
      "default": "https://app.visotrust.com"
    },
    {
      "type": "promptString",
      "id": "viso_token",
      "description": "VISO TRUST API Token",
      "password": true
    }
  ],
  "servers": {
    "viso-mcp": {
      "command": "docker",
      "args": [
        "run",
        "-i",
        "--rm",
        "-e",
        "VISOTRUST_API_TOKEN",
        "-e",
        "VISOTRUST_API_BASEURL",
        "visotrustai/viso-mcp-server:latest"
      ],
      "env": {
        "VISOTRUST_API_BASEURL": "${input:viso_baseurl}",
        "VISOTRUST_API_TOKEN": "${input:viso_token}"
      }
    }
  }
}
```
### Usage with Claude Desktop and other MCP Clients
#### Docker Configuration
```json
{
    "mcpServers": {
        "viso-mcp": {
            "command": "docker",
            "args": [
                "run",
                "-i",
                "--rm",
                "-e", "VISOTRUST_API_TOKEN",
                "-e", "VISOTRUST_API_BASEURL",
                "visotrustai/viso-mcp-server:latest"
            ],
            "env": {
                "VISOTRUST_API_TOKEN": "<your-api-token>",
                "VISOTRUST_API_BASEURL": "https://app.visotrust.com"
            }
        }
    }
}
```

#### Java Configuration
```json
{
    "mcpServers": {
        "viso-mcp": {
            "command": "java",
            "args": [
                "-jar",
                "viso-mcp-server-<version>.jar",
                "--port",
                "8080",
                "--host",
                "localhost"
            ],
            "env": {
                "JAVA_TOOL_OPTIONS": "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005",
                "VISOTRUST_API_TOKEN": "<your-api-token>",
                "VISOTRUST_API_BASEURL": "https://app.visotrust.com"
            }
        }
    }
}
```
Note: The JAVA_TOOL_OPTIONS environment variable is used to set the JVM options for remote debugging. The address and port can be changed as needed.

## 💻 Development

### Docker Setup

#### Build Docker Image
```bash
docker build -t viso-mcp-server .
```

#### Run Docker Container
```bash
docker run -i --rm -e VISOTRUST_API_TOKEN=<your-api-token> viso-mcp-server
```

### Debugging

#### Install MCP Inspector
```bash
npm -g install @modelcontextprotocol/inspector
```

#### Run MCP Inspector for Testing

1. Build MCP Server Jar File
```bash
./gradlew bootJar
```

2. Run MCP Inspector
```bash
npx @modelcontextprotocol/inspector \
    -e JAVA_TOOL_OPTIONS=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=\*:5005 \
    -e VISOTRUST_API_TOKEN=<your-api-token> \
    java -jar build/libs/viso-mcp-server-<version>.jar \
    --port 8080 --host localhost
```

Replace `<version>` with the current version of the project (e.g., `1.0.0` or the version from the latest release).

### CI/CD Pipeline

This project uses GitHub Actions for continuous integration and deployment. The workflow includes the following jobs:

#### Lint

Checks code formatting using Spotless:
```bash
./gradlew spotlessCheck
```

#### Build

Builds the application and creates a JAR file:
```bash
./gradlew build
```

#### Publish

When a new release is created:
1. Updates the project version in build.gradle to match the release tag
2. Uploads the JAR file to the GitHub release with the version from the release tag
3. Builds and pushes the Docker image to Docker Hub with tags:
   - `latest`
   - The release tag (e.g., `v1.0.0`)

##### Required Secrets for Publishing

To enable Docker Hub publishing, add these secrets to your GitHub repository:
- `DOCKERHUB_USERNAME`: Your Docker Hub username
- `DOCKERHUB_TOKEN`: Your Docker Hub access token

## 🛠️ Tools

This section provides documentation for the tools exposed by the VISO MCP Server. Each tool has a specific purpose, input parameters, and output format.

### Assessments

#### `get_assessment` - Get an assessment by its ID
- id: Assessment ID (number, required)

Returns detailed information about a specific assessment.

#### `get_assessment_summary` - Get the summary for an assessment by its ID
- id: Assessment ID (number, required)
- format: `HTML` (default) or `MARKDOWN` (string, optional)

Returns the summary, its `version`, and whether it has been `edited`.

#### `update_assessment_summary` - Replace the text of a completed assessment's AI-generated summary
- id: Assessment ID (number, required)
- summary: The edited summary (string, required)
- format: `HTML` (default) or `MARKDOWN` (string, optional)
- version: The `version` from `get_assessment_summary`; the update is rejected if the summary changed since (string, optional)

Returns the updated summary in the format it was sent in.

#### `create_assessment` - Start an assessment for an existing relationship
- relationshipId: The ID of the relationship for which to create an assessment (number, required)
- recipientEmail: Email address of the assessment recipient (string, optional)
- recipientFirstName: First name of the assessment recipient (string, optional)
- recipientLastName: Last name of the assessment recipient (string, optional)
- publicDocumentUrls: URLs of public documents to include in the assessment (string[], optional)
- followupType: Type of follow-up (string enum, optional)
- followupRiskThreshold: Risk level threshold that triggers follow-up (string enum, optional)
- followupTimeline: Timeline for follow-up actions (string enum, optional)
- collectionTimeline: Timeline for vendor to complete assessment submission (string enum, optional)
- noVendorResponseAction: Action to take when the vendor does not respond (string enum, optional)
- aiProcessingOnly: Whether to only process using AI without human review (boolean, optional)
- requestedAuditTypes: Types of audits requested for this assessment (string[], optional)

Returns the created assessment details.

#### `update_assessment_expiration_date` - Update the deadline by which the vendor must submit their assessment response
- id: Assessment ID (number, required)
- expirationDate: New expiration date/time, ISO-8601 with offset; must be in the future (string, required)

Returns a confirmation message.

#### `update_assessment_followup` - Update the follow-up configuration for an assessment
- id: Assessment ID (number, required)
- followupType: Follow-up type (string enum, required)
- followupRiskThreshold: Risk threshold at or above which a follow-up assessment should be triggered (string enum, optional)
- followupTimeline: Follow-up timeline (string enum, optional)

Returns a confirmation message.

### Audit Logs

#### `get_user_audit_log_events` - Get user-scoped audit log events for your organization
- start: Start date/time of the query, ISO-8601 with offset (string, required)
- end: End date/time of the query, ISO-8601 with offset (string, required)
- eventTypes: Optional set of event types to filter (e.g. `USER_LOGGED_IN`); leave empty for all (string[], optional)

Returns a list of user audit log events, limited to 500 records.

#### `get_audit_log_events` - Get filtered audit log events (user, org, assessment, relationship and own risk advisory events)
- start: Start date/time of the query, ISO-8601 with offset (string, required)
- end: End date/time of the query, ISO-8601 with offset (string, required)
- eventTypes: Optional set of event types to filter (e.g. `ASSESSMENT_COMPLETED`, `RELATIONSHIP_CREATED`, `RISK_ADVISORY_CREATED`); leave empty for all (string[], optional)

Returns polymorphic audit log event records. Each item has at least `auditEventType` and `dateTime`. `RISK_ADVISORY_CREATED`, `RISK_ADVISORY_UPDATED` and `RISK_ADVISORY_DELETED` events, for your organization's own risk advisories, also have `riskAdvisoryId`, `title` and the `userId` and `email` of who made the change.

### Business Units

#### `get_all_business_units` - Get all business units for your organization, sorted by name

Returns each business unit's `id` (usable as a `businessUnitIds` filter in `search_relationships`) and `name` (usable as `businessUnit` in `create_user`).

### Business Cases

#### `get_all_business_cases` - Get all available business cases for your organization
No parameters required.

Returns a list of all business cases available for your organization.

### Data Types

#### `get_all_datatypes` - Get all available data types for your organization
No parameters required.

Returns a list of all data types available for your organization.

### Vendor Directory

#### `search_vendor_directory` - Look up a vendor in the VISO TRUST vendor directory by URL or domain
- urlOrDomain: The URL or domain name to search for, e.g. `example.com` (string, required)

Returns basic vendor metadata (name, homepage, description, favicon, known domains).

### Relationships

Every tool that returns a relationship includes its `riskAcceptanceStatus`, plus `riskAcceptedBy` (the user who accepted the risk) and `riskAcceptedDate`; those two are null unless `riskAcceptanceStatus` is `RISK_ACCEPTED`.

#### `get_all_relationships` - Get a list of all relationships and their assessment details
No parameters required.

Returns information about third-party vendors including their assessment status, risk levels, and contact details.

#### `get_relationship_by_id` - Get a specific relationship and its assessment details by ID
- id: Relationship ID (number, required)

Returns detailed information about a third-party vendor including assessment status, risk levels, and contact details.

#### `get_relationship_assessment_history` - Get the assessment history for a relationship
- id: Relationship ID (number, required)

Returns a list of assessments associated with the specified relationship.

#### `create_relationship` - Create a new relationship with a third-party vendor
- name: Name of the relationship/vendor (string, required)
- homepage: Homepage URL of the vendor; give it whenever the vendor has a website, and leave it out only when the third party has none (string, optional)
- businessOwnerEmail: Email address of the business owner (string, required)
- businessOwnerFirstName: First name of the business owner (string, optional)
- businessOwnerLastName: Last name of the business owner (string, optional)
- description: Description of the relationship/vendor (string, optional)
- contextTypes: List of business context types for this relationship (object[], optional)
- dataTypes: List of data types handled in this relationship (object[], optional)
- tags: List of tags to categorize this relationship (string[], optional)
- thirdPartyContact: Contact details of the third-party vendor representative (object, optional)

Returns the created relationship details.

#### `create_relationship_by_domain` - Create a new relationship using only the vendor domain
- domain: Domain of the vendor, e.g. `visotrust.com` (string, required)
- vendorName: Name of the vendor (string, required)
- product: Product offered by the vendor (string, optional)
- description: Description of the vendor relationship (string, optional)

Returns the created relationship details.

#### `update_relationship` - Update an existing relationship with a third-party vendor
- id: Relationship ID (number, required)
- name: Name of the relationship/vendor (string, optional)
- homepage: Homepage URL of the vendor (string, optional)
- description: Description of the relationship/vendor (string, optional)
- contextTypes: List of business context types (object[], optional)
- dataTypes: List of data types handled in this relationship (object[], optional)
- businessOwnerEmail: Email address of the business owner (string, optional)
- businessOwnerFirstName: First name of the business owner (string, optional)
- businessOwnerLastName: Last name of the business owner (string, optional)
- tags: List of tags (string[], optional)

Only the fields provided are changed; fields left out keep their current value. Returns the updated relationship details.

#### `search_relationships` - Search for relationships by filter criteria
Calls `POST /api/v1/relationships/search`. Every filter is optional; filters combine with AND, and values within one list filter combine with OR.
- request: Search filters (object, optional)
  - tags: Tag names, exactly as they appear in VISO TRUST (string[], optional)
  - domains: Vendor domain names, e.g. `example.com` (string[], optional)
  - name: Exact relationship name (string, optional)
  - externalId: Exact external id (string, optional)
  - statuses: Relationship statuses — `NOT_ONBOARDED`, `ONBOARDED`, `ARCHIVED` (string[], optional)
  - assessmentStatuses: Latest assessment statuses (string[], optional)
  - riskAcceptanceStatuses: `RISK_ACCEPTED`, `REVIEW_NEEDED`, `REMEDIATION_REQUESTED` (string[], optional)
  - inherentRiskLevels / residualRiskLevels: `NO_CONTEXT`, `LOW`, `MEDIUM`, `HIGH`, `EXTREME` (string[], optional)
  - minScore / maxScore: Score range, inclusive (number, optional)
  - businessUnitIds: Business unit ids from `get_all_business_units` (number[], optional)
  - businessOwnerIds / creatorIds: User ids from `get_all_users` (number[], optional)
  - createdAfter / createdBefore, onboardedAfter / onboardedBefore, recertificationAfter / recertificationBefore, assessmentCompletedAfter / assessmentCompletedBefore: ISO-8601 date-times (string, optional)
- page: Zero-based page number (number, optional, default 0)
- size: Page size (number, optional, default 100, max 500)
- sort: Sort orders as `property,asc|desc`; properties `name`, `externalId`, `score`, `createdDate`, `onboardedDate`, `recertificationDate` (string[], optional)

Returns `totalCount`, `page`, `size`, `hasMore` and the page of matching `relationships`.

#### `create_tags` - Create new tags for categorizing relationships
- tags: List of tag names to create (string[], required)

Returns a list of all tags including the newly created ones.

#### `update_third_party_contact` - Update the contact details for a third-party vendor
- relationshipId: Relationship ID (number, required)
- email: Contact email (string, required)
- firstName: Contact first name (string, required)
- lastName: Contact last name (string, required)

Returns the updated relationship details.

#### `onboard_relationship` - Onboard a relationship, optionally with approval summary and lifecycle management settings
- id: Relationship ID (number, required)
- approvalSummary: Optional approval summary recorded at onboarding (string, optional)
- lifecycleManagementUpdateRequest: Optional lifecycle management settings (object, optional)
  - artifactUpdateSettings.artifactUpdateType: Artifact update type (string enum)
  - recertificationSettings.recertificationType: Recertification type (string enum)
  - recertificationSettings.recertificationDate: Date/time of next recertification, ISO-8601 with offset (string)
  - recertificationSettings.reviewFrequency: `THREE_YEARS`, `TWO_YEARS`, `ANNUAL`, `SEMIANNUAL`, or `QUARTERLY` (string enum)

Returns the onboarded relationship details.

#### `offboard_relationship` - Offboard a relationship
- id: Relationship ID (number, required)

Returns the offboarded relationship details.

#### `accept_relationship_risk` - Accept the risk of a relationship
- id: Relationship ID (number, required)
- request: (object, optional)
  - riskReviewNote: Note explaining the decision (string, optional)
  - inherentRiskOverride / residualRiskOverride: `LOW`, `MEDIUM`, `HIGH` or `EXTREME`; give both or neither (string, optional)

Returns the updated relationship.

#### `get_relationship_detections` - Get the detections found in a relationship's evidence
- id: Relationship ID (number, required)
- detectionTypes: `NORMAL`, `SUBSERVICE`, `SHARED_RESPONSIBILITY_MODEL`, `EXCEPTION`, `CUEC`, `SUBPROCESSOR`; defaults to all but `NORMAL` (string[], optional)
- controlDomainTypes: Control domain types to include; defaults to all (string[], optional)
- assessmentId: A completed assessment of this relationship, or its in-progress latest assessment (number, optional)
- includeQuestionnaireAnswers: Include the answers behind supplemental questionnaire detections (boolean, optional)
- afterId: The previous page's `nextAfterId` (number, optional)
- size: Detections per page, 1 to 500 (number, optional, default 100)

Returns one page of detections; read on while `nextAfterId` is not null.

#### `get_relationship_nth_parties` - Get the Nth parties of a relationship
- id: Relationship ID (number, required)

Returns the organizations the relationship's vendor depends on (subservice organizations, auditors and artifact vendors found in the evidence of its active artifacts), each with `orgId`, `name` and `homepage`, ordered by name. An archived relationship returns an empty list.

#### `get_risk_advisories_by_relationship` - Get risk advisories for a relationship's vendor
- id: Relationship ID (number, required)

#### `archive_relationship` - Archive a relationship
- id: Relationship ID (number, required)

Returns the archived relationship details.

### Webhooks

#### `get_all_webhooks` - Get all webhooks
No parameters required.

Returns a list of all webhook configurations.

#### `get_webhook` - Get a webhook configuration by id
- id: Webhook ID (number, required)

Returns details of a specific webhook configuration.

#### `create_webhook_configuration` - Create a webhook configuration
- request: Webhook creation parameters (object, required)
  - url: Webhook URL (string, required)
  - secret: Webhook secret (string, required)
  - eventTypes: Types of events to trigger the webhook (string[], required)
  - serviceType: Type of service for the webhook (string, required)

Returns the created webhook configuration.

#### `update_webhook_configuration` - Update a webhook configuration
- request: Webhook update parameters (object, required)
  - id: Webhook ID (number, required)
  - url: Webhook URL (string, optional)
  - secret: Webhook secret (string, optional)
  - eventTypes: Types of events to trigger the webhook (string[], optional)
  - serviceType: Type of service for the webhook (string, optional)

Returns the updated webhook configuration.

#### `delete_webhook_configuration` - Delete a webhook configuration
- id: Webhook ID (number, required)

Deletes the specified webhook configuration.

### Intelligence Reports

#### `create_bitsight_intelligence_report` - Create a new BitSight intelligence report
- request: BitSight report parameters (object, required)
  - vendorDomain: The vendor's primary domain name (string, required)
  - reportDate: The date/time the report was generated (ISO 8601 string, required)
  - link: Optional link to the provider's UI (string, optional)
  - guid: BitSight GUID for the entity (string, required)
  - customId: Custom identifier from BitSight (string, optional)
  - name: Display name of the BitSight entity (string, optional)
  - description: Description of the BitSight entity (string, optional)
  - primaryDomain: Primary domain for the BitSight entity (string, optional)
  - ratingRange: BitSight rating range (string, optional)
  - ratingColor: BitSight rating color (string, optional)
  - confidence: Confidence level of the BitSight rating (string, optional)

Returns the created intelligence report.

#### `create_security_scorecard_intelligence_report` - Create a new SecurityScorecard intelligence report
- request: SecurityScorecard report parameters (object, required)
  - vendorDomain: The vendor's primary domain name (string, required)
  - reportDate: The date/time the report was generated (ISO 8601 string, required)
  - link: Optional link to the provider's UI (string, optional)
  - grade: SecurityScorecard letter grade (string, required)
  - domain: Domain associated with the scorecard entity (string, optional)
  - score: Numeric score from SecurityScorecard (number, optional)

Returns the created intelligence report.

#### `create_recorded_future_intelligence_report` - Create a new Recorded Future intelligence report
- request: Recorded Future report parameters (object, required)
  - vendorDomain: The vendor's primary domain name (string, required)
  - reportDate: The date/time the report was generated (ISO 8601 string, required)
  - entityType: Recorded Future entity type, e.g. `Company` (string, required)
  - entity: Recorded Future entity identifier (string, required)
  - riskScore: Numeric risk score (number, required)
  - riskLevel: Risk level label, e.g. `Critical`/`High`/`Medium`/`Low` (string, required)
  - link: Optional link to the report in the provider's UI (string, optional)
  - firstSeen: Earliest observed date for the entity, ISO 8601 (string, optional)
  - lastSeen: Most recent observed date for the entity, ISO 8601 (string, optional)
  - triggeredRuleCount: Number of Recorded Future rules that have triggered (number, optional)
  - maxRuleCount: Maximum number of Recorded Future rules evaluated (number, optional)
  - summary: Optional summary text from Recorded Future (string, optional)
  - criticalityLabel: Recorded Future criticality label for the entity (string, optional)

Returns the created intelligence report.

#### `get_intelligence_reports_by_vendor` - Get all intelligence reports for a vendor
- vendorDomain: The vendor's primary domain name (string, required)

Returns a list of intelligence reports for the specified vendor.

#### `get_intelligence_report` - Get an intelligence report by ID
- id: Report ID (UUID, required)

#### `update_bitsight_intelligence_report`, `update_security_scorecard_intelligence_report`, `update_recorded_future_intelligence_report` - Replace an existing intelligence report
- id: Report ID (UUID, required)
- request: Same fields as the matching `create_*_intelligence_report` tool. Optional fields left out are cleared.

#### `delete_intelligence_report` - Permanently delete an intelligence report
- id: Report ID (UUID, required)

#### `bulk_create_bitsight_intelligence_reports`, `bulk_create_security_scorecard_intelligence_reports`, `bulk_create_recorded_future_intelligence_reports` - Create up to 1000 intelligence reports at once
- reports: Same fields as the matching `create_*_intelligence_report` tool (object[], required)

Returns `totalCount`, the `created` report IDs, and `backgroundedCount` for reports queued to be created in the background.

#### `get_latest_intelligence_report` - Get the latest intelligence report for a vendor from a specific source
- vendorDomain: The vendor's primary domain name (string, required)
- source: Intelligence provider (string enum: `BITSIGHT`, `SECURITY_SCORECARD`, or `RECORDED_FUTURE`, required)

Returns the latest intelligence report for the specified vendor and source.

### Risk Advisories

#### `get_risk_advisories_by_vendor` - Get all risk advisories for a vendor
- vendorId: Vendor ID (number, required)

Returns security, compliance, vulnerability, legal, geopolitical, financial and operational advisories published for the vendor.

#### `get_risk_advisories_by_relationship` - Get all risk advisories for the vendor of one of your relationships
- id: Relationship ID (number, required)

Returns the same advisories as `get_risk_advisories_by_vendor`, for the relationship's vendor.

#### Your organization's own risk advisories

Your organization can create risk advisories that only it can see. They appear alongside VISO TRUST's advisories in your lists, including the two tools above, and nobody else sees them, including the organization they are about. Anyone in your organization can read them in the VISO TRUST app, but only program managers and program admins can create, update or delete them. Those are also the only roles that can create an API token for this server. A token whose owner has since become a contributor or viewer can still read them, but its changes are refused.

#### `get_own_risk_advisories` - Get the risk advisories your organization created
- search: Words to find in the title and description (string, optional)
- orgId: Only advisories about this organization (number, optional)
- page: Zero-based page number (number, optional, default 0)
- size: Advisories per page (number, optional, default 100, max 500)

Returns one page of your organization's own advisories, most recently published first: `totalCount` (all matches), `page`, `size`, `hasMore`, and `advisories`.

#### `get_own_risk_advisory` - Get one of your organization's own risk advisories
- id: Risk advisory ID (UUID, required)

Returns the advisory, or a not-found error for one your organization didn't create.

#### `create_own_risk_advisory` - Create a risk advisory only your organization can see
- request: Risk advisory parameters (object, required)
  - orgId: The organization the advisory is about: a vendor in the VISO TRUST directory, one of your own custom organizations, or one you have a relationship with (number, required). Any other organization reads as not found. It can't be changed later; to cover another organization, create a new advisory.
  - type: Kind of risk (string enum: `SECURITY`, `COMPLIANCE`, `SEC_8K`, `LEGAL`, `GEOPOLITICAL`, `FINANCIAL` or `OPERATIONAL`, required). `VULNERABILITY` advisories can't be created this way.
  - title: Short title, at most 125 characters (string, required)
  - description: What happened and why it matters, as HTML, at most 50,000 characters (string, optional). Only a safe subset of tags is kept (no scripts, images or event handlers), and the text comes back HTML-encoded, so use `<br>` or `<p>` for line breaks.
  - publishedDate: When it was published, as `YYYY-MM-DD`; not in the future (string, required)
  - material: Whether it is a material security incident; only a `SECURITY` advisory can be material (boolean, required)
  - url: The http(s) URL the information comes from, at most 2048 characters (string, required). Your organization can't have two advisories about the same organization from the same URL.
  - remediation: What to do about it, as HTML, at most 50,000 characters (string, optional), kept and returned the same way as `description`.

Returns the created advisory.

#### `update_own_risk_advisory` - Change one of your organization's own risk advisories
- id: Risk advisory ID (UUID, required)
- changes: Only the fields to change (object, required). A field left out, or given as an empty string, keeps its current value.
  - type, title, description, publishedDate, material, url, remediation: As for `create_own_risk_advisory`, all optional. Changing `type` away from `SECURITY` makes the advisory not material unless `material` is given.
  - clearDescription, clearRemediation: `true` to remove the description or remediation (boolean, optional). Giving a new value together with its clear flag is refused.

The organization an advisory is about can't change: to cover another organization, create a new advisory. The tool reads the advisory and sends the Client API's full replacement itself, so another change saved between the two is overwritten.

Returns the updated advisory.

#### `delete_own_risk_advisory` - Permanently delete one of your organization's own risk advisories
- id: Risk advisory ID (UUID, required)

Deletes the advisory with its comments and impact report. This cannot be undone.

Creating, updating and deleting them is recorded in your audit log as `RISK_ADVISORY_CREATED`, `RISK_ADVISORY_UPDATED` and `RISK_ADVISORY_DELETED`.

#### Triage and vendor responses

Your organization gives each risk advisory it can see a status: `NEEDS_EVALUATION`, `REQUESTING_VENDOR_RESPONSES`, `RESOLVED` or `NOT_RELEVANT`. Until someone picks one, an advisory is `NEEDS_EVALUATION` when it is about your organization, one of your vendors or an organization in their risk networks, and `NOT_RELEVANT` otherwise. Vendors are asked about an advisory, reminded and removed in the VISO TRUST app; these tools read where they stand and nothing here contacts a vendor.

#### `get_triaged_risk_advisories` - Get the risk advisories your organization can see, with its triage of each
- statuses: Only advisories with one of these statuses (string enum[], optional; all when left out)
- page: Zero-based page number (number, optional, default 0)
- size: Advisories per page (number, optional, default 100, max 500)

Returns one page of every advisory your organization can see, VISO TRUST's and its own, vulnerabilities included, most recently published first: `totalCount`, `page`, `size`, `hasMore`, and `advisories`. Each has the `advisory`, its `status`, `statusAutomatic` (true when nobody has picked a status), its `assignee`, and `vendorResponses`: how many vendors were `asked`, how many the request `reached` and how many `responded`, and whether one is `overdue` or past the `targetFixDate` it gave.

#### `get_risk_advisory_triage` - Get your organization's triage of one risk advisory
- id: Risk advisory ID (UUID, required)

Returns its `status`, `statusAutomatic`, `assignee` and `subscribers`.

#### `set_risk_advisory_status` - Change your organization's status for a risk advisory
- id: Risk advisory ID (UUID, required)
- status: The status to set (string enum, required)

Any advisory can be closed as `RESOLVED` or `NOT_RELEVANT`, which also closes its vendors' requests to answers and changes. To reopen a closed advisory, set `REQUESTING_VENDOR_RESPONSES` if vendors were asked about it and `NEEDS_EVALUATION` if not; the other is refused. An open advisory moves to `REQUESTING_VENDOR_RESPONSES` only when vendors are asked about it in the app, so a change from one open status to the other is refused. Only your organization's admins and the advisory's assignee can change it, going by the role the token's user has now.

Returns the triage as it stands afterwards.

#### `get_risk_advisory_vendor_responses` - Get the vendors your organization asked about a risk advisory
- id: Risk advisory ID (UUID, required)
- page: Zero-based page number (number, optional, default 0)
- size: Vendors per page (number, optional, default 100, max 500)

Returns one page of the vendors asked, in the order they were asked: `totalCount`, `page`, `size`, `hasMore`, and `vendors`. Each has its `relationshipId`, `vendorName`, `tier`, the `contact` the request went to, its `status` (`NO_RESPONSE`, `COULD_NOT_SEND`, `NOT_AFFECTED`, `AFFECTED_REMEDIATED`, `AFFECTED_REMEDIATING` or `STILL_INVESTIGATING`), `withdrawn` (its relationship was archived before it answered), `dueDate`, `overdue`, when the request was sent, viewed and last reminded, its current `answer` and its `versionCount`.

#### `get_risk_advisory_vendor_response` - Get one vendor's response to a risk advisory
- id: Risk advisory ID (UUID, required)
- relationshipId: Your organization's relationship with the vendor (number, required)

Returns the vendor's `response` as listed above, every one of its answer's `versions`, oldest first, and the `evidence` files it submitted, each an attachment on the relationship with the version it came with.

### Users

#### `get_all_users` - Get all users in your organization
- page: Results page to retrieve (number, optional; default 0)
- size: Number of records per page (number, optional; default 20)
- sort: Sorting criteria in the format: property(,asc|desc) (string, optional)

Returns a paginated list of users.

#### `get_user_by_email` - Get a user by email
- email: User's email address (string, required)

Returns the user details.

#### `create_user` - Create a new user
- request: User creation parameters (object, required)
  - email: Email address of the new user (string, required)
  - firstName: First name of the new user (string, required)
  - lastName: Last name of the new user (string, required)

Returns the created user.

## Code Formatting

This project uses [Spotless](https://github.com/diffplug/spotless) with Google Java Format for code formatting. A pre-commit hook is automatically set up to ensure consistent code style.

### Setup

After cloning the repository, the pre-commit hook will be automatically set up when you run any Gradle command.

### Manual Formatting

To manually format all files:

```bash
./gradlew spotlessApply
```

To check if files are formatted correctly:

```bash
./gradlew spotlessCheck
```

If the pre-commit hook rejects your commit due to formatting issues, simply run `./gradlew spotlessApply` to fix the formatting and then try committing again.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
