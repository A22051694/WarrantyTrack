WarrantyTrack — MVP Plan

Project snapshot:

- Bottom navigation app with three fragments: `productFragment` (home), `NotificationsFragment`, and `SettingsFragment`.
- `productFragment` currently shows placeholder data from `placeholder/PlaceholderContent.kt` and uses `productRecyclerViewAdapter` with view binding (`FragmentProductBinding`).
- No persistence layer observed (no Room entities/DAOs), no add/edit product flow, notifications are a placeholder fragment.

MVP scope (minimal, deliverable features):

- Product list (home): show saved warranties in a RecyclerView.
- Add product: form to capture name, purchase date, warranty length (or expiry date), optional notes, vendor, optional photo.
- Product details & edit: view product info and allow editing/deleting.
- Basic local persistence: Room DB (single `Product` entity) and repository.
- Notifications placeholder: schedule local reminders for upcoming warranty expirations (WorkManager integration stub).
- Settings: toggle notification reminders and choose reminder lead-time (e.g., 7 days).

Proposed minimal data model (`Product`):

- `id: Long` (PK)
- `name: String`
- `purchaseDate: Long` (epoch millis)
- `expiryDate: Long` (epoch millis) OR `warrantyMonths: Int`
- `vendor: String?`
- `price: Double?`
- `notes: String?`
- `photoUri: String?`
- `createdAt: Long`, `updatedAt: Long`

Technology choices / rationale:

- Kotlin + AndroidX (existing code).
- Room for local persistence (scales better than SharedPreferences for records).
- ViewBinding is already used — continue with it.
- WorkManager for scheduling notifications.
- Start without remote backup; add export/import or backup later.

Immediate questions (please answer to refine scope):

1. Which Android minSdk should we target? (current project default seems template—what do you prefer?)
2. Do you want photos for products in MVP, or can we skip image support initially?
3. Notifications: should reminders be automatic (e.g., one per product before expiry) or user-scheduled per product?
4. Backup/sync: local-only for MVP, or add Google Drive / cloud sync now?
5. UI expectations: default Material templates are fine, or do you have a specific design/branding?
6. Any additional fields that must be present for each product (receipt number, store, serial)?

Next steps (short term):

1. Implement Room `Product` entity + DAO + repository.
2. Replace `PlaceholderContent` with DB-backed list and update `productRecyclerViewAdapter` to handle `Product` items.
3. Add `AddProductFragment` (or dialog) and `ProductDetailsFragment`.
4. Add WorkManager skeleton to queue reminders; implement settings to enable/disable.
5. Build and run to validate add/list/edit/delete flows.

Where I'll start next: create the Room entities/DAO and the `AddProductFragment` scaffold, then wire the list to the DB.

Plan reference: follow the TODO list in the project workspace for progress tracking.

Decisions / constraints provided by you:

- No continuous alarm/reminder sounds — do NOT implement any alarm that plays repeatedly.
- No reminder/alarm-like function that behaves like a continuous alarm.
- `minSdk`: use an average/default (leave Gradle as-is for now).
- Images: add TODO for image support later; do NOT implement photo capture/storage in MVP (comment: image support later).
- MVP notifications: schedule a single outside-app notification once per day at 6:00 PM for up to 7 days before expiry; defaults: 6 PM and 7 days lead-time.
- Backup/sync: not included in MVP.
- UI: pick a clean Material theme; no custom branding required now.
- Additional fields: include `receiptNumber` / `billNumber` in `Product` (other fields deferred).

Updated short-term next steps (with decisions applied):

1. Implement Room `Product` entity (include `receiptNumber`) + DAO + repository.
2. Replace `PlaceholderContent` with DB-backed list and update `productRecyclerViewAdapter` to handle `Product` items.
3. Add `AddProductFragment` scaffold (no image support yet — TODO comment) and `ProductDetailsFragment`.
4. Add WorkManager skeleton to send one notification per day at 6 PM for products nearing expiry (up to 7 days before) — no continuous alarms.
5. Build & run to validate add/list/edit/delete flows.
When you confirm which option you want, I'll proceed and update this plan with actions taken.
