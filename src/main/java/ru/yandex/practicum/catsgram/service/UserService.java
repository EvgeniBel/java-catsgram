package ru.yandex.practicum.catsgram.service;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.DuplicatedDataException;
import ru.yandex.practicum.catsgram.exception.ValidationException;
import ru.yandex.practicum.catsgram.model.User;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    private final Map<Long, User> users = new HashMap<>();

    public Collection<User> findAll() {
        return users.values();
    }

    public User create(User user) {
        validateEmail(user.getEmail());
        checkEmailDuplicate(user.getEmail());
        validatepassword(user.getPassword());

        user.setId(getNextId());
        user.setRegistrationDate(Instant.now());
        checkUsernameExist(user);
        users.put(user.getId(), user);
        return user;
    }

    public User update(User newUser) {
        // проверяем необходимые условия
        validateId(newUser.getId());
        validateEmail(newUser.getEmail());
        checkEmailDuplicate(newUser.getEmail());
        validatepassword(newUser.getPassword());


        if (!users.containsKey(newUser.getId())) {
            throw new ValidationException("User с id = " + newUser.getId() + " не найден");
        }

        User oldUser = users.get(newUser.getId());
        if (newUser.getEmail() != null && !newUser.getEmail().equals(oldUser.getEmail())) {
            checkEmailDuplicate(newUser.getEmail());
            oldUser.setEmail(newUser.getEmail());
        }
        if (newUser.getUsername() != null) {
            oldUser.setUsername(newUser.getUsername());
        }
        if (newUser.getPassword() != null) {
            oldUser.setPassword(newUser.getPassword());
        }
        if (newUser.getRegistrationDate() != null) {
            oldUser.setRegistrationDate(newUser.getRegistrationDate());
        }
        return oldUser;
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        }
    }

    private void checkEmailDuplicate(String email) {
        boolean emailExist = users.values()
                .stream()
                .anyMatch(existUser -> email.equals(existUser.getEmail()));
        if (emailExist) {
            throw new DuplicatedDataException("Этот имейл уже используется");
        }
    }

    private static void checkUsernameExist(User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            user.setUsername(user.getPassword());
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ConditionsNotMetException("Имейл должен быть указан");
        }
        if (!email.contains("@")) {
            throw new ValidationException("Имейл должен содержать символ - @.");
        }
    }

    private void validatepassword(String login) {
        if (login == null || login.isBlank() || login.contains(" ")) {
            throw new ValidationException("Логин не может быть пустым и содержать пробелы.");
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

    public Optional<User> findUserById(Long userId){
        return Optional.ofNullable(users.get(userId));
    }


}
