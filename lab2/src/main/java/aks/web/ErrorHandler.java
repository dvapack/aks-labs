package aks.web;

import aks.service.InvalidDataException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class ErrorHandler {
    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

    @ExceptionHandler(InvalidDataException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String invalidData(InvalidDataException e, Model model) {
        model.addAttribute("detail", e.getMessage());
        return "error";
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(Model model) {
        model.addAttribute("detail", "Товар или категория не найдены.");
        return "error";
    }

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflict(RuntimeException e, Model model) {
        log.warn("Конфликт при сохранении данных: {}", e.getClass().getSimpleName());
        log.debug("Причина конфликта", e);
        model.addAttribute("detail", "Не удалось сохранить изменения. Обновите список и проверьте данные.");
        return "error";
    }
}
