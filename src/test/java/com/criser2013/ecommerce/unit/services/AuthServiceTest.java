package com.criser2013.ecommerce.unit.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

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

    private NewUserRequest createNewUserRequest() {
        ZipcodeDto zipcode = new ZipcodeDto();
        zipcode.zipcode = "1000000001";
        zipcode.city = "city";
        zipcode.country = "country";
        zipcode.district = "district";
        zipcode.state = "state";

        AddressDto address = new AddressDto();
        address.id = 1L;
        address.address = "Street 34 67-90";
        address.isDefault = true;
        address.zipcode = zipcode;

        NewUserRequest user = new NewUserRequest();
        user.email = "correo@correo.com";
        user.firstName = "name";
        user.lastName = "lastname";
        user.address = address;
        user.questionId = 1L;
        user.phone = "3111111110";
        user.dni = "123456";
        user.password = "password";
        user.securityAnswer = "a safe answer";

        return user;
    }

    private Role createRole() {
        Role role = new Role();
        role.id = 2L;
        role.name = "user";
        return role;
    }

    private SecurityQuestion createSecurityQuestion() {
        SecurityQuestion question = new SecurityQuestion();
        question.id = 1L;
        question.content = "What day is today?";
        return question;
    }

    private Zipcode createZipcode(NewUserRequest request) {
        ZipcodeDto dto = request.address.zipcode;

        return new Zipcode(
                dto.zipcode,
                dto.city,
                dto.country,
                dto.district,
                dto.state);
    }

    private User createUser(NewUserRequest request, Role role,
            SecurityQuestion question) {
        User user = new User(
                role,
                question,
                request.firstName,
                request.lastName,
                request.email,
                request.phone,
                request.dni,
                request.password,
                request.securityAnswer);

        user.id = 1L;
        user.status = 1L;

        return user;
    }

    private void mockCommonDependencies(NewUserRequest request,
            Role role,
            SecurityQuestion question) {

        given(userRepository.findByEmail(request.email))
                .willReturn(null);

        given(roleRepository.findById(role.id))
                .willReturn(Optional.of(role));

        given(securityQuestionRepository.findById(request.questionId))
                .willReturn(Optional.of(question));

        given(passwordEncoder.encode(request.password))
                .willReturn("password");

        given(passwordEncoder.encode(request.securityAnswer))
                .willReturn("a safe answer");
    }

    @Test
    @DisplayName("Should register user when zipcode does not exist")
    void shouldRegisterUserWhenZipcodeDoesNotExist() {

        NewUserRequest request = createNewUserRequest();
        Role role = createRole();
        SecurityQuestion question = createSecurityQuestion();

        Zipcode zipcode = createZipcode(request);
        User user = createUser(request, role, question);

        Address address = new Address(
                user, zipcode, request.address.address, true);

        mockCommonDependencies(request, role, question);

        given(zipcodeRepository.existsById(zipcode.zipcode))
                .willReturn(false);

        given(zipcodeRepository.save(any(Zipcode.class)))
                .willReturn(zipcode);

        given(userRepository.save(any(User.class)))
                .willReturn(user);

        given(addressRepository.save(any(Address.class)))
                .willReturn(address);

        User response = authService.signUp(request);

        assertEquals(user.id, response.id);
        assertEquals(user.email, response.email);
        assertEquals(user.dni, response.dni);

        verify(zipcodeRepository).save(any(Zipcode.class));
        verify(zipcodeRepository, never()).findByZipcode(zipcode.zipcode);
        verify(userRepository).save(any(User.class));
        verify(addressRepository).save(any(Address.class));
    }

    @Test
    @DisplayName("Should register user when zipcode already exists")
    void shouldRegisterUserWhenZipcodeAlreadyExists() {

        NewUserRequest request = createNewUserRequest();
        Role role = createRole();
        SecurityQuestion question = createSecurityQuestion();

        Zipcode zipcode = createZipcode(request);
        User user = createUser(request, role, question);

        Address address = new Address(
                user, zipcode, request.address.address, true);

        mockCommonDependencies(request, role, question);

        given(zipcodeRepository.existsById(zipcode.zipcode))
                .willReturn(true);

        given(zipcodeRepository.findByZipcode(zipcode.zipcode))
                .willReturn(zipcode);

        given(userRepository.save(any(User.class)))
                .willReturn(user);

        given(addressRepository.save(any(Address.class)))
                .willReturn(address);

        User response = authService.signUp(request);

        assertEquals(user.id, response.id);
        assertEquals(user.email, response.email);
        assertEquals(user.dni, response.dni);

        verify(zipcodeRepository).findByZipcode(zipcode.zipcode);
        verify(zipcodeRepository, never()).save(any(Zipcode.class));
        verify(userRepository).save(any(User.class));
        verify(addressRepository).save(any(Address.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        NewUserRequest request = createNewUserRequest();

        given(userRepository.findByEmail(request.email))
                .willReturn(createUser(
                        request,
                        createRole(),
                        createSecurityQuestion()));

        DuplicatedEmailException exception = assertThrows(
                DuplicatedEmailException.class,
                () -> authService.signUp(request));

        assertEquals(
                "The provided email: '" + request.email + "' is alredy registered.",
                exception.error);

        verify(userRepository).findByEmail(request.email);
        verify(userRepository, never()).save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                roleRepository,
                securityQuestionRepository,
                zipcodeRepository,
                addressRepository);
    }

    @Test
    @DisplayName("Should throw exception when security question does not exist")
    void shouldThrowExceptionWhenSecurityQuestionDoesNotExist() {

        NewUserRequest request = createNewUserRequest();
        Role role = createRole();

        given(userRepository.findByEmail(request.email))
                .willReturn(null);

        given(roleRepository.findById(role.id))
                .willReturn(Optional.of(role));

        given(passwordEncoder.encode(request.password))
                .willReturn("password");

        given(passwordEncoder.encode(request.securityAnswer))
                .willReturn("a safe answer");

        given(securityQuestionRepository.findById(request.questionId))
                .willReturn(Optional.empty());

        InvalidIdException exception = assertThrows(
                InvalidIdException.class,
                () -> authService.signUp(request));

        assertEquals(
                "The provided ID '1' at field 'questionId' doesn't exists.",
                exception.error);

        verify(userRepository).findByEmail(request.email);
        verify(roleRepository).findById(role.id);
        verify(passwordEncoder).encode(request.password);
        verify(passwordEncoder).encode(request.securityAnswer);
        verify(securityQuestionRepository).findById(request.questionId);

        verify(userRepository, never()).save(any(User.class));

        verifyNoInteractions(zipcodeRepository, addressRepository);
    }
}
