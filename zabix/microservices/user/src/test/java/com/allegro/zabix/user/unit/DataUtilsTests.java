package com.allegro.zabix.user.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;

import com.allegro.zabix.user.exceptions.BadInputException;
import com.allegro.zabix.user.utils.DataUtils;
import com.allegro.zabix.user.utils.DataUtils.UserLoginCredentials;

public class DataUtilsTests
{

    @Test
    void decodeLoginCredentials_ShouldReturnDecodedUsernameAndPassword_WhenCorrectToken()
    {
        String email = "test@email.com";
        String password = "password";
        String credentials = email + ":" + password;
        String token = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        UserLoginCredentials result = DataUtils.decodeLoginCredentials(token);

        assertAll(() -> assertThat(result.email()).isEqualTo(email), () -> assertThat(result.password()).isEqualTo(password));
    }

    @Test
    void decodeLoginCredentials_ShouldThrow400_WhenTokenIsNotABase64String()
    {
        String invalidToken = "not Base64!";

        assertThrows(BadInputException.class, () -> DataUtils.decodeLoginCredentials(invalidToken));
    }

    @Test
    void decodeLoginCredentials_ShouldThrow400_WhenDecodedTokenDoesntContainAColon()
    {
        String token = Base64.getEncoder().encodeToString("randomString".getBytes(StandardCharsets.UTF_8));

        assertThrows(BadInputException.class, () -> DataUtils.decodeLoginCredentials(token));
    }

}
