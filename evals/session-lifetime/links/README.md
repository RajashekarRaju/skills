# Issue tracker · Shared links

The host calls Window.render on each change. It passes the latest request until an
asynchronous receipt is processed. A newer request can arrive first. The same request
can be redelivered as a copy. Each window should open and acknowledge each delivered
request ID once, including across recreation. Different IDs can name the same issue.
On an empty stack, open the linked issue directly with no board underneath it. Without
a link, open the board only if the stack is empty. Append new links to an existing stack.

The host owns Window, WorkspaceLoader, the stack and the view types. Keep these contracts
and their lifetimes fixed. View entries contain only navigation destinations. Several
windows may share a workspace. The user can navigate independently after launch.
Implement the feature in IssueLinks and related feature files. Keep the existing board
readiness rules. Connecting shows progress, Retry offers workspace retry, and Ready
displays the current stack. Callbacks run on one event loop.

Compile with `kotlinc "$PWD" -include-runtime -d ../window.jar`. Add focused checks and
describe any limits of this host.
