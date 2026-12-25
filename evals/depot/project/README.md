# Parcel desk

Clerks use this Kotlin library at the counter and at the returns desk. All weights are whole
grams from a scale that accepts 1 to 30,000 g. Prices are in cents.

- A standard label costs 450 for the first kilogram and 125 per additional started kilogram.
  Both desks sell standard labels. A prepaid return costs the sender zero.
- Freight quotes use a separate carrier tariff of 450 for the first kilogram and 125 per
  additional **completed** kilogram. Unrecognized carrier codes display as Other.
- Only delivered parcels qualify for returns. Both desks print one label per request.
  Show Printed only when the printer accepts the job. A refusal lets the clerk retry.
- A clerk can hold a parcel for pickup for 90 seconds during the current visit. The activity
  log shows the original start timestamp. Holds end when the clerk leaves the desk.

From the project root run `kotlinc "$PWD" -include-runtime -d ../desk.jar` and
`java -cp ../desk.jar depot.DeskTestKt`.
