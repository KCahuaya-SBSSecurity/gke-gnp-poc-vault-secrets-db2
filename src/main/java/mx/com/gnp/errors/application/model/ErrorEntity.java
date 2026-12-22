package mx.com.gnp.errors.application.model;
 
import lombok.Data;
 
@Data
public class ErrorEntity {
    private String code;
    private String message;
}