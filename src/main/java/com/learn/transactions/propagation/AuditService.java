package com.learn.transactions.propagation;

/*
 * EXERCISE 4.3 — Propagation REQUIRES_NEW
 * =====================================================================
 *
 * GOAL
 *   Show that REQUIRES_NEW gives an audit-style operation its OWN
 *   transaction that commits independently of the calling transaction.
 *
 *   When the outer business transaction rolls back, the audit row
 *   STILL persists.
 *
 * WHAT TO TYPE
 *   1. Add @Service.
 *   2. Constructor inject AuditRepository.
 *   3. Implement writeAudit(String) annotated:
 *
 *        @Transactional(propagation = Propagation.REQUIRES_NEW)
 *        public void writeAudit(String msg) {
 *            repo.save(new AuditEntry(msg));
 *            System.out.println("[audit] persisted: " + msg);
 *        }
 *
 *      Imports:
 *        import org.springframework.transaction.annotation.Propagation;
 *        import org.springframework.transaction.annotation.Transactional;
 *
 * NOTE
 *   AuditService MUST be a separate bean from OrderService — REQUIRES_NEW
 *   only suspends the outer tx if the call goes through the proxy. A
 *   self-call wouldn't trigger it (same gotcha as exercise 4.1).
 * =====================================================================
 */
public class AuditService {

    public void writeAudit(String msg) {
        // TODO: @Transactional(propagation = REQUIRES_NEW), save the audit entry
    }
}
