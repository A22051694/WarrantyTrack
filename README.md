# WarrantyTrack

```mermaid
erDiagram
    CATEGORIES ||--o{ RECEIPTS : categorizes
    RECEIPTS ||--o{ RECEIPT_IMAGES : has
    RECEIPTS ||--o{ REMINDERS : triggers

    CATEGORIES {
        long id PK
        string name
        boolean is_predefined
    }

    RECEIPTS {
        string id PK
        string title
        string model_number
        long purchase_date
        int warranty_duration_months
        long warranty_expiry_date
        string notes
        long category_id FK
        string status
        long created_at
        long updated_at
    }

    RECEIPT_IMAGES {
        string id PK
        string receipt_id FK
        string image_type
        string local_path
        string image_url
        string thumbnail_path
        boolean is_broken
        long last_validated_at
    }

    REMINDERS {
        string id PK
        string receipt_id FK
        long trigger_at
        boolean enabled
        long created_at
    }
```
