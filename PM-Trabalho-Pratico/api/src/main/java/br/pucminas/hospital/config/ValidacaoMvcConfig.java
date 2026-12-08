package br.pucminas.hospital.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Validator;
@ControllerAdvice(assignableTypes=br.pucminas.hospital.controller.CadastroTelaController.class)
public class ValidacaoMvcConfig {
 private final Validator validator;
 public ValidacaoMvcConfig(Validator validator){this.validator=validator;}
 @InitBinder public void binder(org.springframework.web.bind.WebDataBinder binder){binder.addValidators(new org.springframework.validation.beanvalidation.SpringValidatorAdapter(validator));}
}
