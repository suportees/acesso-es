package br.ufrn.imd.acesso.commom;

/**
 * A wrapper class to contains request information to thymeleaf
 */
public class RequestInfo {

    private final String uri;

    public RequestInfo(String uri) {
        this.uri = uri;
    }

    public String getUri() {return uri;}
}
