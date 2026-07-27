package com.expense.Expense.Service.Repository;

import com.expense.Expense.Service.DTO.Response.CategoryBreakdown;
import com.expense.Expense.Service.DTO.Response.MonthlyTrend;
import com.expense.Expense.Service.DTO.Response.TopItem;
import com.expense.Expense.Service.Entity.Expense;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, String>, JpaSpecificationExecutor<Expense> {

    Optional<Expense> findByExpenseIdAndUserId(String expenseId, String userId);

    boolean existsByExpenseIdAndUserId(String expenseId, String userId);

    void deleteByExpenseIdAndUserId(String expenseId, String userId);

    long countByUserIdAndExpenseDateBetween(String userId, LocalDateTime from, LocalDateTime to);

//    @Query("""
//            select coalesce(sum(e.amount), 0)
//            from Expense e
//            where e.userId = :userId and e.expenseDate between :from and :to
//            """)
//    BigDecimal sumAmountForUserBetween(@Param("userId") String userId,
//                                        @Param("from") LocalDateTime from,
//                                        @Param("to") LocalDateTime to);
//
//    @Query("""
//            select new com.expense.Expense.Service.DTO.Response.CategoryBreakdown(e.category, sum(e.amount), count(e))
//            from Expense e
//            where e.userId = :userId and e.expenseDate between :from and :to
//            group by e.category
//            order by sum(e.amount) desc
//            """)
//    List<CategoryBreakdown> categoryBreakdown(@Param("userId") String userId,
//                                               @Param("from") LocalDateTime from,
//                                               @Param("to") LocalDateTime to);
//
//    @Query("""
//            select new com.expense.Expense.Service.DTO.Response.TopItem(e.item, sum(e.amount), count(e))
//            from Expense e
//            where e.userId = :userId and e.expenseDate between :from and :to
//            group by e.item
//            order by sum(e.amount) desc
//            """)
//    List<TopItem> topItems(@Param("userId") String userId,
//                            @Param("from") LocalDateTime from,
//                            @Param("to") LocalDateTime to,
//                            Pageable pageable);
//
//    @Query("""
//            select new com.expense.Expense.Service.DTO.Response.MonthlyTrend(
//                function('year', e.expenseDate), function('month', e.expenseDate), sum(e.amount))
//            from Expense e
//            where e.userId = :userId and e.expenseDate >= :from
//            group by function('year', e.expenseDate), function('month', e.expenseDate)
//            order by function('year', e.expenseDate) desc, function('month', e.expenseDate) desc
//            """)
//    List<MonthlyTrend> monthlyTrend(@Param("userId") String userId,
//                                     @Param("from") LocalDateTime from,
//                                     Pageable pageable);
}
