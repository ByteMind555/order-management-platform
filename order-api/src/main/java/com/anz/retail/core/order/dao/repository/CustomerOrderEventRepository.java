package com.anz.retail.core.order.dao.repository;

import com.anz.retail.core.order.dao.entity.CustomerOrderEvent;
import com.anz.retail.core.order.dao.entity.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CustomerOrderEventRepository extends JpaRepository<CustomerOrderEvent, Long> {

    @Query("SELECT e FROM CustomerOrderEvent e WHERE e.status IN :statuses " +
            "AND (e.nextRetryAt IS NULL OR e.nextRetryAt <= :now) " +
            "ORDER BY e.timeCreated ASC")
    List<CustomerOrderEvent> findByStatusInAndNextRetryAtBefore(
            @Param("statuses") List<EventStatus> statuses,
            @Param("now") LocalDateTime now
    );
}
