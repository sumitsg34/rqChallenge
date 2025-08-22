package com.reliaquest.api.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@JsonNaming(Employee.PrefixNamingStrategy.class)
public class Employee extends BaseEmployee {

    private String email;

    public Employee(UUID id, String name, Integer salary, Integer age, String title, String email) {
        super(id, name, salary, age, title);
        this.email = email;
    }

    static class PrefixNamingStrategy extends PropertyNamingStrategies.NamingBase {

        @Override
        public String translate(String propertyName) {
            if ("id".equals(propertyName)) {
                return propertyName;
            }
            return "employee_" + propertyName;
        }
    }

}
