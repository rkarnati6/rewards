package com.learn.transactions.rollback;

import java.io.IOException;
import java.math.BigDecimal;

/*
 * EXERCISE 4.2 — Rollback rules: checked vs RuntimeException
 * =====================================================================
 *
 * GOAL
 *   Demonstrate the surprising default: Spring rolls back on
 *   RuntimeException and Error, but COMMITS on checked exceptions.
 *   Then fix it with rollbackFor.
 *
 * WHAT TO TYPE
 *
 *   1. Add @Service above the class.
 *      Import: import org.springframework.stereotype.Service;
 *
 *   2. Constructor inject PaymentRepository:
 *
 *        private final PaymentRepository repo;
 *        public PaymentService(PaymentRepository repo) { this.repo = repo; }
 *
 *   3. Implement chargeBroken — throws checked exception:
 *
 *        @Transactional
 *        public void chargeBroken(BigDecimal amount) throws IOException {
 *            repo.save(new PaymentEntity(amount));
 *            System.out.println("[chargeBroken] saved, throwing IOException");
 *            throw new IOException("network failure");
 *        }
 *
 *      Default behavior: tx COMMITS even though we threw. The save persists.
 *
 *   4. Implement chargeFixed — explicit rollbackFor:
 *
 *        @Transactional(rollbackFor = Exception.class)
 *        public void chargeFixed(BigDecimal amount) throws IOException {
 *            repo.save(new PaymentEntity(amount));
 *            System.out.println("[chargeFixed] saved, throwing IOException");
 *            throw new IOException("network failure");
 *        }
 *
 *      Now the tx ROLLS BACK because we expanded the rollback rules.
 *
 *   5. Implement chargeRuntime — RuntimeException always rolls back:
 *
 *        @Transactional
 *        public void chargeRuntime(BigDecimal amount) {
 *            repo.save(new PaymentEntity(amount));
 *            System.out.println("[chargeRuntime] saved, throwing RuntimeException");
 *            throw new IllegalStateException("oops");
 *        }
 *
 *      Default behavior already covers this — RuntimeException → rollback.
 *
 *      Imports:
 *        import org.springframework.transaction.annotation.Transactional;
 *
 * WHY THIS MATTERS
 *   The "checked exception commits" rule comes from JPA's spec history.
 *   It surprises everyone the first time. Memorize the rule:
 *     • RuntimeException, Error → rollback
 *     • Checked exception (IOException, SQLException) → COMMIT
 *     • Override with rollbackFor / noRollbackFor
 *
 * VERIFY
 *   Run RollbackApp. Output:
 *     [chargeBroken] saved, throwing IOException
 *     [main] count after chargeBroken (checked, default): 1   ← committed
 *
 *     [chargeRuntime] saved, throwing RuntimeException
 *     [main] count after chargeRuntime: 1                     ← rolled back
 *                                                                (count unchanged)
 *
 *     [chargeFixed] saved, throwing IOException
 *     [main] count after chargeFixed (rollbackFor=Exception): 1
 *                                                                (rolled back —
 *                                                                count unchanged from broken)
 *
 * BREAK IT
 *   - Switch to noRollbackFor = IllegalStateException.class on chargeRuntime
 *     → that case will start COMMITTING despite the runtime exception.
 * =====================================================================
 */
public class PaymentService {

    public void chargeBroken(BigDecimal amount) throws IOException {
        // TODO
    }

    public void chargeFixed(BigDecimal amount) throws IOException {
        // TODO
    }

    public void chargeRuntime(BigDecimal amount) {
        // TODO
    }
}
