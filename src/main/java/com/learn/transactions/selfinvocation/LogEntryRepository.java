package com.learn.transactions.selfinvocation;

import org.springframework.data.jpa.repository.JpaRepository;

/* Standard Spring Data repo — already complete. */
public interface LogEntryRepository extends JpaRepository<LogEntry, Long> { }
