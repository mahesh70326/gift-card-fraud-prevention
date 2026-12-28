package com.bc0409.giftcard;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="audit_events") public class AuditEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Instant occurredAt=Instant.now();
 @Column(nullable=false) public String action;
 @Column(nullable=false) public String outcome;
 @Column(nullable=false) public String tokenFingerprint;
 protected AuditEvent(){} public AuditEvent(String action,String outcome,String fingerprint){this.action=action;this.outcome=outcome;this.tokenFingerprint=fingerprint;}
}
