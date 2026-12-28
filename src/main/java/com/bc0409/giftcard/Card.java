package com.bc0409.giftcard;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="gift_cards") public class Card {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true,length=64) public String token;
 @Column(name="pin_hash",nullable=false) public String pinHash;
 @Column(nullable=false,precision=14,scale=2) public BigDecimal balance;
 @Column(nullable=false) public int failedAttempts=0;
 @Column(nullable=false) public boolean locked=false;
 @Version public long version;
 protected Card(){} public Card(String token,String pinHash,BigDecimal balance){this.token=token;this.pinHash=pinHash;this.balance=balance;}
}
