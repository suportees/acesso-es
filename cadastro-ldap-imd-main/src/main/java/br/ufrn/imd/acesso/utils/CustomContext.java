package br.ufrn.imd.acesso.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;

@Component
public class CustomContext {

  private static String URL_SISTEMA;

  public static Context getContext() {
    Context ctx = new Context();
    String urlSistema = getUrlSistema();

    ctx.setVariable("urlSistema", urlSistema);
    return ctx;
  }

  @Value("${urlSistema}")
  public void setUrlSistema(String urlSistema) {
    URL_SISTEMA = urlSistema;
  }

  public static String getUrlSistema() {
    return URL_SISTEMA;
  }
}
