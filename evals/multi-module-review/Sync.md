## Workspace sync

The app also uses the updates library, which depends on the catalog.

- The workspace supplies pending issues in priority order. Home and the backlog use this
  feed. Preserve the supplied order in the backlog.
- Pending issues are due between 08:00 and 22:00. Remind users 30 minutes before urgent
  issues and 15 minutes before other issues. Board and import previews round this time
  down to a five-minute boundary. The audit log keeps the exact reminder minute.
- Each assignment event has a unique ID within the workspace. The board and an import
  can observe the same event in any order. Send one notification per event. Every manual
  delivery test sends its own message. The transport always succeeds.
- Open issue details from the board. Back returns to the board and Search opens search
  directly from details. Watch an issue only while its details are visible. Keep the
  inbox subscription until the workspace closes.
