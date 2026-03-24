package br.ufrn.imd.acesso.services;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import br.ufrn.imd.acesso.repository.RecaptchaService;

@ExtendWith(MockitoExtension.class)
class RecaptchaServiceTest {

	@InjectMocks
	private RecaptchaService recaptchaService;

	@Mock
	private RestTemplateBuilder restTemplateBuilder;

	final String GOOGLE_RECAPTCHA_VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

	final String recaptchaSecret = "recaptcha-secret-key";

	@BeforeEach
	public void setUp() {
		MockitoAnnotations.openMocks(this);
		ReflectionTestUtils.setField(recaptchaService, "recaptchaSecret", recaptchaSecret);
	}

	@Test
	void verificarCaptchaSucessoTest() {
		// Given
		String captchaResponse = "captcha-response";
		RestTemplate restTemplate = Mockito.mock(RestTemplate.class);
		Map<String, Object> responseBody = new HashMap<>();
		responseBody.put("success", true);
		responseBody.put("score", 0.7);
		Mockito.when(restTemplateBuilder.build()).thenReturn(restTemplate);
		Mockito.when(restTemplate.postForEntity(
				Mockito.eq(GOOGLE_RECAPTCHA_VERIFY_URL + "?secret=" + recaptchaSecret + "&response=" + captchaResponse),
				Mockito.any(), Mockito.eq(Map.class), Mockito.anyMap()))
				.thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

		boolean result = recaptchaService.verifyCaptcha(captchaResponse);

		Assertions.assertTrue(result);
	}
	
	@Test
	void verificarCaptchaSuccessFalseTest() {
		// Given
		String captchaResponse = "captcha-response";
		RestTemplate restTemplate = Mockito.mock(RestTemplate.class);
		Map<String, Object> responseBody = new HashMap<>();
		responseBody.put("success", false);
		Mockito.when(restTemplateBuilder.build()).thenReturn(restTemplate);
		Mockito.when(restTemplate.postForEntity(
				Mockito.eq(GOOGLE_RECAPTCHA_VERIFY_URL + "?secret=" + recaptchaSecret + "&response=" + captchaResponse),
				Mockito.any(), Mockito.eq(Map.class), Mockito.anyMap()))
				.thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

		boolean result = recaptchaService.verifyCaptcha(captchaResponse);

		Assertions.assertFalse(result);
	}

	@Test
	void verificarCaptchaFalhaTest() {
		// Given
		String captchaResponse = "captcha-response";
		RestTemplate restTemplate = Mockito.mock(RestTemplate.class);
		Map<String, Object> responseBody = new HashMap<>();
		responseBody.put("success", true);
		responseBody.put("score", 0.2);
		Mockito.when(restTemplateBuilder.build()).thenReturn(restTemplate);
		Mockito.when(restTemplate.postForEntity(
						Mockito.eq(GOOGLE_RECAPTCHA_VERIFY_URL + "?secret=" + recaptchaSecret + "&response=" + captchaResponse),
						Mockito.any(), Mockito.eq(Map.class), Mockito.anyMap()))
				.thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

		boolean result = recaptchaService.verifyCaptcha(captchaResponse);

		Assertions.assertFalse(result);
	}
	
	@Test
	void verificarResponseBodyVazioTest() {
		// Given
		String captchaResponse = "captcha-response";
		RestTemplate restTemplate = Mockito.mock(RestTemplate.class);
		Map<String, Object> responseBody = new HashMap<>();
		Mockito.when(restTemplateBuilder.build()).thenReturn(restTemplate);
		Mockito.when(restTemplate.postForEntity(
				Mockito.eq(GOOGLE_RECAPTCHA_VERIFY_URL + "?secret=" + recaptchaSecret + "&response=" + captchaResponse),
				Mockito.any(), Mockito.eq(Map.class), Mockito.anyMap()))
				.thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

		boolean result = recaptchaService.verifyCaptcha(captchaResponse);

		Assertions.assertFalse(result);
	}
	
	@Test
	void verificarResponseBodyNullTest() {
		// Given
		String captchaResponse = "captcha-response";
		RestTemplate restTemplate = Mockito.mock(RestTemplate.class);
		Map<String, Object> responseBody = null;
		Mockito.when(restTemplateBuilder.build()).thenReturn(restTemplate);
		Mockito.when(restTemplate.postForEntity(
				Mockito.eq(GOOGLE_RECAPTCHA_VERIFY_URL + "?secret=" + recaptchaSecret + "&response=" + captchaResponse),
				Mockito.any(), Mockito.eq(Map.class), Mockito.anyMap()))
				.thenReturn(new ResponseEntity<>(responseBody, HttpStatus.OK));

		boolean result = recaptchaService.verifyCaptcha(captchaResponse);

		Assertions.assertFalse(result);
	}
}
