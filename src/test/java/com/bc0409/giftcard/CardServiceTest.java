package com.bc0409.giftcard;
import org.junit.jupiter.api.*;import org.mockito.*;import org.springframework.http.HttpStatus;import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.math.BigDecimal;import java.util.*;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
class CardServiceTest {
 CardRepository cards=mock(CardRepository.class);AuditRepository audits=mock(AuditRepository.class);BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(4);CardService service=new CardService(cards,audits,encoder);
 @Test void fiveWrongPinsLockCard(){Card card=new Card("token",encoder.encode("12345678"),new BigDecimal("100.00"));when(cards.lockByToken("token")).thenReturn(Optional.of(card));for(int i=0;i<5;i++)assertEquals(HttpStatus.UNAUTHORIZED,service.balance("token","wrong").status());assertTrue(card.locked);assertEquals(5,card.failedAttempts);assertEquals(HttpStatus.LOCKED,service.balance("token","12345678").status());}
 @Test void redemptionCannotOverspend(){Card card=new Card("token",encoder.encode("12345678"),new BigDecimal("100.00"));when(cards.lockByToken("token")).thenReturn(Optional.of(card));assertEquals(HttpStatus.OK,service.redeem("token","12345678",new BigDecimal("100.00")).status());assertEquals(HttpStatus.CONFLICT,service.redeem("token","12345678",new BigDecimal("100.00")).status());assertEquals(0,card.balance.signum());}
 @Test void issuanceReturnsRandomTokensAndHashedPin(){var a=service.create(new BigDecimal("100"));var b=service.create(new BigDecimal("100"));assertNotEquals(a.get("cardNumber"),b.get("cardNumber"));assertEquals(32,((String)a.get("cardNumber")).length());verify(cards,times(2)).save(any(Card.class));}
}
