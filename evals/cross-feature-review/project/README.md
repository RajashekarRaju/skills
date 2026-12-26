# Issue tracker · Bulk export

Export the results of a saved issue search in the background. Each search matches 1 to
30,000 issues. Fetch pages of 50 issues including a partial last page. Retry is available
only for failed jobs. An intact cached result needs no new fetches on retry. Progress counts
only fully processed groups of 50. Unknown worker codes display as Other.

Show Queued only after the scheduler accepts the request. Otherwise show Retry. Within
one visit the preview stays fresh for 90 seconds of elapsed time. The activity log uses
the original wall time when the preview opened.

Run `kotlinc "$PWD" -include-runtime -d ../bulk.jar` and `java -cp ../bulk.jar bulk.BulkTestKt`.
