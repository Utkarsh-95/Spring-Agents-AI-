package spring.ai.example.spring_ai_demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import spring.ai.example.spring_ai_demo.entity.HelpDeskTicket;

import java.util.List;

public interface HelpDeskTicketRepository extends JpaRepository<HelpDeskTicket, Long> {

    List<HelpDeskTicket> findByUsername(String username);
}
