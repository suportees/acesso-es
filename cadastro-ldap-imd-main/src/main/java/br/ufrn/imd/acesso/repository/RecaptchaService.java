package br.ufrn.imd.acesso.repository;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class RecaptchaService {

    @Value("${google.recaptcha.secret}") 
    String recaptchaSecret;

    @Autowired
	private RestTemplateBuilder restTemplateBuilder;

    private static final String GOOGLE_RECAPTCHA_VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";    

    public boolean verifyCaptcha(String captchaResponse){

        Map<String, String> body = new HashMap<>();
		    body.put("secret", recaptchaSecret);
		    body.put("response", captchaResponse);

        @SuppressWarnings("rawtypes")
		ResponseEntity<Map> recaptchaResponseEntity = 
            restTemplateBuilder.build()
		        .postForEntity(GOOGLE_RECAPTCHA_VERIFY_URL+
		          "?secret="+this.recaptchaSecret+"&response="+captchaResponse, 
		          body, Map.class, body);

        @SuppressWarnings("unchecked")
		Map<String, Object> responseBody = recaptchaResponseEntity.getBody();
        if (responseBody == null)
        	return false;
        boolean recaptchaSucess = responseBody.containsKey("success") && (Boolean)responseBody.get("success");
        if(recaptchaSucess && responseBody.containsKey("score")){
        	Double score =  (Double) responseBody.get("score");
        	if(score < 0.6) {
        		recaptchaSucess = false;
        	}
        }
        return recaptchaSucess;
    }
    
}

