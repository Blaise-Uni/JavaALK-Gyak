package hu.gyak.beadando.controller;

import hu.gyak.beadando.entity.Message;
import hu.gyak.beadando.form.ContactForm;
import hu.gyak.beadando.repository.MessageRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDateTime;

@Controller
public class MessageController {
    private final MessageRepository messageRepository;

    public MessageController(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @GetMapping("/contact")
    public String contactPage(Model model) {
        model.addAttribute("form", new ContactForm());
        return "contact";
    }

    @PostMapping("/contact")
    public String send(@Valid @ModelAttribute("form") ContactForm form, BindingResult result) {
        if (result.hasErrors()) {
            return "contact";
        }
        Message message = new Message();
        message.setName(form.getName().trim());
        message.setEmail(form.getEmail().trim());
        message.setSubject(form.getSubject().trim());
        message.setContent(form.getContent().trim());
        message.setSentAt(LocalDateTime.now());
        messageRepository.save(message);
        return "redirect:/contact?sent";
    }

    /** Csak bejelentkezett felhasználó éri el (lásd WebSecurityConfig). Legfrissebb elöl. */
    @GetMapping("/messages")
    public String messagesPage(Model model) {
        model.addAttribute("messages", messageRepository.findAllByOrderBySentAtDesc());
        return "messages";
    }
}
