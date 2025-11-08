package ru.yandex.practicum.catsgram.controller;

import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.DuplicatedDataException;
import ru.yandex.practicum.catsgram.exception.NotFoundException;
import ru.yandex.practicum.catsgram.model.User;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private final Map<Long, User> users = new HashMap<>();

    @GetMapping
    public Collection<User> findAll() {
        return users.values();
    }

    @PostMapping
    public User create(@RequestBody User user) {
        // проверяем выполнение необходимых условий
        validateEmail(user.getEmail());
        checkEmailDublicate(user.getEmail());
        // формируем дополнительные данные
        user.setId(getNextId());
        user.setRegistrationDate(Instant.now());
        users.put(user.getId(), user);
        return user;
    }

    @PutMapping
    public User update(@RequestBody User newUser) {
        // проверяем необходимые условия
        validateId(newUser);

        if (!users.containsKey(newUser.getId())) {
            throw new NotFoundException("User с id = " + newUser.getId() + " не найден");
        }

        User oldUser = users.get(newUser.getId());
        if (newUser.getEmail() != null && !newUser.getEmail().equals(oldUser.getEmail())) {
            checkEmailDublicate(newUser.getEmail());
            oldUser.setEmail(newUser.getEmail()); // обновляем только если прошел проверку
        }
        if (newUser.getUsername() != null) {
            oldUser.setUsername(newUser.getUsername());
        }
        if (newUser.getPassword() != null) {
            oldUser.setPassword(newUser.getPassword());
        }
        return oldUser;
    }

    private void validateId(User newUser) {
        if (newUser.getId() == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        }
    }

    private void checkEmailDublicate(String email) {
        boolean emailExist = users.values()
                .stream()
                .anyMatch(existUser -> email.equals(existUser.getEmail()));
        if (emailExist) {
            throw new DuplicatedDataException("Этот имейл уже используется");
        }
    }
    private void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ConditionsNotMetException("Имейл должен быть указан");
        }
    }

    // вспомогательный метод для генерации идентификатора нового поста
    private long getNextId() {
        long currentMaxId = users.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }
}

