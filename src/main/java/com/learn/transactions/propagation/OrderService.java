package com.learn.transactions.propagation;

/*
 * EXERCISE 4.3 — caller side
 * =====================================================================
 *
 * WHAT TO TYPE
 *   1. @Service.
 *   2. Constructor inject OrderRepository AND AuditService.
 *   3. Implement placeOrderAndFail() with @Transactional:
 *
 *        @Transactional
 *        public void placeOrderAndFail(String description) {
 *            orderRepo.save(new OrderRow(description));
 *            System.out.println("[order] saved: " + description);
 *            audit.writeAudit("Order attempted: " + description);
 *            System.out.println("[order] throwing — outer tx will roll back");
 *            throw new IllegalStateException("simulated failure");
 *        }
 *
 *   The outer tx (this method) saves an OrderRow then rolls back.
 *   The audit call uses REQUIRES_NEW, so it commits independently
 *   despite the outer rollback.
 *
 * EXPECTED:
 *   order count after rollback: 0      ← outer rolled back
 *   audit count after rollback: 1      ← REQUIRES_NEW committed
 * =====================================================================
 */
public class OrderService {

    public void placeOrderAndFail(String description) {
        // TODO
    }
}
