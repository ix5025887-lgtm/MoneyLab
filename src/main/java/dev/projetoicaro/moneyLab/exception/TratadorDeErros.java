package dev.projetoicaro.moneyLab.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

// Transforma as exceções em respostas JSON com o status certo
@RestControllerAdvice
public class TratadorDeErros {

    // @Valid falhou (campo vazio, e-mail inválido, valor negativo...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse validacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(erro -> campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
        return new ErroResponse("Dados inválidos.", campos);
    }

    @ExceptionHandler(CampoInvalidoException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse campoInvalido(CampoInvalidoException e) {
        return new ErroResponse("Dados inválidos.", Map.of(e.getCampo(), e.getMessage()));
    }

    // JSON mal formado, tipo inválido (ex.: "tipo": "XYZ") ou mês/data em formato errado
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class, DateTimeParseException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse requisicaoInvalida(Exception e) {
        return new ErroResponse("Dados inválidos: confira os valores enviados.");
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErroResponse credenciais(CredenciaisInvalidasException e) { return new ErroResponse(e.getMessage()); }

    @ExceptionHandler(NaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErroResponse naoEncontrado(NaoEncontradoException e) { return new ErroResponse(e.getMessage()); }

    @ExceptionHandler(ConflitoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResponse conflito(ConflitoException e) { return new ErroResponse(e.getMessage()); }

    @ExceptionHandler(SaldoInsuficienteException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public ErroResponse saldoInsuficiente(SaldoInsuficienteException e) { return new ErroResponse(e.getMessage()); }
}
