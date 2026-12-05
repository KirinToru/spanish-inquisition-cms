erDiagram
    users {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password "BCrypt hash"
        varchar role "ROLE_ADMIN | ROLE_INQUISITOR | ROLE_SCRIBE"
        boolean enabled "UserDetails.isEnabled()"
        boolean account_non_locked "UserDetails.isAccountNonLocked()"
        timestamptz created_at
    }

    refresh_tokens {
        bigint id PK
        bigint user_id FK
        varchar token UK "SHA-256 hash of opaque refresh token"
        timestamptz expires_at
        boolean revoked
        varchar device_info "Optional User-Agent or client info"
        timestamptz created_at
    }

    inquisitors {
        bigint id PK
        bigint user_id FK "UK, nullable"
        varchar full_name
        varchar rank
        varchar title
    }

    sins {
        bigint id PK
        varchar heresy_type UK
        varchar severity_level "MINOR | MODERATE | SEVERE | CAPITAL"
        text description
    }

    heretics {
        bigint id PK
        varchar first_name
        varchar last_name
        int age "0..150"
        boolean baptized
        varchar alias
        varchar origin_place
        varchar status "UNDER_INVESTIGATION | IMPRISONED | CONVICTED | ACQUITTED | EXECUTED"
        varchar verdict
        date registration_date
    }

    interrogation_rooms {
        bigint id PK
        varchar room_number UK
        int dungeon_level
        int capacity
        varchar status "AVAILABLE | OCCUPIED | MAINTENANCE"
    }

    inventory_items {
        bigint id PK
        varchar item_name UK
        varchar category
        varchar condition "NEW | GOOD | WORN | DAMAGED | UNUSABLE"
        int quantity
    }

    heretic_sins {
        bigint id PK
        bigint heretic_id FK
        bigint sin_id FK
        date date_confessed
        varchar reported_by
    }

    interrogations {
        bigint id PK
        bigint heretic_id FK
        bigint inquisitor_id FK
        bigint room_id FK
        int session_number
        timestamptz start_time
        timestamptz end_time
        varchar methods
        boolean confession_obtained
        varchar verdict
    }

    room_inventory {
        bigint id PK
        bigint room_id FK
        bigint item_id FK
        int quantity_assigned
        date last_inspected
    }

    interrogation_records {
        bigint id PK
        bigint interrogation_id FK
        bigint scribe_user_id FK
        text transcript
    }

    users ||--o{ refresh_tokens : has_sessions
    users ||--o| inquisitors : linked_to
    users ||--o{ interrogation_records : writes

    sins ||--o{ heretic_sins : referenced_in
    heretics ||--o{ heretic_sins : accused_of
    heretics ||--o{ interrogations : subjected_to
    inquisitors ||--o{ interrogations : presides_over
    interrogation_rooms ||--o{ interrogations : hosts
    interrogation_rooms ||--o{ room_inventory : houses
    inventory_items ||--o{ room_inventory : stocked_as
    interrogations ||--o{ interrogation_records : yields
