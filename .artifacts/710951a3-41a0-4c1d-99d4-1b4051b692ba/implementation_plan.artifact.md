# OBD Analysis Message Enhancement Plan

This plan aims to improve the AI Agent's analysis messages by adding vehicle information, expandability for details, and robust error handling for disconnections or AI failures.

## User Review Required

> [!NOTE]
> The expansion logic for analysis messages will show selected sensors/DTCs and the exact duration when the message is clicked.

## Proposed Changes

### [Component Name]

#### [MODIFY] [ChatMessage.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/obdapp/data/db/app/entities/ChatMessage.kt)
- Add `carName: String?` to the `ChatMessage` data class to store vehicle info.

#### [MODIFY] [AnalysisWorker.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/obdapp/data/workers/AnalysisWorker.kt)
- Fetch the current vehicle name (Make + Model) at the start of the worker.
- Store the `carName` in the `ChatMessage` when updating the message to `COMPLETED` or `FAILED`.
- Improve error handling: set status to `FAILED` if AI processing fails or if the connection is lost during the "Thinking" phase.
- Ensure `dataJob` covers the entire duration (already verified, but will ensure it cancels correctly).

#### [MODIFY] [AiAgentAdapter.kt](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/java/com/matvappstudio/obdapp/presentation/aiagent/adapter/AiAgentAdapter.kt)
- In `AgentViewHolder`, add `onClickListener` to toggle the expansion state.
- Update `bind()` logic to include the car name in the message.
- Show detailed info (PIDs list, duration) only when expanded.

#### [MODIFY] [strings.xml](file:///C:/Work/Apps/AppOBD/OBDApp/app/src/main/res/values/strings.xml)
- Add or update strings for the enhanced analysis message format, including placeholders for the vehicle name.

## Verification Plan

### Automated Tests
- N/A (Unit tests for AI Agent are not currently in scope, but I can check if existing ones need updates).

### Manual Verification
1. Start an analysis and verify that the message contains the car's make and model.
2. Click on the analysis message to expand and see the list of sensors and duration.
3. Simulate a disconnection during data collection and verify the analysis stops and shows a "Connection Lost" message.
4. Simulate an AI error (by modifying test mode) and verify it shows an AI error message.
5. Verify that data collection continues for the full selected duration (e.g., 1 minute).
