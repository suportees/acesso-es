package br.ufrn.imd.acesso.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelController {
  
  @Autowired
  private Environment environment;

  @ModelAttribute("urlSistema")
  public String getUrlSistema() {
    return environment.getProperty("urlSistema");
  }
}
