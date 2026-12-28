package com.bc0409.giftcard;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
public interface CardRepository extends JpaRepository<Card,Long> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Card c where c.token = :token") Optional<Card> lockByToken(String token);
}
