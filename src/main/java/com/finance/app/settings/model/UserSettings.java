package com.finance.app.settings.model;

import com.finance.app.auth.model.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_settings", indexes = {
    @Index(name = "idx_settings_user_id", columnList = "user_id", unique = true)
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 3)
    @Builder.Default
    private String defaultCurrency = "USD";

    @Column(length = 50)
    @Builder.Default
    private String language = "en";

    @Column(length = 50)
    @Builder.Default
    private String timezone = "UTC";

    @Builder.Default
    private boolean emailNotifications = true;

    @Builder.Default
    private boolean budgetAlerts = true;

    @Builder.Default
    private boolean goalReminders = true;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
