package ru.yandex.practicum.catsgram.exception;

import lombok.Getter;

@Getter
public class ParameterNotValidException extends IllegalArgumentException{
    private final String  parameter;

    public ParameterNotValidException(String parameter, String reason){
        super(reason);
        this.parameter = parameter;
    }

}
