# Issue tracker · Project board

The app consumes the catalog library on one event thread. Run `sh check.sh`.

- Each user can pin one issue per project. A refused save can be retried. A successful
  save fills that user's slot. Each project has its own ProjectPins instance.
- When a user selects an issue, clear the description and show only the latest selection's
  result. Responses can arrive in any order.
- Home shows the earliest pending deadline today, or No issues. Due times are distinct
  minutes after midnight. The board groups the same issues by project.
- Issue keys use an uppercase project code and a positive number, such as APP-42.
  Inputs may contain outer spaces and mixed-case ASCII letters. Only public issues
  allow a share link such as /issues/APP-42. Internal mentions link to the same issue
  with #comments appended. Activity events have separate paths such as /events/42.
- Selected and available filters are tabs. Only unselected tabs have an activation action.
  The accessibility service reads the supplied role, label and selection.
- Unknown integration codes display as Other.
