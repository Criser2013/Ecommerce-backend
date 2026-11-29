package com.criser2013.ecommerce.unit.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.criser2013.ecommerce.dtos.common.AddressDto;
import com.criser2013.ecommerce.dtos.common.ZipcodeDto;
import com.criser2013.ecommerce.dtos.requests.NewUserRequest;
import com.criser2013.ecommerce.exceptions.classes.DuplicatedEmailException;
import com.criser2013.ecommerce.exceptions.classes.InvalidIdException;
import com.criser2013.ecommerce.models.Address;
import com.criser2013.ecommerce.models.Role;
import com.criser2013.ecommerce.models.SecurityQuestion;
import com.criser2013.ecommerce.models.User;
import com.criser2013.ecommerce.models.Zipcode;
import com.criser2013.ecommerce.repositories.AddressRepository;
import com.criser2013.ecommerce.repositories.RoleRepository;
import com.criser2013.ecommerce.repositories.SecurityQuestionRepository;
import com.criser2013.ecommerce.repositories.UserRepository;
import com.criser2013.ecommerce.repositories.ZipcodeRepository;
import com.criser2013.ecommerce.services.AuthService;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private SecurityQuestionRepository securityQuestionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private ZipcodeRepository zipcodeRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName(" Test case 1 - Successfull response on 'signUp' method when Zipcode is not registered.")
    public void testCase1() {
        ZipcodeDto zipcodeDto = new ZipcodeDto();
        zipcodeDto.zipcode = "1000000001";
        zipcodeDto.city = "city";
        zipcodeDto.country = "country";
        zipcodeDto.district = "district";
        zipcodeDto.state = "state";

        AddressDto addressDto = new AddressDto();
        addressDto.id = 1L;
        addressDto.address = "Street 34 67-90";
        addressDto.isDefault = true;
        addressDto.zipcode = zipcodeDto;

        NewUserRequest newUser = new NewUserRequest();
        newUser.email = "correo@correo.com";
        newUser.firstName = "name  ";
        newUser.lastName = "lastname";
        newUser.address = addressDto;
        newUser.questionId = 1L;
        newUser.phone = "3111111110";
        newUser.dni = "123456";
        newUser.password = "password";
        newUser.securityAnswer = "a safe answer";

        Role role = new Role();
        role.id = 2L;
        role.name = "user";

        SecurityQuestion question = new SecurityQuestion();
        question.id = 1L;
        question.content = "What day is today?";

        Zipcode zipcode = new Zipcode(zipcodeDto.zipcode, zipcodeDto.city, zipcodeDto.country, zipcodeDto.district,
                zipcodeDto.state);

        User userInstance = new User(role, question, newUser.firstName, newUser.lastName, newUser.email, newUser.phone,
                newUser.dni, newUser.password, newUser.securityAnswer);
        userInstance.id = 1L;
        userInstance.status = 1L;

        Address address = new Address(userInstance, zipcode, addressDto.address, true);

        // Mocks
        // Get requests at repositories
        given(userRepository.findByEmail(newUser.email)).willReturn(null);
        given(roleRepository.findById(2L)).willReturn(Optional.of(role));
        given(securityQuestionRepository.findById(newUser.questionId)).willReturn(Optional.of(question));
        given(zipcodeRepository.existsById(zipcodeDto.zipcode)).willReturn(false);

        // Save requests at repositories
        given(zipcodeRepository.save(any(Zipcode.class))).willReturn(zipcode);
        given(userRepository.save(any(User.class))).willReturn(userInstance);
        given(addressRepository.save(any(Address.class))).willReturn(address);

        // Mocking password encryption
        given(passwordEncoder.encode(newUser.password)).willReturn("password");
        given(passwordEncoder.encode(newUser.securityAnswer)).willReturn("a safe answer");

        // Method call
        User response = authService.signUp(newUser);

        // Assertions
        assertEquals(response.id, userInstance.id);
        assertEquals(response.email, userInstance.email);
        assertEquals(response.dni, userInstance.dni);

        // Verifying method behavior
        verify(userRepository).findByEmail(newUser.email);
        verify(passwordEncoder).encode(newUser.password);
        verify(passwordEncoder).encode(newUser.securityAnswer);
        verify(roleRepository).findById(2L);
        verify(securityQuestionRepository).findById(newUser.questionId);
        verify(zipcodeRepository).existsById(newUser.address.zipcode.zipcode);
        verify(zipcodeRepository, never()).findByZipcode(newUser.address.zipcode.zipcode);
        verify(zipcodeRepository).save(any(Zipcode.class));
        verify(userRepository).save(any(User.class));
        verify(addressRepository).save(any(Address.class));
    }

    @Test
    @DisplayName(" Test case 2 - Successfull response on 'signUp' method when Zipcode is registered.")
    public void testCase2() {
        ZipcodeDto zipcodeDto = new ZipcodeDto();
        zipcodeDto.zipcode = "1000000001";
        zipcodeDto.city = "city";
        zipcodeDto.country = "country";
        zipcodeDto.district = "district";
        zipcodeDto.state = "state";

        AddressDto addressDto = new AddressDto();
        addressDto.id = 1L;
        addressDto.address = "Street 34 67-90";
        addressDto.isDefault = true;
        addressDto.zipcode = zipcodeDto;

        NewUserRequest newUser = new NewUserRequest();
        newUser.email = "correo@correo.com";
        newUser.firstName = "name  ";
        newUser.lastName = "lastname";
        newUser.address = addressDto;
        newUser.questionId = 1L;
        newUser.phone = "3111111110";
        newUser.dni = "123456";
        newUser.password = "password";
        newUser.securityAnswer = "a safe answer";

        Role role = new Role();
        role.id = 2L;
        role.name = "user";

        SecurityQuestion question = new SecurityQuestion();
        question.id = 1L;
        question.content = "What day is today?";

        Zipcode zipcode = new Zipcode(zipcodeDto.zipcode, zipcodeDto.city, zipcodeDto.country, zipcodeDto.district,
                zipcodeDto.state);

        User userInstance = new User(role, question, newUser.firstName, newUser.lastName, newUser.email, newUser.phone,
                newUser.dni, newUser.password, newUser.securityAnswer);
        userInstance.id = 1L;
        userInstance.status = 1L;

        Address address = new Address(userInstance, zipcode, addressDto.address, true);

        // Mocks
        // Get requests at repositories
        given(userRepository.findByEmail(newUser.email)).willReturn(null);
        given(roleRepository.findById(2L)).willReturn(Optional.of(role));
        given(securityQuestionRepository.findById(newUser.questionId)).willReturn(Optional.of(question));
        given(zipcodeRepository.existsById(zipcodeDto.zipcode)).willReturn(true);
        given(zipcodeRepository.findByZipcode(zipcodeDto.zipcode)).willReturn(zipcode);

        // Save requests at repositories
        given(userRepository.save(any(User.class))).willReturn(userInstance);
        given(addressRepository.save(any(Address.class))).willReturn(address);

        // Mocking password encryption
        given(passwordEncoder.encode(newUser.password)).willReturn("password");
        given(passwordEncoder.encode(newUser.securityAnswer)).willReturn("a safe answer");

        // Method call
        User response = authService.signUp(newUser);

        // Assertions
        assertEquals(userInstance.id, response.id);
        assertEquals(userInstance.email, response.email);
        assertEquals(userInstance.dni, response.dni);

        // Verifying method behavior
        verify(userRepository).findByEmail(newUser.email);
        verify(passwordEncoder).encode(newUser.password);
        verify(passwordEncoder).encode(newUser.securityAnswer);
        verify(roleRepository).findById(2L);
        verify(securityQuestionRepository).findById(newUser.questionId);
        verify(zipcodeRepository).existsById(newUser.address.zipcode.zipcode);
        verify(zipcodeRepository).findByZipcode(newUser.address.zipcode.zipcode);
        verify(zipcodeRepository, never()).save(any(Zipcode.class));
        verify(userRepository).save(any(User.class));
        verify(addressRepository).save(any(Address.class));
    }

    @Test
    @DisplayName("Test case 3 - Validating an exception when the provided email is alredy registered")
    public void testCase3() {
        ZipcodeDto zipcodeDto = new ZipcodeDto();
        zipcodeDto.zipcode = "1000000001";
        zipcodeDto.city = "city";
        zipcodeDto.country = "country";
        zipcodeDto.district = "district";
        zipcodeDto.state = "state";

        AddressDto addressDto = new AddressDto();
        addressDto.id = 1L;
        addressDto.address = "Street 34 67-90";
        addressDto.isDefault = true;
        addressDto.zipcode = zipcodeDto;

        NewUserRequest newUser = new NewUserRequest();
        newUser.email = "correo@correo.com";
        newUser.firstName = "name  ";
        newUser.lastName = "lastname";
        newUser.address = addressDto;
        newUser.questionId = 1L;
        newUser.phone = "3111111110";
        newUser.dni = "123456";
        newUser.password = "password";
        newUser.securityAnswer = "a safe answer";

        Role role = new Role();
        role.id = 2L;
        role.name = "user";

        SecurityQuestion question = new SecurityQuestion();
        question.id = 1L;
        question.content = "What day is today?";

        User userInstance = new User(role, question, newUser.firstName, newUser.lastName, newUser.email, newUser.phone,
                newUser.dni, newUser.password, newUser.securityAnswer);

        // Mocking repository values
        given(userRepository.findByEmail(newUser.email)).willReturn(userInstance);
        
        DuplicatedEmailException exception = assertThrows(DuplicatedEmailException.class, () -> {
                authService.signUp(newUser);
        });

        assertEquals("The provided email: '" + newUser.email + "' is alredy registered.", exception.error);

        // Verifying method behavior
        verify(userRepository).findByEmail(newUser.email);

        verify(passwordEncoder, never()).encode(newUser.password);
        verify(passwordEncoder, never()).encode(newUser.securityAnswer);
        verify(roleRepository, never()).findById(2L);
        verify(securityQuestionRepository, never()).findById(newUser.questionId);
        verify(zipcodeRepository, never()).existsById(newUser.address.zipcode.zipcode);
        verify(zipcodeRepository, never()).findByZipcode(newUser.address.zipcode.zipcode);
        verify(zipcodeRepository, never()).save(any(Zipcode.class));
        verify(userRepository, never()).save(any(User.class));
        verify(addressRepository, never()).save(any(Address.class));
    }

    @Test
    @DisplayName("Test case 4 - Validating an exception when the provided security question doesn't exists")
    public void testCase4() {
        ZipcodeDto zipcodeDto = new ZipcodeDto();
        zipcodeDto.zipcode = "1000000001";
        zipcodeDto.city = "city";
        zipcodeDto.country = "country";
        zipcodeDto.district = "district";
        zipcodeDto.state = "state";

        AddressDto addressDto = new AddressDto();
        addressDto.id = 1L;
        addressDto.address = "Street 34 67-90";
        addressDto.isDefault = true;
        addressDto.zipcode = zipcodeDto;

        NewUserRequest newUser = new NewUserRequest();
        newUser.email = "correo@correo.com";
        newUser.firstName = "name  ";
        newUser.lastName = "lastname";
        newUser.address = addressDto;
        newUser.questionId = 1L;
        newUser.phone = "3111111110";
        newUser.dni = "123456";
        newUser.password = "password";
        newUser.securityAnswer = "a safe answer";

        Role role = new Role();
        role.id = 2L;
        role.name = "user";

        SecurityQuestion question = new SecurityQuestion();
        question.id = 1L;
        question.content = "What day is today?";

        // Mocking repository values
        given(userRepository.findByEmail(newUser.email)).willReturn(null);
        given(securityQuestionRepository.findById(newUser.questionId)).willReturn(Optional.ofNullable(null));
        given(roleRepository.findById(2L)).willReturn(Optional.of(role));
        
        InvalidIdException exception = assertThrows(InvalidIdException.class, () -> {
                authService.signUp(newUser);
        });

        assertEquals("The provided ID '1' at field 'questionId' doesn't exists.", exception.error);

        // Verifying method behavior
        verify(userRepository).findByEmail(newUser.email);

        verify(passwordEncoder).encode(newUser.password);
        verify(passwordEncoder).encode(newUser.securityAnswer);
        verify(roleRepository).findById(2L);
        verify(securityQuestionRepository).findById(newUser.questionId);

        verify(zipcodeRepository, never()).existsById(newUser.address.zipcode.zipcode);
        verify(zipcodeRepository, never()).findByZipcode(newUser.address.zipcode.zipcode);
        verify(zipcodeRepository, never()).save(any(Zipcode.class));
        verify(userRepository, never()).save(any(User.class));
        verify(addressRepository, never()).save(any(Address.class));
    }
}
