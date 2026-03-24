package br.ufrn.imd.acesso.config;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import br.ufrn.imd.acesso.exceptions.NaoPossuiPermissaoException;
import br.ufrn.imd.acesso.exceptions.RecursoNaoEncontradoException;

@ControllerAdvice
public class ExceptionControllerAdvice {
	@ExceptionHandler(NaoPossuiPermissaoException.class)
	public ModelAndView handleNaoPossuiPermissaoError(HttpServletRequest req, NaoPossuiPermissaoException ex) {
		ModelAndView mav = new ModelAndView();
		mav.setViewName("/error/403");
		mav.setStatus(HttpStatus.FORBIDDEN);
		return mav;
	}
	
	@ExceptionHandler(RecursoNaoEncontradoException.class)
	public ModelAndView handleNaoEncontradoExceptionError(HttpServletRequest req, RecursoNaoEncontradoException ex) {
		ModelAndView mav = new ModelAndView();
		mav.setViewName("/error/404");
		mav.setStatus(HttpStatus.NOT_FOUND);
		return mav;
	}
}
