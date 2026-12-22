package spring.ai.example.spring_ai_demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import spring.ai.example.spring_ai_demo.entity.HelpDeskTicket;
import spring.ai.example.spring_ai_demo.model.TicketRequest;
import spring.ai.example.spring_ai_demo.repository.HelpDeskTicketRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HelpDeskTicketService {

    private final HelpDeskTicketRepository helpDeskTicketRepository;

    public HelpDeskTicket createTicket(TicketRequest ticketInput, String username) {
        HelpDeskTicket ticket = HelpDeskTicket.builder()
                .issue(ticketInput.issue())
                .username(username)
                .status("OPEN")
                .createdAt(LocalDateTime.now())
                .eta(LocalDateTime.now().plusDays(7))
                .build();
        return helpDeskTicketRepository.save(ticket);
    }

    public List<HelpDeskTicket> getTicketsByUsername(String username) {
        return helpDeskTicketRepository.findByUsername(username);
    }

}
