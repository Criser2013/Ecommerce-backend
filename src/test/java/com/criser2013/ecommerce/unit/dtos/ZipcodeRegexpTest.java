package com.criser2013.ecommerce.unit.dtos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.criser2013.ecommerce.dtos.common.ZipcodeDto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class ZipcodeRegexpTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    private static ZipcodeDto createDtoWithField(String fieldName, String value) throws Exception{
        ZipcodeDto dto = new ZipcodeDto();

        dto.zipcode = "123456789";
        dto.city = "Bogotá";
        dto.country = "Colombia";
        dto.district = "Suba";
        dto.state = "Cundinamarca";

        Field field = ZipcodeDto.class.getField(fieldName);
        field.set(dto, value);

        return dto;
    }

    private static void assertValidProperty(String fieldName, String value) throws Exception {

        ZipcodeDto dto = createDtoWithField(fieldName, value);

        Set<ConstraintViolation<ZipcodeDto>> violations = validator.validateProperty(dto, fieldName);

        assertTrue(
                violations.isEmpty(),
                "Expected valid " + fieldName + " value '" + value
                        + "', but got " + violations);
    }

    private static void assertInvalidProperty(String fieldName, String value) throws Exception {

        ZipcodeDto dto = createDtoWithField(fieldName, value);

        Set<ConstraintViolation<ZipcodeDto>> violations = validator.validateProperty(dto, fieldName);

        assertFalse(
                violations.isEmpty(),
                "Expected invalid " + fieldName + " value '" + value + "'");
    }

    @Test
    public void checkCityField() throws Exception {
        assertValidProperty("city", "Bogotá");
        assertValidProperty("city", "Cali");
        assertValidProperty("city", "VILLA DE LEIVA");

        assertInvalidProperty("city", "aa");
        assertInvalidProperty("city", "; DROP DATABASE ecommerce;");
        assertInvalidProperty("city", "Bogota23");
        assertInvalidProperty("city", "a".repeat(101));
        assertInvalidProperty("city", "");
    }

    @Test
    public void checkZipcodeField() throws Exception {
        assertValidProperty("zipcode", "123456789");

        assertInvalidProperty("zipcode", "asdfghjkl");
        assertInvalidProperty("zipcode", "1");
        assertInvalidProperty("zipcode", "1234567890");
    }

    @Test
    public void checkCountryField() throws Exception {
        assertValidProperty("country", "colombia");
        assertValidProperty("country", "ÁNGOLA");
        assertValidProperty("country", "asdf");
        assertValidProperty("country", "república del congo");
        assertValidProperty("country", "a".repeat(50));

        assertInvalidProperty("country", "aa");
        assertInvalidProperty("country", "; DROP DATABASE ecommerce;");
        assertInvalidProperty("country", "venezuela23");
        assertInvalidProperty("country", "a".repeat(51));
        assertInvalidProperty("country", "");
    }

    @Test
    public void checkDistrictField() throws Exception {
        assertValidProperty("district", "la castellana");
        assertValidProperty("district", "SANTA FÉ");
        assertValidProperty("district", "aaa");
        assertValidProperty("district", "república del congo");
        assertValidProperty("district", "a".repeat(50));

        assertInvalidProperty("district", "aa");
        assertInvalidProperty("district", "; DROP DATABASE ecommerce;");
        assertInvalidProperty("district", "champagnat23");
        assertInvalidProperty("district", "a".repeat(51));
        assertInvalidProperty("district", "");
    }

    @Test
    public void checkStateField() throws Exception {
        assertValidProperty("state", "cundinamarca");
        assertValidProperty("state", "NARIÑO");
        assertValidProperty("state", "aaa");
        assertValidProperty("state", "dept con espacios");
        assertValidProperty("state", "a".repeat(50));

        assertInvalidProperty("state", "aa");
        assertInvalidProperty("state", "; DROP DATABASE ecommerce;");
        assertInvalidProperty("state", "cesae23");
        assertInvalidProperty("state", "a".repeat(101));
        assertInvalidProperty("state", "");
    }
}
