package co.sena.adso.simuladorclub.error;

import co.sena.adso.simuladorclub.cliente.ProveedorCliente.ProveedorNoDisponibleException;
import co.sena.adso.simuladorclub.cliente.ProveedorCliente.ProveedorRechazadoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorRespuesta> manejarApi(ApiException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorRespuesta(ex.getCodigo(), ex.getMessage()));
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentNotValidException.class,
            HttpMediaTypeNotSupportedException.class
    })
    public ResponseEntity<ErrorRespuesta> manejarSolicitudInvalida(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorRespuesta("SOLICITUD_INVALIDA",
                        "La solicitud es inválida: falta un campo obligatorio o un tipo es incorrecto."));
    }

    @ExceptionHandler(ProveedorRechazadoException.class)
    public ResponseEntity<ErrorRespuesta> manejarProveedorRechazado(ProveedorRechazadoException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorRespuesta("DATOS_RECHAZADOS", ex.getMessage()));
    }

    @ExceptionHandler(ProveedorNoDisponibleException.class)
    public ResponseEntity<ErrorRespuesta> manejarProveedorNoDisponible(ProveedorNoDisponibleException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorRespuesta("PROVEEDOR_NO_DISPONIBLE",
                        "El servicio de matemáticas no respondió."));
    }
}
